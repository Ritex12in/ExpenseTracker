package com.expensetracker.presentation.notification.viewmodel

import com.expensetracker.domain.model.SmsNotification

data class NotificationsScreenState(
    val isLoading: Boolean = true,
    val pendingSmsAlerts: List<SmsNotification> = emptyList(),
    val dismissedCount: Int = 0,
    val error: String? = null
)