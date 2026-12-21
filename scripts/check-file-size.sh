#!/usr/bin/env bash
#
# check-file-size.sh — enforce the PhairCipe source file size rule.
#
# WHY: docs/CONTRIBUTING.md rule 1 forbids oversized source files. A file that
#      grows past the limit is hard to review, hard to split and usually hides
#      more than one responsibility. The check runs in CI, where it is cheap to
#      enforce, instead of during a code review.
#
# LIMITS
#   soft limit  400 lines  -> reported as WARNING, does not fail the run
#   hard limit  550 lines  -> reported as ERROR, fails the run (exit 1)
#
# EXIT CODES
#   0  no hard violation (soft-limit warnings may still be printed)
#   1  at least one file is above the hard limit
#      (or above the soft limit when --strict is given)
#   2  usage error (unknown argument, missing value)
#
# USAGE
#   ./scripts/check-file-size.sh [options]
#
#   --root DIR        directory to scan (default: the repository root)
#   --soft-limit N    soft limit in lines (default: 400)
#   --hard-limit N    hard limit in lines (default: 550)
#   --ext EXT         file extension to check, repeatable (default: .kt)
#   --strict          treat soft-limit violations as errors as well
#   -h, --help        show this help and exit 0
#
# EXAMPLE
#   ./scripts/check-file-size.sh --strict
#

set -euo pipefail

SOFT_LIMIT=400
HARD_LIMIT=550
STRICT=0
ROOT=""
EXTENSIONS=".kt"

usage() {
  sed -n '2,30p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

die_usage() {
  printf 'ERROR: %s\n' "$1" >&2
  printf 'Try "%s --help" for usage.\n' "$0" >&2
  exit 2
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    -h|--help)
      usage
      exit 0
      ;;
    --strict)
      STRICT=1
      shift
      ;;
    --root)
      [ "$#" -ge 2 ] || die_usage "--root requires a directory argument"
      ROOT="$2"
      shift 2
      ;;
    --soft-limit)
      [ "$#" -ge 2 ] || die_usage "--soft-limit requires a number"
      SOFT_LIMIT="$2"
      shift 2
      ;;
    --hard-limit)
      [ "$#" -ge 2 ] || die_usage "--hard-limit requires a number"
      HARD_LIMIT="$2"
      shift 2
      ;;
    --ext)
      [ "$#" -ge 2 ] || die_usage "--ext requires a file extension"
      EXTENSIONS="$EXTENSIONS $2"
      shift 2
      ;;
    *)
      die_usage "unknown argument: $1"
      ;;
  esac
done

if [ -z "$ROOT" ]; then
  ROOT="$(cd "$(dirname "$0")/.." && pwd)"
fi
[ -d "$ROOT" ] || die_usage "not a directory: $ROOT"

checked=0
warnings=0
errors=0
for ext in $EXTENSIONS; do
  while IFS= read -r file; do
    lines=$(wc -l < "$file")
    rel=$(printf '%s\n' "$file" | sed "s|^$ROOT/||")
    checked=$((checked + 1))
    if [ "$lines" -gt "$HARD_LIMIT" ]; then
      printf 'ERROR   %s: %s lines (hard limit %s)\n' "$rel" "$lines" "$HARD_LIMIT"
      errors=$((errors + 1))
    elif [ "$lines" -gt "$SOFT_LIMIT" ]; then
      printf 'WARNING %s: %s lines (soft limit %s)\n' "$rel" "$lines" "$SOFT_LIMIT"
      warnings=$((warnings + 1))
    fi
  done < <(find "$ROOT" -type d \( -name build -o -name .git -o -name .gradle \) -prune -o -type f -name "*$ext" -print | sort)
done

printf 'check-file-size: %s files checked, %s warnings, %s errors\n' "$checked" "$warnings" "$errors"
if [ "$errors" -gt 0 ]; then
  exit 1
fi
if [ "$STRICT" -eq 1 ] && [ "$warnings" -gt 0 ]; then
  exit 1
fi
exit 0
