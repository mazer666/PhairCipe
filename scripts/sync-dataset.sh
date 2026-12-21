#!/usr/bin/env bash
#
# sync-dataset.sh — copy the recipe dataset of Discophery into the assets.
#
# WHY: the recipes and the photos are a snapshot of mazer666/discophery (MIT).
#      The snapshot is updated by this script and not by hand, so that the
#      assets can never drift from the export they came from, and the dataset
#      check runs right after the copy.
#
# WHAT IT DOES
#   1. copies public/data/recipes.json and public/recipes/*.webp of the given
#      Discophery checkout into app/src/main/assets
#   2. removes photos that the new export does not use any more
#   3. runs scripts/check-dataset.py
#
# EXIT CODES
#   0  the assets were replaced and the dataset is valid
#   1  the dataset check failed
#   2  usage error (the checkout does not contain the dataset)
#
# USAGE
#   ./scripts/sync-dataset.sh <path-to-discophery-checkout>
#
# EXAMPLE
#   ./scripts/sync-dataset.sh ../discophery
#

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/app/src/main/assets"

usage() {
  sed -n '2,28p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

if [ "$#" -gt 0 ] && { [ "$1" = "-h" ] || [ "$1" = "--help" ]; }; then
  usage
  exit 0
fi

[ "$#" -eq 1 ] || { printf 'ERROR: the path to a Discophery checkout is required\n' >&2; exit 2; }

SOURCE="$1"
DATA="$SOURCE/public/data/recipes.json"
PHOTOS="$SOURCE/public/recipes"
[ -f "$DATA" ] || { printf 'ERROR: missing %s\n' "$DATA" >&2; exit 2; }
[ -d "$PHOTOS" ] || { printf 'ERROR: missing %s\n' "$PHOTOS" >&2; exit 2; }

revision="unknown"
if git -C "$SOURCE" rev-parse --short HEAD >/dev/null 2>&1; then
  revision="$(git -C "$SOURCE" rev-parse --short HEAD)"
fi

mkdir -p "$DEST/data" "$DEST/recipes"
cp "$DATA" "$DEST/data/recipes.json"
rm -f "$DEST/recipes/"*.webp
cp "$PHOTOS/"*.webp "$DEST/recipes/"

printf 'sync-dataset: copied the dataset of Discophery (%s)\n' "$revision"
python3 "$ROOT/scripts/check-dataset.py"
