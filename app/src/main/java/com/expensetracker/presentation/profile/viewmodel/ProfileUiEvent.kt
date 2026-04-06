package com.expensetracker.presentation.profile.viewmodel

sealed class ProfileUiEvent {
    data class ShareCsv(val content: String) : ProfileUiEvent()
    data class ShowMessage(val message: String) : ProfileUiEvent()
}