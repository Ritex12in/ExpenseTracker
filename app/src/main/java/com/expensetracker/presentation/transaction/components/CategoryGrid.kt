package com.expensetracker.presentation.transaction.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.presentation.ui.theme.NavyBlack

@Composable
fun CategoryGrid(
    selectedCategory: Category,
    transactionType: TransactionType,
    onSelect: (Category) -> Unit
) {
    val relevantCategories = Category.entries.filter { cat ->
        when (transactionType) {
            TransactionType.INCOME  -> cat in listOf(Category.SALARY, Category.FREELANCE, Category.OTHER)
            TransactionType.EXPENSE -> cat !in listOf(Category.SALARY, Category.FREELANCE)
        }
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement   = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        relevantCategories.forEach { cat ->
            val isSelected = cat == selectedCategory
            Surface(
                onClick = { onSelect(cat) },
                shape   = RoundedCornerShape(12.dp),
                color   = if (isSelected) cat.color else cat.color.copy(alpha = 0.12f),
                border  = if (isSelected) null
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = cat.iconRes),
                        contentDescription = cat.label,
                        tint = if (isSelected) NavyBlack else cat.color,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text  = cat.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) NavyBlack else cat.color
                    )
                }
            }
        }
    }
}