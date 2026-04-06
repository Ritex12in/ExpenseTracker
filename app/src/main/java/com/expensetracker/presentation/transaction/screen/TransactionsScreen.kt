package com.expensetracker.presentation.transaction.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.presentation.transaction.components.AllCategoryPill
import com.expensetracker.presentation.transaction.components.TransactionDateHeader
import com.expensetracker.presentation.transaction.components.TransactionsTopBar
import com.expensetracker.presentation.transaction.viewmodel.DateRange
import com.expensetracker.presentation.transaction.viewmodel.TransactionFilter
import com.expensetracker.presentation.transaction.viewmodel.TransactionsScreenState
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.CategoryPill
import com.expensetracker.presentation.components.EmptyState
import com.expensetracker.presentation.components.FilterTabRow
import com.expensetracker.presentation.components.ShimmerBox
import com.expensetracker.presentation.components.TransactionRow
import com.expensetracker.presentation.ui.theme.NavyBlack
import com.expensetracker.presentation.ui.theme.TealGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    state: TransactionsScreenState,
    currency: String = "₹",
    onAddTransaction: () -> Unit = {},
    onEditTransaction: (Transaction) -> Unit = {},
    onDeleteTransaction: (String) -> Unit = {},
    onSearchChange: (String) -> Unit = {},
    onFilterChange: (TransactionFilter) -> Unit = {},
    onCategoryFilterChange: (Category?) -> Unit = {},
    onDateRangeChange: (DateRange) -> Unit = {},
) {
    val groupedTransactions = remember(state.filteredTransactions) {
        state.filteredTransactions
            .groupBy { it.date.toLocalDate() }
            .toSortedMap(reverseOrder())
    }

    Scaffold(
        topBar = {
            TransactionsTopBar(
                searchQuery = state.searchQuery,
                onSearchChange = onSearchChange
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = TealGreen,
                contentColor = NavyBlack,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Transaction")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            FilterTabRow(
                items = TransactionFilter.entries,
                selected = state.selectedFilter,
                onSelect = onFilterChange,
                label = { it.label },
                modifier = Modifier.padding(vertical = 12.dp)
            )

            FilterTabRow(
                items = DateRange.entries,
                selected = state.selectedDateRange,
                onSelect = onDateRangeChange,
                label = { it.label },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // "All" pill – uses a generic filter/search icon
                AllCategoryPill(
                    isSelected = state.selectedCategory == null,
                    onClick = { onCategoryFilterChange(null) }
                )
                Category.entries.forEach { cat ->
                    CategoryPill(
                        category = cat,
                        isSelected = state.selectedCategory == cat,
                        onClick = { onCategoryFilterChange(cat) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (state.isLoading) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(6) {
                        ShimmerBox(
                            Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        )
                    }
                }

            } else if (state.filteredTransactions.isEmpty()) {
                EmptyState(
                    iconRes = if (state.searchQuery.isNotEmpty()) R.drawable.ic_empty_search
                    else R.drawable.ic_bills,
                    title = "No transactions found",
                    subtitle = if (state.searchQuery.isNotEmpty()) "Try a different search"
                    else "Add your first transaction",
                    modifier = Modifier.fillMaxWidth(),
                    action = if (state.searchQuery.isEmpty()) {
                        {
                            Button(
                                onClick = onAddTransaction,
                                colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                            ) { Text("Add Transaction", color = NavyBlack) }
                        }
                    } else null
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    groupedTransactions.forEach { (date, txList) ->
                        item(key = date.toString()) {
                            TransactionDateHeader(
                                date = date,
                                totalExpense = txList.filter { it.type == TransactionType.EXPENSE }
                                    .sumOf { it.amount },
                                totalIncome = txList.filter { it.type == TransactionType.INCOME }
                                    .sumOf { it.amount },
                                currency = currency
                            )
                        }
                        item(key = "card_$date") {
                            AppCard(
                                modifier = Modifier.padding(
                                    horizontal = 20.dp,
                                    vertical = 2.dp
                                )
                            ) {
                                txList.forEachIndexed { i, tx ->
                                    TransactionRow(
                                        transaction = tx,
                                        currency = currency,
                                        onEdit = { onEditTransaction(tx) },
                                        onDelete = { onDeleteTransaction(tx.id) }
                                    )
                                    if (i < txList.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            thickness = DividerDefaults.Thickness,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

