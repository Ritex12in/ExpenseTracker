package com.expensetracker.presentation.transaction.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.expensetracker.presentation.components.AmountInputField

@Composable
fun AmountSection(
    amount: String,
    currency: String,
    isExpense: Boolean,
    focusRequester: FocusRequester,
    onAmountChange: (String) -> Unit
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
            value = amount,
            onValueChange = { v ->
                val clean = v.filter { it.isDigit() || it == '.' }
                val parts = clean.split(".")
                if (parts.size <= 2 && (parts.getOrNull(1)?.length ?: 0) <= 2) {
                    onAmountChange(clean)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .size(1.dp)
                .focusRequester(focusRequester)
        )
        AmountInputField(
            value = amount,
            currency = currency,
            isExpense = isExpense
        )
    }
}