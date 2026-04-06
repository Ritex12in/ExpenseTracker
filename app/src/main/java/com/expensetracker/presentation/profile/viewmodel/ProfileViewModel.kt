package com.expensetracker.presentation.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.UserProfile
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.UserProfileRepository
import com.expensetracker.domain.usecase.ExportTransactionsCsvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: UserProfileRepository,
    private val exportTransactionsCsvUseCase: ExportTransactionsCsvUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileScreenState())
    val uiState: StateFlow<ProfileScreenState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProfileUiEvent>()
    val events: SharedFlow<ProfileUiEvent> = _events.asSharedFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            profileRepository.observe(userId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { profile ->
                    val p = profile ?: UserProfile(
                        userId = userId,
                        name = authRepository.currentUser?.displayName ?: "",
                        email = authRepository.currentUser?.email ?: "",
                        avatarUrl = authRepository.currentUser?.photoUrl,
                        currency = "INR",
                        currencySymbol = "₹",
                        isDarkMode = true,
                        isBiometricEnabled = false,
                        isCloudSyncEnabled = false,
                        monthlyBudget = 0.0
                    )
                    if (profile == null) profileRepository.save(p)
                    _uiState.update { it.copy(isLoading = false, profile = p) }
                }
        }
    }

    fun toggleDarkMode(value: Boolean) = updateProfile { it.copy(isDarkMode = value) }
    fun toggleBiometric(value: Boolean) = updateProfile { it.copy(isBiometricEnabled = value) }

    fun setMonthlyBudget(amount: Double) = updateProfile { it.copy(monthlyBudget = amount) }


    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }

    fun exportTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }

            val result = exportTransactionsCsvUseCase(userId)

            result.onSuccess { csv ->
                _events.emit(ProfileUiEvent.ShareCsv(csv))
            }.onFailure { error ->
                _events.emit(ProfileUiEvent.ShowMessage(error.message ?: "Export failed"))
            }

            _uiState.update { it.copy(isExporting = false) }
        }
    }

    private fun updateProfile(update: (UserProfile) -> UserProfile) {
        val current = _uiState.value.profile ?: return
        val updated = update(current)
        viewModelScope.launch { profileRepository.save(updated) }
        _uiState.update { it.copy(profile = updated) }
    }
}