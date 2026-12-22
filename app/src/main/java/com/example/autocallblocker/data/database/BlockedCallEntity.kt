package com.example.autocallblocker.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "blocked_calls",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["normalizedNumber", "timestamp"])
    ]
)
data class BlockedCallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val normalizedNumber: String,
    val timestamp: Long,
    val matchedPrefix: String,
    val createdAt: Long
)
