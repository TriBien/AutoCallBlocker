# Auto Call Blocker — Product Requirements and Technical Specification

**Document type:** Product Requirements Document (PRD) + Technical Design Specification (TDS)  
**Project name:** Auto Call Blocker  
**Platform:** Android  
**Language:** Kotlin  
**UI framework:** Jetpack Compose  
**Architecture:** MVVM + Clean Architecture principles  
**Database:** Room (SQLite)  
**Network requirement:** None  
**Initial version:** 1.0

---

# 1. Project Overview

## 1.1 Purpose

Auto Call Blocker is a native Android application that automatically rejects incoming phone calls when the caller's phone number starts with one of the configured blocking prefixes.

The initial default blocking prefixes are:

- `0296`
- `0297`

Users can add or remove custom prefixes.

The application must also maintain its own blocked-call history.

## 1.2 Core Design Principle

The application must coexist with the Android system's existing Phone application.

**Auto Call Blocker must NOT become the default dialer application.**

Instead, it must use Android's `RoleManager.ROLE_CALL_SCREENING` role and implement `CallScreeningService`.

The existing Phone application remains responsible for:

- Dial pad.
- Outgoing calls.
- Normal incoming call interface.
- Call management.
- Contact integration.

Auto Call Blocker is responsible only for screening incoming calls and managing blocking rules and history.

## 1.3 Target Users

Android users who want to automatically reject unwanted incoming calls based on phone-number prefixes.

---

# 2. Functional Requirements

## FR-01: Automatic Call Screening

The application must implement Android's official `CallScreeningService`.

When Android Telecom reports an incoming call:

1. Receive the incoming call details.
2. Extract the caller's phone number.
3. Determine whether the number is available.
4. Check whether the caller is a saved contact, if the call is delivered to the screening service.
5. If the caller is a saved contact, allow the call.
6. Otherwise, evaluate configured blocking prefixes.
7. If a prefix matches, reject the call.
8. Save the rejected call in the application's own history.
9. If no prefix matches, allow the call.

The screening decision must be local. No network request is allowed.

## FR-02: Default Blocking Prefixes

The application must initialize with these default prefixes:

| Prefix | Description |
|---|---|
| 0296 | Default blocked prefix |
| 0297 | Default blocked prefix |

Users must be able to remove these prefixes.

Do not automatically restore a prefix after a user removes it.

Default prefixes should be initialized only when no user configuration exists.

## FR-03: Custom Prefix Management

Users must be able to:

- Add a new blocking prefix.
- View all configured prefixes.
- Remove an existing prefix.
- Prevent duplicate prefixes.
- Reject empty or invalid prefix values.

Normalization requirements:

- Remove spaces.
- Remove formatting characters.
- Store digits consistently.
- Do not silently convert international country codes into local prefixes.
- Validate the prefix before saving it.

The matching algorithm must use the normalized phone number and prefix.

A number matches when:

`normalizedNumber.startsWith(configuredPrefix)`

If multiple prefixes match, select the longest matching prefix for history reporting.

## FR-04: Contact Whitelist

**Saved contacts must always be allowed.**

This is a high-priority business rule.

Evaluation order:

1. Identify whether the call is incoming.
2. Handle unavailable or hidden caller IDs.
3. Apply contact-whitelist behavior.
4. Evaluate blocking prefixes.
5. Allow or reject the call.

A saved contact must never be rejected because its number matches a configured blocking prefix.

Request `READ_CONTACTS` permission when needed.

Respect Android's call-screening behavior concerning calls from saved contacts. Verify the current Android API and role requirements. Do not assume that all calls from contacts are delivered to the screening service.

If contact lookup fails, the application must fail open and allow the call rather than risk rejecting a saved contact.

## FR-05: Hidden and Unavailable Caller IDs

If the incoming call has:

- A null phone number.
- An empty phone number.
- A withheld number.
- An unavailable caller ID.
- A number that cannot be normalized safely.

The application must allow the call.

Never reject an unidentified caller merely because its number is unavailable.

## FR-06: Blocked Call History

Maintain a private call history inside the application's own database.

Each record must contain:

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key |
| phoneNumber | String | Original caller number |
| normalizedNumber | String | Normalized number, if available |
| timestamp | Long | Unix timestamp in milliseconds |
| matchedPrefix | String | Prefix responsible for blocking |
| createdAt | Long | Record creation timestamp |

Requirements:

- Save every successfully rejected call.
- Display the newest record first.
- Display caller number.
- Display date and time.
- Display the matched prefix.
- Support clearing all history.
- Handle an empty history.
- Avoid duplicate history records caused by repeated callbacks where possible.
- Keep history persistent across application restarts.

Use Room as the persistence layer.

## FR-07: Call History Management

The history screen must provide:

- A list of blocked calls.
- A timestamp for each record.
- The matched prefix.
- A clear-history action.
- A confirmation dialog before deleting all records.

For the initial release, displaying the latest 500 records is sufficient.

Use pagination if necessary.

## FR-08: Call Screening Role

The application must guide users through enabling the Android call-screening role.

Use:

`RoleManager.ROLE_CALL_SCREENING`

Requirements:

- Check whether the role is available.
- Check whether the application currently holds the role.
- Request the role through Android's system UI.
- Display the current status.
- Explain why the role is required.
- Handle user cancellation.
- Refresh role status when the application resumes.

Do not request the default dialer role.

## FR-09: Permissions

Required permission:

- `android.permission.READ_CONTACTS`

The application must request contact access only when appropriate.

The call-screening service must declare the required binding permission:

`android.permission.BIND_SCREENING_SERVICE`

Do not request unnecessary permissions such as:

- READ_CALL_LOG
- WRITE_CALL_LOG
- READ_PHONE_STATE
- INTERNET

Only add another permission when a documented implementation requirement justifies it.

## FR-10: Offline Operation

The application must work without Internet access.

All screening decisions, prefix rules, and history storage must operate locally.

Do not introduce:

- Cloud APIs.
- Remote databases.
- Analytics services.
- Advertising SDKs.
- Network-dependent call decisions.

---

# 3. Android Platform Constraints

The implementation must follow official Android Telecom APIs.

## 3.1 Call Screening Service

Implement:

`android.telecom.CallScreeningService`

Override:

`onScreenCall(callDetails: Call.Details)`

Use the official Android call response API.

For a blocked call, use the appropriate response configuration, including:

- `setDisallowCall(true)`
- `setRejectCall(true)`

For an allowed call, return an allow response.

## 3.2 Response Deadline

Android expects the screening response within approximately five seconds.

The call-screening path must therefore:

- Avoid network operations.
- Avoid expensive calculations.
- Avoid blocking the main thread.
- Use efficient local storage.
- Use bounded asynchronous operations where necessary.
- Fail open if a decision cannot be completed safely within the deadline.

Never let a database or contact-provider operation indefinitely delay the call response.

## 3.3 System Call Log Limitation

The application must maintain its own blocked-call history.

However, it must NOT promise that rejected calls will disappear from the Android system call log.

Android restricts the effectiveness of `setSkipCallLog(true)` for ordinary third-party screening applications.

Document this limitation clearly.

Do not build a workaround that requires modifying another application's data or accessing unauthorized system functionality.

## 3.4 Android Compatibility

Initial minimum supported version:

- Android 10 (API 29).

Use the current stable Android SDK available in the development environment.

Set `compileSdk` and `targetSdk` to appropriate stable versions and verify compatibility with the selected Android Gradle Plugin.

Keep the implementation compatible with the declared minimum SDK.

Document any device-specific limitations.

---

# 4. Non-Functional Requirements

## NFR-01: Reliability

- The call-screening service must handle exceptions safely.
- Unknown callers must be allowed.
- Contact lookup failures must not result in rejecting calls.
- Configuration must survive application restarts.
- History must remain persistent.

## NFR-02: Performance

- Call decisions must be fast.
- No network access during screening.
- Avoid unnecessary database queries.
- Avoid expensive UI operations inside the screening service.
- Keep the screening response within Android's deadline.

## NFR-03: Privacy

- No data transmission to external services.
- Contact data must not be copied unnecessarily.
- Do not store the entire address book.
- Store only the information required for blocking history.
- Explain the purpose of the Contacts permission.
- Keep application data private to the application.

## NFR-04: Maintainability

- Separate UI, domain logic, data access, and Android integration.
- Use dependency injection where it improves maintainability.
- Avoid business logic inside Composable functions.
- Avoid large classes.
- Use meaningful names.
- Document important Android-specific decisions.

## NFR-05: Testability

The prefix-matching and blocking-policy logic must be independent of Android UI components.

It must be testable with ordinary Kotlin unit tests.

---

# 5. Technical Architecture

Use native Android development.

## 5.1 Technology Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| UI architecture | MVVM |
| Architecture principles | Clean Architecture |
| Database | Room |
| Preferences | DataStore Preferences |
| Async operations | Kotlin Coroutines |
| Dependency injection | Hilt, if justified |
| Android call integration | CallScreeningService |
| Contact integration | Contacts Provider |
| Build system | Gradle Kotlin DSL |
| Testing | JUnit and AndroidX testing |

Use compatible stable library versions. Do not blindly copy outdated dependency versions.

## 5.2 Architecture Layers

### Presentation Layer

Responsibilities:

- Display application screens.
- Receive user actions.
- Display prefix configuration.
- Display blocked-call history.
- Display screening-role status.
- Request user permissions.

Components:

- MainActivity
- Compose screens
- ViewModels
- UI state models

### Domain Layer

Responsibilities:

- Apply blocking policy.
- Normalize phone numbers.
- Match prefixes.
- Determine whether a call should be allowed or rejected.
- Enforce contact-whitelist priority.

Suggested components:

- `CallBlockingPolicy`
- `PhoneNumberNormalizer`
- `PrefixMatcher`
- `CallDecision`
- `BlockingRule`
- `BlockedCall`

The domain layer must not depend on Android UI classes.

### Data Layer

Responsibilities:

- Persist blocking rules.
- Persist blocked-call history.
- Retrieve and delete history.
- Provide repository implementations.

Components:

- Room database
- DAO interfaces
- Entities
- Repository interfaces
- Repository implementations
- DataStore preferences

### Android Integration Layer

Responsibilities:

- Receive incoming calls.
- Read caller details.
- Check contacts.
- Communicate decisions to Android Telecom.
- Manage call-screening role and permissions.

Components:

- `PrefixCallScreeningService`
- `ContactLookupDataSource`
- `CallScreeningRoleManager`

---

# 6. Suggested Project Structure

Generate a complete Android Studio project with a structure similar to:

```text
AutoCallBlocker/
│
├── README.md
├── PROJECT_SPEC.md
├── AGENTS.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
│
├── app/
│   ├── build.gradle.kts
│   │
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   │
│       │   ├── java/com/example/autocallblocker/
│       │   │   │
│       │   │   ├── AutoCallBlockerApp.kt
│       │   │   ├── MainActivity.kt
│       │   │   │
│       │   │   ├── presentation/
│       │   │   │   ├── home/
│       │   │   │   ├── rules/
│       │   │   │   ├── history/
│       │   │   │   ├── settings/
│       │   │   │   └── components/
│       │   │   │
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   ├── policy/
│       │   │   │   └── usecase/
│       │   │   │
│       │   │   ├── data/
│       │   │   │   ├── database/
│       │   │   │   ├── datastore/
│       │   │   │   ├── repository/
│       │   │   │   └── contact/
│       │   │   │
│       │   │   ├── service/
│       │   │   │   └── PrefixCallScreeningService.kt
│       │   │   │
│       │   │   ├── platform/
│       │   │   │   ├── ContactLookup.kt
│       │   │   │   └── CallScreeningRoleManager.kt
│       │   │   │
│       │   │   └── di/
│       │   │
│       │   └── res/
│       │       ├── values/
│       │       └── drawable/
│       │
│       ├── test/
│       │   └── java/com/example/autocallblocker/
│       │
│       └── androidTest/
│           └── java/com/example/autocallblocker/
│
└── docs/
    ├── ARCHITECTURE.md
    ├── BUILD_AND_INSTALL.md
    ├── TESTING.md
    └── ANDROID_LIMITATIONS.md
```

This is the target organization. The coding agent may refine it when there is a clear architectural reason, but must preserve the separation of responsibilities.

---

# 7. User Interface Requirements

Use Material 3 and Jetpack Compose.

The interface should be simple, readable, and functional.

## 7.1 Home Screen

Display:

- Application name.
- Call-screening status.
- Enable call-screening button.
- Contact permission status.
- Number of configured prefixes.
- Number of blocked calls.
- Navigation to prefix management.
- Navigation to blocked-call history.

Example:

```text
Auto Call Blocker

Call Screening
Status: Enabled

[Manage Call Screening]

Contacts Permission
Status: Granted

Blocking Rules
2 active prefixes

Blocked Calls
15 records

[Manage Prefixes]
[View Blocked History]
```

## 7.2 Prefix Management Screen

Display configured prefixes.

Example:

```text
Blocking Prefixes

0296                 [Remove]
0297                 [Remove]
0812                 [Remove]

[Enter new prefix]

[Add Prefix]
```

Requirements:

- Input validation.
- Duplicate prevention.
- Add action.
- Remove action.
- Empty-state message.

## 7.3 Blocked History Screen

Example:

```text
Blocked Call History

0912345678
Matched prefix: 0296
2026-12-22 10:30

0987654321
Matched prefix: 0297
2026-12-22 09:15

[Clear History]
```

Requirements:

- Newest first.
- Date/time formatting according to device locale.
- Empty state.
- Clear confirmation dialog.
- Refresh when new history records are saved.

## 7.4 Settings Screen

Display:

- Call-screening role status.
- Contacts permission status.
- Application version.
- Privacy information.
- About application.
- Instructions for enabling screening.

---

# 8. Business Logic and Call Decision Algorithm

Implement the call-screening decision as an independently testable domain service.

Suggested conceptual algorithm:

```kotlin
fun evaluateCall(
    phoneNumber: String?,
    isSavedContact: Boolean,
    configuredPrefixes: Set<String>
): CallDecision {

    if (phoneNumber.isNullOrBlank()) {
        return CallDecision.ALLOW
    }

    if (isSavedContact) {
        return CallDecision.ALLOW
    }

    val normalizedNumber = normalize(phoneNumber)

    if (normalizedNumber.isEmpty()) {
        return CallDecision.ALLOW
    }

    val matchedPrefix = configuredPrefixes
        .filter { normalizedNumber.startsWith(it) }
        .maxByOrNull { it.length }

    return if (matchedPrefix != null) {
        CallDecision.BLOCK(matchedPrefix)
    } else {
        CallDecision.ALLOW
    }
}
```

This is conceptual code. Adapt the actual implementation to the domain model and error-handling strategy.

**Critical rule:** A saved contact always has higher priority than a blocking prefix.

---

# 9. Testing Requirements

Create unit tests for the domain logic.

## 9.1 Prefix Matching Tests

| Scenario | Expected |
|---|---|
| Number starts with 0296 | Block |
| Number starts with 0297 | Block |
| Number starts with custom prefix | Block |
| Number does not match | Allow |
| Prefix removed | Allow, unless another prefix matches |
| Duplicate prefix added | No duplicate |
| Empty prefix added | Reject input |
| Multiple prefixes match | Longest prefix reported |

## 9.2 Contact Whitelist Tests

| Scenario | Expected |
|---|---|
| Saved contact matches 0296 | Allow |
| Saved contact matches 0297 | Allow |
| Saved contact matches custom prefix | Allow |
| Unknown number matches prefix | Block |
| Contact lookup fails | Allow |

## 9.3 Unknown Caller Tests

| Scenario | Expected |
|---|---|
| Null number | Allow |
| Empty number | Allow |
| Hidden caller ID | Allow |
| Invalid number | Allow |

## 9.4 History Tests

- Insert a blocked-call record.
- Retrieve records newest first.
- Verify the matched prefix.
- Clear all records.
- Verify empty history.
- Verify history persists across database reopen.

## 9.5 Android Integration Tests

Verify on a physical Android device:

1. Screening role can be requested.
2. Screening service is invoked for eligible incoming calls.
3. Matching numbers are rejected.
4. Nonmatching numbers are allowed.
5. Saved contacts are allowed.
6. Hidden caller IDs are allowed.
7. History is saved.
8. Prefix changes take effect.
9. The existing default dialer remains unchanged.

Do not treat passing unit tests as proof that the Android Telecom integration works.

---

# 10. Acceptance Criteria

Version 1.0 is complete only when all of the following are satisfied:

- [ ] Android Studio project opens successfully.
- [ ] Gradle synchronization succeeds.
- [ ] Kotlin compilation succeeds.
- [ ] Debug APK builds successfully.
- [ ] Application installs on a physical Android device.
- [ ] Application can request the call-screening role.
- [ ] Existing Phone app remains the default dialer.
- [ ] Default prefixes 0296 and 0297 are configured on first launch.
- [ ] Users can add custom prefixes.
- [ ] Users can remove prefixes.
- [ ] Matching incoming calls are rejected.
- [ ] Nonmatching calls are allowed.
- [ ] Saved contacts are never intentionally blocked.
- [ ] Hidden caller IDs are allowed.
- [ ] Blocked calls appear in the app's own history.
- [ ] History survives application restarts.
- [ ] Users can clear history.
- [ ] No Internet connection is required.
- [ ] No unauthorized system-call-log modification is implemented.
- [ ] Unit tests pass.
- [ ] Android integration tests are documented.
- [ ] Build and installation instructions are included.

---

# 11. Build and Installation Documentation

The generated project must include a `README.md` with:

1. Project overview.
2. Features.
3. Architecture.
4. Prerequisites.
5. Android Studio setup.
6. Gradle synchronization.
7. Building the debug APK.
8. Installing using USB debugging.
9. Installing using an APK file.
10. Enabling the call-screening role.
11. Granting Contacts permission.
12. Testing incoming calls.
13. Troubleshooting.
14. Known Android limitations.

The project must also include `BUILD_AND_INSTALL.md` with detailed instructions.

---

# 12. Security and Privacy Requirements

- Do not transmit phone numbers externally.
- Do not upload contact information.
- Do not include advertising or tracking SDKs.
- Do not collect unnecessary permissions.
- Keep the database private to the application.
- Do not expose blocked-call history to other applications.
- Explain the purpose of Contacts permission.
- Do not implement hidden background data collection.

---

# 13. Future Enhancements — Not Required for Version 1.0

Keep the initial implementation focused.

Possible future features:

- Allowlist for individual phone numbers.
- Blocklist for individual phone numbers.
- Import and export prefix rules.
- Search blocked-call history.
- Filter history by date.
- Statistics dashboard.
- Multiple blocking profiles.
- Scheduled blocking.
- Backup and restore.
- Additional number-normalization rules.

Do not implement these features unless explicitly requested.

---

# 14. Instructions to the AI Coding Agent

You are an experienced Android software architect and Kotlin developer.

Your task is to implement the complete Auto Call Blocker application described in this specification.

## Mandatory implementation rules

1. Generate actual source files, not just examples or pseudocode.
2. Generate a complete Android Studio project.
3. Use Kotlin and Jetpack Compose.
4. Use the official Android `CallScreeningService` API.
5. Keep the existing Phone application as the default dialer.
6. Use Android's call-screening role, not the default-dialer role.
7. Implement the saved-contact whitelist with higher priority than prefix matching.
8. Implement persistent prefix configuration and blocked-call history.
9. Use Room for the history database.
10. Keep domain logic independent of Android UI.
11. Handle permissions and Android role cancellation correctly.
12. Avoid blocking the call-screening response.
13. Do not make network requests.
14. Do not claim system call-log suppression is guaranteed.
15. Use compatible stable dependency versions.
16. Include unit tests.
17. Include comprehensive README and build instructions.

## Development workflow

Follow this sequence:

### Phase 1: Analyze

- Read the entire specification.
- Identify Android API constraints.
- Check the installed Android SDK and Gradle environment.
- Design the project structure.
- Identify implementation risks.

### Phase 2: Implement

- Create the Gradle project.
- Create the Android manifest.
- Implement the domain layer.
- Implement Room database.
- Implement prefix configuration.
- Implement contact lookup.
- Implement the call-screening service.
- Implement Compose UI.
- Implement ViewModels and repositories.

### Phase 3: Test

- Create unit tests.
- Run all available tests.
- Compile the application.
- Fix all compilation errors.
- Fix all test failures.
- Verify manifest declarations.
- Check Android API compatibility.

### Phase 4: Document

Generate:

- `README.md`
- `PROJECT_SPEC.md`
- `AGENTS.md`
- `docs/ARCHITECTURE.md`
- `docs/BUILD_AND_INSTALL.md`
- `docs/TESTING.md`
- `docs/ANDROID_LIMITATIONS.md`

### Phase 5: Deliver

Provide:

- Complete Android Studio project.
- Source code.
- Unit tests.
- Documentation.
- Successful build instructions.
- Debug APK if the environment supports building it.
- A clear list of tests that were actually executed.
- A clear list of tests requiring a physical Android device.

Do not claim that the application has been tested on a real phone unless that testing has actually occurred.

If an Android API requirement is uncertain, consult current official Android documentation rather than inventing an implementation.

**Start by analyzing the specification, then implement the application incrementally. Do not stop after generating the project skeleton.**
