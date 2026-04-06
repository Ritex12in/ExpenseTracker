package com.expensetracker.presentation.auth.viewmodel

import com.expensetracker.domain.model.AuthUser

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: AuthUser? = null,
    val error: String? = null,
    val passwordResetSent: Boolean = false
)