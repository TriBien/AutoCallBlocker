# Testing

## Overview

This project includes JVM unit tests for the core blocking logic and a small Room instrumentation test. **Real incoming-call behavior must be validated on a physical Android device** because Android Telecom/CallScreeningService integration cannot be fully proven with local unit tests.

## What Is Covered by Unit Tests

Unit tests (JUnit, local JVM) cover:

- Phone number normalization
- Prefix input normalization/validation
- Prefix matching (including longest-prefix selection)
- Call blocking policy decisions:
  - default prefixes (`0296`, `0297`)
  - custom prefixes
  - removed prefixes
  - non-matching numbers
  - saved-contact whitelist priority
  - hidden/null/empty/invalid caller IDs
  - formatted numbers
  - no silent international-to-local conversion
  - multiple-prefix match -> longest prefix
- Screening decision use-case behavior (service-facing logic)

## What Requires a Physical Device (Manual)

The following must be tested on a real Android phone (API 29+):

1. Call screening role request flow works.
2. App can be selected as the call screening app.
3. Default Phone app remains the default dialer.
4. Incoming call matching a blocked prefix is rejected.
5. Incoming call not matching any prefix is allowed.
6. Saved contact matching a blocked prefix is still allowed.
7. Hidden/unavailable caller ID is allowed.
8. Blocked call is recorded in app history.
9. Prefix add/remove takes effect for subsequent calls.
10. History persists across app restart.
11. Clear history works.

## Commands

### Run JVM unit tests

```bash
./gradlew testDebugUnitTest
```

### Build debug APK

```bash
./gradlew assembleDebug
```

### Lint

```bash
./gradlew lintDebug
```

### Instrumentation tests (requires connected device/emulator)

```bash
./gradlew connectedDebugAndroidTest
```

> The included instrumentation test is a Room DAO sanity test. It does not validate Telecom call screening.

## Manual Device Test Checklist

### Setup
- Install debug APK on a physical phone.
- Open app and tap **Manage call screening**; select Auto Call Blocker.
- Grant Contacts permission.
- Confirm default prefixes `0296` and `0297` exist.

### Cases

| Case | Steps | Expected |
|---|---|---|
| Block 0296 | Call from number starting with 0296 | Call rejected, history record added |
| Block 0297 | Call from number starting with 0297 | Call rejected, history record added |
| Custom prefix | Add `0812`, call from `0812...` | Call rejected |
| Remove prefix | Remove `0296`, call from `0296...` | Call allowed (unless another prefix matches) |
| Non-match | Call from number not matching any prefix | Call allowed |
| Saved contact whitelist | Save a `0296...` number to contacts, call from it | Call allowed (not blocked) |
| Hidden caller ID | Call as private/hidden number | Call allowed |
| History UI | Block a call then open History | Newest record shown with number/prefix/time |
| Clear history | Tap Clear history and confirm | History becomes empty |
| Persistence | Restart app after blocking calls | Rules and history remain |

## Test Execution Record (this environment)

The following commands were actually executed in this workspace during implementation:

- `./gradlew testDebugUnitTest` *(run after implementation; see build output in delivery notes)*
- `./gradlew assembleDebug` *(run after implementation; see build output in delivery notes)*

The following were **not** executed / not possible here:

- Real-device call screening validation (no physical phone / telephony test harness in this environment)
- `connectedDebugAndroidTest` on a real device (no connected Android device)

## Notes on Limitations

- Android may still show rejected calls in the system call log; this is outside app control for ordinary third-party screening apps.
- OEM-specific Phone apps may behave differently. Always validate on the target device.
