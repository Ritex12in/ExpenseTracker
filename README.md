# SpendSense — Smart Expense Tracker

A production-grade Android expense tracker built with Jetpack Compose, Firebase, and Gemini AI. SpendSense automatically detects bank transactions from SMS messages, lets you confirm or reject them, and keeps your financial data synced across devices in real time.

---

## Screenshots

|         Home Dashboard         |                  Transactions                  |             Add Transaction              |
|:------------------------------:|:----------------------------------------------:|:----------------------------------------:|
| ![Home](screenshots/home.jpeg) | ![Transactions](screenshots/transactions.jpeg) | ![Add](screenshots/add_transaction.jpeg) |

|        Goals & Challenges        |                Insights                |                  Notifications                   |
|:--------------------------------:|:--------------------------------------:|:------------------------------------------------:|
| ![Goals](screenshots/goals.jpeg) | ![Insights](screenshots/insights.jpeg) | ![Notifications](screenshots/notifications.jpeg) |


---

## Features

### Core Finance
- **Dashboard** — current balance, monthly income vs expense, savings rate progress bar, weekly bar chart, top spending categories, and active goal/challenge mini-cards
- **Transaction Tracking** — add, edit, and delete income and expense entries; filter by type, category, and date range; full-text search; delete/edit; transactions grouped by date with daily totals
- **Export to CSV** — download all transactions as a CSV file directly from the app
- **10 Categories** — Food, Transport, Shopping, Entertainment, Health, Bills, Education, Salary, Freelance, Other — each with a distinct colour and vector icon

### Goals & Challenges
- **Savings Goals** — create goals with a target amount, optional deadline, custom icon, and colour; track progress with animated progress bars; goals move to a "Completed" section automatically
- **Spending Challenges** — set a per-category spending limit for a chosen duration (7–90 days); status labels (On Track / Getting Close / Limit Breached) replace misleading streak counters

### SMS Auto-Detection with AI
- **BroadcastReceiver** — `SmsReceiver` intercepts incoming SMS messages in the background (even when the app is closed) and performs a fast local keyword/regex pre-filter via `SmsParser` to discard OTPs, promotions, and non-financial messages before any network call is made
- **WorkManager pipeline** — if the SMS looks financial, `SmsProcessingWorker` is enqueued with a `CONNECTED` network constraint; WorkManager waits for internet if needed and retries automatically on failure
- **Gemini AI parsing** — the worker calls Firebase AI with a tightly constrained prompt that returns only JSON; the AI extracts amount, transaction type, merchant name, bank name, and category
- **Actionable notification** — a system notification with **Add** and **Dismiss** action buttons is shown immediately after the AI responds; tapping Dismiss marks the entry as reviewed without creating a transaction
- **In-app review screen** — all pending SMS detections appear in the Notifications screen with the original SMS, parsed details, and Save/Reject options

### Authentication
- **Email + Password** sign-in and registration with inline validation and user-friendly Firebase error messages
- **Forgot Password** — sends a Firebase reset link
- **Biometric lock** — optional fingerprint on app open (user sets this in Profile settings)


### Cloud Sync & Offline First
- **Offline first** — all writes go to Firestore directly; the Firestore SDK queues them locally with persistent disk cache when offline and uploads automatically on reconnect; no custom sync queue is needed
- **Real-time listeners** — `DataSyncManager` registers Firestore `addSnapshotListener` on login for all four collections (transactions, goals, challenges, profile); every change from any device arrives in Room within seconds
- **Room as local cache** — all UI reads come from Room Flows; screens never block on network; Room's SQL capabilities (aggregations, date filtering, full-text search) are used for fast local queries that Firestore's SDK alone cannot serve efficiently
- **Listener lifecycle** — listeners are started on login and stopped on logout so no stale data from a previous user ever appears

### UI & Design
- **Material 3** design system with a custom dark-first colour palette — deep navy backgrounds, teal-green primary accent, coral-red for expenses, amber for warnings
- **Sora** display font (geometric, financial feel) paired with **DM Sans** for body text
- **Light and Dark mode** — full `lightColorScheme` / `darkColorScheme` switching driven by a toggle in Profile; status bar tint adapts automatically
- **Animated splash screen** — logo spring-in, app name slide-up, tagline fade-in, pulsing background rings, all using Compose `Animatable` and `spring()` specs; fades out before navigating
- **Screen transitions** — bottom nav items animate in/out with `slideInVertically + fadeIn` / `slideOutVertically + fadeOut`
- **Empty states** — every list has a contextual empty state with an icon, title, and action button
- **Shimmer loading** — animated gradient shimmer placeholders appear while data loads, preventing layout shifts

---

## Architecture

SpendSense follows **Clean Architecture** with a strict three-layer separation:


### State Management

Each screen has exactly one `UiState` data class owned by a `@HiltViewModel`. State flows downward via `StateFlow` collected with `collectAsState()`. Events flow upward via lambda callbacks — screens never call ViewModel methods directly on state objects.

A deliberate adapter layer in `AppNavigation.kt` maps domain-layer state (`HomeUiState`, `GoalsUiState`, etc.) to UI-layer state (`HomeScreenState`, `GoalsScreenState`, etc.). This means screens have no knowledge of domain types and ViewModels have no knowledge of Compose.

### Separation of Concerns

| Layer                      | Knows about                 | Does not know about              |
|----------------------------|-----------------------------|----------------------------------|
| Domain models              | Pure Kotlin only            | Android, Room, Compose, Firebase |
| Repository interfaces      | Domain models               | Room entities, Firestore maps    |
| Repository implementations | Room, Firestore             | Compose, ViewModels              |
| ViewModels                 | Domain models, repositories | Compose, UI state classes        |
| Screens                    | UI state classes            | ViewModels, domain models        |

---

## Tech Stack

| Category             | Library                        |
|----------------------|--------------------------------|
| UI                   | Jetpack Compose + Material 3   |
| Navigation           | Navigation Compose             |
| Dependency Injection | Hilt                           |
| Local Database       | Room                           |
| Remote Database      | Firebase Firestore             |
| Authentication       | Firebase Auth + Google Sign-In |
| AI / LLM             | Firebase AI (Gemini 2.0 Flash) |
| Background Work      | WorkManager + Hilt Work        |
| Network              | Retrofit 2 + Gson              |
| Preferences          | DataStore Preferences          |
| Splash Screen        | AndroidX Core SplashScreen     |
| Coroutines           | Kotlin Coroutines              |
| Language             | Kotlin                         |
| Min SDK              | Android 8.0 (API 26)           |
| Target SDK           | Android 15 (API 35)            |

---

## Project Setup

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- A Firebase project with **Authentication**, **Firestore**, and **Firebase AI** enabled

### 1. Clone the repository

```bash
git clone https://github.com/Ritex12in/ExpenseTracker
cd ExpenseTracker
```

### 2. Add `google-services.json`

This file is intentionally excluded from version control (listed in `.gitignore`) because it contains project-specific Firebase credentials.

1. Open [Firebase Console](https://console.firebase.google.com)
2. Select your project (or create a new one)
3. Go to **Project Settings → Your apps → Android app**
4. Download `google-services.json`
5. Place it at `app/google-services.json`

### 3. Enable Firebase services

In the Firebase Console, enable the following for your project:

**Authentication**
- Go to **Authentication → Sign-in method**
- Enable **Email/Password**

**Firestore**
- Go to **Firestore Database → Create database**
- Choose **Start in production mode**
- Select a region close to your users
- Add the following security rules:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

**Firebase AI (Gemini)**
- Go to **Build → Firebase AI Logic**
- Enable the Gemini API for your project
- No additional configuration is needed; the app uses `Firebase.ai(backend = GenerativeBackend.googleAI())`

---

## Assumptions

- **INR as the base currency** — all transaction amounts are stored and sent to Firestore in Indian Rupees.
- **Single user per device session** — the app is designed for personal use; the data isolation is enforced at the Firestore security rules level using the authenticated user's UID.
- **SMS permissions are optional** — the app works fully without `RECEIVE_SMS` and `READ_SMS` permissions; those features are simply inactive. The user is asked at startup.
- **Gemini AI availability** — the SMS AI parsing requires an internet connection when the WorkManager job runs. If the AI call fails, WorkManager retries with exponential backoff (30 s, 60 s, 120 s). If it continues to fail, the SMS notification is dropped silently; no broken state is persisted.
- **Android 8.0 minimum** — `java.time.*` APIs are used throughout without desugaring; this requires API 26+.

---

## Key Design Decisions

**Why Firestore for writes and Room for reads?**
Firestore's offline persistence handles the hard parts of offline-first sync automatically — write queuing, retry, conflict resolution. Room handles the parts Firestore's SDK does poorly — SQL aggregations, date-range filters, full-text search, and reactive Flows without network cost. Together they give the best of both worlds.

**Why WorkManager for SMS processing instead of doing it in the receiver?**
`BroadcastReceiver.onReceive()` has a strict time budget and is unreliable for work that needs network access. WorkManager survives process death, respects battery optimization, and retries automatically. The receiver stays under 5 ms of work; the worker does everything else.

**Why a local pre-filter before calling Gemini?**
The keyword/regex filter in `SmsParser.looksFinancial()` rejects OTPs, delivery notifications, and promotional messages before they ever reach the AI. This saves Firebase AI quota, reduces latency, and prevents unnecessary background work on every received SMS.

**Why adapter functions in AppNavigation instead of sharing state classes?**
Screens depend on UI state classes (`HomeScreenState`) and ViewModels depend on domain models (`Transaction`, `SavingsGoal`). Keeping them separate means screens can be previewed in isolation with fake state, ViewModels can be unit-tested without Compose, and domain models stay free of any Android dependency.