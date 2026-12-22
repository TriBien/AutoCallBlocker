package com.example.autocallblocker.domain.repository

import com.example.autocallblocker.domain.model.BlockedCall
import kotlinx.coroutines.flow.Flow

interface BlockedCallRepository {
    fun observeLatest(limit: Int = 500): Flow<List<BlockedCall>>
    fun observeCount(): Flow<Int>
    suspend fun add(blockedCall: BlockedCall)
    suspend fun clearAll()
    suspend fun wasRecentlyBlocked(normalizedNumber: String, withinMillis: Long, nowMillis: Long): Boolean
}
