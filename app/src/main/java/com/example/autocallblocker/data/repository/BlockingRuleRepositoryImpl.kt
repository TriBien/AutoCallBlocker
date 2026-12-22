package com.example.autocallblocker.data.repository

import com.example.autocallblocker.data.database.BlockingRuleDao
import com.example.autocallblocker.data.database.BlockingRuleEntity
import com.example.autocallblocker.data.datastore.AppPreferences
import com.example.autocallblocker.domain.model.BlockingRule
import com.example.autocallblocker.domain.policy.PhoneNumberNormalizer
import com.example.autocallblocker.domain.repository.AddPrefixResult
import com.example.autocallblocker.domain.repository.BlockingRuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockingRuleRepositoryImpl(
    private val dao: BlockingRuleDao,
    private val preferences: AppPreferences
) : BlockingRuleRepository {

    override fun observeRules(): Flow<List<BlockingRule>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getPrefixes(): Set<String> = dao.getAllPrefixes().toSet()

    override suspend fun addPrefix(prefix: String): AddPrefixResult {
        val normalized = PhoneNumberNormalizer.normalizePrefixInput(prefix)
        if (!PhoneNumberNormalizer.isValidPrefix(normalized)) return AddPrefixResult.Invalid

        val existing = dao.getAllPrefixes().toSet()
        if (existing.contains(normalized)) return AddPrefixResult.Duplicate

        val rowId = dao.insert(
            BlockingRuleEntity(
                prefix = normalized,
                createdAt = System.currentTimeMillis()
            )
        )
        return if (rowId == -1L) AddPrefixResult.Duplicate else AddPrefixResult.Success
    }

    override suspend fun removePrefix(prefix: String) {
        val normalized = PhoneNumberNormalizer.normalizePrefixInput(prefix).ifEmpty { prefix.trim() }
        dao.deleteByPrefix(normalized)
    }

    override suspend fun ensureDefaultsInitialized() {
        if (preferences.isDefaultsInitialized()) return

        val now = System.currentTimeMillis()
        // Only initialize defaults when there is no existing user configuration.
        if (dao.count() == 0) {
            DEFAULT_PREFIXES.forEachIndexed { index, prefix ->
                dao.insert(BlockingRuleEntity(prefix = prefix, createdAt = now + index))
            }
        }
        preferences.setDefaultsInitialized(true)
    }

    companion object {
        val DEFAULT_PREFIXES: List<String> = listOf("0296", "0297")
    }
}
