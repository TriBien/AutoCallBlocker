package com.example.autocallblocker.presentation.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.autocallblocker.domain.repository.AddPrefixResult
import com.example.autocallblocker.domain.usecase.AddBlockingPrefixUseCase
import com.example.autocallblocker.domain.usecase.ObserveBlockingRulesUseCase
import com.example.autocallblocker.domain.usecase.RemoveBlockingPrefixUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RulesViewModel(
    private val observeBlockingRulesUseCase: ObserveBlockingRulesUseCase,
    private val addBlockingPrefixUseCase: AddBlockingPrefixUseCase,
    private val removeBlockingPrefixUseCase: RemoveBlockingPrefixUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RulesUiState())
    val uiState: StateFlow<RulesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeBlockingRulesUseCase().collect { rules ->
                _uiState.update { it.copy(rules = rules, isLoading = false) }
            }
        }
    }

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(input = value, errorMessage = null, successMessage = null) }
    }

    fun addPrefix() {
        val input = _uiState.value.input
        viewModelScope.launch {
            when (addBlockingPrefixUseCase(input)) {
                AddPrefixResult.Success -> _uiState.update {
                    it.copy(input = "", errorMessage = null, successMessage = "added")
                }
                AddPrefixResult.Invalid -> _uiState.update {
                    it.copy(errorMessage = "invalid", successMessage = null)
                }
                AddPrefixResult.Duplicate -> _uiState.update {
                    it.copy(errorMessage = "duplicate", successMessage = null)
                }
            }
        }
    }

    fun removePrefix(prefix: String) {
        viewModelScope.launch {
            removeBlockingPrefixUseCase(prefix)
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(
            observeBlockingRulesUseCase: ObserveBlockingRulesUseCase,
            addBlockingPrefixUseCase: AddBlockingPrefixUseCase,
            removeBlockingPrefixUseCase: RemoveBlockingPrefixUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RulesViewModel(
                    observeBlockingRulesUseCase,
                    addBlockingPrefixUseCase,
                    removeBlockingPrefixUseCase
                ) as T
            }
        }
    }
}
