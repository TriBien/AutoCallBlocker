package com.example.autocallblocker.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    val allowSavedContacts: Flow<Boolean>
    suspend fun isAllowSavedContacts(): Boolean
    suspend fun setAllowSavedContacts(value: Boolean)
}
