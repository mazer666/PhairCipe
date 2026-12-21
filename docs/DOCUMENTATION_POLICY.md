# Documentation Policy

Three rules that keep the documentation true.

## 1. The same-change rule

A change and its documentation are one commit. When a change makes a document
wrong, the document is updated in the same commit — not "in a follow-up".

| The change … | updates … |
|---|---|
| changes a rule of the product | the test, [`spec/REQUIREMENTS.md`](spec/REQUIREMENTS.md), [`spec/ACCEPTANCE_CRITERIA.md`](spec/ACCEPTANCE_CRITERIA.md) |
| changes the structure | [`ARCHITECTURE.md`](ARCHITECTURE.md), [`WHERE_TO_CHANGE.md`](WHERE_TO_CHANGE.md) |
| changes a decision | a new ADR that supersedes the old one |
| adds a library | [`../THIRD_PARTY.md`](../THIRD_PARTY.md) |
| adds a string | both `strings.xml` files |
| changes the dataset | [`DATASET.md`](DATASET.md), [`../CHANGELOG.md`](../CHANGELOG.md) |
| changes a gate | [`quality/QUALITY.md`](quality/QUALITY.md), [`quality/CI-PIPELINE.md`](quality/CI-PIPELINE.md) |
| changes what the user sees or gets | [`../README.md`](../README.md), [`../CHANGELOG.md`](../CHANGELOG.md) |

## 2. One source per fact

A number, a version or a rule is written in **one** place; every other place
links to it. The version of a library is in `gradle/libs.versions.toml`, the
number of recipes is in the dataset, the state of a requirement is in
[`spec/REQUIREMENTS.md`](spec/REQUIREMENTS.md).

When two documents need the same fact, one of them links to the other. Two
copies of a fact are two facts that will drift apart.

## 3. The archive rule

A document that is replaced is not deleted and not edited in place: it is
moved to `docs/archive/`, marked at the top with the date and the document
that replaced it, and listed in this index. The history of a decision is part
of the decision.

An exception is a correction: a wrong number or a typo is fixed in place, in
the same commit as the change that revealed it.

## What a document may not contain

- A measurement that was not taken. Write "not measured" and the command that
  would measure it.
- A plan written as a fact. "The app will …" belongs in an issue or an ADR, not
  in the README.
- A link to a file that does not exist. `scripts/check-docs-links.py` fails
  the build when one appears.
