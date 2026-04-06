package com.expensetracker.presentation.insight.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.insight.components.CategoryBreakdownCard
import com.expensetracker.presentation.insight.components.ChartLegendRow
import com.expensetracker.presentation.insight.components.MonthlyTrendCard
import com.expensetracker.presentation.insight.components.OverviewKpiRow
import com.expensetracker.presentation.insight.components.PeriodComparisonCard
import com.expensetracker.presentation.insight.components.QuickStatsRow
import com.expensetracker.presentation.insight.viewmodel.InsightsPeriod
import com.expensetracker.presentation.insight.viewmodel.InsightsScreenState
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.FilterTabRow
import com.expensetracker.presentation.components.SectionHeader
import com.expensetracker.presentation.components.ShimmerBox
import com.expensetracker.presentation.components.SimpleBarChart
import com.expensetracker.presentation.ui.theme.CoralRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    state: InsightsScreenState,
    currency: String = "₹",
    onPeriodChange: (InsightsPeriod) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insights", style = MaterialTheme.typography.headlineMedium) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        if (state.isLoading) {
            Column(
                modifier = Modifier.padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { repeat(5) { ShimmerBox(Modifier.fillMaxWidth().height(100.dp)) } }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                FilterTabRow(
                    items    = InsightsPeriod.entries,
                    selected = state.selectedPeriod,
                    onSelect = onPeriodChange,
                    label    = { it.label }
                )
            }

            item { OverviewKpiRow(state, currency) }

            item {
                PeriodComparisonCard(
                    change   = state.comparedToLastPeriod,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item { QuickStatsRow(state, currency) }

            item {
                SectionHeader(title = "Spending by Category")
                Spacer(Modifier.height(8.dp))
                CategoryBreakdownCard(state.categoryBreakdown, currency,
                    Modifier.padding(horizontal = 20.dp))
            }

            item {
                SectionHeader(title = "Weekly Trend")
                Spacer(Modifier.height(8.dp))
                AppCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ChartLegendRow()
                    Spacer(Modifier.height(8.dp))
                    SimpleBarChart(
                        data = state.weeklyTrend,
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            }

            item {
                SectionHeader(title = "6-Month Trend")
                Spacer(Modifier.height(8.dp))
                MonthlyTrendCard(state.monthlyTrend, Modifier.padding(horizontal = 20.dp))
            }

            state.biggestExpense?.let { tx ->
                item {
                    SectionHeader(title = "Biggest Expense")
                    Spacer(Modifier.height(8.dp))
                    AppCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tx.category.color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = tx.category.iconRes),
                                    contentDescription = tx.category.label,
                                    tint = tx.category.color,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title.ifBlank { tx.category.label },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface)
                                Text(tx.category.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("$currency${"%,.0f".format(tx.amount)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = CoralRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
