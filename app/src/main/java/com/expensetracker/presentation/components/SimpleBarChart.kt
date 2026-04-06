package com.expensetracker.presentation.components

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.WeeklyData
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun SimpleBarChart(
    modifier: Modifier = Modifier,
    data: List<WeeklyData>,
) {
    val maxVal = data.maxOfOrNull { maxOf(it.income, it.expense) }?.takeIf { it > 0 } ?: 1.0

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { day ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Income bar
                    val incomeH by animateFloatAsState(
                        (day.income / maxVal).toFloat(),
                        tween(700, easing = EaseOutCubic), label = "incH"
                    )
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height((80 * incomeH).dp.coerceAtLeast(3.dp))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(TealGreen)
                    )
                    // Expense bar
                    val expH by animateFloatAsState(
                        (day.expense / maxVal).toFloat(),
                        tween(700, easing = EaseOutCubic), label = "expH"
                    )
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height((80 * expH).dp.coerceAtLeast(3.dp))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(CoralRed)
                    )
                }
                Text(
                    text = day.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}