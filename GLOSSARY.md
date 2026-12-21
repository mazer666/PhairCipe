# Glossary

The terms of this project, for someone who reads it for the first time.

| Term | Meaning |
|---|---|
| **Discophery** | The web app of the author of this project. PhairCipe uses its recipe collection and its rules for quantities, search and the recipe of the day. |
| **Dataset** | The file `app/src/main/assets/data/recipes.json` and the photos next to it. A snapshot of the Discophery export: 843 recipes, 843 photos. |
| **Collection** | The top level of the dataset: "Einzelrezepte", "Europa", "Asien" … The names are German because they are data. |
| **Region** | The country or area of a recipe, for example "Italien". |
| **Category** | The kind of dish inside a region, for example "Salat". A recipe may have none. |
| **Tag** | A property of a recipe that cuts across the regions: "vegetarisch", "schnell", "ein-topf" … The display names are in `RecipeVocabulary`. |
| **Accessory** | A recipe tagged "zubehör": a side dish, a sauce or a dip that other recipes name as a side. |
| **Recipe of the day** | One recipe per day, chosen by a hash of the date, so that the web app and PhairCipe suggest the same recipe. |
| **FNV-1a** | A small hash function. The recipe of the day uses the 32-bit variant of the web app, with the prefix `discophery-`. |
| **Core** | The module `:core`: the rules of the product, in plain Kotlin, without Android. |
| **Jetpack Compose** | The declarative user interface toolkit of Android that the app uses. |
| **Material 3** | The design system of Compose: colours, typography and the components. |
| **Material You** | The Android 12 feature that lets an app take its colours from the wallpaper of the user. |
| **DataStore** | The Android library that stores small amounts of data. PhairCipe keeps the checked steps, the chosen servings, the filter and the recipe of the day in it. |
| **FileProvider** | The Android component that hands a file of the app to another app without making the file world-readable. |
| **APK** | The installable package of an Android app. |
| **KDoc** | The documentation comment of Kotlin: `/** … */` above a declaration. |
| **Gate** | A check that fails the build when a rule is broken. The gates of this repository are the scripts in `scripts/`. |
| **minSdk / targetSdk / compileSdk** | The oldest Android version the app runs on (26), the version whose behaviour it follows (37), and the version it is compiled against (37.2). |
| **R8** | The shrinker of Android that removes unused code from a release build. PhairCipe does not use it yet. |
| **ADR** | Architecture Decision Record: a short document that says which decision was taken, why, and what it rules out. |
| **Acceptance record** | The document that says what was measured for a milestone, how, and what was not measured. |
