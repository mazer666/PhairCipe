# Security Policy

## What the app is exposed to

PhairCipe has no network input, no account and no permission. Its attack
surface is small by design:

| Entry point | Trust | What the app does with it |
|---|---|---|
| The dataset in the assets | Trusted, but validated | The parser checks every recipe before it is shown: unique slug ids, a plain photo file name, a title, at least one ingredient and one step, finite quantities. A dataset that breaks a rule shows an error instead of a half-empty list. |
| The photo file name | Comes from the dataset | Checked against `^[A-Za-z0-9._-]+\.webp$`, so it can never contain a path or leave the photo directory. |
| The share intents | The user picks the target | The app hands over a file from its own cache through a `FileProvider` that is not exported, with a read permission for that one file. |
| The document picker | The user picks the target | The app writes the PDF into the document the user chose, and keeps no copy. |

## What the code guarantees

- No permission of the system is declared or used. The built APK carries one
  signature permission that `androidx.core` defines for its own receivers;
  `scripts/check-apk.sh` fails on anything else — see
  [`docs/security/PERMISSIONS.md`](docs/security/PERMISSIONS.md).
- The only exported components are the launcher activity, the preview activity
  of the Compose tooling (debug builds only) and the receiver that installs the
  baseline profile, which only the system can reach.
- No source file uses a network API. The only address in the code is the link
  that the shared text and the PDF print; it is never opened.
- The state file is written by `DataStore` into the app sandbox. A damaged
  file is replaced by the empty state instead of keeping the app from starting,
  and a write that fails shows a message instead of ending the app.
- No secret is part of the app; the release build is not signed with a key that
  is stored in this repository.

## What is not covered

- The app was not run on a device, so the behaviour of the system components
  it uses (`PdfDocument`, the share sheet, the document picker) is verified
  by reading their documentation, not by a test on hardware.
- The release build is not shrunk and not obfuscated.

## Reporting a vulnerability

Please open an issue in this repository, or — if the issue should not be
public before it is fixed — contact the author through the GitHub profile of
`mazer666`. A report that contains the version, the device, the steps and the
observed behaviour can be reproduced and fixed fastest.
