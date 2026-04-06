package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.presentation.components.AppCard
import com.expensetracker.presentation.components.LabeledProgressBar
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun ChallengeCard(
    challenge: SpendingChallenge,
    currency: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val progressColor = when {
        challenge.isBreached -> CoralRed
        challenge.progress > 0.75 -> AmberYellow
        else -> TealGreen
    }
    val statusIconRes = when {
        challenge.isBreached -> R.drawable.ic_warning
        challenge.progress > 0.75 -> R.drawable.ic_status_caution
        else -> R.drawable.ic_completed
    }
    val statusText = when {
        challenge.isBreached -> "Limit breached"
        challenge.progress > 0.75 -> "Getting close"
        else -> "On track"
    }

    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(progressColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(
                            id = challenge.category?.iconRes ?: R.drawable.ic_default
                        ),
                        contentDescription = challenge.title,
                        tint = progressColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        challenge.title, style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        challenge.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
                    )
                }
            }

            Surface(
                onClick = onDelete,
                shape = RoundedCornerShape(8.dp),
                color = CoralRed.copy(alpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Streak",
                        tint = CoralRed,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        "Delete",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralRed, fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        LabeledProgressBar(challenge.progress.toFloat(), progressColor)
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "$currency${"%,.0f".format(challenge.spentAmount)} / $currency${
                    "%,.0f".format(
                        challenge.limitAmount
                    )
                }",
                style = MaterialTheme.typography.bodySmall,
                color = progressColor, fontWeight = FontWeight.Medium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(statusIconRes),
                    contentDescription = null,
                    tint = progressColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(statusText, style = MaterialTheme.typography.labelSmall, color = progressColor)
                Text(
                    "·", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${challenge.daysLeft}d left", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}