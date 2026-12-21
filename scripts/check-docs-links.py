#!/usr/bin/env python3
"""check-docs-links.py — every relative link in the documentation resolves.

WHY: a documentation that links to a file that was renamed or never written
     looks fine in a review and is broken for the reader. The check is a
     handful of lines and finds the whole class of mistakes.

WHAT IS CHECKED
  * every relative Markdown link of a .md file points to a file or directory
    that exists
  * links inside fenced code blocks and links that start with http, https,
    mailto or # are not checked

EXIT CODES
  0  every link resolves
  1  at least one link is broken
  2  usage error (the directory does not exist)

USAGE
  ./scripts/check-docs-links.py [--root DIR] [-h]

EXAMPLE
  ./scripts/check-docs-links.py
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
SKIP_DIRECTORIES = {"build", ".git", ".gradle", "node_modules"}
FENCE = "```"


def main() -> int:
    parser = argparse.ArgumentParser(description="Check the relative links of the documentation.")
    parser.add_argument("--root", default=None, help="directory to scan (default: the repository root)")
    args = parser.parse_args()

    root = Path(args.root) if args.root else Path(__file__).resolve().parent.parent
    if not root.is_dir():
        print(f"ERROR: not a directory: {root}", file=sys.stderr)
        return 2

    broken: list[str] = []
    checked = 0
    for path in sorted(root.rglob("*.md")):
        if SKIP_DIRECTORIES.intersection(path.parts):
            continue
        in_code = False
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
            if line.lstrip().startswith(FENCE):
                in_code = not in_code
                continue
            if in_code:
                continue
            for target in LINK.findall(line):
                if target.startswith(("http://", "https://", "mailto:", "#")):
                    continue
                checked += 1
                clean = target.split("#", 1)[0]
                if not clean:
                    continue
                if not (path.parent / clean).exists():
                    broken.append(f"{path.relative_to(root)}:{number}: {target}")

    for entry in broken:
        print(f"ERROR {entry}")
    print(f"check-docs-links: {checked} links checked, {len(broken)} broken")
    return 1 if broken else 0


if __name__ == "__main__":
    sys.exit(main())
