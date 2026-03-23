package com.expensetracker.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.usecase.GetPendingNotificationsUseCase
import com.expensetracker.domain.usecase.ProcessSmsNotificationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<SmsNotification> = emptyList(),
    val pendingCount: Int = 0,
    val errorMessage: String? = null
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val getPendingNotificationsUseCase: GetPendingNotificationsUseCase,
    private val processUseCase: ProcessSmsNotificationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    val pendingCount: StateFlow<Int> = getPendingNotificationsUseCase.getPendingCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            combine(
                getPendingNotificationsUseCase.getAllNotifications(),
                getPendingNotificationsUseCase.getPendingCount()
            ) { notifications, count ->
                NotificationsUiState(
                    isLoading = false,
                    notifications = notifications,
                    pendingCount = count
                )
            }
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun confirmTransaction(notificationId: Long) {
        viewModelScope.launch {
            processUseCase.confirmTransaction(notificationId)
        }
    }

    fun dismissTransaction(notificationId: Long) {
        viewModelScope.launch {
            processUseCase.dismissTransaction(notificationId)
        }
    }
}
