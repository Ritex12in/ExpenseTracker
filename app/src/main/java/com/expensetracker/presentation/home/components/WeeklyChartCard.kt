package com.expensetracker.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.LegendDot
import com.expensetracker.presentation.components.SimpleBarChart
import com.expensetracker.presentation.home.viewmodel.HomeScreenState
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun WeeklyChartCard(state: HomeScreenState) {
    AppCard(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Income vs Expenses",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                Text("Mon – Sun",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot("Income",  TealGreen)
                LegendDot("Expense", CoralRed)
            }
        }
        SimpleBarChart(
            data = state.weeklyData,
            modifier = Modifier.fillMaxWidth().height(90.dp)
        )
    }
}