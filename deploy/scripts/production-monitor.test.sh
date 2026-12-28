#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
MONITOR="$ROOT_DIR/deploy/scripts/production-monitor.sh"
TEST_DIR=$(mktemp -d)
trap 'rm -rf "$TEST_DIR"' EXIT
mkdir -p "$TEST_DIR/bin" "$TEST_DIR/backups"

cat >"$TEST_DIR/production.env" <<EOF
PRODUCTION_API_PORT=3601
PRODUCTION_WEB_PORT=3500
PRODUCTION_ORGANIZER_PORT=3602
PRODUCTION_GUEST_WEB_PORT=3603
EOF
printf 'fixture dump\n' >"$TEST_DIR/backups/production.dump"
sha256sum "$TEST_DIR/backups/production.dump" >"$TEST_DIR/backups/production.dump.sha256"
cat >"$TEST_DIR/bin/curl" <<'EOF'
#!/usr/bin/env bash
[[ "${MONITOR_CURL_FAIL:-0}" != 1 ]]
EOF
cat >"$TEST_DIR/bin/docker" <<'EOF'
#!/usr/bin/env bash
exit 0
EOF
chmod +x "$TEST_DIR/bin/curl" "$TEST_DIR/bin/docker"
export PATH="$TEST_DIR/bin:$PATH"

MONITOR_CURL_FAIL=0 bash "$MONITOR" "$TEST_DIR/production.env" "$ROOT_DIR/deploy/compose.production.yml" "$TEST_DIR/backups" | grep -q 'monitor: PASS'
printf 'relative-path fixture\n' >"$TEST_DIR/backups/relative.dump"
sha256sum "$TEST_DIR/backups/relative.dump" | sed "s#$TEST_DIR/backups/##" >"$TEST_DIR/backups/relative.dump.sha256"
MONITOR_CURL_FAIL=0 bash "$MONITOR" "$TEST_DIR/production.env" "$ROOT_DIR/deploy/compose.production.yml" "$TEST_DIR/backups" | grep -q 'monitor: PASS'
if MONITOR_CURL_FAIL=1 bash "$MONITOR" "$TEST_DIR/production.env" "$ROOT_DIR/deploy/compose.production.yml" "$TEST_DIR/backups" >"$TEST_DIR/failure" 2>&1; then
  echo 'monitor failure path unexpectedly passed' >&2
  exit 1
fi
echo 'production monitor tests: PASS'
