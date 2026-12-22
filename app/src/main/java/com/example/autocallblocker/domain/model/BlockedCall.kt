package com.example.autocallblocker.domain.model

data class BlockedCall(
    val id: Long = 0,
    val phoneNumber: String,
    val normalizedNumber: String,
    val timestamp: Long,
    val matchedPrefix: String,
    val createdAt: Long = timestamp
)
