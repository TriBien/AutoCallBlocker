package com.example.autocallblocker.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocking_rules")
data class BlockingRuleEntity(
    @PrimaryKey val prefix: String,
    val createdAt: Long
)
