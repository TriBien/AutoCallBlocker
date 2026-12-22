package com.example.autocallblocker.domain.usecase

import com.example.autocallblocker.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveAllowSavedContactsUseCase(
    private val repository: AppSettingsRepository
) {
    operator fun invoke(): Flow<Boolean> = repository.allowSavedContacts
}

class SetAllowSavedContactsUseCase(
    private val repository: AppSettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.setAllowSavedContacts(enabled)
    }
}
