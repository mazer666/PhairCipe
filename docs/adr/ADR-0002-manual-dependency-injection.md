# ADR-0002 — Manual dependency injection

**Status:** accepted · **Date:** 2026-12-20

## Context

The app needs a few objects that live as long as the process: the repository
of the dataset, the store of the state, the controller, the writer of the PDF
and the photo reader. A dependency injection framework (Hilt, Koin) would
manage them.

## Decision

There is **no dependency injection framework**. `PhairCipeApplication` creates
the objects in lazy properties, and the view model gets its controller through
a `ViewModelProvider.Factory`.

## Why

- There are fewer than six long-lived objects, none of them with a scope of
  its own, none of them bound to a request. A framework would add annotations,
  a code generator and a runtime to solve a problem the app does not have.
- Every object is built with a constructor that takes its dependencies, so a
  test can build the controller with a store in memory — no test module, no
  reflection.
- The build stays simple: no annotation processor, no generated code to
  review.

## What it rules out

- Hilt or Koin. Both would work; neither would pay for itself here.
- A service locator. It hides the dependencies instead of making them visible.

## Consequences

- The wiring is in one file, `PhairCipeApplication.kt`, and it is short
  enough to read in one go.
- When the app grows a second scope (for example a background worker), this
  decision is revisited — with a new ADR, not by quietly adding a framework.
