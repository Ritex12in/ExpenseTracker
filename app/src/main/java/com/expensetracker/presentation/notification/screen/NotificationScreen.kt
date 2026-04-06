package com.expensetracker.presentation.notification.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.expensetracker.R
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.presentation.notification.components.InfoBanner
import com.expensetracker.presentation.notification.components.SmsAlertCard
import com.expensetracker.presentation.notification.viewmodel.NotificationsScreenState
import com.expensetracker.presentation.components.ShimmerBox
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.TealGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    state: NotificationsScreenState,
    currency: String = "₹",
    onBack: () -> Unit = {},
    onSaveTransaction: (SmsNotification) -> Unit = {},
    onDismissAlert: (String) -> Unit = {},
    onDismissAll: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("SMS Alerts", style = MaterialTheme.typography.headlineMedium)
                        if (state.pendingSmsAlerts.isNotEmpty()) {
                            Text(
                                "${state.pendingSmsAlerts.size} pending review",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberYellow
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                },
                actions = {
                    if (state.pendingSmsAlerts.isNotEmpty()) {
                        TextButton(onClick = onDismissAll) {
                            Text("Dismiss All",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge)
                        }
                    }
                },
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
            ) { repeat(4) { ShimmerBox(Modifier.fillMaxWidth().height(150.dp)) } }
            return@Scaffold
        }

        if (state.pendingSmsAlerts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(TealGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_all_caught_up),
                            contentDescription = null,
                            tint = TealGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text("All caught up!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground)
                    Text("No pending SMS alerts to review.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.dismissedCount > 0) {
                        Text("${state.dismissedCount} alerts dismissed earlier",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { InfoBanner() }

            items(state.pendingSmsAlerts, key = { it.id }) { alert ->
                AnimatedVisibility(
                    visible = true,
                    enter   = fadeIn() + slideInVertically(),
                    exit    = fadeOut() + slideOutHorizontally()
                ) {
                    SmsAlertCard(
                        alert           = alert,
                        currency        = currency,
                        onSave          = { onSaveTransaction(alert) },
                        onDismiss       = { onDismissAlert(alert.id) }
                    )
                }
            }

            if (state.dismissedCount > 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("${state.dismissedCount} alerts dismissed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}