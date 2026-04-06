package com.expensetracker.presentation.profile.viewmodel

import com.expensetracker.domain.model.UserProfile

data class ProfileScreenState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val isSaving: Boolean = false,
    val showCurrencyPicker: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.IDLE,
    val isExporting: Boolean = false,
    val error: String? = null
)
