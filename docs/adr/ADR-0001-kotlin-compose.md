# ADR-0001 — Kotlin, Jetpack Compose and Material 3

**Status:** accepted · **Date:** 2026-12-20

## Context

The app has to be written from scratch, and it has to stay maintainable by one
person. The choices were a View-based interface (XML layouts, adapters) or the
declarative toolkit of Android. The requirement was "best in class" for a
reader app with a list, a detail view and a lot of text.

## Decision

The app is written in **Kotlin** with **Jetpack Compose** and **Material 3**.
The rules of the product live in a plain Kotlin module (`:core`) without an
Android dependency.

## Why

- Compose describes the interface as a function of the state. The screens of
  this app are exactly that: they show a derived state and call actions. The
  alternative would have been a lot of adapter and view-holder code that
  carries no meaning.
- Material 3 gives the components (cards, chips, menus, the top bar) and the
  theming with dynamic colours for free.
- A pure Kotlin module can be tested on the JVM in seconds, without an
  emulator. That is what makes 107 tests of the rules cheap enough to run on
  every change.
- Kotlin is the first-class language of the Android toolchain; the toolchain
  (AGP 9 with built-in Kotlin support) treats it as the default.

## What it rules out

- A View-based interface. It would work, but it would cost more code for the
  same behaviour, and the state would be spread over more places.
- A multiplatform toolkit. The app is an Android app; a second target would
  add a dependency and a build complexity for no gain today.

## Consequences

- The screens cannot be tested without a device or an emulator. That is why
  the screens hold no logic: everything they show is computed in `:core` or
  in the controller, which is tested on the JVM.
- The Compose BOM pins the versions of the Compose artefacts; a version of a
  single artefact is never written by hand.
