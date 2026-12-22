# Build and Install

This document describes how to build, install, and configure Auto Call Blocker.

## 1. Prerequisites

- **Android Studio** (stable) with Android SDK Manager
- **JDK 17+** (Java 25 is supported by Gradle 9.1.0; Android Studio bundled JBR also works)
- **Android SDK**
  - Platform: Android 15 (`android-35`) or compatible
  - Build-Tools: `35.0.0`
  - Platform-Tools (for `adb`)
- **A physical Android device** (Android 10 / API 29 or higher) for real call-screening validation

> Note: Android emulators are generally not reliable for validating real telephony/call-screening behavior.

## 2. Configure SDK Path

Android Studio usually configures this automatically. For command-line builds, ensure `local.properties` exists in the project root:

```properties
sdk.dir=/absolute/path/to/Android/Sdk
```

Example (Linux):

```properties
sdk.dir=/home/<user>/Android/Sdk
```

## 3. Open and Sync in Android Studio

1. Open Android Studio.
2. Select **Open** and choose the `AutoCallBlocker` project folder.
3. Wait for Gradle sync to finish.
4. If prompted, install missing SDK components (API 35 / Build-Tools 35.0.0).

## 4. Build (Command Line)

From the project root:

```bash
./gradlew assembleDebug
```

### Output APK

```
app/build/outputs/apk/debug/app-debug.apk
```

### Other useful commands

```bash
# Unit tests
./gradlew testDebugUnitTest

# Lint
./gradlew lintDebug

# Clean + build
./gradlew clean assembleDebug
```

## 5. Install via USB Debugging (ADB)

1. On the phone, enable **Developer options**.
2. Enable **USB debugging**.
3. Connect the phone via USB.
4. Verify the device is detected:

```bash
adb devices
```

5. Install the debug build:

```bash
./gradlew installDebug
```

Or install the APK directly:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 6. Install via APK File (Sideload)

1. Build the APK (`./gradlew assembleDebug`).
2. Copy `app-debug.apk` to the device.
3. Open it on the device.
4. Allow installation from the chosen source if Android prompts.
5. Complete installation.

## 7. Enable the Call Screening Role

The app must be selected as Android's call screening app to screen incoming calls.

1. Open **Auto Call Blocker**.
2. On the Home screen, tap **Manage call screening**.
3. Android shows the system role request screen.
4. Select **Auto Call Blocker** and confirm.

You can verify status on the Home/Settings screen (it should show **Enabled**).

### Important

- This is **not** the default dialer role.
- Your existing Phone app remains the default dialer.

## 8. Grant Contacts Permission

The app uses Contacts permission only to check whether an incoming number belongs to a saved contact.

1. Open **Auto Call Blocker**.
2. Tap **Grant contacts permission** (Home or Settings).
3. Choose **Allow**.

If permission is denied, the app still works but uses fail-open behavior for contact verification (it will not risk blocking a saved contact).

## 9. Configure Prefix Rules

1. Open **Manage prefixes**.
2. Add numeric prefixes (digits only; spaces/dashes are accepted in input and normalized).
3. Remove prefixes you no longer want.

Default prefixes on first run: `0296`, `0297`.

## 10. Test with Incoming Calls

Use a second phone to place real calls:

- Number starting with `0296`/`0297` (not in contacts): should be rejected
- Non-matching number: should ring normally
- Saved contact with matching prefix: should ring normally
- Hidden caller ID: should ring normally

Check the app's **Blocked call history** for rejected calls.

## 11. Troubleshooting

### Gradle sync/build fails
- Confirm `sdk.dir` in `local.properties` points to a valid Android SDK.
- Install SDK Platform 35 and Build-Tools 35.0.0.
- Use JDK 17+ (Java 25 works; Gradle 9.1.0+ is required for Java 25).

### "Call screening role is not available"
- The device/Android version may not support the role as expected.
- Verify Android version is 10+ (API 29+).

### Calls are not being blocked
- Confirm the call screening role is enabled for Auto Call Blocker.
- Confirm the incoming number actually starts with a configured normalized prefix.
- Confirm the number is not a saved contact.
- Some OEMs/carriers may alter call-screening behavior.

### Saved contact was not recognized
- Ensure Contacts permission is granted.
- Ensure the contact's phone number is saved in the device contacts.
- The app fails open when contact lookup cannot be verified.

### Blocked calls still appear in system call log
- This is an Android platform limitation for ordinary third-party call screening apps.
- The app maintains its own blocked-call history.
