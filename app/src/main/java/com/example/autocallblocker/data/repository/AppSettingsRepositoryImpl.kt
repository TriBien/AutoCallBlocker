package com.example.autocallblocker.data.repository

import com.example.autocallblocker.data.datastore.AppPreferences
import com.example.autocallblocker.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow

class AppSettingsRepositoryImpl(
    private val preferences: AppPreferences
) : AppSettingsRepository {

    override val allowSavedContacts: Flow<Boolean> = preferences.allowSavedContacts

    override suspend fun isAllowSavedContacts(): Boolean = preferences.isAllowSavedContacts()

    override suspend fun setAllowSavedContacts(value: Boolean) {
        preferences.setAllowSavedContacts(value)
    }
}
