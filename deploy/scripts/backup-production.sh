#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 3 ]]; then
  echo "usage: $0 ENV_FILE COMPOSE_FILE BACKUP_DIR" >&2
  exit 2
fi

env_file=$1
compose_file=$2
backup_dir=$3
umask 077

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a
mkdir -p "$backup_dir"

timestamp=$(date -u +%Y%m%dT%H%M%SZ)
dump="$backup_dir/happiguest-production-$timestamp.dump"

docker compose --env-file "$env_file" -f "$compose_file" exec -T postgres \
  sh -c 'set -eu; pgpass=$(mktemp); trap "rm -f \"$pgpass\"" EXIT; chmod 600 "$pgpass"; printf "%s:%s:%s:%s:%s\\n" "*" "*" "*" "$POSTGRES_USER" "$POSTGRES_PASSWORD" >"$pgpass"; PGPASSFILE="$pgpass" pg_dump --format=custom --no-owner --username "$POSTGRES_USER" --dbname "$POSTGRES_DB"' \
  >"$dump"

sha256sum "$dump" >"$dump.sha256"

[[ -n "${OFFSITE_BACKUP_COMMAND:-}" ]] || { echo 'backup: off-site command is not configured' >&2; exit 1; }
bash -c "$OFFSITE_BACKUP_COMMAND" -- "$dump" "$dump.sha256"

find "$backup_dir" -type f -name 'happiguest-production-*.dump' -mtime +14 -delete
find "$backup_dir" -type f -name 'happiguest-production-*.dump.sha256' -mtime +14 -delete
printf 'backup: created local dump and completed off-site command\n'
