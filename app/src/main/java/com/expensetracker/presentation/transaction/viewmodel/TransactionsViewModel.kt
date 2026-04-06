package com.expensetracker.presentation.transaction.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.TransactionRepository
import com.expensetracker.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository,
    private val profileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsScreenState())
    val uiState: StateFlow<TransactionsScreenState> = _uiState.asStateFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val uid = userId
            combine(
                transactionRepository.observeAll(uid),
                profileRepository.observe(uid)
            ) { transactions, profile ->
                val filtered = applyFilters(
                    transactions,
                    _uiState.value.searchQuery,
                    _uiState.value.selectedFilter,
                    _uiState.value.selectedCategory,
                    _uiState.value.selectedDateRange
                )
                _uiState.value.copy(
                    isLoading = false,
                    transactions = transactions,
                    filteredTransactions = filtered,
                    currency = profile?.currencySymbol ?: "₹"
                )
            }
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { _uiState.value = it }
        }
    }

    fun onSearch(query: String) {
        _uiState.update { state ->
            val filtered = applyFilters(
                state.transactions, query, state.selectedFilter,
                state.selectedCategory, state.selectedDateRange
            )
            state.copy(searchQuery = query, filteredTransactions = filtered)
        }
    }

    fun onFilterType(type: TransactionFilter) {
        _uiState.update { state ->
            val filtered = applyFilters(
                state.transactions, state.searchQuery, type,
                state.selectedCategory, state.selectedDateRange
            )
            state.copy(selectedFilter = type, filteredTransactions = filtered)
        }
    }

    fun onFilterCategory(cat: Category?) {
        _uiState.update { state ->
            val filtered = applyFilters(
                state.transactions, state.searchQuery, state.selectedFilter,
                cat, state.selectedDateRange
            )
            state.copy(selectedCategory = cat, filteredTransactions = filtered)
        }
    }

    fun onFilterDate(range: DateRange) {
        _uiState.update { state ->
            val filtered = applyFilters(
                state.transactions, state.searchQuery, state.selectedFilter,
                state.selectedCategory, range
            )
            state.copy(selectedDateRange = range, filteredTransactions = filtered)
        }
    }

    fun delete(id: String) {
        viewModelScope.launch { transactionRepository.delete(id, userId) }
    }

    private fun applyFilters(
        all: List<Transaction>,
        query: String,
        type: TransactionFilter,
        cat: Category?,
        range: DateRange
    ): List<Transaction> {
        val now = LocalDate.now()
        val from = when (range) {
            DateRange.TODAY -> now
            DateRange.THIS_WEEK -> now.minusDays(now.dayOfWeek.value.toLong() - 1)
            DateRange.THIS_MONTH -> now.withDayOfMonth(1)
            DateRange.LAST_MONTH -> now.minusMonths(1).withDayOfMonth(1)
            DateRange.CUSTOM -> LocalDate.MIN
        }
        val to = when (range) {
            DateRange.LAST_MONTH -> now.minusMonths(1).let {
                java.time.YearMonth.from(it).atEndOfMonth()
            }

            else -> now
        }
        return all.filter { tx ->
            val d = tx.date.toLocalDate()
            (range == DateRange.CUSTOM || (!d.isBefore(from) && !d.isAfter(to))) &&
                    (type == TransactionFilter.ALL || tx.type.name == type.name) &&
                    (cat == null || tx.category == cat) &&
                    (query.isEmpty() || tx.title.contains(query, ignoreCase = true) ||
                            tx.category.label.contains(query, ignoreCase = true))
        }
    }
}