# Architecture

## Overview

Auto Call Blocker is a native Android app built with Kotlin and Jetpack Compose. It screens incoming calls using Android's official `CallScreeningService` and `RoleManager.ROLE_CALL_SCREENING`. The app **does not** become the default dialer.

The codebase is organized into four main layers:

- **Presentation** (`presentation/`) — Compose UI, ViewModels, UI state
- **Domain** (`domain/`) — pure Kotlin business logic and use cases
- **Data** (`data/`) — Room/DataStore implementations and mappers
- **Platform/Service** (`platform/`, `service/`) — Android system integrations

A small manual dependency container (`di/AppContainer`) wires dependencies.

## Module/Package Structure

```
com.example.autocallblocker
├── AutoCallBlockerApp.kt          # Application, creates AppContainer
├── MainActivity.kt                # Compose entry point + navigation
├── di/
│   └── AppContainer.kt            # Manual DI / service locator
├── presentation/
│   ├── home/                      # Home screen + ViewModel + state
│   ├── rules/                     # Prefix management screen + ViewModel
│   ├── history/                   # Blocked history screen + ViewModel
│   ├── settings/                  # Settings screen
│   └── theme/                     # Material 3 theme
├── domain/
│   ├── model/                     # CallDecision, BlockingRule, BlockedCall
│   ├── policy/                    # PhoneNumberNormalizer, PrefixMatcher, CallBlockingPolicy
│   ├── repository/                # Repository interfaces
│   └── usecase/                   # Use cases
├── data/
│   ├── database/                  # Room entities, DAOs, AppDatabase
│   ├── datastore/                 # AppPreferences (defaults-initialized flag)
│   ├── repository/                # Repository implementations + mappers
│   └── contact/                   # Contact lookup data source
├── platform/
│   ├── CallScreeningRoleManager.kt
│   └── ContactLookup.kt
└── service/
    └── PrefixCallScreeningService.kt
```

## Data Flow

### Call screening (runtime)

1. Android Telecom invokes `PrefixCallScreeningService.onScreenCall()`.
2. Service extracts the incoming number from `Call.Details`.
3. Service loads configured prefixes from Room (via repository).
4. Service checks contact status via `ContactsContract.PhoneLookup` (fail-open on error/missing permission).
5. `EvaluateIncomingCallUseCase`/`CallBlockingPolicy` applies business rules:
   - hidden/unavailable number -> allow
   - saved contact -> allow
   - longest matching prefix -> block
   - otherwise allow
6. Service responds to Telecom immediately with `CallResponse`.
7. On block, service writes a history record asynchronously (best-effort, bounded timeout, duplicate suppression).

### UI

- Compose screens observe `StateFlow` from ViewModels.
- ViewModels call use cases/repositories.
- Room `Flow` queries provide live updates for rules and history.
- MainActivity refreshes role/permission status on resume.

## Key Design Decisions

### Why `CallScreeningService` (not default dialer)
The spec requires coexisting with the existing Phone app. `ROLE_CALL_SCREENING` is the correct role for screening without replacing the dialer.

### Fail-open safety
The service allows calls when:
- number is missing/invalid
- contact lookup fails or cannot be verified
- rule loading fails
- decision times out

This protects against accidentally rejecting legitimate calls (especially saved contacts).

### Domain isolation
`CallBlockingPolicy`, `PhoneNumberNormalizer`, and `PrefixMatcher` are pure Kotlin and unit-tested. No Android UI/framework dependencies.

### Persistence
- **Room** stores blocking rules and blocked-call history.
- **DataStore Preferences** stores a one-time `defaults_initialized` flag so removed default prefixes are not restored.

### Duplicate history suppression
The service performs a best-effort recent-record check (same normalized number within a short window) before inserting to reduce duplicates from repeated callbacks.

## Trade-offs

- Manual DI (`AppContainer`) instead of Hilt: simpler for a small app and avoids extra annotation processing complexity.
- The service uses `runBlocking` with a strict timeout for decision-making to ensure a response is returned within Telecom's deadline. The decision work is small (local DB read + contact provider query).
- Contact permission missing is treated as fail-open (allow) to satisfy the "never risk rejecting a saved contact" rule.
