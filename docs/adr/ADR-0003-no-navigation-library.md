# ADR-0003 — The navigation is the state

**Status:** accepted · **Date:** 2026-12-20

## Context

The app has two screens: the list and the detail view. The detail view can
lead to another detail view (a side dish that is a recipe), and "back" has to
return to the recipe the user came from, not to the list.

## Decision

There is **no navigation library**. `NavigationState` holds the open recipe
and the ids the user came from; the root composable shows the list or the
detail view depending on that state, and the system back button calls
`goBack()`.

## Why

- The whole navigation is two values and three functions. A navigation library
  would bring a graph, a back stack implementation, a serialization of routes
  and a dependency — for a state that fits in one data class.
- The state is derived like everything else in the app: `RecipesUiState.of()`
  turns the navigation into `openRecipe` and `previousRecipeTitle`, and the
  screens show that. The back label ("Back to <title>") comes from the same
  place as the open recipe.
- The controller can be tested without Android: open, open again, back, back.

## What it rules out

- Jetpack Navigation Compose. It would work, and it would be the right choice
  for an app with a dozen destinations.
- A custom fragment stack.

## Consequences

- The history is limited to 50 entries; a longer chain is cut at the oldest
  end.
- A deep link into a recipe is not implemented. If it is wanted, the state
  gets an initial value from the intent — the design allows it.
- Process death is covered by the DataStore for the cooking state; the open
  recipe is not restored, the app starts on the list.
