#!/usr/bin/env bash
set -euo pipefail

if [[ $# -gt 2 ]]; then
  echo "usage: $0 [ENV_FILE] [COMPOSE_FILE]" >&2
  exit 2
fi

env_file=${1:-/opt/happiguest/production/.env}
compose_file=${2:-/opt/happiguest/production/compose.production.yml}

[[ ${EUID:-$(id -u)} -eq 0 ]] || { echo 'smtp: run as root' >&2; exit 1; }
[[ -f "$env_file" ]] || { echo 'smtp: env file is missing' >&2; exit 1; }
[[ -f "$compose_file" ]] || { echo 'smtp: compose file is missing' >&2; exit 1; }
# Follow a deployment symlink (for example .env -> production.env) and check
# the permissions of the file that actually contains the environment values.
[[ "$(stat -Lc '%a' "$env_file")" == '600' ]] || { echo 'smtp: env file must have mode 0600' >&2; exit 1; }

smtp_user='contact@happinesskolwezi.com'
smtp_from='contact@happinesskolwezi.com'
read -r -s -p "Mot de passe SMTP pour ${smtp_user}: " smtp_password
printf '\n'
[[ -n "$smtp_password" ]] || { echo 'smtp: password is empty' >&2; exit 1; }

tmp_file=$(mktemp "${env_file}.smtp.XXXXXX")
trap 'rm -f "$tmp_file"; unset smtp_password' EXIT
chmod 600 "$tmp_file"

while IFS= read -r line || [[ -n "$line" ]]; do
  case "$line" in
    ONBOARDING_SMTP_HOST=*|ONBOARDING_SMTP_PORT=*|ONBOARDING_SMTP_FROM=*|ONBOARDING_SMTP_USER=*|ONBOARDING_SMTP_PASSWORD=*|ONBOARDING_WEB_ORIGIN=*)
      continue
      ;;
  esac
  printf '%s\n' "$line" >>"$tmp_file"
done <"$env_file"

printf '%s\n' \
  'ONBOARDING_SMTP_HOST=smtp.hostinger.com' \
  'ONBOARDING_SMTP_PORT=587' \
  "ONBOARDING_SMTP_FROM=$smtp_from" \
  "ONBOARDING_SMTP_USER=$smtp_user" \
  "ONBOARDING_SMTP_PASSWORD=$smtp_password" \
  'ONBOARDING_WEB_ORIGIN=https://guest.happinesskolwezi.com' >>"$tmp_file"

chown --reference="$env_file" "$tmp_file"
docker compose --env-file "$tmp_file" -f "$compose_file" config --quiet
install -o root -g root -m 600 "$tmp_file" "$env_file"
printf 'smtp: configuration validated and installed for %s\n' "$smtp_user"
