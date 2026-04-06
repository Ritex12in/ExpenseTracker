package com.expensetracker.presentation.transaction.viewmodel

import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.Transaction

data class TransactionsScreenState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val currency: String = "₹",
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val selectedCategory: Category? = null,
    val selectedDateRange: DateRange = DateRange.THIS_MONTH,
    val error: String? = null
)