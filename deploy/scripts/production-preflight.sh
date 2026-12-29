#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 3 ]]; then
  echo "usage: $0 ENV_FILE COMPOSE_FILE BACKUP_DIR" >&2
  exit 2
fi

env_file=$1
compose_file=$2
backup_dir=$3

[[ -f "$env_file" ]] || { echo 'preflight: env file is missing' >&2; exit 1; }
[[ -f "$compose_file" ]] || { echo 'preflight: compose file is missing' >&2; exit 1; }
[[ -d "$backup_dir" ]] || { echo 'preflight: backup directory is missing' >&2; exit 1; }

mode=$(stat -c '%a' "$env_file")
[[ "$mode" == '600' ]] || { echo 'preflight: env file must have mode 0600' >&2; exit 1; }
if [[ "$(id -u)" == '0' ]]; then
  owner=$(stat -c '%u' "$env_file")
  [[ "$owner" == '0' ]] || { echo 'preflight: env file must be root-owned' >&2; exit 1; }
fi
umask 077

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a

required=(
  APP_ENV PRODUCTION_POSTGRES_IMAGE PRODUCTION_API_IMAGE PRODUCTION_WEB_IMAGE PRODUCTION_ORGANIZER_IMAGE PRODUCTION_GUEST_WEB_IMAGE
  PRODUCTION_API_PORT PRODUCTION_WEB_PORT PRODUCTION_ORGANIZER_PORT PRODUCTION_GUEST_WEB_PORT
  HAPPIGUEST_BACKEND_URL HAPPIGUEST_API_BASE_URL GUEST_WEB_ORIGIN
  ONBOARDING_SMTP_HOST ONBOARDING_SMTP_PORT ONBOARDING_SMTP_FROM ONBOARDING_SMTP_USER
  ONBOARDING_SMTP_PASSWORD ONBOARDING_WEB_ORIGIN
  POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD RUNTIME_DATABASE_USER
  RUNTIME_DATABASE_PASSWORD MIGRATION_DATABASE_USER MIGRATION_DATABASE_PASSWORD
  JWT_SECRET JWT_ISSUER JWT_AUDIENCE ACCESS_TOKEN_TTL_MINUTES REFRESH_TOKEN_TTL_DAYS
  LOG_LEVEL OFFSITE_BACKUP_COMMAND BACKUP_MAX_AGE_SECONDS MIN_FREE_SPACE_KB
)
for name in "${required[@]}"; do
  value=${!name-}
  [[ -n "$value" ]] || { echo "preflight: required configuration is missing ($name)" >&2; exit 1; }
  case "${value,,}" in
    '<'*'>'|changeme|change-me|replace-me|default|example|offsite_destination_required|configure-after-independent-destination|backup_deferred_by_operator)
      echo "preflight: placeholder configuration is not allowed ($name)" >&2
      exit 1
      ;;
  esac
done

for name in PRODUCTION_POSTGRES_IMAGE PRODUCTION_API_IMAGE PRODUCTION_WEB_IMAGE PRODUCTION_ORGANIZER_IMAGE PRODUCTION_GUEST_WEB_IMAGE; do
  value=${!name}
  [[ "$value" =~ @sha256:[0-9a-fA-F]{64}$ ]] || {
    echo "preflight: image must be digest-pinned ($name)" >&2
    exit 1
  }
done

[[ ${#JWT_SECRET} -ge 64 ]] || { echo 'preflight: JWT secret is too short' >&2; exit 1; }
[[ ${#POSTGRES_PASSWORD} -ge 16 ]] || { echo 'preflight: PostgreSQL password is too short' >&2; exit 1; }
[[ ${#RUNTIME_DATABASE_PASSWORD} -ge 16 ]] || { echo 'preflight: runtime database password is too short' >&2; exit 1; }
[[ ${#MIGRATION_DATABASE_PASSWORD} -ge 16 ]] || { echo 'preflight: migration database password is too short' >&2; exit 1; }

available_kb=$(df -Pk "$backup_dir" | awk 'NR == 2 { print $4 }')
[[ "$available_kb" =~ ^[0-9]+$ ]] || { echo 'preflight: free disk space could not be measured' >&2; exit 1; }
[[ "$available_kb" -ge "$MIN_FREE_SPACE_KB" ]] || { echo 'preflight: free disk space is below the configured threshold' >&2; exit 1; }

docker compose --env-file "$env_file" -f "$compose_file" config --quiet

latest_dump=$(find "$backup_dir" -maxdepth 1 -type f -name '*.dump' -printf '%T@ %p\n' | sort -nr | sed -n '1s/^[^ ]* //p')
[[ -n "$latest_dump" ]] || { echo 'preflight: no PostgreSQL dump found' >&2; exit 1; }
checksum_file="$latest_dump.sha256"
[[ -f "$checksum_file" ]] || { echo 'preflight: dump checksum is missing' >&2; exit 1; }
sha256sum -c "$checksum_file" >/dev/null
now=$(date +%s)
dump_time=$(stat -c '%Y' "$latest_dump")
age=$((now - dump_time))
[[ "$age" -le "$BACKUP_MAX_AGE_SECONDS" ]] || { echo 'preflight: latest backup is stale' >&2; exit 1; }

printf 'preflight: PASS (images, secrets, compose, backup and off-site command configured)\n'
