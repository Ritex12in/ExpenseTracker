package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.core.constant.Constants.goalIcons
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun GoalIconRow(selected: Int, onSelect: (Int) -> Unit) {
    Text(
        "Icon", style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        goalIcons.forEach { res ->
            val isSelected = res == selected
            Surface(
                onClick = { onSelect(res) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) TealGreen.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surfaceVariant,
                border = if (isSelected) BorderStroke(2.dp, TealGreen) else null
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(res),
                    contentDescription = null,
                    tint = if (isSelected) TealGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(24.dp)
                )
            }
        }
    }
}