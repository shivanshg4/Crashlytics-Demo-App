# Crashlytics Demo App

A small native Android app that integrates **Firebase Crashlytics** and shows the difference between a **fatal crash** and a **non-fatal exception**.

Built for the Android take-home assignment: *Firebase Crashlytics Integration & Crash Reporting*.

## Features

- **Generate Fatal Crash**: throws an uncaught `NullPointerException`. The app crashes and Crashlytics records a fatal issue.
- **Generate Non-Fatal Exception**: throws a `NullPointerException`, catches it, and reports it with `recordException()`. The app keeps running.
- **Extra non-fatal scenarios** (optional enhancement):
    - Invalid number input (`NumberFormatException`)
    - Empty list access (`IndexOutOfBoundsException`)
- **Debug context added to every report**:
    - Custom keys: `screen`, `action`, `is_fatal`, `triggered_at`
    - A Crashlytics log line before each exception
    - A user ID (`demo_user_001`)
- **Status information on screen** after a non-fatal report: message, count of reports sent, and time of the last report.

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- MVVM (one ViewModel + UI state)
- Firebase Crashlytics and Firebase Analytics (via Firebase BoM)
- Gradle version catalog (`libs.versions.toml`)

## Project Structure

```
com.shivansh.crashlyticsdemo
├── MainActivity.kt
├── crash/
│   └── CrashReporter.kt     // wraps all Crashlytics calls (keys, logs, user ID, recordException)
└── ui/
    ├── MainScreen.kt        // Compose UI + preview
    ├── MainUiState.kt       // data shown on the screen
    ├── MainViewModel.kt     // button logic and exception scenarios
    └── theme/
```

The app has a single screen, so I kept the architecture small. I did not add DI or navigation because they are not needed here.

## Setup and Build

**Requirements:** Android Studio (recent version), JDK 17 or higher, an Android device or emulator with Google Play services and internet access.

1. Clone the repo:
   ```bash
   git clone <https://github.com/shivanshg4/Crashlytics-Demo-App.git>
   ```
2. Open the project in Android Studio.
3. Add your own `google-services.json` (see the Firebase section below) to the `app/` folder.
4. Sync Gradle and run the `app` configuration.

To build an APK: **Build → Generate App Bundles or APKs → Generate APKs**.

## Firebase Crashlytics Setup

`google-services.json` is **not** committed to this repo (it is in `.gitignore`), so you need to create your own:

1. Create a project in the [Firebase console](https://console.firebase.google.com).
2. Add an Android app with the package name `com.shivansh.crashlyticsdemo`.
3. Download `google-services.json` and place it in `app/`.
4. Open **Crashlytics** in the Firebase console and enable it.

## How to Reproduce

### Fatal crash

1. Install and open the app (run it normally from the launcher, not with the debugger attached).
2. Tap **Generate Fatal Crash**. The app closes.
3. **Reopen the app.** Crashlytics uploads the crash report on the next launch.
4. Open the Firebase console, go to Crashlytics, and look for a **fatal** `NullPointerException` (it can take a few minutes to appear).

### Non-fatal exception

1. Tap **Generate Non-Fatal Exception**. The app does not crash, and the status text updates.
2. Reopen the app to make sure the report is sent.
3. In Crashlytics, find the `NullPointerException` under **non-fatal** issues.

### Extra scenarios

Tap **Invalid number input** or **Empty list access**. They are reported as non-fatal in the same way.

## Crashlytics Report Evidence

Screenshots are in the `screenshots/` folder.

| What | File |
|---|---|
| Fatal `NullPointerException` (issue list) | `screenshots/fatal-issue.png` |
| Fatal stack trace | `screenshots/fatal-stacktrace.png` |
| Non-fatal `NullPointerException` (issue list) | `screenshots/non-fatal-issue.png` |
| Non-fatal stack trace | `screenshots/non-fatal-stacktrace.png` |
| Custom keys and logs | `screenshots/keys-and-logs.png` |

Test run date and time: **04 Dec 2026**

## What Each Part Does (Fatal vs Non-Fatal)

- **Fatal:** the exception is not caught, so the app terminates. Crashlytics captures it automatically through its uncaught exception handler.
- **Non-fatal:** the exception is caught in a `try/catch` and sent manually with `recordException()`. The app keeps running.