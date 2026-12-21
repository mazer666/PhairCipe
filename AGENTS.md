# AGENTS.md

How work is done in this repository. These rules apply to every contributor,
human or agent. They exist because a project that is built by several people in
parallel needs rules that are written down, not rules that everyone guesses.

---

## 1. What is true

1. **A fact has one source.** A number, a version or a rule is written in one
   place, and every other place links to it. Two places that can disagree will
   disagree.
2. **Nothing is invented.** A measurement that was not taken is written as
   "not measured". An assumption is written as an assumption.
3. **The documentation changes with the code** — in the same commit, never
   later. See [`docs/DOCUMENTATION_POLICY.md`](docs/DOCUMENTATION_POLICY.md).
4. **A rule that can be checked is a script.** Every rule in this file that
   can be automated is enforced by `scripts/` and runs in CI.

## 2. Before you change something

- Read [`docs/WHERE_TO_CHANGE.md`](docs/WHERE_TO_CHANGE.md) — it names the
  file for the thing you want to change.
- Read the ADRs in [`docs/adr/`](docs/adr/). A decision that is accepted is
  not changed by a pull request; it is changed by a new ADR that supersedes it.
- Check [`docs/spec/REQUIREMENTS.md`](docs/spec/REQUIREMENTS.md) for the
  requirement you touch, and its acceptance criteria.

## 3. While you change something

1. **File size.** A source file stays below 400 lines; above 550 lines it must
   be split. `scripts/check-file-size.sh` enforces this.
2. **KDoc.** Every class says what it is, why it exists and how it is used.
   `scripts/check-kdoc-headers.py` enforces this.
3. **No stubs.** No `TODO`, no function that returns a placeholder, no
   commented-out block. Something that is not finished is not merged.
4. **Tests.** Every rule in `core` has a test. A test that is skipped is a
   test that does not exist: the suite runs with zero skipped tests, and
   `scripts/check-test-reports.py` reads the JUnit reports of the run to
   make sure of it.
5. **Strings.** Every text the user sees comes from `values/strings.xml` and
   exists in `values-de/strings.xml` — the headings of the PDF and of the
   shared text as well. `scripts/check-strings.py` checks that the two files
   agree and that every `R.string.*` of the code exists; a text that is
   written into the code instead of into a resource is not found by a script,
   but by the review.
6. **No dependency without a review.** A new library is added to
   `gradle/libs.versions.toml` and to [`THIRD_PARTY.md`](THIRD_PARTY.md),
   with its licence and the reason it is needed.
7. **No permission, no network, no telemetry.** The app promises this in
   [`PRIVACY.md`](PRIVACY.md); `scripts/check-privacy.sh` checks the
   sources and `scripts/check-apk.sh` checks the built APK, because
   libraries add permissions and components of their own while the app is
   built.
8. **No secret in the repository.** `scripts/check-secrets.sh` looks at the
   tracked files.

## 4. Definition of done

A change is done when all of this is true:

- [ ] `./scripts/verify.sh` is green, and the output is in the acceptance
      record when the change is a milestone.
- [ ] The tests of the changed rule were added or updated, and none is skipped.
- [ ] The documentation of the change is in the same commit.
- [ ] The acceptance criteria of the touched requirements still hold, or the
      record says which one does not and why.
- [ ] An independent review has read the change and its findings are either
      fixed or answered with a reason.

## 5. Forbidden

- Inventing a measurement, a version or a licence.
- Weakening a gate to make a build green. A gate that is wrong is changed in
  its own commit, with the reason.
- Committing a token, a key or `local.properties`.
- Adding a permission, a network call or an analytics library.
- Editing an accepted ADR in place.

## 6. Handoff

Every hand-off — to a person, to a review, to the next session — contains:

```
What was done:      <one or two sentences>
What was measured:  <the command and its result>
What is open:       <the points, each with a reason>
What is not measured: <what a device or a person has to check>
Where to continue:  <file, or "nothing">
```

A hand-off without "what is open" is not a hand-off; it is a report.
