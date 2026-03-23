
# ExpenseTracker

### A Smart, SMS-Aware Personal Finance Tracker for Android

*Tracks your money automatically by reading bank SMS — no manual entry required.*

---

## What Makes This Different from a Regular Expense Tracker?

Most expense tracker apps share the same fundamental flaw: **they depend entirely on you**. You have to remember to open the app, type in the amount, pick a category, and save — every single time. Miss a few days and your data is already inaccurate.

**ExpenseTracker solves this with SMS intelligence.**

In India (and many other countries), every bank transaction — whether you swipe a card, send a UPI payment, or receive a salary — triggers an SMS from your bank. This app intercepts those messages, parses them in the background, and queues them for your review. You only need to open the app to confirm or dismiss — not to enter data.

| Regular Expense Tracker                   | ExpenseTracker                                        |
|-------------------------------------------|-------------------------------------------------------|
| You must manually enter every transaction | SMS from your bank triggers automatic detection       |
| App must be open to log spending          | Works completely in the background, even when closed  |
| Easy to forget and fall behind            | Missed notifications wait in the Notifications screen |
| No connection to real bank events         | Parsed directly from actual bank/UPI messages         |
| Transactions logged when you remember     | Transactions logged the moment they happen            |
| Manual category assignment every time     | Category auto-inferred from merchant/description      |
| Silent when you're not using it           | Inline Add/Dismiss right from the system notification |

---

## Screenshots

> Add your screenshots here after building. Suggested captures: Dashboard with balance banner, Analytics with charts, Notifications screen with pending items, and a system notification with Add/Dismiss buttons.

|                  Dashboard                  |                  Analytics                  |                    Notifications                    |
|:-------------------------------------------:|:-------------------------------------------:|:---------------------------------------------------:|
| ![Dashboard](https://github.com/user-attachments/assets/7ce7ff33-5536-4293-8f26-bd0e85373826) | ![Analytics](https://github.com/user-attachments/assets/8fd42b41-d9b6-4c48-8840-40ce885b1162) | ![Notifications](https://github.com/user-attachments/assets/418d9ad2-306d-45b8-9094-c8abc8cc99a7) |

---

## Features at a Glance

### Dashboard
- Green gradient balance banner showing total net balance
- Income and Expense summary cards with totals
- Recent transactions list (last 10), each tagged with an SMS icon if auto-detected
- Floating Action Button for manual transaction entry with category picker

### Analytics
- Weekly spending bar chart — daily expense for the last 7 days
- Monthly Income vs Expense grouped bar chart — last 6 months
- Category breakdown with percentage-based linear progress bars and color coding for the top 5 expense categories

### Notifications
- Lists every SMS-detected transaction across its full lifecycle
- Tab filter: All / Pending / Added / Dismissed
- Pending count badge on the bottom navigation tab icon
- Each card shows bank name, amount (green for credit, red for debit), description, raw SMS preview, and timestamp
- Add and Dismiss action buttons directly on each pending card
- Unactioned notifications persist until you explicitly decide — nothing is silently dropped

### Background SMS Engine
- Reads incoming bank/UPI SMS even when the app is completely closed
- Parses amount, transaction type, bank name, and merchant description automatically
- Shows a system notification with inline Add / Dismiss buttons — you can classify a transaction without ever opening the app
- Survives device reboot — the SMS listener re-activates automatically
- Deduplication guard prevents the same SMS from creating multiple entries

---

## How It Works — The Full Technical Flow

### The problem with other apps

Most apps require the app to be in the foreground to log a transaction. Some better ones use background Workers, but they still require manual data entry. This app takes a fundamentally different approach: it hooks into the event that already exists — the bank SMS — and processes it as the source of truth.

### The complete flow

```
Bank sends SMS
        │
        ▼
SmsReceiver  ← always-active BroadcastReceiver registered in AndroidManifest
        │
        │  Extracts full SMS body from SmsMessage[]
        │  Starts SmsProcessingService via startForegroundService()
        ▼
SmsProcessingService  ← ForegroundService (survives background restrictions)
        │
        ├─ Step 1: Deduplication check against sms_notifications table
        │          (same smsBody? → skip entirely)
        │
        ├─ Step 2: SmsParser.parse(smsBody)
        │          ├─ Financial keyword gate (drops OTPs, promotions instantly)
        │          ├─ Amount regex extraction (3 patterns tried in order)
        │          ├─ Credit/Debit keyword scoring
        │          ├─ Bank identification (12 banks/UPI platforms)
        │          └─ Merchant description extraction
        │
        ├─ Step 3: SmsNotification saved to Room DB with status = PENDING
        │
        ├─ Step 4: System notification posted
        │          Title: "Debited ₹1,500.00"
        │          Body: "Debited at Swiggy via HDFC"
        │          Actions: [Add]  [Dismiss]
        │
        └─ stopSelf()  ← service cleans up immediately


User interacts:
        │
        ├─ [Taps Add on system notification]
        │        │
        │        ▼
        │  NotificationActionReceiver (ACTION_CONFIRM)
        │        │
        │        ▼
        │  ProcessSmsNotificationUseCase.confirmTransaction()
        │        ├─ Creates Transaction record in Room
        │        └─ Updates SmsNotification status → ADDED
        │
        ├─ [Taps Dismiss on system notification]
        │        │
        │        ▼
        │  NotificationActionReceiver (ACTION_DISMISS)
        │        │
        │        ▼
        │  ProcessSmsNotificationUseCase.dismissTransaction()
        │        └─ Updates SmsNotification status → DISMISSED
        │
        └─ [Ignores / misses the notification]
                 │
                 ▼
         Notification remains in Notifications screen
         Status stays PENDING
         Badge count on nav tab increments
         User can act on it any time later
```

### What SmsParser actually does

The parser (`data/sms/SmsParser.kt`) is a pure Kotlin object with zero Android dependencies. It can be unit-tested on a JVM with no emulator needed.

**Step 1 — Financial gate**

Before doing anything else, the parser checks whether the message is even financial. It looks for any of these keywords (case-insensitive):

- Credit signals: `credited`, `credit`, `received`, `deposited`, `added`, `refund`, `salary`, `cashback`, `reward`, `transferred to your account`
- Debit signals: `debited`, `debit`, `spent`, `paid`, `payment`, `purchase`, `withdrawn`, `transferred from`, `charged`, `deducted`
- General financial: `transaction`, `account`, `balance`, `upi`, `neft`, `imps`, `rtgs`

Non-financial messages (OTPs, delivery alerts, promotions) are dropped here — no database write, no notification.

**Step 2 — Amount extraction**

Three regex patterns are tried in priority order:

```kotlin
// Pattern 1: Rs./INR/₹ before the number  →  Rs. 1,250.00
Pattern.compile("(?i)(?:rs\\.?|inr|₹)\\s*([\\d,]+(?:\\.\\d{1,2})?)")

// Pattern 2: Number before Rs./INR/₹  →  1250 INR
Pattern.compile("(?i)([\\d,]+(?:\\.\\d{1,2})?)\\s*(?:rs\\.?|inr|₹)")

// Pattern 3: Contextual phrase  →  amount of Rs. 500
Pattern.compile("(?i)(?:amount of|for)\\s+(?:rs\\.?|inr|₹)?\\s*([\\d,]+(?:\\.\\d{1,2})?)")
```

**Step 3 — Credit vs Debit scoring**

Rather than relying on a single keyword match, the parser counts how many credit-indicating vs debit-indicating keywords appear in the full SMS and picks the winner. This handles edge cases like: `"Your refund of Rs. 200 has been debited and credited back to your account"`.

**Step 4 — Merchant extraction**

A secondary regex scans for contextual merchant patterns:

```kotlin
Pattern.compile("(?i)(?:at|to|from|by)\\s+([A-Z][\\w\\s]{2,20}?)(?:\\s+on|\\s+for|\\s+via|\\.|,|$)")
```

This extracts strings like `Swiggy`, `Amazon Pay`, `HDFC Credit Card` from sentences like `"Paid at Swiggy on 23-Mar"`.

### Why a ForegroundService?

Android 8.0 (API 26) introduced strict background execution limits. A regular `Service` would be killed within seconds of the app going to the background. A `ForegroundService` is allowed to run as long as needed — it posts a low-priority "Processing SMS" notification briefly while it works, then calls `stopSelf()` to clean up. This is the battery-safe, OS-compliant approach. The service runs for approximately 100–300ms per SMS.

### Why BootReceiver?

When a device restarts, runtime-registered receivers are lost. Since `SmsReceiver` is declared in `AndroidManifest.xml`, it auto-registers after every reboot. The `BootReceiver` catches `BOOT_COMPLETED` and `LOCKED_BOOT_COMPLETED` for any additional startup initialization and to satisfy the Android requirement that apps explicitly declare they need post-boot behavior.

### The notification inbox model

Every parsed SMS creates a `SmsNotification` record that moves through three states:

```
PENDING ──[User taps Add]──→ ADDED      (Transaction record also created)
PENDING ──[User taps Dismiss]──→ DISMISSED
PENDING ──[User ignores]──→ stays PENDING  (visible in Notifications screen with badge)
```

The badge count on the navigation bar is a live `StateFlow` collecting only `PENDING` count from Room. It updates in real-time the moment a notification is processed.

---

## Architecture

This project follows **MVVM + Clean Architecture** with strict three-layer separation enforced through interfaces and dependency inversion.

```
┌────────────────────────────────────────────────────────────┐
│                     Presentation Layer                      │
│                                                             │
│   Compose Screens  ──observe──  ViewModels  ──emit──        │
│                                StateFlow<UiState>           │
│                                                             │
│   DashboardScreen    AnalyticsScreen    NotificationsScreen │
└──────────────────────────┬─────────────────────────────────┘
                           │  inject via Hilt
                           │  depend on interfaces only
┌──────────────────────────▼─────────────────────────────────┐
│                      Domain Layer                           │
│            (zero Android framework dependencies)            │
│                                                             │
│   Use Cases:                                                │
│   GetDashboardSummaryUseCase   GetAnalyticsUseCase          │
│   AddTransactionUseCase        ProcessSmsNotificationUseCase│
│   GetPendingNotificationsUseCase                            │
│                                                             │
│   Repository Interfaces:                                    │
│   TransactionRepository   SmsNotificationRepository        │
│                                                             │
│   Models:                                                   │
│   Transaction  SmsNotification  DashboardSummary  etc.      │
└──────────────────────────┬─────────────────────────────────┘
                           │  implemented by
┌──────────────────────────▼─────────────────────────────────┐
│                       Data Layer                            │
│                                                             │
│   TransactionRepositoryImpl   SmsNotificationRepositoryImpl │
│   TransactionDao              SmsNotificationDao            │
│   TransactionEntity           SmsNotificationEntity         │
│   ExpenseDatabase (Room)      SmsParser                     │
└────────────────────────────────────────────────────────────┘
```

### Key design decisions

**Domain layer purity** — The `domain/` package imports nothing from `android.*` or any third-party library. Every use case is a plain Kotlin class that can be tested in isolation with a mock repository. This is the most important architectural boundary in the project.

**StateFlow over LiveData** — ViewModels expose `StateFlow<UiState>`, collected in Compose screens using `collectAsStateWithLifecycle()`. This respects the Compose lifecycle, prevents leaks, and gives screens a single source of truth.

**Repository pattern with interfaces** — Screens and ViewModels never touch Room directly. The data layer is swappable — you could replace Room with a REST API or a different database without changing a single line of business logic.

**Hilt everywhere** — `@HiltViewModel`, `@AndroidEntryPoint`, `@Singleton`, `@Binds` — no manual object graph construction anywhere in the codebase.

---

## Tech Stack

| Technology            | Version    | Role                                    |
|-----------------------|------------|-----------------------------------------|
| Kotlin                | 2.2.10     | Primary language                        |
| Jetpack Compose BOM   | 2026.03.00 | Declarative UI framework                |
| Material 3            | via BOM    | Design system, green color scheme       |
| Hilt                  | 2.59.2     | Dependency injection                    |
| KSP                   | 2.3.2      | Annotation processor (Hilt + Room)      |
| Room                  | 2.6.1      | Local SQLite ORM                        |
| Navigation Compose    | 2.9.7      | Declarative screen navigation           |
| Lifecycle + ViewModel | 2.10.0     | State management, lifecycle-aware flows |
| Kotlinx Coroutines    | 1.10.2     | Async operations and Flow               |
| WorkManager           | 2.11.1     | Available for scheduled/periodic tasks  |
| DataStore Preferences | 1.2.1      | Key-value preferences                   |
| Android Gradle Plugin | 9.1.0      | Build toolchain                         |

---

## Permissions Explained

| Permission                                            | Type                  | Purpose                                                             |
|-------------------------------------------------------|-----------------------|---------------------------------------------------------------------|
| `READ_SMS` + `RECEIVE_SMS`                            | Runtime               | Core SMS detection — without these the app is a manual tracker only |
| `POST_NOTIFICATIONS`                                  | Runtime (Android 13+) | Show transaction alert notifications with Add/Dismiss actions       |
| `RECEIVE_BOOT_COMPLETED`                              | Install-time          | Keep SMS listener alive after device restart                        |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_DATA_SYNC` | Install-time          | Required to start `SmsProcessingService` from background            |
| `WAKE_LOCK`                                           | Install-time          | Prevent CPU from sleeping during the brief SMS processing window    |
| `VIBRATE`                                             | Install-time          | Vibrate on high-priority transaction notification                   |

The app degrades gracefully — without SMS permissions it works as a standard manual expense tracker. The Notifications screen shows a permission prompt but the Dashboard, Analytics, and manual Add flow are fully functional.


---

## Supported SMS Formats

The parser handles **Indian bank and UPI SMS formats**. Supported institutions:

| Bank / Platform      | Detected from SMS text   |
|----------------------|--------------------------|
| State Bank of India  | `sbi`, `state bank`      |
| HDFC Bank            | `hdfc`                   |
| ICICI Bank           | `icici`                  |
| Axis Bank            | `axis bank`, `axisbank`  |
| Kotak Mahindra       | `kotak`                  |
| Yes Bank             | `yes bank`, `yesbank`    |
| Punjab National Bank | `pnb`, `punjab national` |
| Bank of Baroda       | `bob`, `bank of baroda`  |
| Paytm                | `paytm`                  |
| PhonePe              | `phonepe`                |
| Google Pay           | `gpay`, `google pay`     |
| BHIM                 | `bhim`                   |

**Examples of messages the parser handles:**

```
Dear Customer, Rs.1,500.00 has been debited from your A/c XXXX1234
on 23-Mar-2025 to VPA merchant@upi. Avl Bal:Rs.45,200.50 -HDFC Bank

INR 5000.00 credited to your SBI account XX9876 on 23/03/2025 by NEFT.
Ref No 123456789.

Your a/c XXXX1234 is credited with INR 25,000.00 on 23-Mar by salary
transfer from EMPLOYER. Avl bal: INR 67,430.00

Rs 299 debited from Kotak Bank A/c XX5678 for Amazon Pay on 23-Mar-25.
```

To add support for more banks or formats, edit `BANK_PATTERNS` and `AMOUNT_PATTERNS` in `SmsParser.kt`.

---

## Database Schema

**`transactions`** — user's confirmed financial records

| Column        | Type       | Notes                             |
|---------------|------------|-----------------------------------|
| `id`          | INTEGER PK | Auto-generated                    |
| `amount`      | REAL       | Always positive                   |
| `type`        | TEXT       | `CREDIT` or `DEBIT`               |
| `description` | TEXT       |                                   |
| `category`    | TEXT       | Food, Transport, Shopping, etc.   |
| `date`        | INTEGER    | Unix timestamp via TypeConverter  |
| `bankName`    | TEXT       | Empty for manual entries          |
| `smsId`       | TEXT       | Reserved for future deduplication |
| `isFromSms`   | INTEGER    | `1` if auto-detected from SMS     |

**`sms_notifications`** — the staging queue for SMS-detected transactions

| Column              | Type               | Notes                                   |
|---------------------|--------------------|-----------------------------------------|
| `id`                | INTEGER PK         | Auto-generated                          |
| `smsBody`           | TEXT               | Raw SMS — shown in card, used for dedup |
| `parsedAmount`      | REAL               |                                         |
| `parsedType`        | TEXT               | `CREDIT` or `DEBIT`                     |
| `parsedDescription` | TEXT               | Auto-generated from SMS context         |
| `parsedBankName`    | TEXT               |                                         |
| `receivedAt`        | INTEGER            | Unix timestamp                          |
| `status`            | TEXT               | `PENDING`, `ADDED`, or `DISMISSED`      |
| `transactionId`     | INTEGER (nullable) | Set when status → `ADDED`               |

---

## Extending the App

The layered architecture makes additions surgical — each change touches exactly one layer.

**Add a new bank or UPI platform:**
```kotlin
// SmsParser.kt → BANK_PATTERNS
"Federal Bank" to listOf("federal bank", "fedbank"),
"IDFC First" to listOf("idfc"),
```

**Add a new expense category:**
```kotlin
// UseCases.kt → ProcessSmsNotificationUseCase.inferCategory()
lower.contains("gym") || lower.contains("fitness") -> "Fitness"
lower.contains("netflix") || lower.contains("spotify") -> "Subscriptions"
```

**Add budget / spending limits:**
Add a `Budget` entity → `BudgetRepository` interface → `BudgetRepositoryImpl` → `CheckBudgetUseCase` — the Dashboard ViewModel calls it, the screen shows an alert. The domain layer for existing features is untouched.

**Enable dark mode:**
`DarkColorScheme` is already defined in `Theme.kt`. In `MainActivity`, pass `isSystemInDarkTheme()` or a DataStore-backed toggle to `ExpenseTrackerTheme(darkTheme = ...)`.

**Export transactions to CSV:**
```kotlin
class ExportTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(stream: OutputStream) {
        stream.bufferedWriter().use { writer ->
            writer.write("Date,Amount,Type,Description,Category\n")
            repository.getAllTransactions().first().forEach { txn ->
                writer.write("${txn.date},${txn.amount},${txn.type},${txn.description},${txn.category}\n")
            }
        }
    }
}
```

**Add cloud sync:**
Implement `RemoteTransactionDataSource`, bind it in a new Hilt module, call it from `TransactionRepositoryImpl` — the domain layer and all ViewModels remain completely unchanged.

---

## Known Limitations

- **Physical device required** — Android emulators do not support receiving real SMS broadcasts.
- **Heuristic parsing** — unusual or new bank SMS formats may not parse correctly. The raw `smsBody` is always stored so you can review what was received in the Notifications screen.
- **Local data only** — uninstalling the app will erase all data. No cloud backup is included.
- **India-focused** — currency symbol and amount format are hardcoded to INR (₹). Multi-currency requires parser changes.
- **No recurring transactions** — automated detection of subscription/EMI patterns is not yet implemented.

---

## Contributing

Contributions are welcome. If your bank's SMS is not being detected, please open an issue with a **sanitized** (no real account numbers or personal details) example message and the expected parse output.

For code contributions:
1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Keep new features in the correct layer — business logic through use cases, not directly in ViewModels
4. Open a pull request with a description of what changes and why

---

## Privacy

This app processes all SMS messages **entirely on-device**. No transaction data, SMS content, amounts, bank names, or any other personal or financial information is transmitted to any server, third party, or analytics service. The Room database lives exclusively in the app's private sandbox storage on your device and is never exported or shared.

---

## License

```

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```
