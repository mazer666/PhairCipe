#!/usr/bin/env python3
"""check-dataset.py — the shipped recipe dataset follows the rules the app relies on.

WHY: the app reads one JSON file and the photos next to it. A dataset that
     breaks a rule does not fail visibly on a device — it shows an empty list,
     a missing photo or a crash. The rules are therefore checked on every
     change, and the same rules are checked again by the parser of the app
     (core/src/main/kotlin/com/phaircipe/core/data/RecipeDatasetParser.kt).

WHAT IS CHECKED
  * the file is valid JSON with the fields the app reads
  * every id is a slug of lower-case letters, digits and hyphens, and unique
  * counts.total equals the number of recipes
  * every recipe has a title, at least one serving, an ingredient and a step
  * every quantity is a finite number that is not negative
  * every photo name is a plain .webp file name and the file exists
  * no photo in the assets is left over from an earlier dataset

EXIT CODES
  0  the dataset is valid
  1  at least one rule is broken
  2  usage error (a file or directory is missing)

USAGE
  ./scripts/check-dataset.py [--assets DIR] [-h]

EXAMPLE
  ./scripts/check-dataset.py
"""

from __future__ import annotations

import argparse
import json
import math
import re
import sys
from pathlib import Path

RECIPE_ID = re.compile(r"^[a-z0-9][a-z0-9-]*$")
IMAGE_NAME = re.compile(r"^[A-Za-z0-9._-]+\.webp$")
PHOTO_DIRECTORY = "recipes"


def main() -> int:
    parser = argparse.ArgumentParser(description="Check the shipped recipe dataset.")
    parser.add_argument("--assets", default=None, help="assets directory (default: app/src/main/assets)")
    args = parser.parse_args()

    root = Path(__file__).resolve().parent.parent
    assets = Path(args.assets) if args.assets else root / "app/src/main/assets"
    data_path = assets / "data/recipes.json"
    photo_directory = assets / PHOTO_DIRECTORY
    for path in (data_path, photo_directory):
        if not path.exists():
            print(f"ERROR: missing: {path}", file=sys.stderr)
            return 2

    problems: list[str] = []
    data = json.loads(data_path.read_text(encoding="utf-8"))
    recipes = data.get("recipes", [])
    if not isinstance(recipes, list) or not recipes:
        print("ERROR the dataset contains no recipes")
        return 1

    counts = data.get("counts", {})
    if counts.get("total") != len(recipes):
        problems.append(
            f"counts.total is {counts.get('total')} but the file has {len(recipes)} recipes"
        )

    ids: set[str] = set()
    referenced: set[str] = set()
    for position, recipe in enumerate(recipes, start=1):
        where = f"recipe #{position} ({recipe.get('id')})"
        identifier = recipe.get("id", "")
        if not RECIPE_ID.match(identifier):
            problems.append(f"{where}: the id is not a slug of lower-case letters, digits and hyphens")
        if identifier in ids:
            problems.append(f"{where}: the id is not unique")
        ids.add(identifier)
        if not str(recipe.get("title", "")).strip():
            problems.append(f"{where}: the title is empty")
        if not isinstance(recipe.get("servings"), int) or recipe["servings"] < 1:
            problems.append(f"{where}: the number of servings is below one")
        image = recipe.get("image", "")
        if not IMAGE_NAME.match(image):
            problems.append(f"{where}: the photo name is not a plain .webp file name")
        else:
            referenced.add(image)
            if not (photo_directory / image).is_file():
                problems.append(f"{where}: the photo {image} is missing")
        if not recipe.get("ingredients"):
            problems.append(f"{where}: the recipe has no ingredients")
        if not recipe.get("steps"):
            problems.append(f"{where}: the recipe has no steps")
        for index, ingredient in enumerate(recipe.get("ingredients", []), start=1):
            amount = ingredient.get("amount")
            if amount is None:
                continue
            if (
                not isinstance(amount, (int, float))
                or math.isnan(amount)
                or math.isinf(amount)
                or amount < 0
            ):
                problems.append(f"{where}: ingredient #{index} has an invalid quantity")

    present = {path.name for path in photo_directory.glob("*.webp")}
    for name in sorted(present - referenced):
        problems.append(f"the photo {name} is not used by any recipe")

    for problem in problems[:50]:
        print(f"ERROR {problem}")
    if len(problems) > 50:
        print(f"ERROR … and {len(problems) - 50} more")
    megabytes = sum(path.stat().st_size for path in photo_directory.glob("*.webp")) / (1024 * 1024)
    print(
        f"check-dataset: {len(recipes)} recipes, {len(present)} photos "
        f"({megabytes:.1f} MB), {len(problems)} problems"
    )
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
