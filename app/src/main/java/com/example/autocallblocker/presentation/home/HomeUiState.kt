package com.example.autocallblocker.presentation.home

data class HomeUiState(
    val isRoleAvailable: Boolean = false,
    val isRoleHeld: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val activePrefixCount: Int = 0,
    val blockedCallCount: Int = 0,
    val allowSavedContacts: Boolean = true,
    val isInitializing: Boolean = true
)
