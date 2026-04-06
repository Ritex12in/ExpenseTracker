package com.expensetracker.presentation.auth.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.auth.components.AuthFooterRow
import com.expensetracker.presentation.auth.components.AuthLogo
import com.expensetracker.presentation.auth.components.AuthPrimaryButton
import com.expensetracker.presentation.auth.components.AuthScaffold
import com.expensetracker.presentation.auth.components.AuthTextField
import com.expensetracker.presentation.auth.components.ErrorBanner
import com.expensetracker.presentation.auth.viewmodel.AuthUiState

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (name: String, email: String, password: String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current

    AuthScaffold {
        AuthLogo()
        Spacer(Modifier.height(24.dp))

        Text(
            "Create account",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Start tracking your finances",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(28.dp))

        AuthTextField(
            value = name, onValueChange = { name = it },
            label = "Full name", leadingIcon = Icons.Rounded.Person,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) })
        )
        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = email, onValueChange = { email = it },
            label = "Email address", leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) })
        )
        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = password, onValueChange = { password = it },
            label = "Password", leadingIcon = Icons.Rounded.Lock,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        "Toggle"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) })
        )
        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = confirm, onValueChange = { confirm = it },
            label = "Confirm password", leadingIcon = Icons.Rounded.Lock,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() })
        )

        Spacer(Modifier.height(16.dp))

        val errorMsg = uiState.error ?: localError
        AnimatedVisibility(visible = errorMsg != null) {
            ErrorBanner(errorMsg ?: "")
            Spacer(Modifier.height(8.dp))
        }

        AuthPrimaryButton(
            text = "Create Account",
            isLoading = uiState.isLoading,
            onClick = {
                localError = when {
                    name.isBlank() -> "Enter your name"
                    email.isBlank() -> "Enter email"
                    password.length < 6 -> "Password must be at least 6 characters"
                    password != confirm -> "Passwords do not match"
                    else -> null
                }
                if (localError == null) onRegister(name, email, password)
            }
        )

        Spacer(Modifier.height(24.dp))

        AuthFooterRow(
            hint = "Already have an account?",
            action = "Sign In",
            onClick = onNavigateToLogin
        )
    }
}