package com.expensetracker.presentation.transaction.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionState())
    val uiState: StateFlow<AddTransactionState> = _uiState.asStateFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    fun loadForEdit(id: String) {
        viewModelScope.launch {
            val tx = transactionRepository.getById(id) ?: return@launch
            _uiState.value = AddTransactionState(
                amount = tx.amount.toLong().toString(),
                selectedType = tx.type,
                selectedCategory = tx.category,
                title = tx.title,
                note = tx.note,
                selectedDate = tx.date.toLocalDate(),
                isEditMode = true,
                editingTransactionId = id
            )
        }
    }

    fun prefillFromSms(
        amount: Double,
        merchant: String,
        category: Category,
        type: TransactionType
    ) {
        _uiState.update {
            it.copy(
                amount = amount.toLong().toString(),
                selectedType = type,
                selectedCategory = category,
                title = merchant
            )
        }
    }

    fun onAmount(v: String) {
        _uiState.update { it.copy(amount = v, error = null) }
    }

    fun onType(v: TransactionType) {
        _uiState.update { it.copy(selectedType = v) }
    }

    fun onCategory(v: Category) {
        _uiState.update { it.copy(selectedCategory = v) }
    }

    fun onTitle(v: String) {
        _uiState.update { it.copy(title = v) }
    }

    fun onNote(v: String) {
        _uiState.update { it.copy(note = v) }
    }

    fun onDate(v: LocalDate) {
        _uiState.update { it.copy(selectedDate = v) }
    }

    fun save() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(error = "Enter a valid amount") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val tx = Transaction(
                id = state.editingTransactionId ?: UUID.randomUUID().toString(),
                userId = userId,
                amount = amount,
                type = state.selectedType,
                category = state.selectedCategory,
                title = state.title.trim(),
                note = state.note.trim(),
                date = state.selectedDate.atTime(LocalDateTime.now().toLocalTime()),
                isFromSms = false
            )
            when (val result = transactionRepository.save(tx)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSaved = true
                    )
                }

                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = result.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun resetSaved() {
        _uiState.update { it.copy(isSaved = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}