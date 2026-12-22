package com.example.autocallblocker.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "app_preferences")

class AppPreferences(private val context: Context) {

    private object Keys {
        val DEFAULTS_INITIALIZED = booleanPreferencesKey("defaults_initialized")
        val ALLOW_SAVED_CONTACTS = booleanPreferencesKey("allow_saved_contacts")
    }

    val defaultsInitialized: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[Keys.DEFAULTS_INITIALIZED] ?: false
    }

    val allowSavedContacts: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[Keys.ALLOW_SAVED_CONTACTS] ?: true
    }

    suspend fun isDefaultsInitialized(): Boolean = defaultsInitialized.first()

    suspend fun setDefaultsInitialized(value: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[Keys.DEFAULTS_INITIALIZED] = value
        }
    }

    suspend fun isAllowSavedContacts(): Boolean = allowSavedContacts.first()

    suspend fun setAllowSavedContacts(value: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[Keys.ALLOW_SAVED_CONTACTS] = value
        }
    }
}
