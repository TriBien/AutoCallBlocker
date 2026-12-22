# Auto Call Blocker

Auto Call Blocker is a native Android application that automatically rejects incoming phone calls when the caller's number starts with a configured blocking prefix.

It is designed to **coexist with your existing Phone app**. The app does **not** become the default dialer. Instead, it uses Android's official `RoleManager.ROLE_CALL_SCREENING` role and a `CallScreeningService` to screen incoming calls.

## Features

- Automatic rejection of incoming calls by number prefix (default: `0296`, `0297`)
- Custom prefix management (add/remove, duplicate and input validation)
- Saved-contact whitelist (saved contacts are never blocked)
- Safe handling of hidden/unavailable caller IDs (always allowed)
- Local blocked-call history (private Room database)
- Call screening role status and onboarding
- Contacts permission status and rationale
- Fully offline operation (no network, no ads, no analytics)

## Architecture

The project follows MVVM + clean architecture principles:

- **Presentation**: Jetpack Compose UI + ViewModels + UI state
- **Domain**: pure Kotlin call-blocking policy, normalization, prefix matching, use cases
- **Data**: Room database, DataStore preferences, repository implementations
- **Android integration**: `CallScreeningService`, contacts lookup, role manager

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for details.

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Room (SQLite)
- DataStore Preferences
- Kotlin Coroutines / Flow
- Android CallScreeningService / RoleManager / Contacts Provider
- Gradle Kotlin DSL

## Prerequisites

- Android Studio (latest stable recommended)
- JDK 25
- Android SDK Platform 35
- Android Build-Tools 35.0.0
- A physical Android phone for real call-screening testing (Android 10 / API 29+)

## Project Setup

1. Clone/copy this project.
2. Open the `AutoCallBlocker` folder in Android Studio.
3. Let Gradle sync complete.
4. Create keystore.properties from keystore.sample.properties, and local.properties from local.sample.properties
5. If needed, set your SDK path in `local.properties`:

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

## Build

### Debug APK (command line)

```bash
./gradlew assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

### Run unit tests

```bash
./gradlew testDebugUnitTest
```

### Lint

```bash
./gradlew lintDebug
```

## Install

### Using USB debugging

1. Enable Developer Options and USB debugging on your phone.
2. Connect the phone to your computer.
3. Run:

```bash
./gradlew installDebug
```

Or install the APK manually:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Using an APK file

1. Copy `app-debug.apk` to the phone.
2. Allow installation from the source if prompted.
3. Install the APK.

## Enable Call Screening

1. Open Auto Call Blocker.
2. Tap **Manage call screening**.
3. Select **Auto Call Blocker** in the system role screen.
4. Grant **Contacts** permission when prompted (recommended).

> Important: Auto Call Blocker uses the call-screening role only. It will not replace your default Phone/dialer app.

## How Blocking Works

For each incoming call:

1. If the number is hidden/unavailable/invalid -> **allow**.
2. If the number belongs to a saved contact -> **allow** (highest priority).
3. If the normalized number starts with a configured prefix -> **reject** and save to app history.
4. Otherwise -> **allow**.

The longest matching prefix is recorded when multiple prefixes match.

## Testing Incoming Calls

Use a second phone/SIM to place real calls. Android call screening cannot be fully validated with local JVM tests alone.

Recommended manual checks:

- Call from a number starting with `0296` or `0297` -> rejected.
- Call from a non-matching number -> allowed.
- Call from a saved contact whose number matches a blocked prefix -> allowed.
- Call with hidden caller ID (if carrier/device supports it) -> allowed.
- Confirm blocked calls appear in the app's **Blocked call history**.

## Known Android Limitations

- The app **cannot guarantee** that rejected calls will be removed from the system Phone app's call log. Android restricts `setSkipCallLog(true)` for ordinary third-party screening apps.
- Call screening behavior can vary by OEM, Android version, region, and default Phone app.
- Some calls may not be delivered to third-party screening services depending on Android's rules (for example certain emergency/managed cases).
- Real-device testing is required to confirm behavior.

See [`docs/ANDROID_LIMITATIONS.md`](docs/ANDROID_LIMITATIONS.md).

## Privacy

- No Internet permission.
- No analytics, ads, or tracking SDKs.
- No contact upload or phone-number upload.
- Blocking rules and blocked-call history are stored locally in the app's private storage.

## Documentation

- [`PROJECT_SPEC.md`](PROJECT_SPEC.md)
- [`AGENTS.md`](AGENTS.md)
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
- [`docs/BUILD_AND_INSTALL.md`](docs/BUILD_AND_INSTALL.md)
- [`docs/TESTING.md`](docs/TESTING.md)
- [`docs/ANDROID_LIMITATIONS.md`](docs/ANDROID_LIMITATIONS.md)

## Production build
```
./gradlew assembleRelease
```

Output APK: app/build/outputs/apk/release/app-release.apk