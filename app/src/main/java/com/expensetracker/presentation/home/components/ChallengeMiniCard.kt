package com.expensetracker.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.LabeledProgressBar
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun ChallengeMiniCard(challenge: SpendingChallenge, modifier: Modifier = Modifier) {
    val progressColor = when {
        challenge.isBreached -> CoralRed
        challenge.progress > 0.75 -> AmberYellow
        else -> TealGreen
    }
    AppCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(progressColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    id = challenge.category?.iconRes ?: R.drawable.ic_default
                ),
                contentDescription = challenge.title,
                tint = progressColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(challenge.title, style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        LabeledProgressBar(challenge.progress.toFloat(), progressColor)
        Spacer(Modifier.height(4.dp))
        Text("${challenge.daysLeft}d left",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}