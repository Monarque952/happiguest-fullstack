#!/usr/bin/env bash
set -euo pipefail

BASE_DIR=${BASE_DIR:-/srv/happiguest}
ENV_FILE=${ENV_FILE:-$BASE_DIR/.env}
COMPOSE_FILE=${COMPOSE_FILE:-$BASE_DIR/compose.preprod.yml}

docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" restart api
for attempt in $(seq 1 30); do
  if curl --fail --silent http://127.0.0.1:3501/ready >/dev/null; then
    printf 'controlled api restart passed on attempt %s\n' "$attempt"
    exit 0
  fi
  sleep 2
done
printf 'api did not become ready after controlled restart\n' >&2
exit 1
