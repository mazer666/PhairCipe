#!/usr/bin/env python3
"""check-kdoc-headers.py — every Kotlin class needs a KDoc header.

WHY: docs/CONTRIBUTING.md rule 2 asks every class to say WHAT it does, WHY it
     exists and HOW to use it. A class without that header is a trap for the
     next reader, and the header is the cheapest place to explain why a detail
     looks the way it does. The check runs in CI so the header cannot be
     forgotten in a hurry.

WHAT IS CHECKED
  Every class-like declaration (class, object, interface, data class, sealed
  interface, enum class, companion object, …) must be preceded by a KDoc block
  (/** … */) that
    * ends directly above the declaration — only annotations and blank lines
      may sit in between, and
    * contains at least one line of description text.
  Declarations inside comments and inside text blocks are ignored.

EXIT CODES
  0  every class has a KDoc header
  1  at least one class is missing its KDoc header
  2  usage error (the directory does not exist)

USAGE
  ./scripts/check-kdoc-headers.py [--root DIR] [-h]

EXAMPLE
  ./scripts/check-kdoc-headers.py
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

MODIFIERS = (
    "public|internal|private|protected|abstract|open|final|sealed|data|value|"
    "enum|annotation|inner|expect|actual"
)
DECLARATION = re.compile(
    r"^\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:(?:" + MODIFIERS + r")\s+)*"
    r"(?:class|object|interface)\s+(?P<name>[A-Za-z_][A-Za-z0-9_]*)"
)
COMPANION = re.compile(r"^\s*(?:(?:" + MODIFIERS + r")\s+)*companion\s+object\b")
ANNOTATION = re.compile(r"^\s*@\w")
SKIP_DIRECTORIES = {"build", ".git", ".gradle"}


def declarations(lines: list[str]):
    """Yield the index and the name of every class-like declaration."""
    in_block_comment = False
    in_text_block = False
    for index, line in enumerate(lines):
        stripped = line.strip()
        if in_block_comment:
            if "*/" in stripped:
                in_block_comment = False
            continue
        if in_text_block:
            if '"""' in stripped:
                in_text_block = False
            continue
        if stripped.startswith("/*"):
            if "*/" not in stripped:
                in_block_comment = True
            continue
        if stripped.startswith("//"):
            continue
        if stripped.startswith('"""'):
            if stripped.count('"""') == 1:
                in_text_block = True
            continue
        declaration = DECLARATION.match(line)
        if declaration:
            yield index, declaration.group("name")
        elif COMPANION.match(line):
            yield index, "companion object"


def has_kdoc(lines: list[str], index: int) -> bool:
    """True when the declaration at [index] has a KDoc block with text."""
    cursor = index - 1
    while cursor >= 0:
        stripped = lines[cursor].strip()
        if stripped == "" or ANNOTATION.match(lines[cursor]):
            cursor -= 1
            continue
        break
    if cursor < 0:
        return False
    above = lines[cursor].strip()
    if above.startswith("/**") and above.endswith("*/"):
        # A KDoc block that fits on one line.
        return bool(above[3:-2].strip())
    if above != "*/":
        return False
    start = cursor
    while start >= 0 and "/**" not in lines[start]:
        start -= 1
    if start < 0:
        return False
    text = [line.strip().lstrip("*").strip() for line in lines[start : cursor + 1]]
    text = [entry for entry in text if entry and entry not in ("/**", "*/")]
    return bool(text)


def main() -> int:
    parser = argparse.ArgumentParser(description="Check the KDoc headers of Kotlin classes.")
    parser.add_argument("--root", default=None, help="directory to scan (default: the repository root)")
    args = parser.parse_args()

    root = Path(args.root) if args.root else Path(__file__).resolve().parent.parent
    if not root.is_dir():
        print(f"ERROR: not a directory: {root}", file=sys.stderr)
        return 2

    files = sorted(
        path for path in root.rglob("*.kt") if not SKIP_DIRECTORIES.intersection(path.parts)
    )
    missing: list[str] = []
    checked = 0
    for path in files:
        lines = path.read_text(encoding="utf-8").splitlines()
        for index, name in declarations(lines):
            checked += 1
            if not has_kdoc(lines, index):
                missing.append(f"{path.relative_to(root)}:{index + 1}: {name}")

    for entry in missing:
        print(f"ERROR {entry} has no KDoc header")
    print(f"check-kdoc-headers: {len(files)} files, {checked} declarations, {len(missing)} missing")
    return 1 if missing else 0


if __name__ == "__main__":
    sys.exit(main())
