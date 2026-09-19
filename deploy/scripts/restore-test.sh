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

restore_db="${POSTGRES_DB}_restore_$(date -u +%Y%m%d%H%M%S)"
cleanup() {
  docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T \
    -e PGPASSWORD="$POSTGRES_PASSWORD" postgres \
    dropdb --if-exists --username "$POSTGRES_USER" "$restore_db" >/dev/null 2>&1 || true
}
trap cleanup EXIT

sha256sum --check "$DUMP_FILE.sha256"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T \
  -e PGPASSWORD="$POSTGRES_PASSWORD" postgres \
  createdb --username "$POSTGRES_USER" "$restore_db"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T \
  -e PGPASSWORD="$POSTGRES_PASSWORD" postgres \
  pg_restore --exit-on-error --no-owner --username "$POSTGRES_USER" --dbname "$restore_db" <"$DUMP_FILE"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T \
  -e PGPASSWORD="$POSTGRES_PASSWORD" postgres \
  psql --username "$POSTGRES_USER" --dbname "$restore_db" --tuples-only --no-align \
  --command 'SELECT current_database(), count(*) FROM users;'
printf 'restore test passed for %s\n' "$DUMP_FILE"
