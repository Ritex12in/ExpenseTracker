package com.expensetracker.presentation.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.R
import com.expensetracker.domain.model.CategoryData
import com.expensetracker.domain.model.MonthlyData
import com.expensetracker.domain.model.WeeklyData
import com.expensetracker.presentation.components.BarChart
import com.expensetracker.presentation.components.EmptyStateView
import com.expensetracker.presentation.components.SectionHeader
import com.expensetracker.presentation.theme.Green500
import com.expensetracker.presentation.theme.RedAccent

private val CategoryColors = listOf(
    Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFF9800),
    Color(0xFF9C27B0), Color(0xFFF44336), Color(0xFF00BCD4),
    Color(0xFFFFEB3B), Color(0xFF795548)
)

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            uiState.data == null -> EmptyStateView(
                message = "No data available yet",
                iconRes = R.drawable.ic_analytics,
                modifier = Modifier.align(Alignment.Center)
            )
            else -> {
                val data = uiState.data!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // Page header
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Analytics",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Your spending overview",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    // Weekly spending bar chart
                    item {
                        SectionHeader(title = "This Week's Spending")
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                WeeklyBarChart(data = data.weeklySpending)
                            }
                        }
                    }

                    // Monthly income vs expense
                    item {
                        SectionHeader(title = "Monthly Overview")
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                MonthlyIncomeExpenseChart(data = data.monthlyExpense)
                            }
                        }
                    }

                    // Category breakdown
                    item {
                        SectionHeader(title = "Spending by Category")
                    }
                    if (data.categoryBreakdown.isEmpty()) {
                        item {
                            EmptyStateView(
                                message = "No expense data for categories",
                                iconRes = R.drawable.ic_category
                            )
                        }
                    } else {
                        items(data.categoryBreakdown.size) { index ->
                            val category = data.categoryBreakdown[index]
                            CategoryProgressItem(
                                categoryData = category,
                                color = CategoryColors[index % CategoryColors.size],
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(data: List<WeeklyData>) {
    Column {
        Text(
            text = "Daily expenses",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        BarChart(
            data = data.map { it.day to it.amount },
            barColor = MaterialTheme.colorScheme.primary,
            maxBarHeight = 100.dp
        )
    }
}

@Composable
private fun MonthlyIncomeExpenseChart(data: List<MonthlyData>) {
    Column {
        // Legend
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(color = Green500, label = "Income")
            LegendItem(color = RedAccent, label = "Expense")
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Grouped bars
        val maxValue = data.maxOf { maxOf(it.income, it.expense) }.coerceAtLeast(1.0)
        val barMaxHeight = 90.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { month ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Income bar
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(barMaxHeight * (month.income / maxValue).toFloat().coerceAtLeast(0.02f))
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(Green500)
                        )
                        // Expense bar
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(barMaxHeight * (month.expense / maxValue).toFloat().coerceAtLeast(0.02f))
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(RedAccent)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = month.month,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CategoryProgressItem(
    categoryData: CategoryData,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = categoryData.category,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹%.2f".format(categoryData.amount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = RedAccent
                    )
                    Text(
                        text = "%.1f%%".format(categoryData.percentage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (categoryData.percentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f)
            )
        }
    }
}
