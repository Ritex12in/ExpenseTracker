package com.expensetracker.presentation.insight.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.presentation.insight.viewmodel.InsightsScreenState
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.VioletAccent

@Composable
fun OverviewKpiRow(state: InsightsScreenState, currency: String) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KpiCard("Income",  "$currency${"%,.0f".format(state.totalIncome)}",
            TealGreen,    R.drawable.ic_income,  Modifier.weight(1f))
        KpiCard("Expense", "$currency${"%,.0f".format(state.totalExpense)}",
            CoralRed,     R.drawable.ic_expense, Modifier.weight(1f))
        KpiCard("Savings", "$currency${"%,.0f".format(state.netSavings)}",
            VioletAccent, R.drawable.outline_savings_24, Modifier.weight(1f))
    }
}