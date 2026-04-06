package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.presentation.components.EmptyState
import com.expensetracker.presentation.components.ShimmerBox
import com.expensetracker.presentation.ui.theme.NavyBlack
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun GoalsList(
    goals: List<SavingsGoal>,
    currency: String,
    isLoading: Boolean,
    onGoalClick: (SavingsGoal) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onAddGoal: () -> Unit
) {
    if (isLoading) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(120.dp)) } }
        return
    }

    if (goals.isEmpty()) {
        EmptyState(
            iconRes  = R.drawable.outline_savings_24,
            title = "No savings goals",
            subtitle = "Set a goal and start saving towards it",
            action = {
                Button(
                    onClick = onAddGoal,
                    colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                ) { Text("Create Goal", color = NavyBlack) }
            }
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary card
        item {
            GoalsSummaryBanner(goals = goals, currency = currency)
        }
        // Completed goals section
        val completed = goals.filter { it.isCompleted }
        val active = goals.filter { !it.isCompleted }

        if (active.isNotEmpty()) {
            item {
                Text("Active", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(active) { goal ->
                GoalCard(goal = goal, currency = currency, onClick = { onGoalClick(goal) },
                    onDelete = { onDeleteGoal(goal.id) })
            }
        }
        if (completed.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Completed", style = MaterialTheme.typography.labelLarge, color = TealGreen)
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_completed),
                        contentDescription = null,
                        tint = TealGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            items(completed) { goal ->
                GoalCard(goal = goal, currency = currency, onClick = { onGoalClick(goal) },
                    onDelete = { onDeleteGoal(goal.id) })
            }
        }
    }
}