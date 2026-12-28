#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
PROMOTE="$ROOT_DIR/deploy/scripts/promote-production.sh"
ROLLBACK="$ROOT_DIR/deploy/scripts/rollback-production.sh"
PREFLIGHT_ENV="$ROOT_DIR/deploy/scripts/production-preflight.test.sh"
COMPOSE_FILE="$ROOT_DIR/deploy/compose.production.yml"
TEST_DIR=$(mktemp -d)
trap 'rm -rf "$TEST_DIR"' EXIT

cat >"$TEST_DIR/production.env" <<EOF
APP_ENV=production
PRODUCTION_POSTGRES_IMAGE=postgres:16-alpine@sha256:aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
PRODUCTION_API_IMAGE=registry.example/backend:release@sha256:bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
PRODUCTION_WEB_IMAGE=registry.example/web:release@sha256:dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd
PRODUCTION_ORGANIZER_IMAGE=registry.example/organizer:release@sha256:cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
PRODUCTION_GUEST_WEB_IMAGE=registry.example/guest-web:release@sha256:cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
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
POSTGRES_USER=owner
POSTGRES_PASSWORD=postgres_password_value
RUNTIME_DATABASE_USER=runtime
RUNTIME_DATABASE_PASSWORD=runtime_password_value
MIGRATION_DATABASE_USER=migration
MIGRATION_DATABASE_PASSWORD=migration_password_value
JWT_SECRET=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
JWT_ISSUER=https://guest.happinesskolwezi.com
JWT_AUDIENCE=happiguest-organizer
ACCESS_TOKEN_TTL_MINUTES=15
REFRESH_TOKEN_TTL_DAYS=30
LOG_LEVEL=INFO
OFFSITE_BACKUP_COMMAND=true
BACKUP_MAX_AGE_SECONDS=3600
MIN_FREE_SPACE_KB=1
EOF
chmod 600 "$TEST_DIR/production.env"
mkdir -p "$TEST_DIR/backups" "$TEST_DIR/bin" "$TEST_DIR/evidence"
printf 'fixture dump\n' >"$TEST_DIR/backups/production.dump"
sha256sum "$TEST_DIR/backups/production.dump" >"$TEST_DIR/backups/production.dump.sha256"
printf 'current upstream\n' >"$TEST_DIR/current.conf"
printf 'candidate upstream\n' >"$TEST_DIR/candidate.conf"
printf 'previous upstream\n' >"$TEST_DIR/previous.conf"
printf 'smoke fixture\n' >"$TEST_DIR/smoke.mjs"
ln -s current.conf "$TEST_DIR/current.link"
if test -L "$TEST_DIR/current.link"; then
  current_route="$TEST_DIR/current.link"
else
  # Windows Git Bash may materialize symlinks as regular files; Linux deployment
  # exercises the real symlink path through readlink -f.
  current_route="$TEST_DIR/current.conf"
fi

cat >"$TEST_DIR/bin/docker" <<'EOF'
#!/usr/bin/env bash
exit 0
EOF
cat >"$TEST_DIR/bin/curl" <<'EOF'
#!/usr/bin/env bash
if [[ "${CURL_FAIL:-0}" == 1 ]]; then exit 22; fi
exit 0
EOF
cat >"$TEST_DIR/bin/nginx" <<'EOF'
#!/usr/bin/env bash
if [[ "${NGINX_FAIL_TEST:-0}" == 1 && " $* " == *" -t "* ]]; then exit 1; fi
exit 0
EOF
cat >"$TEST_DIR/bin/node" <<'EOF'
#!/usr/bin/env bash
exit 0
EOF
chmod +x "$TEST_DIR/bin/"*

# Make the mode check deterministic under Git Bash; Linux deployment uses the real stat.
real_stat=$(command -v stat)
cat >"$TEST_DIR/bin/stat" <<'EOF'
#!/usr/bin/env bash
last=${!#}
if [[ "$last" == "$PREFLIGHT_TEST_ENV_FILE" && "$*" == *"%a"* ]]; then
  printf '600\n'
elif [[ "$last" == "$PREFLIGHT_TEST_ENV_FILE" && "$*" == *"%u"* ]]; then
  printf '1000\n'
else
  exec "$PREFLIGHT_REAL_STAT" "$@"
fi
EOF
chmod +x "$TEST_DIR/bin/stat"
export PREFLIGHT_TEST_ENV_FILE="$TEST_DIR/production.env"
export PREFLIGHT_REAL_STAT="$real_stat"
export PATH="$TEST_DIR/bin:$PATH"
export PROMOTION_WAIT_ATTEMPTS=2
export PROMOTION_WAIT_DELAY_SECONDS=0

expect_failure() {
  if "$@" >"$TEST_DIR/output" 2>&1; then
    echo 'expected command to fail' >&2
    exit 1
  fi
}

export CURL_FAIL=1
expect_failure bash "$PROMOTE" "$TEST_DIR/production.env" "$COMPOSE_FILE" "$TEST_DIR/backups" "$current_route" "$TEST_DIR/candidate.conf" "$TEST_DIR/evidence" "$TEST_DIR/smoke.mjs" ''
grep -q 'current upstream' "$current_route"

export CURL_FAIL=0
bash "$PROMOTE" "$TEST_DIR/production.env" "$COMPOSE_FILE" "$TEST_DIR/backups" "$current_route" "$TEST_DIR/candidate.conf" "$TEST_DIR/evidence" "$TEST_DIR/smoke.mjs" ''
cmp "$current_route" "$TEST_DIR/candidate.conf"
test -s "$TEST_DIR/evidence/promotion.txt"

bash "$ROLLBACK" "$TEST_DIR/production.env" "$COMPOSE_FILE" "$current_route" "$TEST_DIR/previous.conf" "$TEST_DIR/evidence" "$TEST_DIR/smoke.mjs" ''
cmp "$current_route" "$TEST_DIR/previous.conf"
test -s "$TEST_DIR/evidence/rollback.txt"
echo 'production promotion tests: PASS'
