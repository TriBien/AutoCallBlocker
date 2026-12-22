package com.example.autocallblocker.domain.usecase

import com.example.autocallblocker.domain.repository.AddPrefixResult
import com.example.autocallblocker.domain.repository.BlockingRuleRepository

class ObserveBlockingRulesUseCase(private val repository: BlockingRuleRepository) {
    operator fun invoke() = repository.observeRules()
}

class AddBlockingPrefixUseCase(private val repository: BlockingRuleRepository) {
    suspend operator fun invoke(prefix: String): AddPrefixResult = repository.addPrefix(prefix)
}

class RemoveBlockingPrefixUseCase(private val repository: BlockingRuleRepository) {
    suspend operator fun invoke(prefix: String) = repository.removePrefix(prefix)
}

class EnsureDefaultPrefixesUseCase(private val repository: BlockingRuleRepository) {
    suspend operator fun invoke() = repository.ensureDefaultsInitialized()
}
