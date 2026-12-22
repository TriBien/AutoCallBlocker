package com.example.autocallblocker.domain.model

data class BlockingRule(
    val prefix: String,
    val createdAt: Long = 0L
)
