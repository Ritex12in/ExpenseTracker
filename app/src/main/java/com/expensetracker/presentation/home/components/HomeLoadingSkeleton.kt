package com.expensetracker.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.components.ShimmerBox

@Composable
fun HomeLoadingSkeleton() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShimmerBox(Modifier.fillMaxWidth().height(140.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(60.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(120.dp))
        repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(64.dp)) }
    }
}