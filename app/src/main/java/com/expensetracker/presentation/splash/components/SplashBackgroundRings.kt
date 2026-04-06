package com.expensetracker.presentation.splash.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.VioletAccent

@Composable
fun SplashBackgroundRings() {
    val infiniteTransition = rememberInfiniteTransition(label = "rings")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size(320.dp)
            .scale(pulse)
            .clip(RoundedCornerShape(50))
            .background(TealGreen.copy(alpha = 0.04f))
    )
    Box(
        modifier = Modifier
            .size(480.dp)
            .scale(1f / pulse)  // counter-pulse for depth
            .clip(RoundedCornerShape(50))
            .background(VioletAccent.copy(alpha = 0.03f))
    )
}