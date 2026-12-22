package com.example.autocallblocker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.autocallblocker.domain.usecase.EnsureDefaultPrefixesUseCase
import com.example.autocallblocker.domain.usecase.ObserveAllowSavedContactsUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockedCallCountUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockingRulesUseCase
import com.example.autocallblocker.domain.usecase.SetAllowSavedContactsUseCase
import com.example.autocallblocker.platform.CallScreeningRoleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val ensureDefaultPrefixesUseCase: EnsureDefaultPrefixesUseCase,
    private val observeBlockingRulesUseCase: ObserveBlockingRulesUseCase,
    private val observeBlockedCallCountUseCase: ObserveBlockedCallCountUseCase,
    private val observeAllowSavedContactsUseCase: ObserveAllowSavedContactsUseCase,
    private val setAllowSavedContactsUseCase: SetAllowSavedContactsUseCase,
    private val roleManager: CallScreeningRoleManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ensureDefaultPrefixesUseCase()
            _uiState.update { it.copy(isInitializing = false) }
        }
        viewModelScope.launch {
            observeBlockingRulesUseCase().collect { rules ->
                _uiState.update { it.copy(activePrefixCount = rules.size) }
            }
        }
        viewModelScope.launch {
            observeBlockedCallCountUseCase().collect { count ->
                _uiState.update { it.copy(blockedCallCount = count) }
            }
        }
        viewModelScope.launch {
            observeAllowSavedContactsUseCase().collect { enabled ->
                _uiState.update { it.copy(allowSavedContacts = enabled) }
            }
        }
    }

    fun refreshStatus(hasContactsPermission: Boolean) {
        _uiState.update {
            it.copy(
                isRoleAvailable = roleManager.isRoleAvailable(),
                isRoleHeld = roleManager.isRoleHeld(),
                hasContactsPermission = hasContactsPermission
            )
        }
    }

    fun roleRequestIntent() = roleManager.createRequestIntent()

    fun setAllowSavedContacts(enabled: Boolean) {
        viewModelScope.launch {
            setAllowSavedContactsUseCase(enabled)
        }
    }

    companion object {
        fun factory(
            ensureDefaultPrefixesUseCase: EnsureDefaultPrefixesUseCase,
            observeBlockingRulesUseCase: ObserveBlockingRulesUseCase,
            observeBlockedCallCountUseCase: ObserveBlockedCallCountUseCase,
            observeAllowSavedContactsUseCase: ObserveAllowSavedContactsUseCase,
            setAllowSavedContactsUseCase: SetAllowSavedContactsUseCase,
            roleManager: CallScreeningRoleManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    ensureDefaultPrefixesUseCase,
                    observeBlockingRulesUseCase,
                    observeBlockedCallCountUseCase,
                    observeAllowSavedContactsUseCase,
                    setAllowSavedContactsUseCase,
                    roleManager
                ) as T
            }
        }
    }
}
