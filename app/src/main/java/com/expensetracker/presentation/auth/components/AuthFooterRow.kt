package com.expensetracker.presentation.auth.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.TealGreen
import com.expensetracker.presentation.ui.theme.TextSecondaryDark

@Composable
fun AuthFooterRow(hint: String, action: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
        Spacer(Modifier.width(4.dp))
        TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) {
            Text(
                action,
                style = MaterialTheme.typography.bodyMedium,
                color = TealGreen,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}