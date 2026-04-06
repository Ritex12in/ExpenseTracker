package com.expensetracker.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.LabeledProgressBar
import com.expensetracker.presentation.home.viewmodel.HomeScreenState
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun SavingsRateCard(state: HomeScreenState) {
    AppCard(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Savings Rate", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "${(state.savingsRate * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = TealGreen, fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(10.dp))
        LabeledProgressBar(state.savingsRate, TealGreen)
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    if (state.savingsRate >= 0.2f) R.drawable.ic_completed
                    else R.drawable.ic_warning
                ),
                contentDescription = null,
                tint = if (state.savingsRate >= 0.2f) TealGreen else AmberYellow,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (state.savingsRate >= 0.2f) "Great savings this month!"
                else "Try to save at least 20%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}