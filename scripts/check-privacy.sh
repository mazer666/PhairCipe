#!/usr/bin/env bash
#
# check-privacy.sh — the app promises to work offline and to ask for nothing.
#
# WHY: PRIVACY.md says that PhairCipe declares no permission, opens no
#      connection and collects nothing. That promise is only worth something
#      when a change that breaks it fails the build instead of being noticed
#      months later.
#
# WHAT IS CHECKED
#   1. the manifest declares no permission
#   2. the manifest does not export a provider
#   3. no Kotlin source uses a network API
#   4. every address in the Kotlin sources is on the allow list
#      (scripts/allowlists/urls.txt)
#
# EXIT CODES
#   0  the promise holds
#   1  at least one check failed
#   2  usage error
#
# USAGE
#   ./scripts/check-privacy.sh [-h]
#
# EXAMPLE
#   ./scripts/check-privacy.sh
#

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MANIFEST="$ROOT/app/src/main/AndroidManifest.xml"
ALLOWLIST="$ROOT/scripts/allowlists/urls.txt"
SOURCES="$ROOT/app/src/main/kotlin $ROOT/core/src/main/kotlin"
NETWORK_API='java\.net\.|HttpURLConnection|URLConnection|okhttp3|retrofit2|WebView|Socket\(|DatagramSocket|InetAddress'

usage() {
  sed -n '2,30p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

if [ "$#" -gt 0 ] && { [ "$1" = "-h" ] || [ "$1" = "--help" ]; }; then
  usage
  exit 0
fi

[ -f "$MANIFEST" ] || { printf 'ERROR: missing %s\n' "$MANIFEST" >&2; exit 2; }
[ -f "$ALLOWLIST" ] || { printf 'ERROR: missing %s\n' "$ALLOWLIST" >&2; exit 2; }

errors=0

if grep -q 'uses-permission' "$MANIFEST"; then
  printf 'ERROR the manifest declares a permission:\n'
  grep -n 'uses-permission' "$MANIFEST"
  errors=$((errors + 1))
fi

if grep -A6 '<provider' "$MANIFEST" | grep -q 'android:exported="true"'; then
  printf 'ERROR the manifest exports a provider\n'
  errors=$((errors + 1))
fi

for source in $SOURCES; do
  if matches=$(grep -rnE "$NETWORK_API" "$source" 2>/dev/null); then
    printf 'ERROR a source uses a network API:\n%s\n' "$matches"
    errors=$((errors + 1))
  fi
  while IFS= read -r url; do
    [ -n "$url" ] || continue
    if ! grep -Fxq "$url" "$ALLOWLIST"; then
      printf 'ERROR %s is not on the allow list of addresses\n' "$url"
      errors=$((errors + 1))
    fi
  done < <(grep -rhoE 'https?://[A-Za-z0-9./_#?=&%-]+' "$source" 2>/dev/null | sed 's/[.,)]*$//' | sort -u)
done

printf 'check-privacy: %s problems\n' "$errors"
[ "$errors" -eq 0 ] || exit 1
exit 0
