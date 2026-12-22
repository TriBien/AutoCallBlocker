package com.example.autocallblocker.domain

import com.example.autocallblocker.domain.model.CallDecision
import com.example.autocallblocker.domain.policy.CallBlockingPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CallBlockingPolicyTest {

    private val policy = CallBlockingPolicy()
    private val defaultPrefixes = setOf("0296", "0297")

    @Test
    fun `number starting with 0296 is blocked`() {
        val decision = policy.evaluate("0296123456", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertTrue(decision is CallDecision.Block)
        assertEquals("0296", (decision as CallDecision.Block).matchedPrefix)
    }

    @Test
    fun `number starting with 0297 is blocked`() {
        val decision = policy.evaluate("0297123456", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertTrue(decision is CallDecision.Block)
        assertEquals("0297", (decision as CallDecision.Block).matchedPrefix)
    }

    @Test
    fun `number starting with custom prefix is blocked`() {
        val decision = policy.evaluate("0812345678", isSavedContact = false, configuredPrefixes = setOf("0812"))
        assertEquals(CallDecision.Block("0812"), decision)
    }

    @Test
    fun `non-matching number is allowed`() {
        val decision = policy.evaluate("0912345678", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `removed prefix no longer blocks unless another prefix matches`() {
        val afterRemoval = setOf("0297")
        val decision = policy.evaluate("0296123456", isSavedContact = false, configuredPrefixes = afterRemoval)
        assertEquals(CallDecision.Allow, decision)

        val stillBlocked = policy.evaluate("0297123456", isSavedContact = false, configuredPrefixes = afterRemoval)
        assertEquals(CallDecision.Block("0297"), stillBlocked)
    }

    @Test
    fun `saved contact matching blocked prefix is allowed when bypass enabled`() {
        val decision = policy.evaluate(
            "0296123456",
            isSavedContact = true,
            configuredPrefixes = defaultPrefixes,
            allowSavedContacts = true
        )
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `saved contact matching custom prefix is allowed when bypass enabled`() {
        val decision = policy.evaluate(
            "0812345678",
            isSavedContact = true,
            configuredPrefixes = setOf("0812"),
            allowSavedContacts = true
        )
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `saved contact matching prefix is blocked when bypass disabled`() {
        val decision = policy.evaluate(
            "0296123456",
            isSavedContact = true,
            configuredPrefixes = defaultPrefixes,
            allowSavedContacts = false
        )
        assertEquals(CallDecision.Block("0296"), decision)
    }

    @Test
    fun `unknown number matching prefix is blocked`() {
        val decision = policy.evaluate("0297000111", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertEquals(CallDecision.Block("0297"), decision)
    }

    @Test
    fun `null number is allowed`() {
        assertEquals(CallDecision.Allow, policy.evaluate(null, false, defaultPrefixes))
    }

    @Test
    fun `empty number is allowed`() {
        assertEquals(CallDecision.Allow, policy.evaluate("", false, defaultPrefixes))
        assertEquals(CallDecision.Allow, policy.evaluate("   ", false, defaultPrefixes))
    }

    @Test
    fun `hidden or invalid caller id is allowed`() {
        assertEquals(CallDecision.Allow, policy.evaluate("PRIVATE", false, defaultPrefixes))
        assertEquals(CallDecision.Allow, policy.evaluate("UNKNOWN", false, defaultPrefixes))
        assertEquals(CallDecision.Allow, policy.evaluate("ANONYMOUS", false, defaultPrefixes))
    }

    @Test
    fun `formatted number is normalized before matching`() {
        val decision = policy.evaluate("0296 123 456", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertEquals(CallDecision.Block("0296"), decision)
    }

    @Test
    fun `international number is not converted to local prefix`() {
        // +84296... normalizes to digits 84296..., which should NOT match local prefix 0296.
        val decision = policy.evaluate("+84 296 123 456", isSavedContact = false, configuredPrefixes = defaultPrefixes)
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `longest matching prefix is reported`() {
        val prefixes = setOf("029", "0296", "02")
        val decision = policy.evaluate("0296123456", isSavedContact = false, configuredPrefixes = prefixes)
        assertEquals(CallDecision.Block("0296"), decision)
    }

    @Test
    fun `empty prefix set allows calls`() {
        assertEquals(CallDecision.Allow, policy.evaluate("0296123456", false, emptySet()))
    }

    @Test
    fun `invalid configured prefixes are ignored`() {
        val decision = policy.evaluate("0296123456", isSavedContact = false, configuredPrefixes = setOf("", "ABC", "0296"))
        assertEquals(CallDecision.Block("0296"), decision)
    }
}
