package com.expensetracker.presentation.insight.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Today
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.insight.viewmodel.InsightsScreenState

@Composable
fun QuickStatsRow(state: InsightsScreenState, currency: String) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickStatChip(
            label   = "Avg Daily Spend",
            value   = "$currency${"%,.0f".format(state.avgDailySpend)}",
            iconVec = Icons.Rounded.Today,
            modifier = Modifier.weight(1f)
        )
        QuickStatChip(
            label   = "Top Merchant",
            value   = state.topMerchant,
            iconVec = Icons.Rounded.Store,
            modifier = Modifier.weight(1f)
        )
    }
}