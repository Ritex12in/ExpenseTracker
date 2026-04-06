package com.expensetracker.domain.model

import androidx.compose.ui.graphics.Color
import com.expensetracker.R
import com.expensetracker.presentation.ui.theme.CatBills
import com.expensetracker.presentation.ui.theme.CatEducation
import com.expensetracker.presentation.ui.theme.CatEntertainment
import com.expensetracker.presentation.ui.theme.CatFood
import com.expensetracker.presentation.ui.theme.CatHealth
import com.expensetracker.presentation.ui.theme.CatOther
import com.expensetracker.presentation.ui.theme.CatShopping
import com.expensetracker.presentation.ui.theme.CatTransport
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.VioletAccent

enum class Category(val label: String, val color: Color, val iconRes: Int) {
    FOOD("Food", CatFood, R.drawable.ic_food),
    TRANSPORT("Transport", CatTransport, R.drawable.ic_transport),
    SHOPPING("Shopping", CatShopping, R.drawable.ic_shopping),
    ENTERTAINMENT("Entertainment", CatEntertainment, R.drawable.ic_entertainment),
    HEALTH("Health", CatHealth, R.drawable.ic_health),
    BILLS("Bills", CatBills, R.drawable.ic_bills),
    EDUCATION("Education", CatEducation, R.drawable.ic_education),
    SALARY("Salary", TealGreen, R.drawable.ic_salary),
    FREELANCE("Freelance", VioletAccent, R.drawable.ic_freelance),
    OTHER("Other", CatOther, R.drawable.ic_category);

    companion object {
        fun fromName(name: String) = entries.firstOrNull { it.name == name } ?: OTHER
    }
}