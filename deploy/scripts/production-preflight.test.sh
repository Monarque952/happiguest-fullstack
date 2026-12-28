#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
PREFLIGHT="$ROOT_DIR/deploy/scripts/production-preflight.sh"
COMPOSE_FILE="$ROOT_DIR/deploy/compose.production.yml"
TEST_DIR=$(mktemp -d)
trap 'rm -rf "$TEST_DIR"' EXIT

write_env() {
  local path=$1
  local offsite=${2-true}
  cat >"$path" <<EOF
APP_ENV=production
PRODUCTION_POSTGRES_IMAGE=postgres:16-alpine@sha256:aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
PRODUCTION_API_IMAGE=registry.example/happiguest-backend:release-test@sha256:bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
PRODUCTION_WEB_IMAGE=registry.example/happiguest-web:release-test@sha256:dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd
PRODUCTION_ORGANIZER_IMAGE=registry.example/happiguest-organizer:release-test@sha256:cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
PRODUCTION_GUEST_WEB_IMAGE=registry.example/happiguest-guest-web:release-test@sha256:cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
PRODUCTION_API_PORT=3601
PRODUCTION_WEB_PORT=3500
PRODUCTION_ORGANIZER_PORT=3602
PRODUCTION_GUEST_WEB_PORT=3603
HAPPIGUEST_API_BASE_URL=http://api:8080
HAPPIGUEST_BACKEND_URL=http://api:8080
GUEST_WEB_ORIGIN=https://invite.happinesskolwezi.com
ONBOARDING_SMTP_HOST=smtp.hostinger.com
ONBOARDING_SMTP_PORT=587
ONBOARDING_SMTP_FROM=contact@happinesskolwezi.com
ONBOARDING_SMTP_USER=contact@happinesskolwezi.com
ONBOARDING_SMTP_PASSWORD=smtp_password_value
ONBOARDING_WEB_ORIGIN=https://guest.happinesskolwezi.com
POSTGRES_DB=production
POSTGRES_USER=postgres_owner
POSTGRES_PASSWORD=postgres_password_value
RUNTIME_DATABASE_USER=runtime_user
RUNTIME_DATABASE_PASSWORD=runtime_password_value
MIGRATION_DATABASE_USER=migration_user
MIGRATION_DATABASE_PASSWORD=migration_password_value
JWT_SECRET=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
JWT_ISSUER=https://guest.happinesskolwezi.com
JWT_AUDIENCE=happiguest-organizer
ACCESS_TOKEN_TTL_MINUTES=15
REFRESH_TOKEN_TTL_DAYS=30
LOG_LEVEL=INFO
OFFSITE_BACKUP_COMMAND=$offsite
BACKUP_MAX_AGE_SECONDS=3600
MIN_FREE_SPACE_KB=1
EOF
  chmod 600 "$path"
}

expect_failure() {
  local label=$1
  shift
  if "$@" >"$TEST_DIR/output" 2>&1; then
    echo "FAIL: $label unexpectedly passed" >&2
    exit 1
  fi
  if grep -Eq 'aaaaaaaaaaaaaaaa|password_value|runtime_password|smtp_password' "$TEST_DIR/output"; then
    echo "FAIL: $label leaked a secret" >&2
    exit 1
  fi
}

valid_env="$TEST_DIR/production.env"
write_env "$valid_env"
mkdir -p "$TEST_DIR/backups"
printf 'fixture dump\n' >"$TEST_DIR/backups/production.dump"
sha256sum "$TEST_DIR/backups/production.dump" >"$TEST_DIR/backups/production.dump.sha256"

# Git Bash on Windows applies a process umask when reporting POSIX modes.
# Keep the mode assertions deterministic here; the real mode check is also
# exercised on the Linux VPS during deployment verification.
real_stat=$(command -v stat)
mkdir -p "$TEST_DIR/bin"
cat >"$TEST_DIR/bin/stat" <<'EOF'
#!/usr/bin/env bash
last=${!#}
if [[ "$last" == "$PREFLIGHT_TEST_ENV_FILE" && "$*" == *"%a"* ]]; then
  printf '%s\n' "${PREFLIGHT_EXPECT_MODE:-600}"
elif [[ "$last" == "$PREFLIGHT_TEST_ENV_FILE" && "$*" == *"%u"* ]]; then
  printf '1000\n'
else
  exec "$PREFLIGHT_REAL_STAT" "$@"
fi
EOF
chmod +x "$TEST_DIR/bin/stat"
export PREFLIGHT_TEST_ENV_FILE="$valid_env"
export PREFLIGHT_REAL_STAT="$real_stat"
export PATH="$TEST_DIR/bin:$PATH"

expect_failure 'missing env file' bash "$PREFLIGHT" "$TEST_DIR/missing.env" "$COMPOSE_FILE" "$TEST_DIR/backups"

chmod 644 "$valid_env"
export PREFLIGHT_EXPECT_MODE=644
expect_failure 'insecure env mode' bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups"
chmod 600 "$valid_env"
export PREFLIGHT_EXPECT_MODE=600

sed -i 's#PRODUCTION_API_IMAGE=.*#PRODUCTION_API_IMAGE=registry.example/happiguest-backend:latest#' "$valid_env"
expect_failure 'mutable image' bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups"
write_env "$valid_env"

write_env "$valid_env" ''
expect_failure 'missing offsite destination' bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups"
write_env "$valid_env" OFFSITE_DESTINATION_REQUIRED
expect_failure 'placeholder offsite destination' bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups"
write_env "$valid_env" BACKUP_DEFERRED_BY_OPERATOR
expect_failure 'deferred offsite backup' bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups"
write_env "$valid_env"

output=$(bash "$PREFLIGHT" "$valid_env" "$COMPOSE_FILE" "$TEST_DIR/backups")
grep -q 'preflight: PASS' <<<"$output"
echo 'production preflight tests: PASS'
