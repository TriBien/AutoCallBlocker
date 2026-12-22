# AGENTS.md — Auto Call Blocker

This file provides guidance for coding agents working in this repository.

## Project Summary

Auto Call Blocker is a native Android app (Kotlin + Jetpack Compose) that rejects incoming calls whose numbers start with configured prefixes. It uses Android's `CallScreeningService` and `RoleManager.ROLE_CALL_SCREENING`.

**Critical constraint:** this app must NOT become the default dialer.

## Key Business Rules

1. **Saved contacts are allowed by default** when "Allow saved contacts even if prefix matches" is checked (the default). When unchecked, prefix rules apply to saved contacts too. Android Telecom only delivers saved-contact calls to the screening service if `READ_CONTACTS` is granted, so that permission is required to block saved contacts.
2. **Hidden/unavailable/invalid caller IDs are allowed** (fail open).
3. **Contact lookup failures must fail open** (never reject because lookup errored).
4. **No network access**. All decisions and storage are local.
5. **Do not claim system call-log suppression is guaranteed**.
6. Default prefixes (`0296`, `0297`) are seeded only when no user configuration exists. Do not restore a prefix after user removal.

## Architecture

- `presentation/` — Compose UI, ViewModels, UI state (no business logic)
- `domain/` — pure Kotlin policy/normalization/matching/use cases (no Android UI deps)
- `data/` — Room DB/DAOs/entities, DataStore, repository implementations
- `platform/` — Android-specific adapters (role manager, contact lookup)
- `service/` — `PrefixCallScreeningService`
- `di/` — simple manual app container

## Important Implementation Notes

- Screening response must be fast (Telecom expects ~5s). Avoid blocking calls and network. Use bounded timeouts and fail-open behavior.
- Prefix matching uses normalized digits-only values: `normalizedNumber.startsWith(prefix)`.
- If multiple prefixes match, report the **longest** prefix.
- Do not auto-convert international numbers to local format.
- Keep permissions minimal: `READ_CONTACTS` and service `BIND_SCREENING_SERVICE` only.

## Build / Test Commands

Use JDK 17+ (Java 25 supported with Gradle 9.1.0) and an Android SDK with platform 35 + build-tools 35.0.0.

```bash
# Unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Lint
./gradlew lintDebug
```

If SDK path is not auto-detected, set `local.properties`:

```properties
sdk.dir=/absolute/path/to/android-sdk
```

## Testing Expectations

- JVM unit tests cover domain/policy logic.
- Android instrumentation/real-device tests are required to validate actual call screening behavior (role, Telecom callbacks, real incoming calls).
- Do not claim real-device call tests were executed unless they were.

## Files to Know

- `PROJECT_SPEC.md` — product/technical specification (source of truth)
- `app/src/main/AndroidManifest.xml` — permissions and service declaration
- `service/PrefixCallScreeningService.kt` — call screening entry point
- `domain/policy/CallBlockingPolicy.kt` — blocking decision rules
- `docs/ANDROID_LIMITATIONS.md` — platform limitations

## Style

- Keep code small, explicit, and readable.
- Prefer pure domain logic with unit tests.
- Handle Android API failures safely (fail open for call decisions).
