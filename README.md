# Expense Tracker — Quantum Ledger & Splitwise Engine

A modern, futuristic Android **Expense Tracker** with a built-in **Splitwise** bill-splitting and debt-simplification engine. Built with **Jetpack Compose**, **Material 3 (Dynamic Color + Cyber-FinTech palette)**, **Clean Architecture**, **MVVM**, **Room**, **Hilt**, and **DataStore**.

---

## Screenshots

| Splash & Branding | Interactive Onboarding | Home Dashboard |
| :---: | :---: | :---: |
| <img src="docs/screenshots/splash.png" width="240" alt="Quantum Splash Screen"/> | <img src="docs/screenshots/onboarding.png" width="240" alt="Interactive Onboarding"/> | <img src="docs/screenshots/dashboard.png" width="240" alt="Home Dashboard"/> |

| Financial Telemetry & Charts | Splitwise Hub & Debt Simplifier | Budgets, Goals & Subscriptions |
| :---: | :---: | :---: |
| <img src="docs/screenshots/analytics.png" width="240" alt="Analytics Screen"/> | <img src="docs/screenshots/splitwise.png" width="240" alt="Splitwise Hub"/> | <img src="docs/screenshots/vault.png" width="240" alt="Financial Vault"/> |

---

## Key Features

### Personal Expense & Wealth Tracking
- **Multi-Account Ledger**: Track Checking, Savings, Credit Cards, Cash, Digital Wallets, and Investments with automatic balance updates across Income, Expense, and Account Transfers.
- **Activity & Smart Filters**: Search by merchant, title, tag, or note; filter by transaction type, account, or category; swipe/edit with Undo snackbar.
- **Real-Time Telemetry & Analytics**:
  - Financial IQ Health Score gauge (`0–99`).
  - Net cash flow, savings rate, daily burn rate, and projected month-end spend.
  - Custom Jetpack Compose Canvas **7-Day Spend Pulse** Bezier curve and **Interactive Category Donut Chart**.
  - One-tap **CSV Ledger Export** via Android Share Sheet.
- **Financial Vault**:
  - Monthly category budgets with threshold alerts and animated neon progress bars.
  - Savings goals with target dates and quick fund boosts.
  - Recurring subscriptions tracker with **1-tap Pay & Log Now** and automatic next-billing-date advancement.

### Built-In Splitwise Engine
- **Shared Groups**: Create groups for Trips, Home, Couples, Work, or Friends and manage members dynamically.
- **4 Split Modes**: Split expenses **Equally** (with cent-accurate remainder distribution), **Exact Amounts**, **Percentages (%)**, or **Weighted Shares**.
- **Minimum-Transfer Debt Simplifier**: Automatically simplifies multi-member transitive debts into the fewest settlement transfers.
- **Settle Up & Personal Sync**: One-tap settle up inside any group with optional sync directly into your personal account ledger.

### Futuristic Material 3 Experience
- **Material-Adaptive App Icon & Splash**: Adaptive launcher icon (`drawable-v31` / `drawable-night-v31` + Android 13+ monochrome themed icon) that adapts to the device's Material You wallpaper theme and carries seamlessly into the Android 12+ SplashScreen and animated `QuantumSplashScreen`.
- **Adaptive Layouts**: Edge-to-edge UI with `NavigationBar` on phones and `NavigationRail` on tablets/foldables (`>= 600dp`).
- **4-Page Interactive Onboarding**: Introduces telemetry, Splitwise, and Vault, and lets users customize name, currency (`$`, `₹`, `€`, `£`, `¥`), theme (`System`, `Dark`, `Light`), and Material You Dynamic Color.
- **Clean Fresh Install**: Starts with `0` accounts, `0` transactions, and `0` groups (`allowBackup="false"`).

### Multi-Language Localization (6 Languages)
- English (`values`)
- Hindi (`values-hi`)
- Kannada (`values-kn`)
- French (`values-fr`)
- German (`values-de`)
- Chinese (`values-zh`)
- Configured with `locales_config.xml` for Android 13+ per-app language selection.

---

## Architecture

The project follows **Clean Architecture + MVVM**:

```text
app/src/main/java/com/three/tech/expencetracker/
├── domain/
│   ├── model/         # Pure Kotlin domain models (Account, Transaction, SplitGroup, etc.)
│   ├── repository/    # Repository interfaces
│   └── usecase/       # DebtSimplifierUseCase, CalculateSplitSharesUseCase,
│                      # ComputeFinancialInsightsUseCase, ExportTransactionsCsvUseCase
├── data/
│   ├── local/         # Room entities, DAOs, TypeConverters, ExpenseTrackerDatabase
│   ├── mapper/        # Entity <-> Domain mappers
│   └── repository/    # ExpenseRepositoryImpl, SplitwiseRepositoryImpl, PreferencesRepositoryImpl
├── di/                # Hilt DatabaseModule & RepositoryModule
└── ui/
    ├── theme/         # Material 3 Dynamic Color + Cyber-FinTech Theme, Typography, Colors
    ├── components/    # GlassBentoCard, Canvas Charts (Donut, Pulse, Gauge)
    ├── navigation/    # Adaptive NavigationBar / NavigationRail & NavHost
    └── screens/       # Splash, Onboarding, Dashboard, Transactions, Analytics,
                       # Splitwise, GroupDetail, Vault, Settings
```

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3, Custom Canvas Graphics
- **Architecture**: Clean Architecture, MVVM, StateFlow / Coroutines
- **DI**: Hilt (`2.61`)
- **Database & Persistence**: Room (`2.8.5`), Jetpack DataStore Preferences (`1.3.0`)
- **Navigation**: Navigation Compose (`2.10.2`), Hilt Navigation Compose (`1.4.0`)
- **Splash**: AndroidX Core SplashScreen (`1.2.0`)
- **Build System**: Gradle Kotlin DSL, Version Catalog (`libs.versions.toml`), AGP `9.5.3`, KSP `2.3.16`

---

## Getting Started

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd ExpenceTracker
   ```
2. Open in **Android Studio** (or build via Gradle):
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Run Android Lint:
   ```bash
   ./gradlew :app:lintDebug
   ```
