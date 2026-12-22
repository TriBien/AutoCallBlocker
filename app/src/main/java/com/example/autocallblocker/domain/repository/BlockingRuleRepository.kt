package com.example.autocallblocker.domain.repository

import com.example.autocallblocker.domain.model.BlockingRule
import kotlinx.coroutines.flow.Flow

interface BlockingRuleRepository {
    fun observeRules(): Flow<List<BlockingRule>>
    suspend fun getPrefixes(): Set<String>
    suspend fun addPrefix(prefix: String): AddPrefixResult
    suspend fun removePrefix(prefix: String)
    suspend fun ensureDefaultsInitialized()
}

sealed class AddPrefixResult {
    data object Success : AddPrefixResult()
    data object Invalid : AddPrefixResult()
    data object Duplicate : AddPrefixResult()
}
