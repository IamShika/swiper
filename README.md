# Swiper

Swipe photos away instead of scrolling a grid and tapping tiny checkboxes.

Pick an album, swipe left to throw a photo in the trash can, swipe right to keep it.
When you are done, open the trash can and empty it in one go. Open source, no account,
no upload, no subscription — the app only touches your own media index.

> Status: first version. The app builds to an APK from GitHub Actions; see
> [Build](#build) and [Getting the APK](#getting-the-apk).

## Screens

| Screen | What it does |
| --- | --- |
| Albums | Grid of every album on the device. `ALL ALBUM` is first, `See More ›` reveals the rest, `OPEN FOLDER` picks any folder through the system file picker, and the trash can at the bottom opens the review list. |
| Swipe | A picker asks which photo to start from (reopen it any time with `START FROM` in the header). Then one photo per card: drag left (or tap `‹ Trash`) to send it to the trash can, drag right (or tap `Keep ›`) to keep it. Photos already in the trash never come back to the deck. The header shows the file name, size, date, resolution, device and format; the footer keeps a running `Trashed {count} @ {size}`. |
| Trash can | Everything you marked, as thumbnails. Tap a thumbnail to change your mind, tap `clear all!` to delete for real, then a `WHOA! YOU SAVED {size}! AMAZING!` screen. |
| How to use | The `?` button in the header. |

## How deleting works

Swiper never deletes on the swipe itself. A swipe only builds a list, which makes the
trash can safe to explore — and it matches how Android wants it done:

- **Android 11 and newer** — `MediaStore.createDeleteRequest()` collects every trashed
  photo into one system confirmation dialog. One prompt for the whole batch, then the
  files are gone.
- **Android 10 and older** — the app deletes through the content resolver directly,
  which needs the legacy `WRITE_EXTERNAL_STORAGE` permission (declared with
  `maxSdkVersion="29"`) and `requestLegacyExternalStorage`.
- **Folders opened with `OPEN FOLDER`** — files outside the media index are deleted with
  `DocumentsContract.deleteDocument()`, using the write permission granted by the folder
  picker.

Nothing is uploaded and no network permission is requested at all.

## Project layout

```
app/src/main/java/com/swiper/app/
├── MainActivity.kt           Compose entry point
├── SwiperViewModel.kt        Albums, photos, trash, delete flow
├── data/
│   ├── Photo.kt              Photo and Album models
│   ├── PhotoRepository.kt    MediaStore + SAF queries
│   └── TrashStore.kt         Trash list persisted in SharedPreferences
├── ui/
│   ├── SwiperApp.kt          Screen switching, permission + delete launchers
│   ├── AlbumPickerScreen.kt  Albums grid, open folder, trash can entry
│   ├── SwipeScreen.kt        Drag-to-decide card deck + start-from picker
│   ├── TrashScreen.kt        Trash grid, clear all, saved-space screen
│   ├── HelpDialog.kt         "How to use"
│   ├── Icons.kt              Trash can and check mark drawn with Canvas
│   └── Theme.kt              Ink / lime / pink palette
└── util/
    ├── Format.kt             Byte, date and format labels
    └── Thumbnails.kt         Sampled bitmap loading with an LRU cache
```

Kotlin + Jetpack Compose, single activity, no third-party libraries beyond AndroidX.

## Build

Requirements: JDK 17 and the Android SDK (compile SDK 35).

```bash
gradle :app:assembleRelease
```

Or open the folder in Android Studio and press Run. Output:
`app/build/outputs/apk/release/app-release.apk`. A local build without the signing
environment variables below is signed with your debug key, which is fine for trying
it out. CI builds use one permanent key, so they install over each other (see
[Signing](#signing)).

## Getting the APK

`.github/workflows/build-apk.yml` builds on every push to `main` and on every tag.

1. Open the **Actions** tab, pick the latest `Build APK` run.
2. Download the `Swiper-apk` artifact.
3. Tagged builds (`v0.1.0`, `v0.2.0`, …) also appear on the **Releases** page.

## Signing

Android only installs an update when it carries the same signature as the app already on
the phone. The workflow takes care of that on its own: it creates a signing key once,
keeps it in the Actions cache (`swiper-signing-key-v1`) and signs every build with it, so
a newer APK installs straight over the old one instead of asking for an uninstall.

To use a key that is yours — the better choice if you want it to survive a cache reset —
add these repository secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | `base64 -w0 swiper-release.jks` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias inside the keystore |
| `KEY_PASSWORD` | key password |

The workflow writes the keystore to a temp file and points `KEYSTORE_PATH` at it. When
these secrets exist they replace the generated key. Keep whichever key you pick: an APK
signed by a different key still needs one uninstall, because Android treats it as a
different app.

## Permissions

| Permission | Why |
| --- | --- |
| `READ_MEDIA_IMAGES` (Android 13+) | List albums and photos. |
| `READ_EXTERNAL_STORAGE` (up to Android 12) | Same, on older versions. |
| `WRITE_EXTERNAL_STORAGE` (up to Android 10) | Delete requests on older versions. |
| SAF folder grant | Read/write inside a folder you pick with `OPEN FOLDER`. |

## Ideas for later

- Undo the last swipe while still on the deck.
- Sort albums and photos (oldest first, largest first).
- Video support next to images.
- A "review before deleting" confirmation for the trash can.

## License

MIT — see [LICENSE](LICENSE).
