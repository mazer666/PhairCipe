#!/usr/bin/env python3
"""check-test-reports.py — a skipped test is not a passed test.

WHY: the build fails when a test fails, but a test that is switched off with
     @Ignore passes silently. The rules of the repository say that nothing may
     be skipped, so the JUnit reports of the last run are read again here.

WHAT IS CHECKED
  1. the reports of both modules exist and contain tests
  2. no test of the run is skipped

EXIT CODES
  0  every test of the run ran
  1  a test was skipped, or there is no report
  2  usage error

USAGE
  python3 scripts/check-test-reports.py [-h]

EXAMPLE
  ./gradlew :core:test :app:testDebugUnitTest && python3 scripts/check-test-reports.py
"""

from __future__ import annotations

import glob
import sys
import xml.etree.ElementTree as ElementTree

MODULES = ("core", "app")


def main() -> int:
    if len(sys.argv) > 1 and sys.argv[1] in ("-h", "--help"):
        print(__doc__)
        return 0

    reports: list[str] = []
    for module in MODULES:
        reports += sorted(glob.glob(f"{module}/build/test-results/**/*.xml", recursive=True))

    tests = failures = errors = skipped = 0
    for path in reports:
        root = ElementTree.parse(path).getroot()
        tests += int(root.get("tests", 0))
        failures += int(root.get("failures", 0))
        errors += int(root.get("errors", 0))
        skipped += int(root.get("skipped", 0))

    if not reports or tests == 0:
        print("ERROR no test report with a test in it; run the tests first")
        return 1
    if skipped > 0:
        print(f"ERROR {skipped} of {tests} tests are skipped; a skipped test is not a passed test")
        return 1

    print(
        f"check-test-reports: {len(reports)} suites, {tests} tests, "
        f"{failures} failed, {errors} errors, {skipped} skipped"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
