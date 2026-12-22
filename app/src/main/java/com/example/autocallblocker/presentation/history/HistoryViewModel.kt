package com.example.autocallblocker.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.autocallblocker.domain.usecase.ClearBlockedHistoryUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockedCallsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val observeBlockedCallsUseCase: ObserveBlockedCallsUseCase,
    private val clearBlockedHistoryUseCase: ClearBlockedHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeBlockedCallsUseCase(500).collect { records ->
                _uiState.update { it.copy(records = records, isLoading = false) }
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            clearBlockedHistoryUseCase()
        }
    }

    companion object {
        fun factory(
            observeBlockedCallsUseCase: ObserveBlockedCallsUseCase,
            clearBlockedHistoryUseCase: ClearBlockedHistoryUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HistoryViewModel(
                    observeBlockedCallsUseCase,
                    clearBlockedHistoryUseCase
                ) as T
            }
        }
    }
}
