package com.example.autocallblocker.domain.policy

import com.example.autocallblocker.domain.model.CallDecision

class CallBlockingPolicy(
    private val normalizer: PhoneNumberNormalizer = PhoneNumberNormalizer,
    private val matcher: PrefixMatcher = PrefixMatcher()
) {

    fun evaluate(
        phoneNumber: String?,
        isSavedContact: Boolean,
        configuredPrefixes: Set<String>,
        allowSavedContacts: Boolean = true
    ): CallDecision {
        // Hidden/unavailable/blank numbers are always allowed.
        if (phoneNumber.isNullOrBlank()) {
            return CallDecision.Allow
        }

        // Saved contacts can optionally bypass prefix blocking.
        if (allowSavedContacts && isSavedContact) {
            return CallDecision.Allow
        }

        val normalizedNumber = normalizer.normalize(phoneNumber)
        if (normalizedNumber.isEmpty()) {
            // Could not normalize safely (e.g., withheld markers with no digits).
            return CallDecision.Allow
        }

        val normalizedPrefixes = configuredPrefixes
            .map { normalizer.normalizePrefixInput(it) }
            .filter { normalizer.isValidPrefix(it) }
            .toSet()

        val matched = matcher.findMatchingPrefix(normalizedNumber, normalizedPrefixes)
        return if (matched != null) {
            CallDecision.Block(matchedPrefix = matched)
        } else {
            CallDecision.Allow
        }
    }

    fun normalizeNumber(raw: String?): String = normalizer.normalize(raw)
}
