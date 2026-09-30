#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 8 ]]; then
  echo "usage: $0 ENV_FILE COMPOSE_FILE BACKUP_DIR CURRENT_NGINX CANDIDATE_NGINX EVIDENCE_DIR SMOKE_SCRIPT RELEASE_NOTE" >&2
  exit 2
fi

env_file=$1
compose_file=$2
backup_dir=$3
current_config=$4
candidate_config=$5
evidence_dir=$6
smoke_script=$7
release_note=$8
[[ -z "$release_note" ]] || { echo 'promotion: unexpected release note argument' >&2; exit 2; }

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a
mkdir -p "$evidence_dir"
[[ -f "$current_config" ]] || { echo 'promotion: current Nginx config is missing' >&2; exit 1; }
[[ -f "$candidate_config" ]] || { echo 'promotion: candidate Nginx config is missing' >&2; exit 1; }

script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
"$script_dir/production-preflight.sh" "$env_file" "$compose_file" "$backup_dir"
docker compose --env-file "$env_file" -f "$compose_file" up -d

wait_for() {
  local url=$1
  local attempts=${PROMOTION_WAIT_ATTEMPTS:-30}
  local delay=${PROMOTION_WAIT_DELAY_SECONDS:-1}
  while (( attempts > 0 )); do
    if curl --fail --silent --show-error --max-time 5 "$url" >/dev/null; then
      return 0
    fi
    attempts=$((attempts - 1))
    sleep "$delay"
  done
  return 1
}

api_url="http://127.0.0.1:${PRODUCTION_API_PORT}/health"
organizer_url="http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}/organizer/login"
wait_for "$api_url" || { echo 'promotion: candidate API did not become healthy' >&2; exit 1; }
wait_for "$organizer_url" || { echo 'promotion: candidate Organizer did not become healthy' >&2; exit 1; }

if [[ -n "$smoke_script" ]]; then
  ORGANIZER_BASE_URL="http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}" node "$smoke_script"
fi

nginx -t -c "$candidate_config"
cp "$current_config" "$evidence_dir/pre-cutover.nginx"
temporary_config="$current_config.tmp.$$"
cp "$candidate_config" "$temporary_config"
mv -f "$temporary_config" "$current_config"
if ! nginx -t; then
  cp "$evidence_dir/pre-cutover.nginx" "$temporary_config"
  mv -f "$temporary_config" "$current_config"
  echo 'promotion: candidate Nginx config failed validation; current route restored' >&2
  exit 1
fi
nginx -s reload

{
  echo 'status=PASS'
  printf 'release_commit=%s\n' "${RELEASE_COMMIT:-unknown}"
  printf 'api_image=%s\n' "$PRODUCTION_API_IMAGE"
  printf 'organizer_image=%s\n' "$PRODUCTION_ORGANIZER_IMAGE"
  printf 'promoted_at=%s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
} >"$evidence_dir/promotion.txt"
echo 'promotion: PASS'
