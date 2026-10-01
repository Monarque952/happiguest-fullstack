#!/usr/bin/env bash
set -euo pipefail

BASE_DIR=${BASE_DIR:-/srv/happiguest}
ENV_FILE=${ENV_FILE:-$BASE_DIR/.env}
COMPOSE_FILE=${COMPOSE_FILE:-$BASE_DIR/compose.preprod.yml}
BACKUP_DIR=${BACKUP_DIR:-$BASE_DIR/backups}

umask 077
set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a
mkdir -p "$BACKUP_DIR"

db_exec() {
  docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T postgres \
    sh -c 'set -eu; pgpass=$(mktemp); trap "rm -f \"$pgpass\"" EXIT; chmod 600 "$pgpass"; printf "%s:%s:%s:%s:%s\\n" "*" "*" "*" "$POSTGRES_USER" "$POSTGRES_PASSWORD" >"$pgpass"; PGPASSFILE="$pgpass" "$@"' \
    sh "$@"
}

timestamp=$(date -u +%Y%m%dT%H%M%SZ)
dump="$BACKUP_DIR/happiguest-preprod-$timestamp.dump"

db_exec pg_dump --format=custom --no-owner --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" >"$dump"
sha256sum "$dump" >"$dump.sha256"
find "$BACKUP_DIR" -type f -name 'happiguest-preprod-*.dump' -mtime +14 -delete
find "$BACKUP_DIR" -type f -name 'happiguest-preprod-*.dump.sha256' -mtime +14 -delete
printf 'created %s\n' "$dump"
