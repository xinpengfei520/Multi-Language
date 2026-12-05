# Multi-Language

**A minimal Android sample that switches the app language at runtime across 58 language and region variants — from Simplified Chinese to Vietnamese — and remembers the choice across restarts.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-1.0-blue.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![minSdk](https://img.shields.io/badge/minSdk-19-3DDC84.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg)](https://github.com/xinpengfei520/Multi-Language)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey.svg)](https://github.com/xinpengfei520/Multi-Language)
[![Download](https://img.shields.io/badge/Download-v1.0-success.svg)](https://github.com/xinpengfei520/Multi-Language/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/Multi-Language.svg?style=social)](https://github.com/xinpengfei520/Multi-Language/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/Multi-Language.svg)](https://github.com/xinpengfei520/Multi-Language/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/Multi-Language/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="Multi-Language architecture: UI layer, locale core, preferences, and Android resources" width="100%" />
</p>

<p align="center">
  <sub>UI → locale core → persisted preference → localized resources, with the saved locale restored on every start.</sub>
</p>

---

## Table of contents

- [Why this project](#why-this-project)
- [Features](#features)
- [Architecture](#architecture)
- [Locale resource folders](#locale-resource-folders)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Usage](#usage)
- [API reference](#api-reference)
- [Project structure](#project-structure)
- [Compatibility and known limitations](#compatibility-and-known-limitations)
- [FAQ](#faq)
- [Contributing](#contributing)
- [Author](#author)
- [License](#license)
- [Acknowledgements](#acknowledgements)

## Why this project

Android ships with a built-in resource-qualifier system for translations, but many
apps only ever test the system default and never let the user choose a language
inside the app. This repository is a deliberately small, readable reference that
shows the complete loop: pick a language, persist it, override the configuration,
keep it when the system language changes, and restart cleanly.

It is useful if you want to:

- add an in-app language picker without pulling in a large i18n library;
- understand how `values-*` folders map to languages and regions;
- copy a working `LocaleUtil` into an existing Android project.

The sample is not a translation framework. It does not download languages at
runtime, and it does not manage translation files — it works with the resource
folders that are already in `app/src/main/res`.

## Features

- ✅ **Runtime language switching** — choose from 58 language/region variants in a searchable picker; no system-settings trip required.
- ✅ **Globe action in the title bar** — the language picker opens from a globe icon on the right of the action bar.
- ✅ **Persisted choice** — the selected language index is stored in `SharedPreferences` and re-applied in `Application.onCreate()` on every launch.
- ✅ **Survives system changes** — `onConfigurationChanged()` re-applies the saved locale, so a system language change does not silently reset the app.
- ✅ **Clean restart** — `LocaleUtil.restartApp()` relaunches the launcher activity with `CLEAR_TASK | NEW_TASK` so all visible strings refresh.
- ✅ **Complete resource sets** — all 58 locale folders plus the `values`/`values-en`/`values-ja`/`values-ko` fallbacks define the same eight string keys, so resource linking never fails.
- ✅ **API 19+ aware** — reads the current locale through `Configuration#getLocales()` on Android 7.0+ and the legacy `locale` field below it.
- ✅ **Folder reference table** — a full list of Android language/region resource-folder qualifiers (see [Locale resource folders](#locale-resource-folders)).

## Architecture

```mermaid
graph TB
    subgraph UI["UI layer"]
        A["MainActivity<br/>(launcher + globe action)"]
        B["MultiLanguage<br/>(searchable picker)"]
        A -->|"tap globe"| B
    end

    B -->|"Save: language index"| C["LocaleUtil"]
    C -->|"save index"| D["SpUtil<br/>SharedPreferences: app_sp"]
    C -->|"updateConfiguration()"| E["Android resources<br/>58 locale folders"]
    E -->|"strings reload"| A

    F["MyApplication.onCreate()"] -->|"restore saved locale"| C
    G["System configuration change"] -->|"onConfigurationChanged()"| C
    C -->|"restartApp(): CLEAR_TASK + NEW_TASK"| A
```

The flow has four steps:

1. **Select** — `MultiLanguage` renders every entry in `LocaleUtil.languages`; the saved index is the item's position in that list, which follows the folder-table order.
2. **Persist and apply** — `LocaleUtil.changeAppLanguage(context, index)` writes `currentLanguage` to `SharedPreferences` and calls `Resources.updateConfiguration()` with the matching `Locale`.
3. **Restore** — on the next launch, `MyApplication.onCreate()` calls `LocaleUtil.changeAppLanguage(context)`, which reads the saved index and applies it before any activity inflates. Each activity also overrides `attachBaseContext` with `LocaleUtil.wrapContext`, so its layout resources use the saved language on Android 12+.
4. **Restart** — after saving, `restartApp()` starts `MainActivity` with a fresh task so already-inflated screens pick up the new strings.

If the user has never chosen a language, the saved value is `-1` and the app
follows the system locale instead of forcing a language.

## Locale resource folders

Android selects a `values-*` folder from the device language and region. The
suffixes below are the standard qualifiers; **every folder in the table is
included**, and the picker lists all 58 entries. The base folders `values`,
`values-en`, `values-ja`, and `values-ko` remain as fallbacks.

| Language / region | Resource folder |
| --- | --- |
| Chinese (China) | `values-zh-rCN` |
| Chinese (Taiwan) | `values-zh-rTW` |
| Chinese (Hong Kong) | `values-zh-rHK` |
| English (United States) | `values-en-rUS` |
| English (United Kingdom) | `values-en-rGB` |
| English (Australia) | `values-en-rAU` |
| English (Canada) | `values-en-rCA` |
| English (Ireland) | `values-en-rIE` |
| English (India) | `values-en-rIN` |
| English (New Zealand) | `values-en-rNZ` |
| English (Singapore) | `values-en-rSG` |
| English (South Africa) | `values-en-rZA` |
| Arabic (Egypt) | `values-ar-rEG` |
| Arabic (Israel) | `values-ar-rIL` |
| Bulgarian | `values-bg-rBG` |
| Catalan | `values-ca-rES` |
| Czech | `values-cs-rCZ` |
| Danish | `values-da-rDK` |
| German (Austria) | `values-de-rAT` |
| German (Switzerland) | `values-de-rCH` |
| German (Germany) | `values-de-rDE` |
| German (Liechtenstein) | `values-de-rLI` |
| Greek | `values-el-rGR` |
| Spanish (Spain) | `values-es-rES` |
| Spanish (United States) | `values-es-rUS` |
| Finnish (Finland) | `values-fi-rFI` |
| French (Belgium) | `values-fr-rBE` |
| French (Canada) | `values-fr-rCA` |
| French (Switzerland) | `values-fr-rCH` |
| French (France) | `values-fr-rFR` |
| Hebrew | `values-iw-rIL` |
| Hindi | `values-hi-rIN` |
| Croatian | `values-hr-rHR` |
| Hungarian | `values-hu-rHU` |
| Indonesian | `values-in-rID` |
| Italian (Switzerland) | `values-it-rCH` |
| Italian (Italy) | `values-it-rIT` |
| Japanese | `values-ja-rJP` |
| Korean | `values-ko-rKR` |
| Lithuanian | `values-lt-rLT` |
| Latvian | `values-lv-rLV` |
| Norwegian Bokmål | `values-nb-rNO` |
| Dutch (Belgium) | `values-nl-rBE` |
| Dutch (Netherlands) | `values-nl-rNL` |
| Polish | `values-pl-rPL` |
| Portuguese (Brazil) | `values-pt-rBR` |
| Portuguese (Portugal) | `values-pt-rPT` |
| Romanian | `values-ro-rRO` |
| Russian | `values-ru-rRU` |
| Slovak | `values-sk-rSK` |
| Slovenian | `values-sl-rSI` |
| Serbian | `values-sr-rRS` |
| Swedish | `values-sv-rSE` |
| Thai | `values-th-rTH` |
| Tagalog | `values-tl-rPH` |
| Turkish | `values-tr-rTR` |
| Ukrainian | `values-uk-rUA` |
| Vietnamese | `values-vi-rVN` |

> Resource qualifier names are matched case-sensitively by the build tools.
> Use lowercase language codes and an uppercase region after `-r`.

## Requirements

| Item | Requirement |
| --- | --- |
| Platform | Android 4.4 (API 19) and newer |
| Compile / target SDK | compileSdk 35 (Android 15) / targetSdk 34 (Android 14) |
| Language | Kotlin 2.1.0 |
| Build tool | Gradle 8.9 (wrapper) with Android Gradle Plugin 8.7.2 |
| Tooling | JDK 17+ (verified with JDK 21), Android SDK Platform 35, Build Tools 34+ |
| Hardware | None — everything runs on a device or emulator |

## Installation

### Option 1: Download the APK

Download `app-release.apk` from
[GitHub Releases](https://github.com/xinpengfei520/Multi-Language/releases/latest),
then install it on your device. You may need to allow installation from unknown
sources.

### Option 2: Build from source

```bash
git clone https://github.com/xinpengfei520/Multi-Language.git
cd Multi-Language
./gradlew assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected device or emulator:

```bash
./gradlew installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

You can also open the project in a recent Android Studio (Ladybug or newer) and
run the `app` configuration. The Gradle wrapper downloads Gradle 8.9 on first
use; you need JDK 17+ and Android SDK Platform 35 installed.

## Quick start

The two entry points are the launcher activity and the picker:

```text
MainActivity  →  globe action  →  MultiLanguage picker  →  Save
```

To apply a language from your own code, call the same utility the sample uses:

```kotlin
// The index is the position in LocaleUtil.languages (folder-table order).
// Resolve a tag instead of hard-coding a position:
val index = LocaleUtil.indexOfTag("en-US")
LocaleUtil.changeAppLanguage(context, index)
```

To read the persisted selection later, call the no-index overload. It applies
the saved language, or follows the system locale when nothing has been saved:

```kotlin
LocaleUtil.changeAppLanguage(context)
```

To reuse the utility in another project, copy `LocaleUtil.kt` and `SpUtil.kt`
into your package, then call `LocaleUtil.changeAppLanguage(this)` from
`Application.onCreate()`.

## Usage

1. Launch the app. The action bar shows a globe icon and the screen shows a
   greeting (`hello_world`, the same Chinese sentence in every locale).
2. Tap the globe to open the searchable picker. It lists all 58 language/region
   variants; type in the search box to filter, and the current selection is
   restored from `SharedPreferences`.
3. Pick a language and tap **保存 / Save**.
4. The app shows a success toast and restarts the launcher activity. Every
   visible string is now read from the matching resource folder.
5. Kill and reopen the app: the saved language is applied again from
   `MyApplication.onCreate()`.

Tapping **Save** without selecting anything shows the
`select_please` toast instead of restarting.

## API reference

### `LocaleUtil`

| Method | Description |
| --- | --- |
| `val languages: List<AppLanguage>` | The 58 variants, ordered like the folder table; the saved index is the position in this list. |
| `indexOfTag(tag: String): Int` | Returns the index for a tag such as `en-US`, or `-1` when unknown. |
| `changeAppLanguage(context: Context)` | Applies the saved language index; falls back to the system locale when no choice was saved. |
| `changeAppLanguage(context: Context, currentLanguage: Int)` | Saves the index, applies the locale, shows a success toast, and restarts the app. |
| `getUserLocale()` | Returns the `Locale` for the saved index (Simplified Chinese when unset). |
| `getCurrentLocale(context: Context)` | Returns the active locale; uses `getLocales().get(0)` on API 24+ and `configuration.locale` below it. |
| `wrapContext(context: Context): Context` | Returns a Context whose resources use the saved locale; called from each activity's `attachBaseContext`. |
| `updateLocale(context: Context, locale: Locale)` | Updates `Resources` configuration with the given locale when it differs from the current one. |
| `needUpdateLocale(context: Context, locale: Locale?)` | Returns `true` when the requested locale differs from the active one. |
| `setLanguage(context: Context, newConfig: Configuration)` | Re-applies the saved locale after a system configuration change. |
| `restartApp(context: Context)` | Restarts `MainActivity` with `CLEAR_TASK` and `NEW_TASK`. |

`AppLanguage` carries `index`, `tag` (for example `de-AT`), `locale`, and a
native `displayName`. The saved index is the item's position in `languages`,
which follows the folder-table order; `-1` means "follow the system locale".
Use `indexOfTag()` instead of hard-coding a position.

### `SpUtil`

| Method | Description |
| --- | --- |
| `SpUtil.getInstance()` | Returns the singleton object backed by `SharedPreferences` file `app_sp`. |
| `save(key: String, value: Any?)` | Stores a `String`, `Boolean`, or `Int` with `commit()`. |
| `getString(key: String, defValue: String)` | Reads a string value (nullable result). |
| `getBoolean(key: String, defValue: Boolean)` | Reads a boolean value. |
| `getInt(key: String, defValue: Int)` | Reads an integer value. |
| `clearAll()` | Clears every key in the preferences file. |

`SpUtil` is initialized through `MyApplication.getContext()`, so it must not be
used before `Application.onCreate()` has run.

## Project structure

```text
Multi-Language/
├── app/
│   ├── build.gradle                     # app module: compileSdk 35, targetSdk 34, appcompat 1.6.1
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # declares MainActivity and MultiLanguage
│       │   ├── java/com/xpf/multi_language/
│       │   │   ├── MainActivity.kt      # launcher screen
│       │   │   ├── MyApplication.kt     # restores locale on startup / config change
│       │   │   ├── activity/MultiLanguage.kt     # language picker
│       │   │   └── utils/
│       │   │       ├── LocaleUtil.kt    # locale application and restart logic
│       │   │       └── SpUtil.kt        # SharedPreferences helper
│       │   └── res/
│       │       ├── values/              # default strings (Simplified Chinese)
│       │       ├── values-en/           # English fallback strings
│       │       ├── values-ja/           # Japanese fallback strings
│       │       ├── values-ko/           # Korean fallback strings
│       │       ├── values-*/            # 58 locale folders (see the table above)
│       │       ├── drawable/ic_globe.xml
│       │       ├── menu/menu_main.xml   # globe action in the action bar
│       │       └── layout/              # main screen and picker layouts
│       ├── test/                        # local JUnit test
│       └── androidTest/                 # instrumented test
├── build.gradle                         # AGP 8.7.2 + Kotlin 2.1.0
├── gradle/wrapper/                      # Gradle 8.9 wrapper
├── gradlew / gradlew.bat
└── README.md
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| Android 4.4+ (API 19+) | Supported; `minSdk 19`, compiled against API 35 and targeted at API 34. |
| Android 7.1–12 (API 25–31) | Supported. `Resources.updateConfiguration()` is deprecated from API 25 onward but still works; this sample relies on it. |
| Android 13+ (API 33+) | Runs, but the sample still uses the deprecated `Resources.updateConfiguration()`; the platform per-app language API is the recommended alternative there. |
| Language options | All 58 language/region variants in the folder table are shipped, each with a full string set. |
| AndroidX | The app uses AndroidX (`appcompat 1.6.1`); Jetifier is not enabled because no support-library dependency remains. |
| Translation completeness | Every resource folder must define the full key set; lint reports `MissingTranslation`, and release builds fail on fatal resource issues. |
| Vivo / Xiaomi English quirk | Covered: `values-en-rUS`, `values-en-rGB`, and the region-agnostic `values-en` are all shipped. |

## FAQ

<details>
<summary><b>Why does English not change on my phone?</b></summary>

Some phone vendors ship British English (`en-GB`) as their default English
locale. If an app only provides `values-en-rUS`, Android finds no matching folder
and falls back to the default strings; the original author hit this on a Redmi
Note 4. This repo now ships `values-en-rUS`, `values-en-rGB`, and the
region-agnostic `values-en`, so British English is covered.
</details>

<details>
<summary><b>Why does the app restart after saving?</b></summary>

`LocaleUtil.restartApp()` relaunches the launcher activity with
`FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK`. Activities that were already
inflated keep the old configuration, so a restart is the simplest way to make
every screen pick up the new strings.
</details>

<details>
<summary><b>Does the app follow the system language?</b></summary>

Yes, until the user explicitly saves a choice. The saved index defaults to `-1`;
in that case `changeAppLanguage()` reads the current configuration locale
instead of forcing Chinese or English.
</details>

<details>
<summary><b>How do I add another language?</b></summary>

Add the tag to `LANGUAGE_TAGS` in `LocaleUtil`, create a `values-<qualifier>`
folder with every key from `values/strings.xml`, and translate the values. The
picker and index mapping update automatically; keep `LANGUAGE_TAGS` aligned with
the README folder table so the persisted indices stay stable.
</details>

<details>
<summary><b>Is this a reusable library?</b></summary>

No. It is a sample app. `LocaleUtil` and `SpUtil` are Kotlin `object`s, so you
can copy them into another project, but they are not published as an artifact
and there is no dependency coordinate to add.
</details>

## Contributing

Contributions are welcome — especially additional language resource folders,
compatibility fixes, and documentation improvements.

1. Fork the repository.
2. Create a branch: `git checkout -b feat/my-change`.
3. Make the change and build it with `./gradlew assembleDebug`.
4. Commit with a clear message (Conventional Commits are preferred).
5. Open a pull request describing what you changed and how you tested it.

Please keep every resource folder in sync: if you add a string, add it to
`values` and every `values-*` folder in the same pull request.

## Author

**xinpengfei520** ([@xinpengfei520](https://github.com/xinpengfei520))

## License

This repository does not include a `LICENSE` file, and no open-source license
is declared on GitHub. The source is publicly readable, but no permission is
granted for reuse or redistribution. If you plan to reuse the code, ask the
author or add a license appropriate for your project.

## Acknowledgements

- The Android [localization guide](https://developer.android.com/guide/topics/resources/localization) for the resource-qualifier rules.
- The original README for documenting the OEM English-locale pitfall and the translation-completeness requirement.
- Everyone who reported issues and sent pull requests.

---

If this project helps you, please consider giving it a ⭐.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/Multi-Language&type=Date)](https://star-history.com/#xinpengfei520/Multi-Language&Date)
