package com.example.autocallblocker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedCallDao {
    @Query("SELECT * FROM blocked_calls ORDER BY timestamp DESC, id DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<BlockedCallEntity>>

    @Query("SELECT COUNT(*) FROM blocked_calls")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: BlockedCallEntity): Long

    @Query("DELETE FROM blocked_calls")
    suspend fun clearAll()

    @Query(
        "SELECT COUNT(*) FROM blocked_calls WHERE normalizedNumber = :normalizedNumber AND timestamp >= :sinceTimestamp"
    )
    suspend fun countRecentForNumber(normalizedNumber: String, sinceTimestamp: Long): Int
}
