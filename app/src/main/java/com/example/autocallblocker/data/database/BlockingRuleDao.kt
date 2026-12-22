package com.example.autocallblocker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockingRuleDao {
    @Query("SELECT * FROM blocking_rules ORDER BY createdAt ASC, prefix ASC")
    fun observeAll(): Flow<List<BlockingRuleEntity>>

    @Query("SELECT prefix FROM blocking_rules")
    suspend fun getAllPrefixes(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(rule: BlockingRuleEntity): Long

    @Query("DELETE FROM blocking_rules WHERE prefix = :prefix")
    suspend fun deleteByPrefix(prefix: String)

    @Query("SELECT COUNT(*) FROM blocking_rules")
    suspend fun count(): Int
}
