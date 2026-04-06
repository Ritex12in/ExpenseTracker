package com.expensetracker.domain.usecase

import com.expensetracker.data.export.CsvExporter
import com.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ExportTransactionsCsvUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val csvExporter: CsvExporter
) {
    suspend operator fun invoke(userId: String): Result<String> {
        return withContext(Dispatchers.IO){
            try {
                val transactions = transactionRepository.observeAll(userId).first()

                if (transactions.isEmpty()) {
                    Result.failure(Exception("No transactions to export"))
                } else {
                    val csv = csvExporter.exportTransactions(transactions)
                    Result.success(csv)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}