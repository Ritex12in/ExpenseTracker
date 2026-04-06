package com.expensetracker.presentation.transaction.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.presentation.transaction.components.AmountSection
import com.expensetracker.presentation.transaction.components.CategoryGrid
import com.expensetracker.presentation.transaction.components.DatePickerField
import com.expensetracker.presentation.transaction.components.SectionLabel
import com.expensetracker.presentation.transaction.components.TypeToggle
import com.expensetracker.presentation.transaction.viewmodel.AddTransactionState
import com.expensetracker.presentation.ui.theme.CoralRed
import com.expensetracker.presentation.ui.theme.NavyBlack
import com.expensetracker.presentation.ui.theme.TealGreen
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    state: AddTransactionState,
    currency: String = "₹",
    onBack: () -> Unit = {},
    onAmountChange: (String) -> Unit = {},
    onTypeChange: (TransactionType) -> Unit = {},
    onCategoryChange: (Category) -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
    onDateChange: (LocalDate) -> Unit = {},
    onSave: () -> Unit = {}
) {
    val isExpense = state.selectedType == TransactionType.EXPENSE
    val accentColor = if (isExpense) CoralRed else TealGreen
    val focusRequester = remember { FocusRequester() }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Transaction" else "Add Transaction",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.Close, "Close") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            TypeToggle(
                selected = state.selectedType,
                onSelect = onTypeChange,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
            )

            AmountSection(
                amount = state.amount,
                currency = currency,
                isExpense = isExpense,
                focusRequester = focusRequester,
                onAmountChange = onAmountChange
            )

            SectionLabel("Category")
            CategoryGrid(
                selectedCategory = state.selectedCategory,
                transactionType = state.selectedType,
                onSelect = onCategoryChange
            )

            SectionLabel("Title (optional)")
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                placeholder = { Text("e.g. Swiggy, Monthly Salary...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = outlinedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            SectionLabel("Date")
            DatePickerField(
                date = state.selectedDate,
                onClick = { showDatePicker = true },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            SectionLabel("Note (optional)")
            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                placeholder = { Text("Add a note...") },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = outlinedFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            AnimatedVisibility(
                visible = state.error != null,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralRed.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Warning, null,
                            tint = CoralRed, modifier = Modifier.size(18.dp)
                        )
                        Text(
                            state.error ?: "",
                            style = MaterialTheme.typography.bodySmall, color = CoralRed
                        )
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = state.amount.isNotBlank() && state.amount != "0" && !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (state.isEditMode) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = NavyBlack
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.isEditMode) "Update Transaction" else "Save Transaction",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.selectedDate
                .atStartOfDay()
                .toInstant(ZoneOffset.UTC)
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val local = Instant.ofEpochMilli(it)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateChange(local)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = TealGreen,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
)