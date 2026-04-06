package com.expensetracker.presentation.insight.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.components.LegendDot
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun ChartLegendRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot("Income",  TealGreen)
        LegendDot("Expense", CoralRed)
    }
}