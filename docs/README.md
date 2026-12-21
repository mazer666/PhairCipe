# PhairCipe Documentation Index

Every document of this repository, what it owns, and where to look when you
need something. **Only files that exist are listed here.**

**Start here if you are new:** [`../README.md`](../README.md) → what the app
is · [`../AGENTS.md`](../AGENTS.md) → how work is done ·
[`CONTRIBUTING.md`](CONTRIBUTING.md) → how a change gets merged ·
[`WHERE_TO_CHANGE.md`](WHERE_TO_CHANGE.md) → where the code for your idea
lives.

---

## Root — the entry points

| Document | What it owns |
|---|---|
| [`../README.md`](../README.md) | What PhairCipe is, the features, the installation, the honest limitations and the licence. |
| [`../AGENTS.md`](../AGENTS.md) | The rules for everyone who changes the repository, the definition of done, the forbidden behaviours and the hand-off template. |
| [`../GLOSSARY.md`](../GLOSSARY.md) | Every term of the project explained for a beginner. |
| [`../PRIVACY.md`](../PRIVACY.md) | What is stored on the device, what leaves it, and what the app never does. |
| [`../SECURITY.md`](../SECURITY.md) | The attack surface, the guarantees of the code, the limits and how to report a vulnerability. |
| [`../THIRD_PARTY.md`](../THIRD_PARTY.md) | Every library with version and licence, and the origin of the data. |
| [`../CHANGELOG.md`](../CHANGELOG.md) | Every released and unreleased change, in the Keep-a-Changelog format. |
| [`../LICENSE`](../LICENSE) | The AGPL-3.0 licence text. |

## What the product must do — `docs/spec/`

| Document | What it owns |
|---|---|
| [`spec/REQUIREMENTS.md`](spec/REQUIREMENTS.md) | The requirement IDs (`FR-xx`, `NFR-xx`), what is out of scope, and the differences to the web app. |
| [`spec/ACCEPTANCE_CRITERIA.md`](spec/ACCEPTANCE_CRITERIA.md) | The measurable acceptance criteria — each with a "How to Verify" and a "Pass Condition". |

## How the product is built

| Document | What it owns |
|---|---|
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | The modules, the data flow, the derived state, the navigation, the PDF and the share path. |
| [`TESTING.md`](TESTING.md) | How to run the tests and the gates, what is covered by an automated test, and what a device has to show. |
| [`WHERE_TO_CHANGE.md`](WHERE_TO_CHANGE.md) | The table "I want to change X → that is here", with the real paths. |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | The coding rules, the pull-request checklist and the commit-message style. |
| [`DOCUMENTATION_POLICY.md`](DOCUMENTATION_POLICY.md) | What has to be updated together with a change, and where a document goes when it is replaced. |
| [`DATASET.md`](DATASET.md) | Where the recipes and the photos come from, which revision they are, and how they are updated. |

## Security

| Document | What it owns |
|---|---|
| [`security/PERMISSIONS.md`](security/PERMISSIONS.md) | The permissions the app declares — none — and the components it exports. |

## Quality

| Document | What it owns |
|---|---|
| [`quality/QUALITY.md`](quality/QUALITY.md) | The quality model, the gates, the current state and the target of every dimension. |
| [`quality/CI-PIPELINE.md`](quality/CI-PIPELINE.md) | The pipeline of the repository: the jobs, the gates and the artefacts. |
| [`acceptance/M1-ACCEPTANCE.md`](acceptance/M1-ACCEPTANCE.md) | The acceptance record of the first milestone: what was measured, how, and what was not. |

## Architecture decisions — `docs/adr/`

Accepted decisions. A change to one of them is a new ADR that supersedes it,
not an edit.

| Document | What it owns |
|---|---|
| [`adr/ADR-0001-kotlin-compose.md`](adr/ADR-0001-kotlin-compose.md) | Why the app is written in Kotlin with Jetpack Compose and Material 3. |
| [`adr/ADR-0002-manual-dependency-injection.md`](adr/ADR-0002-manual-dependency-injection.md) | Why there is no dependency injection framework. |
| [`adr/ADR-0003-no-navigation-library.md`](adr/ADR-0003-no-navigation-library.md) | Why the navigation is the state itself. |
| [`adr/ADR-0004-compile-sdk-37-target-sdk-37.md`](adr/ADR-0004-compile-sdk-37-target-sdk-37.md) | Why the app compiles against API 37.2, targets API 37 and runs from API 26. |
| [`adr/ADR-0005-dataset-snapshot-and-licences.md`](adr/ADR-0005-dataset-snapshot-and-licences.md) | Why the dataset is a snapshot in the assets, and how code and data are licensed. |
| [`adr/ADR-0006-pdf-without-a-library.md`](adr/ADR-0006-pdf-without-a-library.md) | Why the PDF is written with `android.graphics.pdf` and not with a PDF library. |

---

## How to keep this index honest

The index lists **only files that exist**. When you add a document, add a row
here in the same change — that is the same-change rule of
[`DOCUMENTATION_POLICY.md`](DOCUMENTATION_POLICY.md).
