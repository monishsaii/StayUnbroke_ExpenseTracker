<div align="center">

# StayUnBroke

**A student-first expense tracker for Android. Log spending, set a budget, scan receipts, and get a Spotify-Wrapped-style review of your month.**

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![License](https://img.shields.io/badge/license-MIT-green)

</div>

---

## Table of contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Firestore data model](#firestore-data-model)
- [How the interesting parts work](#how-the-interesting-parts-work)
- [Project structure](#project-structure)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

---

## Features

**Core tracking**
- Email/password sign-up and login (Firebase Auth)
- Add, edit and delete expenses with a category, note and date picker
- Eight default categories (Food, Travel, Education, Entertainment, Shopping, Bills, Health, Other)
- Searchable, filterable expense history
- Real-time sync across devices via Firestore, with offline support

**Budgeting**
- Monthly budget with a live progress bar
- Warning banners at 80% (approaching) and 100% (exceeded)
- Per-month budget history

**Insights**
- Donut chart of spending by category
- 7-day trend chart, with daily / weekly / monthly ranges
- **Month in Review**: a swipeable, Spotify-Wrapped-style story with total spent, daily average, change vs. last month, top category, biggest expense and a budget verdict

**Automation**
- **Scan receipt**: take a photo or pick one from the gallery, and on-device OCR pulls out the total and opens *Add Expense* pre-filled
- **Autopay / recurring expenses**: daily, weekly or monthly rules (rent, subscriptions, EMIs) that log themselves via a background worker

**Quality of life**
- Dark-first premium UI with a light theme option (persisted)
- Currency selector: INR, USD, EUR, GBP, JPY, AUD, CAD, SGD
- Export all expenses to **CSV** or **PDF** and share them through the system share sheet
- Editable profile (name, phone number)
- Boot screen with a random finance quote

---

## Screenshots

> Add your own screenshots to `docs/screenshots/` and update the table below.

| Dashboard | Statistics | Month in Review | Scan Receipt |
|:---:|:---:|:---:|:---:|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Statistics](docs/screenshots/statistics.png) | ![Review](docs/screenshots/review.png) | ![Scan](docs/screenshots/scan.png) |

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose, Material 3, Navigation-Compose |
| Architecture | MVVM, Repository pattern, unidirectional data flow (`StateFlow`) |
| Dependency injection | Hilt (+ `hilt-work`, `hilt-navigation-compose`) |
| Auth | Firebase Authentication (email/password) |
| Database | Cloud Firestore (offline persistence on by default) |
| Background work | WorkManager (daily recurring-expense job) |
| Local preferences | Jetpack DataStore (theme, currency) |
| OCR | Google ML Kit Text Recognition (bundled, on-device) |
| Async | Kotlin Coroutines and Flow |
| Charts | Custom Compose `Canvas` (no charting library) |

**Min SDK** 26 · **Target / Compile SDK** 34 · **AGP** 8.5.2 · **Compose compiler** 1.5.14

---

## Architecture

```
UI (Compose screens)
   │  observes StateFlow<UiState>
   ▼
ViewModel (@HiltViewModel)
   │  calls suspend functions / collects Flows
   ▼
Repository (Auth / Expense / Budget / Category / Recurring)
   │
   ▼
Firebase Auth + Cloud Firestore
```

- **One-way data flow:** UI events go to the ViewModel, then the Repository, then Firestore. Firestore snapshot listeners flow back up as `Flow`s into `StateFlow<UiState>`, which recomposes the UI.
- **Transactional budget sync:** adding, editing or deleting an expense updates the month's `spent` total in the *same Firestore transaction*, so the two numbers can never drift apart.
- **App-wide settings without prop-drilling:** the selected currency is exposed through a `CompositionLocal`, so any screen can call `formatMoney(amount)` without receiving a currency parameter.

---

## Getting started

### Prerequisites
- Android Studio (Koala or newer recommended)
- JDK 17
- A Google account for Firebase (the free Spark plan is enough)

### 1. Clone and open
```bash
git clone https://github.com/<your-username>/StayUnBroke.git
```
Open the folder in Android Studio and let Gradle sync. If Android Studio offers to create or upgrade the Gradle wrapper, accept.

### 2. Create a Firebase project
1. Go to the [Firebase console](https://console.firebase.google.com) and click **Add project**.
2. Click **Add app → Android** and use the package name `com.example.expensetracker`. If you change `applicationId` in `app/build.gradle.kts`, register that value instead.
3. Download `google-services.json` and place it at **`app/google-services.json`**. It is git-ignored, so don't commit it.
4. **Build → Authentication → Sign-in method:** enable **Email/Password**.
5. **Build → Firestore Database → Create database.** Start in test mode for development.

### 3. Lock down Firestore rules before sharing the app
Each user may only touch their own data:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;

      match /{subcollection=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

### 4. Run
Select a device or emulator (API 26+) and press **Run**. Register an account in the app and the default categories are seeded automatically.

> **Emulator tip:** receipt scanning works best on an emulator image that includes Google Play services, or on a physical device. For camera capture on an emulator, configure a virtual scene camera in the AVD settings.

---

## Firestore data model

Everything lives under the signed-in user's document, which keeps queries scoped and the security rules a one-liner.

```
users/{uid}
 ├── displayName, email, phoneNumber, currency
 │
 ├── expenses/{expenseId}
 │     amount, category, note, date, isRecurring, createdAt, updatedAt
 │
 ├── categories/{categoryId}
 │     name, icon, colorHex, isDefault
 │
 ├── budgets/{yyyy-MM}
 │     limit, spent, categoryLimits
 │
 └── recurringExpenses/{ruleId}
       amount, category, note, frequency, dayOfMonth, dayOfWeek,
       isActive, lastGeneratedDate
```

---

## How the interesting parts work

### Receipt scanning
1. The user takes a photo (system camera app via intent, so no `CAMERA` permission is needed) or picks one with the Photo Picker.
2. ML Kit runs text recognition on-device. Nothing is uploaded.
3. `ReceiptParser` works on ML Kit's **structured** output (block → line → bounding box) rather than flattened text. It looks for keyword lines (`Grand Total`, `Amount Due`, `Total`, …) in priority order, prefers the **bottom-most** match since totals sit at the bottom of a receipt, and explicitly ignores look-alikes such as `Subtotal` and `Total Qty`. If no keyword matches, it falls back to the largest number in the bottom 40% of the receipt.
4. The result (amount, guessed category, guessed merchant) is handed to *Add Expense* through a small singleton cache and shown for the user to confirm.

OCR on receipts is heuristic. The confirmation step exists because it will occasionally be wrong. Tune the keyword lists in `util/ReceiptParser.kt` if your local receipt formats differ.

### Autopay / recurring expenses
Rules are stored in Firestore. A `WorkManager` periodic job (`RecurringExpenseWorker`, roughly daily) finds rules that are due and creates real expenses through the same transactional path as manual entries, so the monthly budget stays accurate. Android may delay the job under Doze or battery saver, which is fine for a daily check.

### Currency
The currency setting changes the displayed symbol and formatting everywhere, including exports. It does **not** convert amounts with live exchange rates.

### Export
CSV and PDF are generated on-device (hand-written CSV, Android's built-in `PdfDocument`), written to the app cache and shared via `FileProvider`, so no storage permission is required.

---

## Project structure

```
app/src/main/java/com/example/expensetracker/
├── data/
│   ├── local/          # DataStore preferences, receipt-scan hand-off cache
│   ├── model/          # Expense, Category, Budget, RecurringTemplate, UserProfile
│   └── repository/     # Auth, Expense, Budget, Category, Recurring
├── di/                 # Hilt modules
├── navigation/         # Screen routes and NavGraph (bottom nav)
├── ui/
│   ├── auth/           # Login, Register
│   ├── dashboard/
│   ├── addexpense/     # Add / edit, date picker, scan prefill
│   ├── history/        # Search and filter
│   ├── budget/
│   ├── statistics/     # Donut + trend charts
│   ├── report/         # Month in Review
│   ├── receiptscan/    # Camera/gallery + OCR
│   ├── recurring/      # Autopay rules
│   ├── profile/
│   ├── settings/       # Theme, currency, export, logout
│   ├── splash/         # Boot screen + quotes
│   ├── components/     # Shared composables
│   └── theme/          # Colors, type, shapes, currency CompositionLocal
├── util/               # CurrencyFormatter, ExportUtils, ReceiptParser
├── worker/             # RecurringExpenseWorker
├── ExpenseTrackerApp.kt
└── MainActivity.kt
```

---

## Roadmap

- [ ] Attach the original receipt photo to an expense (Firebase Storage)
- [ ] Per-category budget limits (the data model already supports it)
- [ ] Push notifications when crossing 80% / 100% of the budget
- [ ] Live exchange-rate conversion
- [ ] Profile photo upload
- [ ] Google Sign-In
- [ ] Optional cloud / vision-LLM receipt parsing for hard-to-read receipts
- [ ] Unit tests for `ReceiptParser` and repository logic

---

## Contributing

Issues and pull requests are welcome. For larger changes, please open an issue first to discuss what you'd like to change.

1. Fork the repo and create a branch: `git checkout -b feature/my-change`
2. Commit your changes: `git commit -m "Add my change"`
3. Push and open a pull request

---

## License

Released under the [MIT License](LICENSE). Add a `LICENSE` file to the repo root if you haven't yet.
