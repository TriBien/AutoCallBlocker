package com.example.autocallblocker.domain.usecase

import com.example.autocallblocker.domain.model.BlockedCall
import com.example.autocallblocker.domain.repository.BlockedCallRepository

class ObserveBlockedCallsUseCase(private val repository: BlockedCallRepository) {
    operator fun invoke(limit: Int = 500) = repository.observeLatest(limit)
}

class ObserveBlockedCallCountUseCase(private val repository: BlockedCallRepository) {
    operator fun invoke() = repository.observeCount()
}

class AddBlockedCallUseCase(private val repository: BlockedCallRepository) {
    suspend operator fun invoke(call: BlockedCall) = repository.add(call)
}

class ClearBlockedHistoryUseCase(private val repository: BlockedCallRepository) {
    suspend operator fun invoke() = repository.clearAll()
}
