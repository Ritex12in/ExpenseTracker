package com.expensetracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.Category

@Composable
fun CategoryPill(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) category.color else category.color.copy(alpha = 0.12f)
    val contentColor = if (isSelected) Color.White else category.color

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier =
                Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = category.iconRes),
                contentDescription = category.label,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}