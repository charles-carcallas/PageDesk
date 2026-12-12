# PageDesk

![PageDesk beta](https://img.shields.io/badge/PageDesk-0.0.1--beta-2563eb)
![Android 10 or newer](https://img.shields.io/badge/Android-10%2B-15803d)
![Kotlin and Jetpack Compose](https://img.shields.io/badge/UI-Kotlin%20%2B%20Jetpack%20Compose-6941c6)
![Rust engine](https://img.shields.io/badge/engine-Rust-b45309)
[![MIT OR Apache-2.0](https://img.shields.io/badge/license-MIT%20OR%20Apache--2.0-475569)](#credits--license)

**PageDesk is built for Android tablets.** It brings a desktop-style writing workflow to large screens, with offline editing and a focus on preserving Microsoft Word layout and DOCX pagination.

![PageDesk tablet editor showing the ribbon, live ruler, formatted Sample document, scrollbar and status bar](docs/images/tablet-editor-light.png)

On a tablet, the Home screen puts a navigation rail, folders and recent documents side by side. In the editor, the ribbon keeps formatting tools in reach, the live ruler and optional gridlines help you align content, and a persistent status bar shows page, section and word counts alongside zoom controls. On phones, PageDesk switches to a compact layout.

PageDesk is the word processor in Desk Suite. Its Kotlin and Jetpack Compose interface works with a Rust engine that lays out and renders documents on your device.

## Tablet views

| Tablet Home & Pinned Folders | Dark Page Mode & Scrollbar |
| :---: | :---: |
| ![PageDesk tablet Home screen with navigation rail, quick actions, folder pinning and recent documents](docs/images/tablet-home.png) | ![PageDesk tablet editor in Dark Page mode with the View ribbon and floating page badge](docs/images/tablet-editor-dark.png) |

| Section & Page Numbering |
| :---: |
| ![PageDesk Page Number Format dialog showing document pages, section breaks, position and numbering options](docs/images/tablet-page-numbers.png) |

## Working with documents

- **Open and edit offline.** Work with `.docx`, `.odt`, `.rtf` and `.txt` files without an account. For plain text, Save As defaults to a `.docx` copy.
- **Keep files close.** Star recent documents to add them to Favorites. Pin local folders through Android's Storage Access Framework (SAF) and browse their subfolders from Home. The layout adapts to portrait and landscape screens.
- **Format on a tablet.** Use the ribbon, live ruler and optional gridlines to position text, tables and shapes. The status bar shows the current page, section count and word count.
- **Navigate long documents.** Drag the right-edge scrollbar and watch the live page badge. Switch between light and dark pages independently of the app theme.
- **Number pages by section.** Add or remove section breaks, choose a number format and restart numbering for the main text after the front matter.
- **Review and annotate.** Reply to comments, accept or reject tracked changes, draw with ink or highlight passages. Read Aloud uses your device's speech engine.

### Microsoft Word layout compatibility

PageDesk aims to preserve DOCX line breaks, table layout and pagination. It bundles metric-compatible open fonts, including Carlito for Calibri, Caladea for Cambria, Liberation Sans for Arial and Liberation Serif for Times New Roman. Page breaks can still differ from Microsoft Word, especially when a document uses other fonts.

## Build an Android APK

The beta uses application ID `com.desksuite.pagedesk`, requires Android 10 (API 29) or newer and targets API 36.

Install JDK 17 or newer, Android SDK Platform 37, NDK `29.0.14206865` and [rustup](https://rustup.rs/). Set `ANDROID_HOME` to your SDK directory. The [Rust toolchain file](rust-toolchain.toml) pins the compiler and Android targets.

From the repository root, build for 64-bit ARM devices with:

```sh
cargo install cargo-ndk --version 4.1.2 --locked
cd apps/wordcraft-android/android
./gradlew assembleRelease -Pwordcraft.abis=arm64-v8a
```

On Windows PowerShell, use `.\gradlew.bat assembleRelease "-Pwordcraft.abis=arm64-v8a"` for the last command.

The first build needs internet access to download dependencies and fonts. Gradle builds the Rust engine, generates Kotlin bindings and writes the APK to `app/build/outputs/apk/release/app-release.apk` under the Android project directory. Without a configured release key, the default local build uses the debug key for testing.

## Credits & License

PageDesk is a fork of [WordCraft for Android](https://github.com/artcraft-android/wordcraft-android) by the ArtCraft Team. Its Rust engine comes from [WordCraft](https://github.com/storytold/wordcraft) by storytold and the WordCraft contributors.

PageDesk and its upstream code are dual-licensed under **MIT OR Apache-2.0**. You may choose the [MIT License](LICENSE-MIT) or the [Apache License 2.0](LICENSE-APACHE). See [NOTICE](NOTICE) and [ATTRIBUTION.md](ATTRIBUTION.md) for upstream credits and the separate licenses covering third-party materials.

PageDesk is not affiliated with or endorsed by Microsoft. Microsoft Word is a trademark of Microsoft Corporation.
