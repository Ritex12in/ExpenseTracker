package com.expensetracker.domain.model

data class CategorySpending(
    val category: Category,
    val amount: Double,
    val percentage: Float,
    val transactionCount: Int
)