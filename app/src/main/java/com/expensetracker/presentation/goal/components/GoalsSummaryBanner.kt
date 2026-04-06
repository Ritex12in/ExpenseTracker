package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.presentation.components.LabeledProgressBar
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun GoalsSummaryBanner(goals: List<SavingsGoal>, currency: String) {
    val totalTarget = goals.sumOf { it.targetAmount }
    val totalSaved  = goals.sumOf { it.savedAmount }
    val overallProgress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat() else 0f

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TealGreen.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, TealGreen.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Saved", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$currency${"%,.0f".format(totalSaved)}",
                        style = MaterialTheme.typography.headlineMedium, color = TealGreen,
                        fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Target", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$currency${"%,.0f".format(totalTarget)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Spacer(Modifier.height(12.dp))
            LabeledProgressBar(progress = overallProgress, color = TealGreen)
            Spacer(Modifier.height(6.dp))
            Text("${(overallProgress * 100).toInt()}% of total goal reached",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}