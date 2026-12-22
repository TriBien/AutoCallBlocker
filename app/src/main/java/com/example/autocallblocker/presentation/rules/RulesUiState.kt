package com.example.autocallblocker.presentation.rules

import com.example.autocallblocker.domain.model.BlockingRule

data class RulesUiState(
    val rules: List<BlockingRule> = emptyList(),
    val input: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = true
)
