package com.example.autocallblocker.domain

import com.example.autocallblocker.domain.policy.PrefixMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrefixMatcherTest {
    private val matcher = PrefixMatcher()

    @Test
    fun `returns null when no prefixes match`() {
        assertNull(matcher.findMatchingPrefix("0912345678", setOf("0296", "0297")))
    }

    @Test
    fun `returns matching prefix`() {
        assertEquals("0296", matcher.findMatchingPrefix("0296123456", setOf("0296", "0297")))
    }

    @Test
    fun `returns longest matching prefix`() {
        assertEquals("02961", matcher.findMatchingPrefix("0296123456", setOf("0", "029", "0296", "02961")))
    }

    @Test
    fun `empty number or prefixes returns null`() {
        assertNull(matcher.findMatchingPrefix("", setOf("0296")))
        assertNull(matcher.findMatchingPrefix("0296123", emptySet()))
    }
}
