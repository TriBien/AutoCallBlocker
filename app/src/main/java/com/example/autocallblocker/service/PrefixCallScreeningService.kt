package com.example.autocallblocker.service

import android.net.Uri
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.CallScreeningService.CallResponse
import android.util.Log
import com.example.autocallblocker.data.database.AppDatabase
import com.example.autocallblocker.data.datastore.AppPreferences
import com.example.autocallblocker.data.repository.AppSettingsRepositoryImpl
import com.example.autocallblocker.data.repository.BlockedCallRepositoryImpl
import com.example.autocallblocker.data.repository.BlockingRuleRepositoryImpl
import com.example.autocallblocker.domain.model.BlockedCall
import com.example.autocallblocker.domain.model.CallDecision
import com.example.autocallblocker.domain.usecase.EvaluateIncomingCallUseCase
import com.example.autocallblocker.platform.ContactLookup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class PrefixCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val rawNumber = extractPhoneNumber(callDetails)

        try {
            val decision = decideWithTimeout(callDetails, rawNumber)
            when (decision) {
                is CallDecision.Allow -> respondAllow(callDetails)
                is CallDecision.Block -> {
                    persistBlockedCallAsync(rawNumber, decision.matchedPrefix)
                    respondBlock(callDetails)
                }
            }
        } catch (t: Throwable) {
            // Fail open on any unexpected error.
            Log.e(TAG, "Screening failed; allowing call", t)
            respondAllow(callDetails)
        }
    }

    private fun decideWithTimeout(callDetails: Call.Details, rawNumber: String?): CallDecision {
        // Only screen incoming calls. For anything else, allow.
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            return CallDecision.Allow
        }

        if (rawNumber.isNullOrBlank()) {
            return CallDecision.Allow
        }

        // Bounded decision to stay within Telecom response deadline.
        val decision = runBlocking {
            withTimeoutOrNull(DECISION_TIMEOUT_MS) {
                evaluate(rawNumber)
            }
        }

        return decision ?: CallDecision.Allow
    }

    private suspend fun evaluate(rawNumber: String): CallDecision {
        val appContext = applicationContext
        val db = AppDatabase.getInstance(appContext)
        val prefs = AppPreferences(appContext)
        val ruleRepo = BlockingRuleRepositoryImpl(db.blockingRuleDao(), prefs)
        val settingsRepo = AppSettingsRepositoryImpl(prefs)

        // Ensure defaults exist on first real use too (in case app UI was never opened).
        try {
            ruleRepo.ensureDefaultsInitialized()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to ensure defaults; continuing with current rules", t)
        }

        val prefixes = try {
            ruleRepo.getPrefixes()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to load prefixes; allowing call", t)
            return CallDecision.Allow
        }

        val allowSavedContacts = try {
            settingsRepo.isAllowSavedContacts()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to load settings; defaulting to allow saved contacts", t)
            true
        }

        val isSavedContact = if (allowSavedContacts) {
            val contactResult = ContactLookup(appContext).lookup(rawNumber)
            if (contactResult.shouldFailOpen) {
                // Contact lookup failure / inability to verify must never risk rejecting a saved contact.
                Log.w(TAG, "Contact lookup unavailable; allowing call")
                return CallDecision.Allow
            }
            contactResult.isSavedContact
        } else {
            // User disabled saved-contact bypass; prefix rules apply to everyone.
            false
        }

        val evaluator = EvaluateIncomingCallUseCase()
        val decision = evaluator.execute(
            phoneNumber = rawNumber,
            isSavedContact = isSavedContact,
            configuredPrefixes = prefixes,
            allowSavedContacts = allowSavedContacts
        )
        Log.d(TAG, "Screening decision=$decision allowSavedContacts=$allowSavedContacts")
        return decision
    }

    private fun persistBlockedCallAsync(rawNumber: String?, matchedPrefix: String) {
        val number = rawNumber.orEmpty()
        val appContext = applicationContext
        val db = AppDatabase.getInstance(appContext)
        val blockedRepo = BlockedCallRepositoryImpl(db.blockedCallDao())
        val evaluator = EvaluateIncomingCallUseCase()
        val normalized = evaluator.normalize(number)
        val now = System.currentTimeMillis()

        // Best-effort async write. Do not delay the Telecom response.
        // Use a detached scope because the service may be destroyed right after responding.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                withTimeoutOrNull(HISTORY_WRITE_TIMEOUT_MS) {
                    val recent = if (normalized.isNotEmpty()) {
                        blockedRepo.wasRecentlyBlocked(normalized, DUPLICATE_WINDOW_MS, now)
                    } else {
                        false
                    }
                    if (!recent) {
                        blockedRepo.add(
                            BlockedCall(
                                phoneNumber = number,
                                normalizedNumber = normalized,
                                timestamp = now,
                                matchedPrefix = matchedPrefix,
                                createdAt = now
                            )
                        )
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to persist blocked call history", t)
            }
        }
    }

    private fun respondAllow(callDetails: Call.Details) {
        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSilenceCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, response)
    }

    private fun respondBlock(callDetails: Call.Details) {
        val response = CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSilenceCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, response)
    }

    private fun extractPhoneNumber(callDetails: Call.Details): String? {
        return try {
            val handle: Uri? = callDetails.handle
            val scheme = handle?.scheme
            val number = when (scheme) {
                "tel" -> handle.schemeSpecificPart
                else -> handle?.schemeSpecificPart
            }
            number?.trim()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to extract phone number", t)
            null
        }
    }

    companion object {
        private const val TAG = "PrefixScreeningSvc"
        private const val DECISION_TIMEOUT_MS = 3500L
        private const val HISTORY_WRITE_TIMEOUT_MS = 1500L
        private const val DUPLICATE_WINDOW_MS = 10_000L
    }
}
