package com.expensetracker.presentation.profile.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.profile.components.BudgetSetting
import com.expensetracker.presentation.profile.components.ClickableSetting
import com.expensetracker.presentation.profile.components.ProfileHeader
import com.expensetracker.presentation.profile.components.SettingsSection
import com.expensetracker.presentation.profile.components.ToggleSetting
import com.expensetracker.presentation.profile.viewmodel.ProfileScreenState
import com.expensetracker.presentation.ui.theme.CoralRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileScreenState,
    onToggleDarkMode: (Boolean) -> Unit = {},
    onToggleBiometric: (Boolean) -> Unit = {},
    onBudgetChange: (Double) -> Unit = {},
    onSignOut: () -> Unit = {},
    onExportData: () -> Unit = {}
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            ProfileHeader(
                profile = state.profile
            )

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Preferences") {
                ToggleSetting(
                    icon = Icons.Rounded.DarkMode,
                    label = "Dark Mode",
                    subtitle = "Switch between light and dark theme",
                    checked = state.profile?.isDarkMode ?: false,
                    onCheckedChange = onToggleDarkMode
                )
                SettingsDivider()
                BudgetSetting(
                    budget = state.profile?.monthlyBudget ?: 0.0,
                    currency = state.profile?.currencySymbol ?: "₹",
                    onBudgetChange = onBudgetChange
                )
            }

            Spacer(Modifier.height(16.dp))

            SettingsSection(title = "Security") {
                ToggleSetting(
                    icon = Icons.Rounded.Fingerprint,
                    label = "Biometric Lock",
                    subtitle = "Use fingerprint or face unlock",
                    checked = state.profile?.isBiometricEnabled ?: false,
                    onCheckedChange = onToggleBiometric
                )
            }

            Spacer(Modifier.height(16.dp))

            SettingsSection(title = "Account") {
                ClickableSetting(
                    icon = Icons.Rounded.Download,
                    label = if (state.isExporting) "Exporting..." else "Export Data",
                    subtitle = "Download your transactions as CSV",
                    onClick = onExportData
                )
                SettingsDivider()
                ClickableSetting(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    label = "Sign Out",
                    subtitle = "You will need to log in again",
                    iconTint = CoralRed,
                    onClick = onSignOut
                )
            }

            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "SpendSense",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Version 1.0.0  ·  Build 1",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}


@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = DividerDefaults.Thickness,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    )
}