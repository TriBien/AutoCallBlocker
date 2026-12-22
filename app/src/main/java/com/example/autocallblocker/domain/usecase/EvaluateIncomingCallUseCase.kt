package com.example.autocallblocker.domain.usecase

import com.example.autocallblocker.domain.model.CallDecision
import com.example.autocallblocker.domain.policy.CallBlockingPolicy

class EvaluateIncomingCallUseCase(
    private val policy: CallBlockingPolicy = CallBlockingPolicy()
) {
    fun execute(
        phoneNumber: String?,
        isSavedContact: Boolean,
        configuredPrefixes: Set<String>,
        allowSavedContacts: Boolean = true
    ): CallDecision = policy.evaluate(phoneNumber, isSavedContact, configuredPrefixes, allowSavedContacts)

    fun normalize(phoneNumber: String?): String = policy.normalizeNumber(phoneNumber)
}
