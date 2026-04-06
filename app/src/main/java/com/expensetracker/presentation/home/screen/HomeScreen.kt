package com.expensetracker.presentation.home.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.presentation.home.components.BalanceCard
import com.expensetracker.presentation.home.components.ChallengeMiniCard
import com.expensetracker.presentation.home.components.GoalMiniCard
import com.expensetracker.presentation.home.components.HomeHeader
import com.expensetracker.presentation.home.components.HomeLoadingSkeleton
import com.expensetracker.presentation.home.components.SavingsRateCard
import com.expensetracker.presentation.home.components.TopCategoriesCard
import com.expensetracker.presentation.home.components.WeeklyChartCard
import com.expensetracker.presentation.home.viewmodel.HomeScreenState
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.EmptyState
import com.expensetracker.presentation.components.SectionHeader
import com.expensetracker.presentation.components.TransactionRow
import com.expensetracker.presentation.ui.theme.NavyBlack
import com.expensetracker.presentation.ui.theme.TealGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeScreenState,
    onNavigateToTransactions: () -> Unit = {},
    onNavigateToAddTransaction: () -> Unit = {},
    onNavigateToGoals: () -> Unit = {},
    onNavigateToInsights: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
) {

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTransaction,
                containerColor = TealGreen,
                contentColor = NavyBlack,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Transaction")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item { HomeHeader(state, onNavigateToNotifications) }

            if (state.isLoading) {
                item { HomeLoadingSkeleton() }
                return@LazyColumn
            }

            item { BalanceCard(state) }
            item { SavingsRateCard(state) }

            item {
                SectionHeader(title = "This Week", actionLabel = "Insights →", onAction = onNavigateToInsights)
                WeeklyChartCard(state)
            }

            if (state.activeGoal != null || state.activeChallenge != null) {
                item {
                    SectionHeader(title = "Active", actionLabel = "All Goals →", onAction = onNavigateToGoals)
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.activeGoal?.let {
                            GoalMiniCard(it, state.currency, Modifier.weight(1f))
                        }
                        state.activeChallenge?.let {
                            ChallengeMiniCard(it, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Recent", actionLabel = "See All →", onAction = onNavigateToTransactions)
                if (state.recentTransactions.isEmpty()) {
                    EmptyState(
                        iconRes  = R.drawable.ic_bills,
                        title    = "No transactions yet",
                        subtitle = "Tap + to add your first entry"
                    )
                } else {
                    AppCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                        state.recentTransactions.forEachIndexed { i, tx ->
                            TransactionRow(transaction = tx, currency = state.currency)
                            if (i < state.recentTransactions.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    thickness = DividerDefaults.Thickness,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }

            if (state.topCategories.isNotEmpty()) {
                item {
                    SectionHeader(title = "Top Categories")
                    Spacer(Modifier.height(8.dp))
                    TopCategoriesCard(state.topCategories, state.currency)
                }
            }
        }
    }
}