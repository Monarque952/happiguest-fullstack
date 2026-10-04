#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 7 ]]; then
  echo "usage: $0 ENV_FILE PREVIOUS_COMPOSE_FILE CURRENT_NGINX PREVIOUS_NGINX EVIDENCE_DIR SMOKE_SCRIPT RELEASE_NOTE" >&2
  exit 2
fi

env_file=$1
compose_file=$2
current_config=$3
previous_config=$4
evidence_dir=$5
smoke_script=$6
release_note=$7
[[ -z "$release_note" ]] || { echo 'rollback: unexpected release note argument' >&2; exit 2; }
[[ -n "$smoke_script" && -f "$smoke_script" ]] || { echo 'rollback: Organizer smoke script is required' >&2; exit 1; }

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a
mkdir -p "$evidence_dir"
[[ -f "$current_config" ]] || { echo 'rollback: current Nginx config is missing' >&2; exit 1; }
[[ -f "$previous_config" ]] || { echo 'rollback: previous Nginx config is missing' >&2; exit 1; }
route_target="$current_config"
if [[ -L "$current_config" ]]; then
  route_target=$(readlink -f "$current_config")
fi

current_backup="$evidence_dir/pre-rollback.nginx"
cp "$route_target" "$current_backup"
temporary_config="$route_target.tmp.$$"
cp "$previous_config" "$temporary_config"
mv -f "$temporary_config" "$route_target"
if ! nginx -t; then
  cp "$current_backup" "$temporary_config"
  mv -f "$temporary_config" "$route_target"
  echo 'rollback: previous Nginx config failed validation; current route restored' >&2
  exit 1
fi
nginx -s reload

# Re-pin the previous application bundle. No database downgrade is attempted.
docker compose --env-file "$env_file" -f "$compose_file" up -d
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_API_PORT}/health" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_WEB_PORT}/login" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}/organizer/login" >/dev/null
ORGANIZER_BASE_URL="http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}" node "$smoke_script"

{
  echo 'status=PASS'
  echo 'database_downgrade=NOT_ATTEMPTED'
  printf 'rolled_back_at=%s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
} >"$evidence_dir/rollback.txt"
echo 'rollback: PASS (database downgrade not attempted)'
