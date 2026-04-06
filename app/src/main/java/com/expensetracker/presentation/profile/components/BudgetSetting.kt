package com.expensetracker.presentation.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.TealGreen

@Composable
fun BudgetSetting(budget: Double, currency: String, onBudgetChange: (Double) -> Unit) {
    var budgetText by remember(budget) {
        mutableStateOf(
            if (budget > 0) budget.toLong().toString() else ""
        )
    }
    var isEditing by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AmberYellow.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Wallet, null,
                    tint = AmberYellow, modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    "Monthly Budget", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isEditing) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter { c -> c.isDigit() } },
                        singleLine = true,
                        prefix = { Text(currency) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AmberYellow,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Text(
                        text = if (budget > 0) "$currency${"%,.0f".format(budget)} / month"
                        else "Tap to set a budget",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (budget > 0) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (isEditing) {
            IconButton(onClick = {
                budgetText.toDoubleOrNull()?.let { onBudgetChange(it) }
                isEditing = false
            }) {
                Icon(Icons.Rounded.Check, null, tint = TealGreen)
            }
        } else {
            IconButton(onClick = { isEditing = true }) {
                Icon(
                    Icons.Rounded.Edit, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}