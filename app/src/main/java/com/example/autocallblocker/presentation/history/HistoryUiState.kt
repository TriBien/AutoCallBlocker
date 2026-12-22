package com.example.autocallblocker.presentation.history

import com.example.autocallblocker.domain.model.BlockedCall

data class HistoryUiState(
    val records: List<BlockedCall> = emptyList(),
    val isLoading: Boolean = true
)
