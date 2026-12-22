package com.example.autocallblocker.domain

import com.example.autocallblocker.domain.policy.PhoneNumberNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberNormalizerTest {

    @Test
    fun `normalize removes spaces dashes and plus`() {
        assertEquals("0296123456", PhoneNumberNormalizer.normalize("0296 123 456"))
        assertEquals("0296123456", PhoneNumberNormalizer.normalize("0296-123-456"))
        assertEquals("840296123456", PhoneNumberNormalizer.normalize("+84 0296 123 456"))
        assertEquals("0296123456", PhoneNumberNormalizer.normalize("(0296)123.456"))
    }

    @Test
    fun `normalize returns empty for null blank or no digits`() {
        assertEquals("", PhoneNumberNormalizer.normalize(null))
        assertEquals("", PhoneNumberNormalizer.normalize(""))
        assertEquals("", PhoneNumberNormalizer.normalize("   "))
        assertEquals("", PhoneNumberNormalizer.normalize("UNKNOWN"))
    }

    @Test
    fun `normalizePrefixInput accepts digits and formatting but rejects letters`() {
        assertEquals("0296", PhoneNumberNormalizer.normalizePrefixInput(" 0296 "))
        assertEquals("0296", PhoneNumberNormalizer.normalizePrefixInput("02-96"))
        assertEquals("", PhoneNumberNormalizer.normalizePrefixInput("02A6"))
        assertEquals("", PhoneNumberNormalizer.normalizePrefixInput("abc"))
    }

    @Test
    fun `isValidPrefix requires non-empty digits within length`() {
        assertTrue(PhoneNumberNormalizer.isValidPrefix("0"))
        assertTrue(PhoneNumberNormalizer.isValidPrefix("0296"))
        assertFalse(PhoneNumberNormalizer.isValidPrefix(""))
        assertFalse(PhoneNumberNormalizer.isValidPrefix("0296A"))
        assertFalse(PhoneNumberNormalizer.isValidPrefix("1".repeat(21)))
    }
}
