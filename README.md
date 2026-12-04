# Crashlytics Demo App

A small native Android app that integrates **Firebase Crashlytics** and shows the difference between a **fatal crash** and a **non-fatal exception**, with debugging context attached to every report.

Built for the Android take-home assignment: *Firebase Crashlytics Integration & Crash Reporting*.

## Quick Links

| | |
|---|---|
| **Download APK** | [app-debug.apk](apk%20file/app-debug.apk?raw=true) |
| **Crashlytics evidence** | [Jump to screenshots](#crashlytics-report-evidence) |
| **How to reproduce** | [Jump to steps](#how-to-reproduce) |

> To install the APK, open the link on your Android phone, download it, and allow "Install unknown apps" for your browser or file manager when asked. It is a debug build.

## Overview

The app has one screen with buttons that trigger test exceptions. Each action is reported to Firebase Crashlytics, where fatal and non-fatal issues appear as separate entries in the issues list.

| App screen | Crashlytics issues list |
|---|---|
| <img src="screenshots/app_screen.png" width="260"> | <img src="screenshots/crashlytics_issues_list.png" width="520"> |

In the issues list, **Crash** entries are fatal issues and **Non-fatal** entries are exceptions reported with `recordException()`. The list also contains a few entries from earlier test runs while I was building the app.

## Features

- **Generate Fatal Crash**: throws an uncaught `NullPointerException`. The app crashes and Crashlytics records a **fatal** issue.
- **Generate Non-Fatal Exception**: throws a `NullPointerException`, catches it, and reports it with `recordException()`. The app keeps running and Crashlytics records a **non-fatal** issue.
- **Extra non-fatal scenarios** (optional enhancement):
  - Invalid number input (`NumberFormatException`)
  - Empty list access (`IndexOutOfBoundsException`)
- **Debug context added to every report:**
  - Custom keys: `screen`, `action`, `is_fatal`, `triggered_at`
  - A Crashlytics log line written before the exception
  - A user ID (`demo_user_001`)
- **On-screen status** after a non-fatal report: a message, the number of reports sent, and the time of the last report.

## Crashlytics Report Evidence

Tested on a physical device (Motorola Edge 50 Pro). Test date: **04 Dec 2026, <add time>**.

### Fatal `NullPointerException`

The exception is not caught, so the app terminates. Crashlytics captures it through its uncaught exception handler.

| Stack trace | Custom keys | Logs |
|---|---|---|
| <img src="screenshots/fatal_stack_trace.png" width="260"> | <img src="screenshots/fatal_keys.png" width="260"> | <img src="screenshots/fatal_logs.png" width="260"> |

Plain-text stack trace: [fatal_stack_trace.txt](screenshots/fatal_stack_trace.txt)

### Non-fatal `NullPointerException`

The exception is caught in a `try/catch` and sent manually with `recordException()`. The app keeps running.

| Stack trace | Custom keys | Logs |
|---|---|---|
| <img src="screenshots/non_fatal_stack_trace.png" width="260"> | <img src="screenshots/non_fatal_keys.png" width="260"> | <img src="screenshots/non_fatal_logs.png" width="260"> |

Plain-text stack trace: [non_fatal_stack_trace.txt](screenshots/non_fatal_stack_trace.txt)

## How It Works

All Crashlytics calls live in one small class, `CrashReporter`. The ViewModel decides *what* to throw, and `CrashReporter` decides *how* it is reported.

**Fatal (not caught):**

```kotlin
fun triggerFatal() {
    crashReporter.addContext(action = "fatal_crash", isFatal = true)
    readUserNameLength()   // throws NullPointerException, nothing catches it
}
```

**Non-fatal (caught and reported):**

```kotlin
fun triggerNonFatal() {
    crashReporter.addContext(action = "non_fatal_exception", isFatal = false)
    try {
        readCartSize()     // throws NullPointerException
    } catch (e: NullPointerException) {
        crashReporter.recordNonFatal(e)   // sent to Crashlytics, app keeps running
    }
}
```

**Context attached to each report:**

```kotlin
crashlytics.setCustomKey("screen", "MainScreen")
crashlytics.setCustomKey("action", action)
crashlytics.setCustomKey("is_fatal", isFatal)
crashlytics.setCustomKey("triggered_at", currentTime())
crashlytics.log("Action: $action (fatal=$isFatal)")
```

The fatal and non-fatal buttons use two different code paths (`readUserNameLength` and `readCartSize`), so they show up as two separate issues in the dashboard.

## How to Reproduce

### Fatal crash

1. Install and open the app. Run it normally from the launcher, not with the debugger attached.
2. Tap **Generate Fatal Crash**. The app closes.
3. **Reopen the app.** Crashlytics uploads the crash report on the next launch.
4. In the Firebase console, open Crashlytics and look for a **fatal** `NullPointerException`. It can take a few minutes to appear.

### Non-fatal exception

1. Tap **Generate Non-Fatal Exception**. The app does not crash, and the status text updates.
2. Reopen the app to make sure the report is uploaded.
3. In Crashlytics, find the `NullPointerException` under **non-fatal** issues.

### Extra scenarios

Tap **Invalid number input** or **Empty list access**. Each is reported as a non-fatal issue.

In the dashboard, open an issue and check the **Keys** tab (`action`, `is_fatal`, ...) and the **Logs** tab to see the added context.

## Project Structure

```
CrashlyticsDemoApp
├── apk file/
│   └── app-debug.apk
├── app/src/main/java/com/shivansh/crashlyticsdemo/
│   ├── MainActivity.kt
│   ├── crash/
│   │   └── CrashReporter.kt     // all Crashlytics calls (keys, logs, user ID, recordException)
│   └── ui/
│       ├── MainScreen.kt        // Compose UI + preview
│       ├── MainUiState.kt       // data shown on screen
│       ├── MainViewModel.kt     // button logic and exception scenarios
│       └── theme/
├── screenshots/                 // Crashlytics evidence
└── README.md
```

The app has a single screen, so I kept the architecture small: one ViewModel, one UI state, and one reporter class. DI and navigation were left out on purpose because they are not needed here.

## Setup and Build

**Requirements:** Android Studio (recent version), JDK 17 or higher, and a device or emulator with Google Play services and internet access.

1. Clone the repo and open it in Android Studio.
2. Add your own `google-services.json` to the `app/` folder (see below).
3. Sync Gradle and run the `app` configuration.

To build an APK yourself: **Build → Generate App Bundles or APKs → Generate APKs**.

## Firebase Crashlytics Setup

`google-services.json` is **not** committed to this repo (it is in `.gitignore`), so you need your own:

1. Create a project in the [Firebase console](https://console.firebase.google.com).
2. Add an Android app with the package name `com.shivansh.crashlyticsdemo`.
3. Download `google-services.json` and place it in `app/`.
4. Open **Crashlytics** in the console and enable it.
5. Make sure the Gradle files include:
  - Plugins: `com.google.gms.google-services` and `com.google.firebase.crashlytics`
  - Dependencies: Firebase BoM, `firebase-crashlytics`, `firebase-analytics`

The APK in this repo was built with my own Firebase project. If you run your own build, reports go to your project instead.

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- MVVM (ViewModel + StateFlow)
- Firebase Crashlytics and Firebase Analytics (via Firebase BoM)
- Gradle version catalog (`libs.versions.toml`)

## Assumptions and Known Limitations

- Exceptions are thrown on purpose and only from the test buttons.
- Fatal crashes are uploaded on the next app launch, and the dashboard can take a few minutes to update.
- Crashlytics is active in debug builds too, so reports can be tested without a release build.
- The APK is a debug build and is not signed for release.
- The UI is intentionally simple, since the focus of the assignment is Crashlytics integration and debugging information.