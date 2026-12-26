<div align="center">
  <h1>💍 Ring Sizer</h1>

  <p>
    <strong>Measure ring sizes accurately right on your screen.</strong><br />
    Built with Kotlin, Jetpack Compose, Room, Koin, and Firebase.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Platform" />
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Min%20SDK-24-blue" alt="Min SDK" />
    <img src="https://img.shields.io/badge/Target%20SDK-37-blue" alt="Target SDK" />
    <img src="https://img.shields.io/badge/Version-1.0.0-informational" alt="Version" />
  </p>

  <p>
    <a href="#features">Features</a> •
    <a href="#tech-stack">Tech Stack</a> •
    <a href="#project-structure">Project Structure</a> •
    <a href="#firebase-remote-config">Remote Config</a> •
    <a href="#getting-started">Getting Started</a> •
    <a href="#legal--contact">Legal</a>
  </p>
</div>

---

## Features

- **Match Ring**: Place an existing ring directly on your screen and adjust the on-screen ring outline to find its diameter and corresponding international ring size.
- **Paper Strip Measurement**: Step-by-step guided workflow to measure a finger's circumference using a paper strip and an on-screen ruler.
- **Screen Calibration**: Calibrate your display to improve accuracy and minimize measurement variance (with separate calibrated and estimated error bounds).
- **Gift Mode**: Dedicated flow for keeping track of sizes for someone else.
- **Width Guide & Size Converter**: Interactive band width slider and international sizing guide.
- **Saved Sizes & People**: Store measurements locally with **Room**, organize them by person, search and filter with chips, edit details (hand, finger, band width, notes), and swipe to delete with an **Undo** snackbar.
- **Export & Share**: Export saved sizes or single results as **CSV**, **PDF**, or **plain Text** via Android's share sheet or save directly to a file using the Storage Access Framework. Includes toggles for notes and accuracy metadata.
- **Backup & Restore**: Local data backup and restore support.
- **Remote Config Feature Flags**: Remotely tune sizing bounds, error margins, contact/legal links, and toggle features (`enable_gift_mode`, `enable_paper_strip`, `enable_pdf_export`) without shipping an app update.
- **Settings & About**: Configure measurement preferences (units, haptics) and access Privacy Policy, Terms & Conditions, Play Store rating, and feedback email.

---

## Tech Stack

| Category | Technologies |
| :--- | :--- |
| **Language & UI** | Kotlin, Jetpack Compose, Material 3 (Compose BOM), Navigation Compose |
| **Architecture** | Feature-based modular package structure, MVVM / Unidirectional State (`StateFlow`) |
| **Dependency Injection** | Koin (`koin-core`, `koin-android`, `koin-androidx-compose`) |
| **Local Storage** | Room (with KSP schema export), DataStore Preferences |
| **Serialization & Logging** | `kotlinx.serialization-json`, Timber |
| **Firebase** | Analytics, Crashlytics, Remote Config, Performance Monitoring, Cloud Messaging (FCM), App Distribution |
| **Build & Toolchain** | Gradle (Kotlin DSL), AGP, KSP, Java 11, R8 Release Optimization |

---

## Project Structure

```text
app/src/main/java/com/dynasty/ringsizer/
├── core/
│   ├── analytics/          # Firebase Analytics abstraction & events
│   ├── common/             # Sizing math, models (Hand, Finger, BandWidth, SizingConfig), export helpers
│   ├── database/           # Room database, DAOs, and entities (SavedSizeEntity, PersonEntity)
│   ├── designsystem/       # Theme, colors, typography, and reusable Compose components
│   ├── messaging/          # FCM repository & RingSizerMessagingService
│   └── remoteconfig/       # Remote Config repository, defaults, and RemoteConfigValues model
└── features/
    ├── home/               # Home dashboard, hero card, calibration banner, feature-flagged tiles
    ├── measure/            # Match Ring & Paper Strip measurement flows
    ├── calibration/        # Screen calibration flow
    ├── result/             # Measurement result screen & ResultSaveSheet
    ├── saved/              # Saved sizes list (swipe-to-delete, search, filters), detail & edit sheets, people
    ├── tools/              # Width guide slider & size converter
    └── settings/           # Settings, Export (CSV/PDF/Text), Backup/Restore, About

## Firebase Remote Config

All configurable parameters and default fallback values are defined in `RemoteConfigValues.kt` and can be imported directly into **Firebase Console → Remote Config → Publish from a file**.

| Key | Type | Default | Description |
| --- | --- | --- | --- |
| `calibrated_error_mm` | Number | `0.3` | Expected error margin after calibration (mm) |
| `estimated_error_mm` | Number | `1.0` | Expected error margin before calibration (mm) |
| `usual_min_diameter_mm` | Number | `12.4` | Minimum usual ring diameter (mm) |
| `usual_max_diameter_mm` | Number | `24.0` | Maximum usual ring diameter (mm) |
| `usual_min_circumference_mm` | Number | `39.0` | Minimum usual ring circumference (mm) |
| `usual_max_circumference_mm` | Number | `76.0` | Maximum usual ring circumference (mm) |
| `enable_gift_mode` | Boolean | `true` | Shows/hides the Gift Mode tile on Home |
| `enable_paper_strip` | Boolean | `true` | Shows/hides the Paper Strip option on Home |
| `enable_pdf_export` | Boolean | `true` | Enables/disables PDF in the Export format selector |
| `feedback_email` | String | `zainshahid4950@gmail.com` | Contact email launched from About |
| `privacy_policy_url` | String | [Privacy Policy](https://ringsizer.blogspot.com/2026/12/privacy-policy.html) | External Privacy Policy link |
| `terms_and_conditions_url` | String | [Terms & Conditions](https://ringsizer.blogspot.com/2026/12/terms-and-conditions.html) | External Terms & Conditions link |

---

## Getting Started

### Prerequisites

* Android Studio (latest stable supporting AGP & Compose BOM)
* JDK 11
* A Firebase project configured for package `com.dynasty.ringsizer`

### Setup

1. **Clone the repository**
```bash
git clone [https://github.com/thezayin/RingSizer.git](https://github.com/thezayin/RingSizer.git)
cd RingSizer

```


2. **Add Firebase configuration**
* Download `google-services.json` from your Firebase project.
* Place it inside `app/google-services.json`.


3. **Configure Remote Config (optional)**
* Import your `remoteconfig.template.json` in **Firebase Console → Remote Config**.
* Local defaults in `RemoteConfigValues.kt` are used automatically offline or before the first fetch.


4. **Build & Run**
* Open the project in Android Studio, let Gradle sync, and run the `app` configuration on an emulator or physical device.



---

## Building for Release

```bash
./gradlew bundleRelease

```

Release builds enable R8 optimization (`optimization { enable = true }`). Before publishing to Google Play, verify on a physical device:

* Screen calibration & measurement persistence
* Room database CRUD & Backup/Restore
* CSV, PDF, and Text export/sharing via `FileProvider`
* Firebase Remote Config fetch & About screen links

---

## Legal & Contact

* **Privacy Policy**: [https://ringsizer.blogspot.com/2026/12/privacy-policy.html](https://ringsizer.blogspot.com/2026/12/privacy-policy.html)
* **Terms & Conditions**: [https://ringsizer.blogspot.com/2026/12/terms-and-conditions.html](https://ringsizer.blogspot.com/2026/12/terms-and-conditions.html)
* **Contact / Support**: [zainshahid4950@gmail.com](https://www.google.com/search?q=mailto%3Azainshahid4950%40gmail.com)

---

## License

Copyright © 2026 Dynasty. All rights reserved.

```

<ElicitationsGroup message="Need anything else before you push?">
  <Elicitation label="Generate a .gitignore for Android and Firebase" query="Give me a clean .gitignore file for this Android Ring Sizer project with Room schemas, Gradle, and google-services.json handled properly."/>
  <Elicitation label="Check R8/ProGuard keep rules for release build" query="Review what R8/ProGuard keep rules I need for Ring Sizer with Koin, Room, Firebase, and kotlinx.serialization before building the release AAB."/>
</ElicitationsGroup>

```
