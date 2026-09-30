#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 6 ]]; then
  echo "usage: $0 ENV_FILE PREVIOUS_COMPOSE_FILE CURRENT_NGINX PREVIOUS_NGINX EVIDENCE_DIR RELEASE_NOTE" >&2
  exit 2
fi

env_file=$1
compose_file=$2
current_config=$3
previous_config=$4
evidence_dir=$5
release_note=$6
[[ -z "$release_note" ]] || { echo 'rollback: unexpected release note argument' >&2; exit 2; }

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a
mkdir -p "$evidence_dir"
[[ -f "$current_config" ]] || { echo 'rollback: current Nginx config is missing' >&2; exit 1; }
[[ -f "$previous_config" ]] || { echo 'rollback: previous Nginx config is missing' >&2; exit 1; }

current_backup="$evidence_dir/pre-rollback.nginx"
cp "$current_config" "$current_backup"
temporary_config="$current_config.tmp.$$"
cp "$previous_config" "$temporary_config"
mv -f "$temporary_config" "$current_config"
if ! nginx -t; then
  cp "$current_backup" "$temporary_config"
  mv -f "$temporary_config" "$current_config"
  echo 'rollback: previous Nginx config failed validation; current route restored' >&2
  exit 1
fi
nginx -s reload

# Re-pin the previous application bundle. No database downgrade is attempted.
docker compose --env-file "$env_file" -f "$compose_file" up -d
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_API_PORT}/health" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}/organizer/login" >/dev/null

{
  echo 'status=PASS'
  echo 'database_downgrade=NOT_ATTEMPTED'
  printf 'rolled_back_at=%s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
} >"$evidence_dir/rollback.txt"
echo 'rollback: PASS (database downgrade not attempted)'
