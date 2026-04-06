package com.expensetracker.presentation.transaction.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TransactionDateHeader(
    date: LocalDate,
    totalExpense: Double,
    totalIncome: Double,
    currency: String
) {
    val today = LocalDate.now()
    val label = when (date) {
        today              -> "Today"
        today.minusDays(1) -> "Yesterday"
        else               -> date.format(DateTimeFormatter.ofPattern("dd MMM, yyyy"))
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (totalIncome > 0) {
                Text("+$currency${"%,.0f".format(totalIncome)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TealGreen, fontWeight = FontWeight.SemiBold)
            }
            if (totalExpense > 0) {
                Text("-$currency${"%,.0f".format(totalExpense)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoralRed, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}