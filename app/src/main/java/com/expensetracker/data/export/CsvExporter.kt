package com.expensetracker.data.export

import com.expensetracker.domain.model.Transaction
import javax.inject.Inject

class CsvExporter @Inject constructor() {

    fun exportTransactions(transactions: List<Transaction>): String {
        val header = listOf(
            "Id",
            "Date",
            "Type",
            "Category",
            "Amount",
            "Note"
        ).joinToString(",")

        val rows = transactions.joinToString("\n") { transaction ->
            listOf(
                escape(transaction.id),
                escape(transaction.date.toString()),
                escape(transaction.type.name),
                escape(transaction.category.name),
                escape(transaction.amount.toString()),
                escape(transaction.note)
            ).joinToString(",")
        }

        return "$header\n$rows"
    }

    private fun escape(value: String): String {
        return "\"${value.replace("\"", "\"\"")}\""
    }
}