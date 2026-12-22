package com.example.autocallblocker.domain.policy

object PhoneNumberNormalizer {
    /**
     * Normalizes a phone number for prefix matching.
     * - Removes spaces and common formatting characters.
     * - Keeps leading '+' if present, but also produces a digits-only form for matching.
     * - Returns digits-only string for consistent prefix comparison.
     *
     * The function does NOT convert international country codes to local prefixes.
     */
    fun normalize(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""

        // Keep digits only. This removes +, spaces, -, (, ), dots, etc.
        val digitsOnly = buildString(trimmed.length) {
            for (ch in trimmed) {
                if (ch.isDigit()) append(ch)
            }
        }
        return digitsOnly
    }

    /**
     * Validates a user-entered prefix.
     * Rules:
     * - not blank
     * - after normalization contains digits only
     * - original/normalized length reasonable (1..20)
     * - must consist of digits (optionally with spaces/dashes in input, but stored normalized)
     */
    fun normalizePrefixInput(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        // Reject if contains letters or other unexpected chars except digits, spaces, +, -, (, ), .
        val allowed = trimmed.all { it.isDigit() || it == ' ' || it == '-' || it == '(' || it == ')' || it == '.' }
        if (!allowed) return ""
        return normalize(trimmed)
    }

    fun isValidPrefix(prefix: String): Boolean {
        return prefix.isNotEmpty() && prefix.length <= 20 && prefix.all { it.isDigit() }
    }
}
