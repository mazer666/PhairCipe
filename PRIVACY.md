# Privacy

PhairCipe does not collect anything, does not send anything and does not ask
for anything. This page says what that means in detail, and where in the code
each statement is true.

## What the app stores

| Data | Where | Why |
|---|---|---|
| Checked ingredients and steps | `DataStore` file `phaircipe_state` in the app sandbox | So that a recipe that is being cooked is still checked after the app was closed. |
| The chosen number of servings | same file | So that the quantities stay as the user set them. |
| The recipe of the day | same file | So that the suggestion does not change while the app is open or after a restart. |
| The filter of the list | same file | So that the list looks the same after a restart. |
| The photo and the PDF of a share | `cache/share/` in the app sandbox | Handed to the app the user picks; removed when PhairCipe starts again. |

The file is part of the Android backup of the app
(`res/xml/backup_rules.xml`), so a restore to a new device brings the checked
steps back. It contains no personal data — only recipe ids and numbers.

## What leaves the device

Nothing, unless the user asks for it:

- **Share** opens the share sheet of Android. What leaves the device is sent
  by the app the user picks, not by PhairCipe.
- **Save as PDF** writes the file to the place the user picks in the document
  picker.
- The shared text and the PDF footer contain the address of the recipe in the
  Discophery web app, so that the reader can open it there. PhairCipe itself
  never opens this address.

## What the app does not do

- It asks for **no permission of the system**. The one permission in the built
  APK is a signature permission that `androidx.core` defines for its own
  receivers; `scripts/check-apk.sh` fails the build on anything else. See
  [`docs/security/PERMISSIONS.md`](docs/security/PERMISSIONS.md).
- It opens **no connection**. No source file uses a network API;
  `scripts/check-privacy.sh` checks this.
- It contains **no analytics, no telemetry, no crash reporting and no
  advertising library**.
- It has **no account** and no login.

## Third parties

The app contains the recipe data and the photos of Discophery. They are
shipped inside the APK and are not loaded from a server. The libraries the app
uses are listed in [`THIRD_PARTY.md`](THIRD_PARTY.md), including the ones that
arrive through another library; none of them is an analytics or networking
library.
