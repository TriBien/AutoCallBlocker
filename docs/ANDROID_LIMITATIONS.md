# Android Limitations

This app uses Android's official call-screening APIs, but real-world behavior has platform constraints.

## 1. No Guaranteed System Call-Log Suppression

Auto Call Blocker records blocked calls in its **own** local history.

It does **not** guarantee that a rejected call will be removed from the system Phone app's call log. Android restricts `setSkipCallLog(true)` for ordinary third-party call-screening apps. The service sets `skipCallLog=false` and does not attempt unauthorized workarounds.

## 2. Role/Availability Differences

- Call screening depends on `RoleManager.ROLE_CALL_SCREENING` availability.
- Behavior can vary by Android version, OEM, carrier, region, and default Phone app.
- On unsupported devices, the app will show that the role is unavailable.

## 3. Not All Calls May Be Screened

Android may not deliver every call to third-party screening services (for example emergency-related or system-managed cases). The app can only decide on calls that Android delivers to it.

## 4. Saved Contacts and `READ_CONTACTS`

Android Telecom **does not pass calls from saved contacts** to a third-party `CallScreeningService` unless the app holds `READ_CONTACTS`.

- To screen saved-contact calls at all (including blocking them when "Allow saved contacts even if prefix matches" is unchecked), the user must grant `READ_CONTACTS`.
- When saved-contact bypass is enabled (default) and permission is missing or contact lookup fails, the app **fails open** (allows the call) to avoid blocking a saved contact.
- When saved-contact bypass is disabled and permission is granted, the app skips contact lookup and applies prefix rules to every call Android delivers.

## 5. Number Normalization Is Conservative

The app normalizes numbers by removing formatting characters and keeping digits for comparison. It does **not** guess country-code/local-prefix conversions (e.g., it does not convert `+84...` into a local `0...` prefix). This avoids incorrect blocking but may require users to add prefixes that match the actual incoming format.

## 6. Response Deadline

Android expects a screening response within a short window (~5 seconds). The app uses bounded local lookups/timeouts and fails open on delays/errors. Very slow devices or edge cases should still default to allowing the call.

## 7. Real-Device Testing Required

Unit tests validate domain logic only. Actual screening must be tested on a physical device with real calls/SIMs.
