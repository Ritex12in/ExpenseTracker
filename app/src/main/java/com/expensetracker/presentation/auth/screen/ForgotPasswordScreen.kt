package com.expensetracker.presentation.auth.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.auth.components.AuthPrimaryButton
import com.expensetracker.presentation.auth.components.AuthScaffold
import com.expensetracker.presentation.auth.components.AuthTextField
import com.expensetracker.presentation.auth.components.ErrorBanner
import com.expensetracker.presentation.auth.viewmodel.AuthUiState
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun ForgotPasswordScreen(
    uiState: AuthUiState,
    onSendReset: (email: String) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }

    AuthScaffold {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack, "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(TealGreen.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.LockReset, "Reset",
                tint = TealGreen, modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Reset password",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Enter your email and we'll send a reset link.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        if (uiState.passwordResetSent) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TealGreen.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, TealGreen.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = TealGreen)
                    Text(
                        "Reset link sent! Check your email.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TealGreen
                    )
                }
            }
        } else {
            AuthTextField(
                value = email, onValueChange = { email = it },
                label = "Email address", leadingIcon = Icons.Rounded.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                )
            )
            Spacer(Modifier.height(16.dp))
            AnimatedVisibility(visible = uiState.error != null) {
                ErrorBanner(uiState.error ?: "")
                Spacer(Modifier.height(8.dp))
            }
            AuthPrimaryButton(
                text = "Send Reset Link",
                isLoading = uiState.isLoading,
                onClick = { onSendReset(email) }
            )
        }
    }
}