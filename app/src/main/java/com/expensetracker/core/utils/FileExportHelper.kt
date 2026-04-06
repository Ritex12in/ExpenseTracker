package com.expensetracker.core.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object FileExportHelper {

    suspend fun createCsvFile(context: Context, csvContent: String): Uri {
        return withContext(Dispatchers.IO) {
            val file = File(
                context.cacheDir,
                "transactions_${System.currentTimeMillis()}.csv"
            )

            file.writeText(csvContent)

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        }
    }
}