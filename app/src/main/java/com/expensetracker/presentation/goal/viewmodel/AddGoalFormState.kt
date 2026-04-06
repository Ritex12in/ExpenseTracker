package com.expensetracker.presentation.goal.viewmodel

import com.expensetracker.R
import java.time.LocalDate

data class AddGoalFormState(
    val title: String = "",
    val targetAmount: String = "",
    val savedAmount: String = "0",
    val deadline: LocalDate? = null,
    val iconRes: Int = R.drawable.ic_default,
    val colorHex: String = "#00C896",
    val isSaving: Boolean = false,
    val error: String? = null
)