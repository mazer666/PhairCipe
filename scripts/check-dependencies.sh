#!/usr/bin/env bash
#
# check-dependencies.sh — every dependency is declared once and reviewed once.
#
# WHY: docs/CONTRIBUTING.md rule 6 asks for a review (licence, maintenance,
#      security, size) before a dependency is added, and THIRD_PARTY.md is the
#      record of that review. A dependency that is not in the record has not
#      been reviewed; a version that is written into a build file instead of
#      the version catalog is a second source for the same fact.
#
# WHAT IS CHECKED
#   1. every module of the version catalog appears in THIRD_PARTY.md
#   2. no build file names a module or a version directly
#
# EXIT CODES
#   0  every dependency is declared and documented
#   1  at least one check failed
#   2  usage error
#
# USAGE
#   ./scripts/check-dependencies.sh [-h]
#
# EXAMPLE
#   ./scripts/check-dependencies.sh
#

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CATALOG="$ROOT/gradle/libs.versions.toml"
THIRD_PARTY="$ROOT/THIRD_PARTY.md"

usage() {
  sed -n '2,30p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

if [ "$#" -gt 0 ] && { [ "$1" = "-h" ] || [ "$1" = "--help" ]; }; then
  usage
  exit 0
fi

[ -f "$CATALOG" ] || { printf 'ERROR: missing %s\n' "$CATALOG" >&2; exit 2; }
[ -f "$THIRD_PARTY" ] || { printf 'ERROR: missing %s\n' "$THIRD_PARTY" >&2; exit 2; }

errors=0
modules=0

while IFS= read -r module; do
  modules=$((modules + 1))
  artifact=$(printf '%s\n' "$module" | sed 's|^[^:]*:||')
  if ! grep -Fq "$artifact" "$THIRD_PARTY"; then
    printf 'ERROR %s is not documented in THIRD_PARTY.md\n' "$module"
    errors=$((errors + 1))
  fi
done < <(grep -oE 'module = "[^"]+"' "$CATALOG" | sed 's/module = "//; s/"$//' | sort -u)

while IFS= read -r build; do
  [ -n "$build" ] || continue
  relative=$(printf '%s\n' "$build" | sed "s|^$ROOT/||")
  if matches=$(grep -nE '(implementation|api|compileOnly|testImplementation|debugImplementation|classpath)\("' "$build"); then
    printf 'ERROR %s names a module directly:\n%s\n' "$relative" "$matches"
    errors=$((errors + 1))
  fi
  if matches=$(grep -nE 'version\s*=\s*"' "$build"); then
    printf 'ERROR %s names a version directly:\n%s\n' "$relative" "$matches"
    errors=$((errors + 1))
  fi
done < <(find "$ROOT" -name '*.gradle.kts' -not -path '*/build/*' -not -path '*/.gradle/*' | sort)

printf 'check-dependencies: %s modules checked, %s problems\n' "$modules" "$errors"
[ "$errors" -eq 0 ] || exit 1
exit 0
