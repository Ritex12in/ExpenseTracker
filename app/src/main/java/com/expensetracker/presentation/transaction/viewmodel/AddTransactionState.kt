package com.expensetracker.presentation.transaction.viewmodel

import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.TransactionType
import java.time.LocalDate

data class AddTransactionState(
    val amount: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val selectedCategory: Category = Category.OTHER,
    val title: String = "",
    val note: String = "",
    val selectedDate: LocalDate = LocalDate.now(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false,
    val editingTransactionId: String? = null
)