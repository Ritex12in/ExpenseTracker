package com.expensetracker.presentation.insight.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.CategorySpending
import com.expensetracker.domain.model.MonthlyData
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.domain.model.WeeklyData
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
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository,
    private val profileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsScreenState())
    val uiState: StateFlow<InsightsScreenState> = _uiState.asStateFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        load()
    }

    fun selectPeriod(period: InsightsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val uid = userId
            val period = _uiState.value.selectedPeriod
            val now = LocalDate.now()

            val (from, to) = when (period) {
                InsightsPeriod.THIS_WEEK -> now.minusDays(now.dayOfWeek.value.toLong() - 1) to now
                InsightsPeriod.THIS_MONTH -> now.withDayOfMonth(1) to YearMonth.from(now)
                    .atEndOfMonth()

                InsightsPeriod.LAST_MONTH -> now.minusMonths(1).withDayOfMonth(1) to
                        YearMonth.from(now.minusMonths(1)).atEndOfMonth()

                InsightsPeriod.LAST_3_MONTHS -> now.minusMonths(3).withDayOfMonth(1) to now
                InsightsPeriod.THIS_YEAR -> now.withDayOfYear(1) to now
            }

            val (prevFrom, prevTo) = when (period) {
                InsightsPeriod.THIS_WEEK -> from.minusWeeks(1) to from.minusDays(1)
                InsightsPeriod.THIS_MONTH -> from.minusMonths(1) to to.minusMonths(1)
                else -> from.minusMonths(1) to from.minusDays(1)
            }

            combine(
                transactionRepository.observeByDateRange(uid, from, to),
                profileRepository.observe(uid)
            ) { transactions, profile ->
                val income =
                    transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense =
                    transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                val days =
                    java.time.temporal.ChronoUnit.DAYS.between(from, to).toInt().coerceAtLeast(1)

                val catBreakdown = transactions.filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { (_, v) -> v.sumOf { it.amount } }
                    .entries
                    .sortedByDescending { it.value }
                    .map { (cat, amt) ->
                        CategorySpending(
                            cat, amt, if (expense > 0) (amt / expense).toFloat() else 0f,
                            transactions.count { it.category == cat })
                    }

                val topMerchant = transactions.filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.title }
                    .maxByOrNull { (_, v) -> v.size }?.key ?: ""

                val biggest = transactions.filter { it.type == TransactionType.EXPENSE }
                    .maxByOrNull { it.amount }

                // Weekly trend (last 7 days within range)
                val weekly = (6 downTo 0).map { daysAgo ->
                    val day = now.minusDays(daysAgo.toLong())
                    val dayTx = transactions.filter { it.date.toLocalDate() == day }
                    WeeklyData(
                        listOf(
                            "Mon",
                            "Tue",
                            "Wed",
                            "Thu",
                            "Fri",
                            "Sat",
                            "Sun"
                        )[day.dayOfWeek.value - 1],
                        dayTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        dayTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    )
                }

                // Monthly trend (last 6 months)
                val monthly = (5 downTo 0).map { monthsAgo ->
                    val ym = YearMonth.from(now.minusMonths(monthsAgo.toLong()))
                    val mTx = transactions.filter {
                        YearMonth.from(it.date.toLocalDate()) == ym
                    }
                    MonthlyData(
                        ym.month.name.take(3).lowercase()
                        .replaceFirstChar { it.uppercase() },
                        mTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        mTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount })
                }

                InsightsScreenState(
                    isLoading = false,
                    selectedPeriod = period,
                    totalIncome = income,
                    totalExpense = expense,
                    netSavings = income - expense,
                    avgDailySpend = expense / days,
                    topMerchant = topMerchant,
                    comparedToLastPeriod = 0.0,
                    categoryBreakdown = catBreakdown,
                    weeklyTrend = weekly,
                    monthlyTrend = monthly,
                    biggestExpense = biggest,
                    currency = profile?.currencySymbol ?: "₹"
                )
            }
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { state ->
                    val prevExpense =
                        transactionRepository.getTotalExpense(userId, prevFrom, prevTo)
                    val change = if (prevExpense > 0)
                        ((state.totalExpense - prevExpense) / prevExpense) * 100
                    else 0.0
                    _uiState.value = state.copy(comparedToLastPeriod = change)
                }
        }
    }
}