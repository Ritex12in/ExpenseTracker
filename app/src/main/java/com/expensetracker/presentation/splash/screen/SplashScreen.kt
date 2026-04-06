package com.expensetracker.presentation.splash.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.presentation.splash.components.SplashBackgroundRings
import com.expensetracker.presentation.ui.theme.NavyDark
import com.expensetracker.presentation.ui.theme.NavyLight
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.TextPrimaryDark
import com.expensetracker.presentation.ui.theme.TextSecondaryDark
import com.expensetracker.presentation.ui.theme.VioletAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen() {
    val logoScale  = remember { Animatable(0.4f) }
    val logoAlpha  = remember { Animatable(0f) }
    val nameOffset = remember { Animatable(30f) }
    val nameAlpha  = remember { Animatable(0f) }
    val tagAlpha   = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness    = Spring.StiffnessMedium
                )
            )
        }
        logoAlpha.animateTo(1f, tween(400))

        delay(200)

        launch { nameOffset.animateTo(0f, tween(500, easing = EaseOutCubic)) }
        nameAlpha.animateTo(1f, tween(500))

        delay(300)

        tagAlpha.animateTo(1f, tween(400))

    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(alpha = screenAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(NavyLight, NavyDark),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        SplashBackgroundRings()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .scale(logoScale.value)
                    .graphicsLayer(alpha = logoAlpha.value)
                    .size(96.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(TealGreen, VioletAccent.copy(alpha = 0.8f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.app_logo_filled),
                    contentDescription = "SpendSense",
                    tint    = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer(
                        alpha        = nameAlpha.value,
                        translationY = nameOffset.value
                    )
            ) {
                Text(
                    text  = "SpendSense",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text  = "Smart money, smarter you",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryDark,
                    modifier = Modifier.graphicsLayer(alpha = tagAlpha.value)
                )
            }
        }

        LinearProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .width(120.dp)
                .clip(RoundedCornerShape(50)),
            color      = TealGreen,
            trackColor = TealGreen.copy(alpha = 0.15f)
        )
    }
}