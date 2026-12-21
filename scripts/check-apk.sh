#!/usr/bin/env bash
#
# check-apk.sh — the promise of PRIVACY.md, measured on the built app.
#
# WHY: the source manifest of the app declares no permission and exports
#      nothing but its launcher activity. Libraries add components and
#      permissions of their own while the app is built, so the promise has to
#      be measured on the APK that is shipped — not on the file a developer
#      wrote. Every entry that is allowed is named in scripts/allowlists/.
#
# WHAT IS CHECKED
#   1. every permission the APK declares or uses is on
#      scripts/allowlists/permissions.txt
#   2. every exported component is on
#      scripts/allowlists/exported-components.txt
#   3. the APK contains the dataset and one photo per recipe
#
# EXIT CODES
#   0  the promise holds
#   1  at least one check failed
#   2  the APK or aapt2 is missing (build the app first)
#
# USAGE
#   ./scripts/check-apk.sh [--apk PATH] [-h]
#
# EXAMPLE
#   ./gradlew :app:assembleDebug && ./scripts/check-apk.sh
#

set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
PERMISSIONS="$ROOT/scripts/allowlists/permissions.txt"
COMPONENTS="$ROOT/scripts/allowlists/exported-components.txt"
DATASET="$ROOT/app/src/main/assets/data/recipes.json"

usage() {
  sed -n '2,28p' "$0" | sed 's/^#\{1,2\} \{0,1\}//'
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    -h|--help)
      usage
      exit 0
      ;;
    --apk)
      APK="$2"
      shift 2
      ;;
    *)
      printf 'ERROR: unknown argument: %s\n' "$1" >&2
      exit 2
      ;;
  esac
done

[ -f "$APK" ] || { printf 'ERROR: %s does not exist; build the app first\n' "$APK" >&2; exit 2; }
[ -f "$PERMISSIONS" ] || { printf 'ERROR: missing %s\n' "$PERMISSIONS" >&2; exit 2; }
[ -f "$COMPONENTS" ] || { printf 'ERROR: missing %s\n' "$COMPONENTS" >&2; exit 2; }

AAPT2="$(printenv AAPT2 || true)"
if [ -z "$AAPT2" ]; then
  SDK="$(printenv ANDROID_HOME || true)"
  [ -n "$SDK" ] || SDK="$HOME/Android/Sdk"
  AAPT2="$(ls -d "$SDK"/build-tools/*/aapt2 2>/dev/null | sort -V | tail -1)"
fi
if [ -z "$AAPT2" ] || [ ! -x "$AAPT2" ]; then
  printf 'ERROR: aapt2 was not found; set ANDROID_HOME or AAPT2\n' >&2
  exit 2
fi

errors=0

permissions="$("$AAPT2" dump permissions "$APK" 2>/dev/null)" || {
  printf 'ERROR: aapt2 could not read %s\n' "$APK" >&2
  exit 2
}

while IFS= read -r line; do
  case "$line" in
    "uses-permission: name='"*)
      name="$(printf '%s' "$line" | sed "s/^uses-permission: name='//; s/'.*$//")"
      kind="uses"
      ;;
    "permission: "*)
      name="$(printf '%s' "$line" | sed 's/^permission: //')"
      kind="declares"
      ;;
    *)
      continue
      ;;
  esac
  if ! grep -Fxq "$name" "$PERMISSIONS"; then
    printf 'ERROR the APK %s a permission that is not allowed: %s\n' "$kind" "$name"
    errors=$((errors + 1))
  fi
done <<EOF
$permissions
EOF

exported="$("$AAPT2" dump xmltree "$APK" --file AndroidManifest.xml 2>/dev/null | awk '
  /^[[:space:]]*E: / { comp = 0; name = "" }
  /^[[:space:]]*E: (activity|receiver|provider|service) / { comp = 1; next }
  comp && name == "" && /android:name\(0x01010003\)=/ {
    line = $0; sub(/^[^=]*="/, "", line); sub(/".*$/, "", line); name = line; next
  }
  comp && /android:exported\(0x01010010\)=true/ { print name }
')"

while IFS= read -r name; do
  [ -n "$name" ] || continue
  if ! grep -Fxq "$name" "$COMPONENTS"; then
    printf 'ERROR the APK exports a component that is not allowed: %s\n' "$name"
    errors=$((errors + 1))
  fi
done <<EOF
$exported
EOF

# The listing is written to a file: a pipe into "grep -q" ends early and
# makes the pipeline fail under "pipefail", although the entry is there.
listing="$(mktemp)"
trap 'rm -f "$listing"' EXIT
unzip -l "$APK" > "$listing"

if ! grep -q 'assets/data/recipes.json' "$listing"; then
  printf 'ERROR the APK does not contain assets/data/recipes.json\n'
  errors=$((errors + 1))
fi

photos="$(grep -c 'assets/recipes/.*\.webp' "$listing" || true)"
recipes="$(python3 -c 'import json, sys; print(len(json.load(open(sys.argv[1]))["recipes"]))' "$DATASET")"
if [ "$photos" != "$recipes" ]; then
  printf 'ERROR the APK contains %s photos for %s recipes\n' "$photos" "$recipes"
  errors=$((errors + 1))
fi

printf 'check-apk: %s problems (%s photos, %s recipes)\n' "$errors" "$photos" "$recipes"
[ "$errors" -eq 0 ] || exit 1
exit 0
