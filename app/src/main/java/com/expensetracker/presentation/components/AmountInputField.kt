package com.expensetracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun AmountInputField(
    modifier: Modifier = Modifier,
    value: String,
    currency: String = "₹",
    isExpense: Boolean = true
) {
    val accentColor = if (isExpense) CoralRed else TealGreen

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = currency,
                style = MaterialTheme.typography.displayMedium,
                color = accentColor.copy(alpha = 0.6f)
            )
            if (value.isEmpty()) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayLarge,
                    color = accentColor
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            thickness = 2.dp,
            color = accentColor.copy(alpha = 0.4f)
        )
    }
}