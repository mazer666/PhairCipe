#!/usr/bin/env bash
#
# verify.sh — run every gate of the repository, in the order of the pipeline.
#
# WHY: the gates are only worth something when they run together and on every
#      change. This script is what CI calls, and what a contributor runs before
#      a commit. "Every gate" includes Android Lint and the built APK: a
#      promise that is only checked in the sources is not checked.
#
# EXIT CODES
#   0  every gate passed
#   1  at least one gate failed
#   2  usage error
#
# USAGE
#   ./scripts/verify.sh [--skip-build] [-h]
#
#   --skip-build   run the static gates only (no Gradle, no network)
#
# EXAMPLE
#   ./scripts/verify.sh
#

set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SKIP_BUILD=0

usage() {
  sed -n '2,/^$/p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    -h|--help)
      usage
      exit 0
      ;;
    --skip-build)
      SKIP_BUILD=1
      shift
      ;;
    *)
      printf 'ERROR: unknown argument: %s\n' "$1" >&2
      exit 2
      ;;
  esac
done

cd "$ROOT"
failed=0

run() {
  printf '\n── %s\n' "$1"
  shift
  if "$@"; then
    return 0
  fi
  printf 'FAILED: %s\n' "$*"
  failed=1
}

run "file size" ./scripts/check-file-size.sh
run "KDoc headers" python3 scripts/check-kdoc-headers.py
run "strings" python3 scripts/check-strings.py
run "dataset" python3 scripts/check-dataset.py
run "privacy" ./scripts/check-privacy.sh
run "dependencies" ./scripts/check-dependencies.sh
run "secrets" ./scripts/check-secrets.sh
run "documentation links" python3 scripts/check-docs-links.py

if [ "$SKIP_BUILD" -eq 0 ]; then
  run "unit tests" ./gradlew --no-daemon --console=plain :core:test :app:testDebugUnitTest
  run "skipped tests" python3 scripts/check-test-reports.py
  run "lint" ./gradlew --no-daemon --console=plain :app:lintDebug
  run "debug APK" ./gradlew --no-daemon --console=plain :app:assembleDebug
  run "APK contents" ./scripts/check-apk.sh
fi

printf '\n'
if [ "$failed" -eq 0 ]; then
  printf 'verify: every gate passed\n'
  exit 0
fi
printf 'verify: at least one gate failed\n'
exit 1
