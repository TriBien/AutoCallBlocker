package com.example.autocallblocker.data.datastore

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

// Legacy DataStore file used by earlier builds; read once to preserve user settings on upgrade.
private val Context.legacyAppDataStore by preferencesDataStore(name = "app_preferences")

/**
 * App preferences backed by SharedPreferences.
 * SharedPreferences gives synchronous, reliable reads in the call-screening hot path
 * (no risk of a DataStore read timeout defaulting the saved-contact setting back to true).
 */
class AppPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private object Keys {
        const val DEFAULTS_INITIALIZED = "defaults_initialized"
        const val ALLOW_SAVED_CONTACTS = "allow_saved_contacts"
    }

    private object LegacyKeys {
        val DEFAULTS_INITIALIZED = booleanPreferencesKey("defaults_initialized")
        val ALLOW_SAVED_CONTACTS = booleanPreferencesKey("allow_saved_contacts")
    }

    val defaultsInitialized: Flow<Boolean> = booleanFlow(Keys.DEFAULTS_INITIALIZED, default = false)
    val allowSavedContacts: Flow<Boolean> = booleanFlow(Keys.ALLOW_SAVED_CONTACTS, default = true)

    init {
        migrateLegacyPreferencesIfNeeded()
    }

    suspend fun isDefaultsInitialized(): Boolean = prefs.getBoolean(Keys.DEFAULTS_INITIALIZED, false)

    suspend fun setDefaultsInitialized(value: Boolean) {
        prefs.edit().putBoolean(Keys.DEFAULTS_INITIALIZED, value).apply()
    }

    suspend fun isAllowSavedContacts(): Boolean = prefs.getBoolean(Keys.ALLOW_SAVED_CONTACTS, true)

    suspend fun setAllowSavedContacts(value: Boolean) {
        prefs.edit().putBoolean(Keys.ALLOW_SAVED_CONTACTS, value).apply()
    }

    private fun booleanFlow(key: String, default: Boolean): Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, changedKey ->
            if (changedKey == key) {
                trySend(sharedPreferences.getBoolean(key, default))
            }
        }
        trySend(prefs.getBoolean(key, default))
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged().conflate()

    private fun migrateLegacyPreferencesIfNeeded() {
        if (prefs.contains(Keys.ALLOW_SAVED_CONTACTS) &&
            prefs.contains(Keys.DEFAULTS_INITIALIZED)
        ) return

        runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(LEGACY_MIGRATION_TIMEOUT_MS) {
                val legacy = try {
                    appContext.legacyAppDataStore.data.first()
                } catch (t: Throwable) {
                    return@withTimeoutOrNull
                }
                prefs.edit().apply {
                    if (!prefs.contains(Keys.ALLOW_SAVED_CONTACTS)) {
                        legacy[LegacyKeys.ALLOW_SAVED_CONTACTS]?.let {
                            putBoolean(Keys.ALLOW_SAVED_CONTACTS, it)
                        }
                    }
                    if (!prefs.contains(Keys.DEFAULTS_INITIALIZED)) {
                        legacy[LegacyKeys.DEFAULTS_INITIALIZED]?.let {
                            putBoolean(Keys.DEFAULTS_INITIALIZED, it)
                        }
                    }
                }.apply()
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val LEGACY_MIGRATION_TIMEOUT_MS = 250L
    }
}
