package com.expensetracker.presentation.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.domain.model.CategorySpending
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.domain.model.WeeklyData
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.SavingsGoalRepository
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.SpendingChallengeRepository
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
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository,
    private val goalRepository: SavingsGoalRepository,
    private val challengeRepository: SpendingChallengeRepository,
    private val smsRepository: SmsNotificationRepository,
    private val profileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeScreenState())
    val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val uid = userId
            if (uid.isEmpty()) return@launch

            val now = LocalDate.now()
            val monthStart = now.withDayOfMonth(1)
            val monthEnd = YearMonth.from(now).atEndOfMonth()

            combine(
                transactionRepository.observeAll(uid),
                goalRepository.observeAll(uid),
                challengeRepository.observeAll(uid),
                smsRepository.observePendingCount(uid),
                profileRepository.observe(uid)
            ) { transactions, goals, challenges, pendingCount, profile ->

                val monthTx = transactions.filter {
                    !it.date.toLocalDate().isBefore(monthStart) &&
                            !it.date.toLocalDate().isAfter(monthEnd)
                }
                val income =
                    monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense =
                    monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                val balance = income - expense
                val savings =
                    if (income > 0) ((income - expense) / income).toFloat().coerceIn(0f, 1f) else 0f

                // Top categories
                val catMap = monthTx.filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { (_, v) -> v.sumOf { it.amount } }
                val top = catMap.entries
                    .sortedByDescending { it.value }
                    .take(4)
                    .map { (cat, amt) ->
                        CategorySpending(
                            cat, amt, if (expense > 0) (amt / expense).toFloat() else 0f,
                            monthTx.count { it.category == cat })
                    }

                val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                val weekly = (6 downTo 0).map { daysAgo ->
                    val day = now.minusDays(daysAgo.toLong())
                    val dayTx = transactions.filter { it.date.toLocalDate() == day }
                    WeeklyData(
                        dayLabel = dayLabels[day.dayOfWeek.value - 1],
                        income = dayTx.filter { it.type == TransactionType.INCOME }
                            .sumOf { it.amount },
                        expense = dayTx.filter { it.type == TransactionType.EXPENSE }
                            .sumOf { it.amount }
                    )
                }

                HomeScreenState(
                    isLoading = false,
                    userName = profile?.name ?: authRepository.currentUser?.displayName ?: "",
                    currency = profile?.currencySymbol ?: "₹",
                    totalIncome = income,
                    totalExpense = expense,
                    totalBalance = balance,
                    savingsRate = savings,
                    recentTransactions = transactions.take(5),
                    weeklyData = weekly,
                    topCategories = top,
                    activeGoal = goals.firstOrNull { !it.isCompleted },
                    activeChallenge = challenges.firstOrNull { it.isActive },
                    pendingNotifications = pendingCount,
                    error = null
                )
            }.catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { state -> _uiState.value = state }
        }
    }
}