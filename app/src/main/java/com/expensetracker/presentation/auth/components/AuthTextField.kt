package com.expensetracker.presentation.auth.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.NavyBorder
import com.expensetracker.presentation.ui.theme.NavyLight
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.TextPrimaryDark
import com.expensetracker.presentation.ui.theme.TextSecondaryDark

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(leadingIcon, null, modifier = Modifier.size(20.dp)) },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TealGreen,
            unfocusedBorderColor = NavyBorder,
            focusedLabelColor = TealGreen,
            unfocusedLabelColor = TextSecondaryDark,
            focusedContainerColor = NavyLight,
            unfocusedContainerColor = NavyLight,
            focusedTextColor = TextPrimaryDark,
            unfocusedTextColor = TextPrimaryDark,
            cursorColor = TealGreen,
            focusedLeadingIconColor = TealGreen,
            unfocusedLeadingIconColor = TextSecondaryDark
        ),
        modifier = Modifier.fillMaxWidth()
    )
}