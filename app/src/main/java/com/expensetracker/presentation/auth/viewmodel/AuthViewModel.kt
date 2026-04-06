package com.expensetracker.presentation.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean?> = authRepository.observeAuthState()
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val appResult = authRepository.signInWithEmail(email, password)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        user = appResult.data
                    )
                }

                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = appResult.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val appResult = authRepository.signUpWithEmail(email, password, name)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        user = appResult.data
                    )
                }

                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = appResult.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val appResult = authRepository.sendPasswordResetEmail(email)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        passwordResetSent = true
                    )
                }

                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = appResult.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }
}