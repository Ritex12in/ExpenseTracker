package com.expensetracker.presentation.auth.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.NavyDark
import com.expensetracker.presentation.ui.theme.NavyMedium
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.VioletAccent

@Composable
fun AuthScaffold(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NavyDark, NavyMedium)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-80).dp, y = (-60).dp)
                .clip(RoundedCornerShape(50))
                .background(TealGreen.copy(alpha = 0.06f))
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .offset(x = 200.dp, y = 600.dp)
                .clip(RoundedCornerShape(50))
                .background(VioletAccent.copy(alpha = 0.05f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}