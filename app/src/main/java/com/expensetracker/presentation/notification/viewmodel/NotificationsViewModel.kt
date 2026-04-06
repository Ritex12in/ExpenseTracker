package com.expensetracker.presentation.notification.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.data.mapper.toTransaction
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val smsRepository: SmsNotificationRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsScreenState())
    val uiState: StateFlow<NotificationsScreenState> = _uiState.asStateFlow()

    val pendingCount: StateFlow<Int> = smsRepository
        .observePendingCount(authRepository.currentUser?.uid ?: "")
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        viewModelScope.launch {
            smsRepository.observePending(userId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingSmsAlerts = list
                        )
                    }
                }
        }
    }

    fun saveTransaction(alert: SmsNotification){
        viewModelScope.launch {
            transactionRepository.save(alert.toTransaction())
            smsRepository.dismiss(alert.id)
        }
    }

    fun dismiss(id: String) {
        viewModelScope.launch {
            smsRepository.dismiss(id)
            _uiState.update { it.copy(dismissedCount = it.dismissedCount + 1) }
        }
    }

    fun dismissAll() {
        viewModelScope.launch {
            smsRepository.dismissAll(userId)
            _uiState.update { it.copy(dismissedCount = it.dismissedCount + it.pendingSmsAlerts.size) }
        }
    }
}