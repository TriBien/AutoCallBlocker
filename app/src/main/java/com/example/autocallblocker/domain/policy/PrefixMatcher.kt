package com.example.autocallblocker.domain.policy

class PrefixMatcher {
    /**
     * Returns the longest matching prefix, or null if none match.
     * Comparison is done on normalized (digits-only) values.
     */
    fun findMatchingPrefix(normalizedNumber: String, prefixes: Collection<String>): String? {
        if (normalizedNumber.isEmpty() || prefixes.isEmpty()) return null
        return prefixes
            .asSequence()
            .filter { it.isNotEmpty() && normalizedNumber.startsWith(it) }
            .maxByOrNull { it.length }
    }
}
