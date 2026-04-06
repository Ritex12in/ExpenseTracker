package com.expensetracker.data.sms

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.expensetracker.R
import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.presentation.MainActivity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.json.JSONObject
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.TimeUnit

@HiltWorker
class SmsProcessingWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val smsNotificationDao: SmsNotificationDao,
    private val auth: FirebaseAuth
) : CoroutineWorker(appContext, workerParams) {

    companion object {

        private const val KEY_USER_ID = "userId"
        private const val KEY_SMS_BODY = "smsBody"
        private const val KEY_SENDER = "sender"

        const val CHANNEL_ID_ALERTS = "sms_transaction_alerts"
        const val CHANNEL_ID_SERVICE = "sms_processing_service"

        fun enqueue(context: Context, userId: String, smsBody: String, sender: String) {

            val data = workDataOf(
                KEY_USER_ID to userId,
                KEY_SMS_BODY to smsBody,
                KEY_SENDER to sender
            )

            val request = OneTimeWorkRequestBuilder<SmsProcessingWorker>()
                .setInputData(data)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueue(request)

        }
    }

    override suspend fun doWork(): Result {

        val userId = inputData.getString(KEY_USER_ID)
        val smsBody = inputData.getString(KEY_SMS_BODY)

        if (userId == null) {
            return Result.failure()
        }

        if (smsBody == null) {
            return Result.failure()
        }

        val currentUid = auth.currentUser?.uid

        if (currentUid != userId) {
            return Result.failure()
        }

        val looksFinancial = SmsParser.looksFinancial(smsBody)

        if (!looksFinancial) {
            return Result.failure()
        }

        val aiResult = runCatching { callGemini(smsBody) }
            .getOrNull()


        val finalAmount = aiResult?.amount ?: 0.0
        val finalType = aiResult?.type ?: TransactionType.EXPENSE
        val finalMerchant = aiResult?.merchant ?: "NA"
        val finalCategory = aiResult?.category ?: Category.OTHER
        val finalBank = aiResult?.bank ?: "BANK"


        if (finalAmount <= 0) {
            return Result.success()
        }

        val entity = SmsNotificationEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            rawMessage = smsBody.take(500),
            parsedAmount = finalAmount,
            parsedMerchant = finalMerchant.take(60),
            parsedCategory = finalCategory.name,
            suggestedType = finalType.name,
            receivedAt = LocalDateTime.now(),
            bankName = finalBank.take(40)
        )

        smsNotificationDao.upsert(entity)

        showNotification(entity)


        return Result.success()
    }

    private data class AiResult(
        val amount: Double,
        val type: TransactionType,
        val merchant: String,
        val bank: String,
        val category: Category
    )

    private suspend fun callGemini(smsBody: String): AiResult? {

        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-3-flash-preview")

        val response = model.generateContent(content { text(buildPrompt(smsBody)) })
        val rawText = response.text?.trim()


        if (rawText.isNullOrBlank()) {
            return null
        }

        val json = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()


        val obj = runCatching { JSONObject(json) }
            .getOrNull() ?: return null

        if (!obj.optBoolean("isFinancial", false)) {
            return null
        }

        val amount = obj.optDouble("amount", 0.0)
        if (amount <= 0) {
            return null
        }

        return AiResult(
            amount = amount,
            type = if (obj.optString("type") == "INCOME") TransactionType.INCOME
            else TransactionType.EXPENSE,
            merchant = obj.optString("merchant", ""),
            bank = obj.optString("bank", ""),
            category = runCatching {
                Category.valueOf(obj.optString("category", "OTHER").uppercase())
            }.getOrDefault(Category.OTHER)
        )
    }

    private fun buildPrompt(smsBody: String): String = """
        You are a financial SMS parser for Indian banks. Analyze the SMS and return ONLY valid JSON.
        
        SMS: "$smsBody"
        
        Rules:
        - "isFinancial": true only for actual bank transactions (debit, credit, UPI, NEFT, IMPS, ATM).
        - "isFinancial": false for OTPs, promotions, alerts without a transaction amount.
        - "amount": the transaction amount as a number, no currency symbols.
        - "type": "INCOME" if money was credited/received, "EXPENSE" if debited/spent.
        - "merchant": merchant, payee, or sender name (max 50 chars). Empty string if unknown.
        - "bank": bank or wallet name (e.g. HDFC, PhonePe). Empty string if unknown.
        - "category": exactly one of: FOOD, TRANSPORT, SHOPPING, ENTERTAINMENT, HEALTH, BILLS, EDUCATION, SALARY, FREELANCE, OTHER
        
        Respond with ONLY this JSON object, no markdown, no explanation:
        {"isFinancial":false,"amount":0.0,"type":"EXPENSE","merchant":"","bank":"","category":"OTHER"}
    """.trimIndent()

    private fun showNotification(entity: SmsNotificationEntity) {

        val systemNotifId = entity.id.hashCode()
        val typeLabel = if (entity.suggestedType == "INCOME") "credited" else "debited"
        val amountStr = "₹${"%,.0f".format(entity.parsedAmount)}"
        val title = "$amountStr $typeLabel"
        val text = "${entity.parsedMerchant} · ${entity.bankName} — tap to review"


        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val tapPending = PendingIntent.getActivity(
            applicationContext,
            systemNotifId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val addIntent = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_ADD
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, entity.id)
            putExtra(NotificationActionReceiver.EXTRA_SYSTEM_NOTIF_ID, systemNotifId)
        }

        val addPending = PendingIntent.getBroadcast(
            applicationContext,
            systemNotifId * 10 + 1,
            addIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_DISMISS
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, entity.id)
            putExtra(NotificationActionReceiver.EXTRA_SYSTEM_NOTIF_ID, systemNotifId)
        }

        val dismissPending = PendingIntent.getBroadcast(
            applicationContext,
            systemNotifId * 10 + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID_ALERTS)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(false)
            .setContentIntent(tapPending)
            .addAction(R.drawable.ic_add, "Add", addPending)
            .addAction(R.drawable.ic_close, "Dismiss", dismissPending)
            .build()

        applicationContext.getSystemService(NotificationManager::class.java)
            .notify(systemNotifId, notification)

    }
}