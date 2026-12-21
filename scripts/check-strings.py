#!/usr/bin/env python3
"""check-strings.py — the German translation is complete, and every string exists.

WHY: a string that exists in English but not in German shows the English text
     on a German device, and a string that is used in the code but not defined
     does not compile. Both are cheap to find here and expensive to find on a
     device.

WHAT IS CHECKED
  * every string and plural of values/strings.xml exists in values-de/strings.xml
    and the other way round
  * a translation uses the same placeholders as the base string
  * every R.string.* and R.plurals.* the Kotlin sources use is defined

EXIT CODES
  0  the translation is complete
  1  at least one difference
  2  usage error (a file is missing)

USAGE
  ./scripts/check-strings.py [-h]

EXAMPLE
  ./scripts/check-strings.py
"""

from __future__ import annotations

import argparse
import re
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

BASE = Path("app/src/main/res/values/strings.xml")
TRANSLATION = Path("app/src/main/res/values-de/strings.xml")
SOURCES = Path("app/src/main/kotlin")
PLACEHOLDER = re.compile(r"%(\d+\$)?[-#+ 0]*\d*\.?\d*[sdf]")
REFERENCE = re.compile(r"R\.(string|plurals)\.([A-Za-z0-9_]+)")


def read(path: Path) -> dict[str, tuple[str, str]]:
    """The entries of a string resource file: name -> (kind, text)."""
    entries: dict[str, tuple[str, str]] = {}
    root = ElementTree.parse(path).getroot()
    for child in root:
        name = child.get("name")
        if not name:
            continue
        if child.tag == "string":
            entries[name] = ("string", "".join(child.itertext()))
        elif child.tag == "plurals":
            items = sorted((item.get("quantity", ""), "".join(item.itertext())) for item in child)
            entries[name] = ("plurals", "|".join(text for _, text in items))
    return entries


def placeholders(text: str) -> list[str]:
    return sorted(match.group(0) for match in PLACEHOLDER.finditer(text))


def main() -> int:
    parser = argparse.ArgumentParser(description="Check the string resources of the app.")
    parser.parse_args()

    root = Path(__file__).resolve().parent.parent
    for path in (BASE, TRANSLATION):
        if not (root / path).is_file():
            print(f"ERROR: missing file: {path}", file=sys.stderr)
            return 2

    base = read(root / BASE)
    translation = read(root / TRANSLATION)
    problems: list[str] = []

    for name in sorted(set(base) - set(translation)):
        problems.append(f"{name} is missing in {TRANSLATION}")
    for name in sorted(set(translation) - set(base)):
        problems.append(f"{name} exists only in {TRANSLATION}")
    for name in sorted(set(base) & set(translation)):
        if base[name][0] != translation[name][0]:
            problems.append(
                f"{name} is a {base[name][0]} in the base and a {translation[name][0]} in the translation"
            )
            continue
        if placeholders(base[name][1]) != placeholders(translation[name][1]):
            problems.append(
                f"{name} uses {placeholders(base[name][1])} in the base and "
                f"{placeholders(translation[name][1])} in the translation"
            )

    used = set()
    for path in sorted((root / SOURCES).rglob("*.kt")):
        for _, name in REFERENCE.findall(path.read_text(encoding="utf-8")):
            used.add(name)
    for name in sorted(used - set(base)):
        problems.append(f"{name} is used in the sources but not defined in {BASE}")

    for problem in problems:
        print(f"ERROR {problem}")
    print(
        f"check-strings: {len(base)} entries in the base, {len(translation)} in the "
        f"translation, {len(used)} used, {len(problems)} problems"
    )
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
