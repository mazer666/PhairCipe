# Contributing

The rules for a change to this repository. Every rule that can be automated is
a script in `scripts/`, and `./scripts/verify.sh` runs all of them.

---

## Rule 1 — File size

A source file stays below **400 lines**; above **550 lines** it must be split.
A file that grows past the limit is hard to review and usually hides more than
one responsibility.

```bash
./scripts/check-file-size.sh          # warnings above 400, errors above 550
./scripts/check-file-size.sh --strict # errors above 400
```

## Rule 2 — Comments

Every class has a KDoc header that says **what** it is, **why** it exists and
**how** it is used. A comment explains a decision, not a syntax: "why this
value" is worth a comment, "increment the counter" is not.

```bash
python3 scripts/check-kdoc-headers.py
```

## Rule 3 — No stubs

No `TODO`, no placeholder return, no commented-out block. Something that is
not finished is not merged. An open point is written in the acceptance record
or in the issue, with a reason.

## Rule 4 — Tests

Every rule in `core` has a test, and the test asserts a value that was
computed independently — for the rules that were ported from the web app, the
expected values come from the original TypeScript code. A skipped test is a
test that does not exist: the suite runs with **zero skipped tests**, and the
reports of the run are read again to make sure of it.

```bash
./gradlew :core:test :app:testDebugUnitTest
python3 scripts/check-test-reports.py
```

## Rule 5 — Strings

Every text the user sees comes from `app/src/main/res/values/strings.xml` and
exists in `values-de/strings.xml` with the same placeholders. The names of
collections and tags are **not** strings: they belong to the dataset and live
in `core` (`RecipeCollection`, `RecipeVocabulary`), because a search for
"Europa" has to match even when the interface is English.

Two places hand their words in from the resources: `ShareLabels` for the
shared text and `PdfLabels` for the PDF. A word that is written into the code
instead is not found by the script — it is found by the review.

```bash
python3 scripts/check-strings.py
```

## Rule 6 — Dependencies and permissions

- A new library is added to `gradle/libs.versions.toml` **and** to
  [`../THIRD_PARTY.md`](../THIRD_PARTY.md), with its licence and the reason it
  is needed. A version is written in the catalog, never in a build file.
- A new permission is added only with the call site that needs it, and it is
  documented in [`security/PERMISSIONS.md`](security/PERMISSIONS.md). The app
  uses no permission of the system; `scripts/check-privacy.sh` checks the
  sources, and `scripts/check-apk.sh` checks the built APK, where libraries
  add permissions and components of their own. Every entry that is allowed is
  named in `scripts/allowlists/` with the reason.

## Pull request checklist

- [ ] `./scripts/verify.sh` is green.
- [ ] The tests of the changed rule were added or updated.
- [ ] The documentation is in the same commit.
- [ ] The acceptance criteria of the touched requirements still hold.
- [ ] The limitations in [`../README.md`](../README.md) are still true.

## Commit messages

```
<type>(<scope>): <what changed, in the imperative, one line>

<why it changed, and what was measured — optional, wrapped at 72 columns>
```

Types: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`. Scopes:
`core`, `app`, `pdf`, `share`, `dataset`, `scripts`, `docs`, `ci`.

The repository language is English: code, comments, commit messages and
documentation.
