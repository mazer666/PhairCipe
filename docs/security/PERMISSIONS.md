# Permissions and Exported Components

The promise of this app is small: it asks for nothing and sends nothing. This
page says what the **built APK** really contains. The source manifest is only
half of the story, because libraries add components and permissions of their
own while the app is built — which is why the promise is measured on the
artifact and not on a file a developer wrote.

`scripts/check-apk.sh` reads the manifest of the built APK with `aapt2` and
fails when a permission or an exported component appears that is not named in
`scripts/allowlists/`. `scripts/check-privacy.sh` keeps checking the sources:
no permission in the manifest, no network API, no address outside the allow
list.

## Permissions

**The app declares no permission, and the built APK uses no permission of the
system.**

`aapt2 dump permissions app-debug.apk` prints exactly one entry:

| Permission | Who declares it | What it is |
|---|---|---|
| `com.phaircipe.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core` | A signature permission the library defines for its own broadcast receivers that must not be exported. It is not a system permission, it never appears in the app settings, and it grants the app nothing. |

| What the app does instead | How it works without a permission |
|---|---|
| Read the recipes and the photos | They are assets of the app. |
| Remember what the user did | A `DataStore` file in the app sandbox. |
| Save a PDF | The document picker (`ACTION_CREATE_DOCUMENT`) gives the app a file to write into; no storage permission is involved. |
| Share a photo or a PDF | A `FileProvider` hands a file from the cache to the app the user picks, with a read permission for that one file. |
| Show the recipe in the web app | The app never opens the address; it only prints it in the shared text and in the PDF footer. |

## Components of the built APK

| Component | Exported | Where it comes from |
|---|---|---|
| `com.phaircipe.MainActivity` | yes | The launcher activity of the app. |
| `androidx.core.content.FileProvider` | no | Declared by the app for shared files; a file is handed over with a temporary read permission, not by exporting the provider. |
| `androidx.startup.InitializationProvider` | no | `androidx.startup`, which initialises `emoji2`, the process lifecycle and the profile installer. |
| `androidx.compose.ui.tooling.PreviewActivity` | yes | The preview tooling of Compose. It is a debug dependency (`debugImplementation`) and is not part of a release build. |
| `androidx.profileinstaller.ProfileInstallReceiver` | yes | Installs the baseline profile of the app. It is guarded by `android.permission.DUMP`, so only the system can reach it. |

No service is declared. The release build was not built, so the table above is
measured for the debug APK; `PreviewActivity` is expected to be absent from a
release build because its dependency is a debug dependency.

## What this means for the promise

- No system permission, no dangerous permission, nothing the user has to grant
  and nothing that appears in the app settings.
- The only exported components besides the launcher activity come from
  libraries; one of them exists in debug builds only, the other can be reached
  by the system alone.
- A new permission or a new exported component fails
  `./scripts/verify.sh`, because the gate reads the APK.
