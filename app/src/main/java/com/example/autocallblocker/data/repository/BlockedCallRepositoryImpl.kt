package com.example.autocallblocker.data.repository

import com.example.autocallblocker.data.database.BlockedCallDao
import com.example.autocallblocker.domain.model.BlockedCall
import com.example.autocallblocker.domain.repository.BlockedCallRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockedCallRepositoryImpl(
    private val dao: BlockedCallDao
) : BlockedCallRepository {

    override fun observeLatest(limit: Int): Flow<List<BlockedCall>> =
        dao.observeLatest(limit).map { list -> list.map { it.toDomain() } }

    override fun observeCount(): Flow<Int> = dao.observeCount()

    override suspend fun add(blockedCall: BlockedCall) {
        dao.insert(blockedCall.toEntity())
    }

    override suspend fun clearAll() {
        dao.clearAll()
    }

    override suspend fun wasRecentlyBlocked(normalizedNumber: String, withinMillis: Long, nowMillis: Long): Boolean {
        if (normalizedNumber.isBlank()) return false
        val since = (nowMillis - withinMillis).coerceAtLeast(0L)
        return dao.countRecentForNumber(normalizedNumber, since) > 0
    }
}
