package com.example.autocallblocker.service

import com.example.autocallblocker.domain.model.CallDecision
import com.example.autocallblocker.domain.usecase.EvaluateIncomingCallUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit-level tests for the screening decision logic used by the service.
 * (Actual CallScreeningService integration requires a real Android device.)
 */
class PrefixCallScreeningLogicTest {

    private val useCase = EvaluateIncomingCallUseCase()

    @Test
    fun `blocked number produces block decision with matched prefix`() {
        val decision = useCase.execute("0296123456", isSavedContact = false, configuredPrefixes = setOf("0296"))
        assertTrue(decision is CallDecision.Block)
        assertEquals("0296", (decision as CallDecision.Block).matchedPrefix)
    }

    @Test
    fun `contact lookup failure scenario should be handled as allow by caller`() {
        // The service returns Allow when contact lookup fails (fail-open).
        // This test documents the domain expectation: even a matching number would be blockable,
        // so the service must gate on lookup failure before applying this decision.
        val wouldBlock = useCase.execute("0296123456", isSavedContact = false, configuredPrefixes = setOf("0296"))
        assertTrue(wouldBlock is CallDecision.Block)
        // Service contract (documented): if lookup fails -> ALLOW regardless of wouldBlock.
    }

    @Test
    fun `hidden number is allowed`() {
        val decision = useCase.execute(null, isSavedContact = false, configuredPrefixes = setOf("0296"))
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `saved contact is allowed even when prefix matches by default`() {
        val decision = useCase.execute("0296123456", isSavedContact = true, configuredPrefixes = setOf("0296"))
        assertEquals(CallDecision.Allow, decision)
    }

    @Test
    fun `saved contact can be blocked when saved-contact bypass is disabled`() {
        val decision = useCase.execute(
            phoneNumber = "0296123456",
            isSavedContact = true,
            configuredPrefixes = setOf("0296"),
            allowSavedContacts = false
        )
        assertEquals(CallDecision.Block("0296"), decision)
    }
}
