#!/usr/bin/env bash
set -euo pipefail

BASE_DIR=${BASE_DIR:-/srv/happiguest}
ENV_FILE=${ENV_FILE:-$BASE_DIR/.env}
COMPOSE_FILE=${COMPOSE_FILE:-$BASE_DIR/compose.preprod.yml}
DUMP_FILE=${1:?usage: restore-test.sh /path/to/dump}

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

db_exec() {
  docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T postgres \
    sh -c 'set -eu; pgpass=$(mktemp); trap "rm -f \"$pgpass\"" EXIT; chmod 600 "$pgpass"; printf "%s:%s:%s:%s:%s\\n" "*" "*" "*" "$POSTGRES_USER" "$POSTGRES_PASSWORD" >"$pgpass"; PGPASSFILE="$pgpass" "$@"' \
    sh "$@"
}

restore_db="${POSTGRES_DB}_restore_$(date -u +%Y%m%d%H%M%S)"
cleanup() {
  db_exec dropdb --if-exists --username "$POSTGRES_USER" "$restore_db" >/dev/null 2>&1 || true
}
trap cleanup EXIT

sha256sum --check "$DUMP_FILE.sha256"
db_exec createdb --username "$POSTGRES_USER" "$restore_db"
db_exec pg_restore --exit-on-error --no-owner --username "$POSTGRES_USER" --dbname "$restore_db" <"$DUMP_FILE"
db_exec psql --username "$POSTGRES_USER" --dbname "$restore_db" --tuples-only --no-align \
  --command 'SELECT current_database(), count(*) FROM users;'
printf 'restore test passed for %s\n' "$DUMP_FILE"
