package com.expensetracker.presentation.goal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.core.utils.toColor
import com.expensetracker.core.utils.toHex
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.SavingsGoalRepository
import com.expensetracker.domain.repository.SpendingChallengeRepository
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
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val goalRepository: SavingsGoalRepository,
    private val challengeRepository: SpendingChallengeRepository,
    private val profileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsScreenState())
    val uiState: StateFlow<GoalsScreenState> = _uiState.asStateFlow()

    private val _goalForm = MutableStateFlow(AddGoalFormState())
    val goalForm: StateFlow<AddGoalFormState> = _goalForm.asStateFlow()

    private val _challengeForm = MutableStateFlow(AddChallengeFormState())
    val challengeForm: StateFlow<AddChallengeFormState> = _challengeForm.asStateFlow()

    private val userId get() = authRepository.currentUser?.uid ?: ""

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val uid = userId
            combine(
                goalRepository.observeAll(uid),
                challengeRepository.observeAll(uid),
                profileRepository.observe(uid)
            ) { goals, challenges, profile ->
                _uiState.value.copy(
                    isLoading = false,
                    goals = goals,
                    challenges = challenges,
                    currency = profile?.currencySymbol ?: "₹"
                )
            }
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { _uiState.value = it }
        }
    }

    fun showAddGoalSheet(goal: SavingsGoal? = null) {
        _goalForm.value = if (goal != null) {
            AddGoalFormState(
                title = goal.title,
                targetAmount = goal.targetAmount.toLong().toString(),
                savedAmount = goal.savedAmount.toLong().toString(),
                deadline = goal.deadline,
                iconRes = goal.iconRes,
                colorHex = goal.color.toHex()
            )
        } else AddGoalFormState()
        _uiState.update { it.copy(showAddGoalSheet = true, editingGoal = goal) }
    }

    fun hideGoalSheet() {
        _uiState.update { it.copy(showAddGoalSheet = false, editingGoal = null) }
    }

    fun onGoalTitle(v: String) {
        _goalForm.update { it.copy(title = v, error = null) }
    }

    fun onGoalTarget(v: String) {
        _goalForm.update { it.copy(targetAmount = v, error = null) }
    }

    fun onGoalSaved(v: String) {
        _goalForm.update { it.copy(savedAmount = v) }
    }

    fun onGoalDeadline(v: LocalDate?) {
        _goalForm.update { it.copy(deadline = v) }
    }

    fun onGoalIcon(v: Int) {
        _goalForm.update { it.copy(iconRes = v) }
    }

    fun onGoalColor(v: String) {
        _goalForm.update { it.copy(colorHex = v) }
    }

    fun saveGoal() {
        val form = _goalForm.value
        val target = form.targetAmount.toDoubleOrNull()
        val saved = form.savedAmount.toDoubleOrNull() ?: 0.0
        if (form.title.isBlank()) {
            _goalForm.update { it.copy(error = "Enter a title") }; return
        }
        if (target == null || target <= 0) {
            _goalForm.update { it.copy(error = "Enter a valid target") }; return
        }

        viewModelScope.launch {
            _goalForm.update { it.copy(isSaving = true) }
            val editId = _uiState.value.editingGoal?.id
            val goal = SavingsGoal(
                id = editId ?: UUID.randomUUID().toString(),
                userId = userId,
                title = form.title.trim(),
                targetAmount = target,
                savedAmount = saved,
                deadline = form.deadline,
                iconRes = form.iconRes,
                color = form.colorHex.toColor()
            )
            when (val result = goalRepository.save(goal)) {
                is AppResult.Success -> {
                    _goalForm.update { it.copy(isSaving = false) }
                    hideGoalSheet()
                }

                is AppResult.Error -> _goalForm.update {
                    it.copy(
                        isSaving = false,
                        error = result.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch { goalRepository.delete(id, userId) }
    }

    fun showAddChallengeSheet(challenge: SpendingChallenge? = null) {
        _challengeForm.value = if (challenge != null) {
            AddChallengeFormState(
                title = challenge.title,
                description = challenge.description,
                limitAmount = challenge.limitAmount.toLong().toString(),
                amountSpent = challenge.spentAmount.toLong().toString(),
                category = challenge.category,
                durationDays = challenge.daysLeft.coerceAtLeast(1)
            )
        } else AddChallengeFormState()
        _uiState.update { it.copy(showAddChallengeSheet = true, editingChallenge = challenge) }
    }

    fun hideChallengeSheet() {
        _uiState.update { it.copy(showAddChallengeSheet = false, editingChallenge = null) }
    }

    fun onChallengeTitle(v: String) {
        _challengeForm.update { it.copy(title = v, error = null) }
    }

    fun onChallengeDesc(v: String) {
        _challengeForm.update { it.copy(description = v) }
    }

    fun onChallengeLimit(v: String) {
        _challengeForm.update { it.copy(limitAmount = v, error = null) }
    }

    fun onChallengeAmount(v: String) {
        _challengeForm.update { it.copy(amountSpent = v) }
    }

    fun onChallengeCategory(v: Category?) {
        _challengeForm.update { it.copy(category = v) }
    }

    fun onChallengeDuration(v: Int) {
        _challengeForm.update { it.copy(durationDays = v) }
    }

    fun saveChallenge() {
        val form = _challengeForm.value
        val limit = form.limitAmount.toDoubleOrNull()
        val amountSpent = form.amountSpent.toDoubleOrNull() ?: 0.0
        if (form.title.isBlank()) {
            _challengeForm.update { it.copy(error = "Enter a title") }; return
        }
        if (limit == null || limit <= 0) {
            _challengeForm.update { it.copy(error = "Enter a valid limit") }; return
        }

        viewModelScope.launch {
            _challengeForm.update { it.copy(isSaving = true) }
            val editId = _uiState.value.editingChallenge?.id
            val now = LocalDate.now()
            val challenge = SpendingChallenge(
                id = editId ?: UUID.randomUUID().toString(),
                userId = userId,
                title = form.title.trim(),
                description = form.description.trim(),
                limitAmount = limit,
                spentAmount = amountSpent,
                category = form.category,
                startDate = now,
                endDate = now.plusDays(form.durationDays.toLong()),
                streakDays = _uiState.value.editingChallenge?.streakDays ?: 0,
                isActive = true
            )
            when (val result = challengeRepository.save(challenge)) {
                is AppResult.Success -> {
                    _challengeForm.update { it.copy(isSaving = false) }
                    hideChallengeSheet()
                }

                is AppResult.Error -> _challengeForm.update {
                    it.copy(
                        isSaving = false,
                        error = result.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteChallenge(id: String) {
        viewModelScope.launch { challengeRepository.delete(id, userId) }
    }
}
