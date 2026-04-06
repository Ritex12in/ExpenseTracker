package com.expensetracker.presentation.goal.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.Category
import com.expensetracker.presentation.goal.viewmodel.AddChallengeFormState
import com.expensetracker.presentation.ui.theme.AmberYellow
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.NavyBlack
import com.expensetracker.presentation.ui.theme.TealGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddChallengeSheet(
    form: AddChallengeFormState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    onLimitChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategoryChange: (Category?) -> Unit,
    onDurationChange: (Int) -> Unit,
    onSave: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Spending Challenge",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close")
                }
            }

            SheetTextField(
                value = form.title, onValueChange = onTitleChange,
                label = "Challenge title", placeholder = "e.g. No Dining Out"
            )

            SheetTextField(
                value = form.description, onValueChange = onDescChange,
                label = "Description (optional)", placeholder = "Keep food spending under ₹2k",
                minLines = 2
            )

            SheetTextField(
                value = form.limitAmount, onValueChange = onLimitChange,
                label = "Spending limit", keyboardType = KeyboardType.Decimal
            )

            SheetTextField(
                value = form.amountSpent, onValueChange = onAmountChange,
                label = "Amount spent", keyboardType = KeyboardType.Decimal
            )

            // Category (optional — null = all)
            Text(
                "Category (optional)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // "All" chip
                FilterChip(
                    selected = form.category == null,
                    onClick = { onCategoryChange(null) },
                    label = { Text("All Categories") }
                )
                Category.entries.forEach { cat ->
                    FilterChip(
                        selected = form.category == cat,
                        onClick = { onCategoryChange(cat) },
                        label = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(cat.iconRes),
                                    cat.label,
                                    Modifier.size(14.dp)
                                )
                                Text(cat.label)
                            }
                        }
                    )
                }
            }

            // Duration
            Text(
                "Duration: ${form.durationDays} days",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = form.durationDays.toFloat(),
                onValueChange = { onDurationChange(it.toInt()) },
                valueRange = 7f..90f,
                steps = 82,
                colors = SliderDefaults.colors(thumbColor = TealGreen, activeTrackColor = TealGreen)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "7 days", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "90 days", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (form.error != null) {
                Text(form.error, style = MaterialTheme.typography.bodySmall, color = CoralRed)
            }

            Button(
                onClick = onSave,
                enabled = !form.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberYellow)
            ) {
                if (form.isSaving) {
                    CircularProgressIndicator(
                        Modifier.size(20.dp),
                        color = NavyBlack,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Start Challenge", color = NavyBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}