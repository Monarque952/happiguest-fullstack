#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 3 ]]; then
  echo "usage: $0 ENV_FILE COMPOSE_FILE BACKUP_DIR" >&2
  exit 2
fi

env_file=$1
compose_file=$2
backup_dir=$3
set -a
# shellcheck disable=SC1090
source "$env_file"
set +a

curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_API_PORT}/health" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_API_PORT}/ready" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_WEB_PORT}/login" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_ORGANIZER_PORT}/organizer/login" >/dev/null
curl --fail --silent --show-error --max-time 5 "http://127.0.0.1:${PRODUCTION_GUEST_WEB_PORT}/" >/dev/null
docker compose --env-file "$env_file" -f "$compose_file" ps --status running >/dev/null
latest_dump=$(find "$backup_dir" -maxdepth 1 -type f -name '*.dump' -printf '%T@ %p\n' | sort -nr | sed -n '1s/^[^ ]* //p')
[[ -n "$latest_dump" ]] || { echo 'monitor: no backup found' >&2; exit 1; }
expected_hash=$(awk 'NF { print $1; exit }' "$latest_dump.sha256")
actual_hash=$(sha256sum "$latest_dump" | awk '{ print $1 }')
[[ -n "$expected_hash" && "$expected_hash" == "$actual_hash" ]] || {
  echo 'monitor: backup checksum mismatch' >&2
  exit 1
}
echo 'monitor: PASS'
