#!/usr/bin/env bash
#
# check-secrets.sh — no credential and no local configuration in the repository.
#
# WHY: a token that is committed once stays in the history even after it is
#      removed. The check looks at the files that are tracked, which is where a
#      secret would be published from.
#
# WHAT IS CHECKED
#   1. no tracked file is a credential file (.env, key, keystore, local.properties)
#   2. no tracked file contains a known token pattern
#
# EXIT CODES
#   0  nothing found
#   1  at least one finding
#   2  usage error
#
# USAGE
#   ./scripts/check-secrets.sh [-h]
#
# EXAMPLE
#   ./scripts/check-secrets.sh
#

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
FORBIDDEN_NAMES='(^|/)\.env($|\.)|\.pem$|\.jks$|\.keystore$|\.p12$|(^|/)local\.properties$|(^|/)id_rsa$'
FORBIDDEN_CONTENT='ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----|Authorization: [Bb]earer [A-Za-z0-9._-]{20,}'

usage() {
  sed -n '2,28p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

if [ "$#" -gt 0 ] && { [ "$1" = "-h" ] || [ "$1" = "--help" ]; }; then
  usage
  exit 0
fi

cd "$ROOT"
if git rev-parse --git-dir >/dev/null 2>&1; then
  mapfile -t files < <(git ls-files)
else
  mapfile -t files < <(find . -type f -not -path './.git/*' -not -path '*/build/*' -not -path '*/.gradle/*' | sed 's|^\./||' | sort)
fi

errors=0
checked=0
for file in "${files[@]}"; do
  [ -f "$file" ] || continue
  checked=$((checked + 1))
  if printf '%s' "$file" | grep -Eq "$FORBIDDEN_NAMES"; then
    printf 'ERROR %s is a credential or local configuration file\n' "$file"
    errors=$((errors + 1))
  fi
  if matches=$(grep -nE "$FORBIDDEN_CONTENT" "$file" 2>/dev/null); then
    printf 'ERROR %s contains a token pattern:\n%s\n' "$file" "$matches"
    errors=$((errors + 1))
  fi
done

printf 'check-secrets: %s files checked, %s findings\n' "$checked" "$errors"
[ "$errors" -eq 0 ] || exit 1
exit 0
