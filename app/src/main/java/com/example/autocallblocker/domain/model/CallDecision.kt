package com.example.autocallblocker.domain.model

sealed class CallDecision {
    data object Allow : CallDecision()
    data class Block(val matchedPrefix: String) : CallDecision()

    val isBlocked: Boolean get() = this is Block
}
