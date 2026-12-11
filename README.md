![Expense Manager Android](docs/images/splash.png)

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.darshanmakwana.expensemanager" target="_blank">
    <img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png' width="320" />
  </a>
</p>

<h1 align="center">Expense Manager</h1>

<p align="center">
  Track expenses, budgets &amp; debts, see where your money goes. Simple, private, ad-free.<br/>
  An open-source Android app built 100% with Kotlin &amp; Jetpack Compose.
</p>

<p align="center">
  <a href="https://developer.android.com/about/versions/oreo"><img src="https://img.shields.io/badge/API-26%2B-brightgreen.svg?style=flat" alt="API 26+"></a>
  <img src="https://img.shields.io/badge/version-1.4.38-informational.svg?style=flat" alt="Version 1.4.38">
  <a href="https://github.com/makwana-darshan/expensemanager/actions/workflows/build.yml"><img src="https://github.com/makwana-darshan/expensemanager/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-100%25-7F52FF.svg?style=flat&logo=kotlin&logoColor=white" alt="Kotlin"></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4.svg?style=flat&logo=jetpackcompose&logoColor=white" alt="Compose"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="License"></a>
</p>

---

## About

**Expense Manager** is a simple, ad-free personal finance app for Android. Log an expense in seconds, scan a receipt, organise transactions by category and account, track money lent or borrowed, set budgets, and view clear charts of your income, expenses, and savings. Everything stays on your device — no account, no sign-up, works offline.

### At a glance

- **Built by [Darshan Makwana](https://github.com/makwana-darshan)** ([LinkedIn](https://www.linkedin.com/in/darshan-makwana-dev) · [Email](mailto:makwanadarshan901@gmail.com))
- **Free & open source.** No ads, no in-app purchases, no subscriptions — licensed under Apache 2.0
- **No account required.** Works fully offline with on-device persistence
- **Private by design.** Transactions, notes, debt records, and receipt photos stay on your phone. Anonymous telemetry (Firebase Analytics/Crashlytics) never sends amounts, balances, notes, or free-text entries (enforced via `AnalyticsPrivacy`), and the app never reads your SMS or bank accounts
- **Any currency & format.** Supports custom currency symbols, prefix/suffix placement, number formatting, and configurable date/time formats
- **16 languages.** Full in-app locale switching without restarting the system language

It is also a reference codebase for modern Android development: a single-Activity, multi-module Clean Architecture project with Jetpack Compose, MVI-flavoured MVVM, Koin DI, Room 3, Kotlin Multiplatform-ready `core:*` layers, custom `Em*` design-system lint rules, Roborazzi screenshot tests, and Macrobenchmark Baseline Profiles.

---

## Screenshots

|                                  Home                                   |                                      Transactions                                       |                                    Analysis                                     |
|:-----------------------------------------------------------------------:|:---------------------------------------------------------------------------------------:|:-------------------------------------------------------------------------------:|
| <img src="docs/images/screenshots/home.webp" width="250px" alt="Home"/> | <img src="docs/images/screenshots/transactions.webp" width="250px" alt="Transactions"/> | <img src="docs/images/screenshots/analysis.webp" width="250px" alt="Analysis"/> |

|                                     Categories                                      |                                   Budgets                                    |                                        New Transaction                                        |
|:-----------------------------------------------------------------------------------:|:----------------------------------------------------------------------------:|:---------------------------------------------------------------------------------------------:|
| <img src="docs/images/screenshots/categories.webp" width="250px" alt="Categories"/> | <img src="docs/images/screenshots/budget.webp" width="250px" alt="Budgets"/> | <img src="docs/images/screenshots/add-transaction.webp" width="250px" alt="New Transaction"/> |

<details>
<summary><b>More screens</b> (settings, currency, account re-order, dark theme)</summary>
<br/>

|                      Settings                      |                      Currency                      |                  Account Re-order                  |                    Dark Theme                     |
|:--------------------------------------------------:|:--------------------------------------------------:|:--------------------------------------------------:|:-------------------------------------------------:|
| <img src="docs/images/image11.png" width="200px"/> | <img src="docs/images/image12.png" width="200px"/> | <img src="docs/images/image10.png" width="200px"/> | <img src="docs/images/image8.png" width="200px"/> |

</details>

---

## Features

### 💰 Track every transaction
- Record **expenses, income, and transfers** between accounts
- **Scan receipts** with on-device document scanning and OCR text recognition (ML Kit), or attach receipt photos directly
- One-tap **frequent expense** suggestions and quick-log directly from reminder notifications
- **Recurring transactions** for bills, rent, and salary — daily, weekly, monthly, or yearly
- **Multiple accounts** — cash, bank, savings, credit cards (with available-limit tracking), with drag-to-reorder
- **Custom categories** with selectable default expense/income categories and icon picker
- Fast search, type filtering, and period/account filters
- Optional built-in **calculator** for amount entry

### 🤝 People & Debts
- Track **money lent or borrowed** grouped by person
- Record **partial repayments**, due dates, and overdue indicators

### 📊 Insights & statistics
- **Dashboard** with period summary, account balances, category breakdown, and upcoming/budget cards
- **Category breakdown** and **spending trends** powered by Vico charts
- **Period comparisons** across day, week, month, year, or custom date ranges

### 🎯 Budgets
- Monthly budgets across all spending or scoped to specific categories and accounts
- Spent, remaining, and percentage progress tracking with threshold alerts

### 🔔 Reminders & home screen widget
- Customizable **daily reminder** notifications with quick-add action
- **Home screen widget** (Jetpack Glance) displaying balance, category icons, recent transactions, and quick add

### 🔒 Private, secure & portable
- **Biometric / device credential app lock**
- **Encrypted backup & restore** (`.emb2` / AES-GCM + PBKDF2 passphrase protection) including receipt/account images, plus scheduled **auto backup**
- Export transactions and summaries to **CSV** or **PDF**

### 🎨 Personalized experience
- Material 3 light & dark themes built on the custom `Em*` design system
- Configurable **date format**, **time format (12h/24h)**, currency symbol, and number formatting
- In-app language switcher supporting **16 languages**: English, Arabic, Chinese (Simplified), French, German, Hindi, Indonesian, Italian, Japanese, Korean, Polish, Portuguese (Brazil), Russian, Spanish, Turkish, and Vietnamese
- Guided onboarding for country, currency, and initial account setup

---

## Architecture & Tech Stack

Expense Manager follows a strict one-way Clean Architecture dependency graph across 32 Gradle sub-projects:

```
:app ──▶ :feature:* ──▶ :core:domain ──▶ :core:repository ◀── :core:data ──▶ :core:database / :core:datastore
                │                                                                    │
                └──────────────────▶ :core:designsystem / :core:navigation / :core:common / :core:model
```

### UI & State Pattern
Every screen uses a consistent **MVI-flavoured MVVM** structure:
- `<Screen>State` — immutable `@Stable` data class rendered by a stateless `<Screen>Content` composable
- `<Screen>Action` — sealed hierarchy of user intents
- `<Screen>ViewModel` — exposes `StateFlow<State>` and handles intents via a single `processAction(action)` entry point
- `<Screen>Event` — optional one-off effects (`Channel` + `receiveAsFlow()`)
- Navigation goes through `AppComposeNavigator` with type-safe `@Serializable` routes in `:core:navigation`; ViewModels never hold a `NavController`.

### Design System & Multiplatform Core
- Core domain, model, repository, settings, database, datastore, and design-system layers target **Kotlin Multiplatform (`commonMain`)**, sharing business logic, Room 3 schemas/migrations, cryptographic backup format, CSV/PDF layout engines, and Compose Multiplatform UI/resources.
- Every feature module uses `Em*` components and `EmTheme` tokens exclusively — enforced at build time by custom Android Lint checks in `:lint-rules` (`RawMaterialUsage`, `HardcodedTextStyle`, `HardcodedColor`, `HardcodedShape`) and verified visually with **Roborazzi** screenshot tests.

| Area | Libraries & Tools |
|---|---|
| **Language** | 100% [Kotlin](https://kotlinlang.org/) 2.4 |
| **UI** | [Jetpack Compose](https://developer.android.com/jetpack/compose) (BOM 2026.09), [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) resources, [Material 3](https://m3.material.io/), [Glance](https://developer.android.com/jetpack/compose/glance), [Vico](https://github.com/patrykandpatrick/vico), [Coil 3](https://coil-kt.github.io/coil/), [Lottie](https://airbnb.io/lottie/) |
| **Navigation** | [Compose Navigation](https://developer.android.com/jetpack/compose/navigation) with type-safe `@Serializable` routes |
| **Async & State** | Kotlin Coroutines & Flow, Lifecycle `collectAsStateWithLifecycle` |
| **Persistence** | [Room 3](https://developer.android.com/training/data-storage/room) (`androidx.room3` + `AndroidSQLiteDriver`, hand-written migrations), [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) |
| **Background Work** | [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (reminders, recurring transactions, auto backup) |
| **DI** | [Koin](https://insert-koin.io/) (initialized via [App Startup](https://developer.android.com/topic/libraries/app-startup)) |
| **Scanning & Security** | ML Kit Document Scanner & Text Recognition, AndroidX Biometric, `cryptography-kotlin` (AES-GCM / PBKDF2) |
| **Export** | OpenCSV-compatible writer + custom PDF renderer (`PdfDocument`) |
| **Quality & Performance** | JUnit 4, Robolectric, Roborazzi, Turbine, Truth, Mockito, Jacoco, Macrobenchmark + Baseline Profiles, custom `:lint-rules`, Spotless + ktlint |
| **Release & Telemetry** | GitHub Actions, Gradle Play Publisher, Firebase Analytics / Crashlytics |

---

## Getting Started

### Prerequisites
- Latest stable **Android Studio** (AGP 9.3+)
- **JDK 17+**
- **Android SDK 37** (`compileSdk` / `targetSdk` 37, `minSdk` 26)

### Build & Install

```bash
# Clone the repository
git clone https://github.com/makwana-darshan/expensemanager.git
cd expensemanager

# Build the debug APK
./gradlew assembleDebug

# Install on a connected device or emulator
./gradlew installDebug

# Build release bundle
./gradlew --no-configuration-cache bundleRelease
```

### Tests, Lint & Verification

```bash
# Run all unit tests across modules
./gradlew test

# Verify design system screenshots (Roborazzi)
./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true
# (use -Proborazzi.test.record=true to update golden screenshots intentionally)

# Run Android Lint (includes custom :lint-rules design system checks)
./gradlew lintDebug

# Check & auto-fix code formatting (Spotless + ktlint)
./gradlew spotlessCheck
./gradlew spotlessApply

# Run Room migration & backup compatibility instrumented tests (device/emulator required)
./gradlew :core:database:connectedAndroidDeviceTest
./gradlew :core:data:connectedAndroidDeviceTest

# Aggregated Jacoco coverage report
./gradlew allDebugCoverage
```

---

## Project Structure

```
expensemanager/
├── app/                     # Single Activity, root NavHost, Koin bootstrap, app lock, Glance widget
├── build-logic/             # Gradle convention plugins (SDK config, Compose, Room 3, KMP, DI)
├── lint-rules/              # Custom Android Lint detector enforcing Em* design system usage
├── macrobenchmark/          # Startup/scroll benchmarks & Baseline Profile generation
├── core/
│   ├── foundation/          # Pure Kotlin date keys, Instant helpers & coroutine dispatchers
│   ├── model/               # Multiplatform domain models
│   ├── repository/          # Repository interfaces & privacy-guarded analytics contracts
│   ├── domain/              # Use cases grouped by feature + Koin modules
│   ├── data/                # Repository implementations, encrypted backup, CSV/PDF export, mappers
│   ├── database/            # Room 3 database, DAOs, entities & hand-written migrations
│   ├── datastore/           # Named DataStore preference wrappers
│   ├── settings/            # Number, date & time formatting settings
│   ├── navigation/          # AppComposeNavigator & type-safe route definitions
│   ├── designsystem/        # EmTheme tokens, Em* components, CMP resources & Roborazzi tests
│   ├── notification/        # Daily reminders, auto backup & recurring transaction workers
│   ├── common/              # Android helpers, formatters & Koin dispatcher module
│   └── testing/             # Shared test rules & fixtures
├── feature/
│   ├── account/             # Accounts list, creation/editing & drag-to-reorder
│   ├── analysis/            # Charts, trends & category breakdowns
│   ├── budget/              # Budget management & progress tracking
│   ├── country/             # Country picker & onboarding setup
│   ├── currency/            # Currency & number format configuration
│   ├── dashboard/           # Home summary, notification centre & What's New
│   ├── debt/                # People & debt ledger with partial repayments
│   ├── export/              # CSV/PDF export & encrypted backup/restore screens
│   ├── filter/              # Global date-range, type & account filters
│   ├── language/            # In-app 16-language selector
│   ├── reminder/            # Daily reminder scheduling & troubleshooting
│   ├── settings/            # Preferences, theme, security lock & app settings
│   ├── theme/               # Light/Dark/System theme configuration
│   └── transaction/         # Transaction list, search, creation, receipt scan & categories
└── docs/                    # Documentation & screenshots
```

---

## Contributing

Contributions are welcome — bug fixes, features, performance improvements, translations, or documentation updates.

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/my-change`)
3. **Run checks** before committing:
   ```bash
   ./gradlew spotlessApply test lintDebug :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true
   ```
4. **Commit** your changes and **open a Pull Request**

Please [open an issue](https://github.com/makwana-darshan/expensemanager/issues) for bugs, suggestions, or feature requests.

---

## License

**Expense Manager** is distributed under the terms of the Apache License (Version 2.0). See [LICENSE](LICENSE) for details.

```
Copyright 2026 Darshan Makwana

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```
