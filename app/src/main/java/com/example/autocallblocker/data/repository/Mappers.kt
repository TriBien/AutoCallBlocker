package com.example.autocallblocker.data.repository

import com.example.autocallblocker.data.database.BlockedCallEntity
import com.example.autocallblocker.data.database.BlockingRuleEntity
import com.example.autocallblocker.domain.model.BlockedCall
import com.example.autocallblocker.domain.model.BlockingRule

fun BlockingRuleEntity.toDomain(): BlockingRule = BlockingRule(prefix = prefix, createdAt = createdAt)

fun BlockingRule.toEntity(): BlockingRuleEntity = BlockingRuleEntity(prefix = prefix, createdAt = createdAt)

fun BlockedCallEntity.toDomain(): BlockedCall = BlockedCall(
    id = id,
    phoneNumber = phoneNumber,
    normalizedNumber = normalizedNumber,
    timestamp = timestamp,
    matchedPrefix = matchedPrefix,
    createdAt = createdAt
)

fun BlockedCall.toEntity(): BlockedCallEntity = BlockedCallEntity(
    id = id,
    phoneNumber = phoneNumber,
    normalizedNumber = normalizedNumber,
    timestamp = timestamp,
    matchedPrefix = matchedPrefix,
    createdAt = createdAt
)
