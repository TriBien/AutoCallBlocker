package com.example.autocallblocker.di

import android.content.Context
import com.example.autocallblocker.data.database.AppDatabase
import com.example.autocallblocker.data.datastore.AppPreferences
import com.example.autocallblocker.data.repository.AppSettingsRepositoryImpl
import com.example.autocallblocker.data.repository.BlockedCallRepositoryImpl
import com.example.autocallblocker.data.repository.BlockingRuleRepositoryImpl
import com.example.autocallblocker.domain.repository.AppSettingsRepository
import com.example.autocallblocker.domain.repository.BlockedCallRepository
import com.example.autocallblocker.domain.repository.BlockingRuleRepository
import com.example.autocallblocker.domain.usecase.AddBlockedCallUseCase
import com.example.autocallblocker.domain.usecase.AddBlockingPrefixUseCase
import com.example.autocallblocker.domain.usecase.ClearBlockedHistoryUseCase
import com.example.autocallblocker.domain.usecase.EnsureDefaultPrefixesUseCase
import com.example.autocallblocker.domain.usecase.ObserveAllowSavedContactsUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockedCallCountUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockedCallsUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockingRulesUseCase
import com.example.autocallblocker.domain.usecase.RemoveBlockingPrefixUseCase
import com.example.autocallblocker.domain.usecase.SetAllowSavedContactsUseCase
import com.example.autocallblocker.platform.CallScreeningRoleManager
import com.example.autocallblocker.platform.ContactLookup

/**
 * Simple service locator for app-wide singletons.
 * Hilt is not required for this small app; this keeps dependencies explicit and testable.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    private val preferences = AppPreferences(appContext)

    val blockingRuleRepository: BlockingRuleRepository =
        BlockingRuleRepositoryImpl(database.blockingRuleDao(), preferences)

    val blockedCallRepository: BlockedCallRepository =
        BlockedCallRepositoryImpl(database.blockedCallDao())

    val appSettingsRepository: AppSettingsRepository =
        AppSettingsRepositoryImpl(preferences)

    val callScreeningRoleManager = CallScreeningRoleManager(appContext)
    val contactLookup = ContactLookup(appContext)

    val observeBlockingRulesUseCase = ObserveBlockingRulesUseCase(blockingRuleRepository)
    val addBlockingPrefixUseCase = AddBlockingPrefixUseCase(blockingRuleRepository)
    val removeBlockingPrefixUseCase = RemoveBlockingPrefixUseCase(blockingRuleRepository)
    val ensureDefaultPrefixesUseCase = EnsureDefaultPrefixesUseCase(blockingRuleRepository)

    val observeBlockedCallsUseCase = ObserveBlockedCallsUseCase(blockedCallRepository)
    val observeBlockedCallCountUseCase = ObserveBlockedCallCountUseCase(blockedCallRepository)
    val addBlockedCallUseCase = AddBlockedCallUseCase(blockedCallRepository)
    val clearBlockedHistoryUseCase = ClearBlockedHistoryUseCase(blockedCallRepository)

    val observeAllowSavedContactsUseCase = ObserveAllowSavedContactsUseCase(appSettingsRepository)
    val setAllowSavedContactsUseCase = SetAllowSavedContactsUseCase(appSettingsRepository)
}
