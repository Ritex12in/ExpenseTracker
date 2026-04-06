package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.expensetracker.core.constant.Constants.goalColors
import com.expensetracker.core.utils.toColor

@Composable
fun GoalColorRow(selected: String, onSelect: (String) -> Unit) {
    Text(
        "Color", style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        goalColors.forEach { hex ->
            val color = hex.toColor()
            val isSelected = hex == selected
            Box(
                modifier = Modifier
                    .size(if (isSelected) 38.dp else 32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}