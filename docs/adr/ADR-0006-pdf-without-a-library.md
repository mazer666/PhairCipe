# ADR-0006 — The PDF is written with `android.graphics.pdf`

**Status:** accepted · **Date:** 2026-12-20

## Context

The web app builds its PDF with `pdf-lib` in the browser. The Android app needs
the same document: A4, title block and photo in the header, ingredients in two
columns, numbered steps with the ingredients emphasised, the sides, and a
footer.

## Decision

The PDF is written with **`android.graphics.pdf.PdfDocument`**, the API of the
Android framework. No PDF library is added.

## Why

- The framework API draws text, lines, rounded rectangles and bitmaps on a
  page — everything the layout needs. A library would add a dependency (and,
  with it, a licence and a size) to do the same.
- The document is rendered twice: once to count the pages, once to write them.
  Android allows one open page at a time, and the footer needs the total
  number of pages. Two passes over a few hundred lines of text cost
  milliseconds.
- The quantities inside the steps come from the same annotator as the screen,
  so the PDF and the app cannot disagree.

## What it rules out

- A PDF library such as iText (AGPL or commercial), PdfBox-Android or
  Android-PdfMyXml. Each would work; none is needed.
- A WebView that renders HTML to PDF. It would be the shortest path, and it
  would put a browser engine into an app that promises to stay small and
  offline.

## Consequences

- The address in the footer is **text, not a link**: `PdfDocument` cannot add
  a link annotation. The limitation is documented in the README, in the
  requirements and in the acceptance record.
- The writer cannot be tested on the JVM; it is verified on a device
  (AC-07). The text helpers (line breaks, tokens) are pure and were reviewed
  against the original.
