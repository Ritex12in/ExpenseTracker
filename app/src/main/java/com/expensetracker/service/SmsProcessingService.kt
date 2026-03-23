package com.expensetracker.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.expensetracker.MainActivity
import com.expensetracker.R
import com.expensetracker.data.sms.SmsParser
import com.expensetracker.domain.model.TransactionType
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.receiver.NotificationActionReceiver
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsProcessingService : LifecycleService() {

    companion object {
        const val EXTRA_SMS_BODY = "sms_body"
        const val EXTRA_SMS_SENDER = "sms_sender"
        const val CHANNEL_ID_EXPENSE = "expense_notifications"
        const val CHANNEL_ID_SERVICE = "service_channel"
        const val FOREGROUND_NOTIF_ID = 1001
    }

    @Inject
    lateinit var smsNotificationRepository: SmsNotificationRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        try {
            startForeground(FOREGROUND_NOTIF_ID, buildForegroundNotification())
        } catch (_: Exception) {
        }

        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val smsBody = intent.getStringExtra(EXTRA_SMS_BODY)
        intent.getStringExtra(EXTRA_SMS_SENDER)

        if (smsBody == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        serviceScope.launch {
            try {
                processSms(smsBody)
            } catch (_: Exception) {
            } finally {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun processSms(smsBody: String) {
        val alreadyProcessed = try {
            smsNotificationRepository.isSmsAlreadyProcessed(smsBody)
        } catch (_: Exception) {
            false
        }

        if (alreadyProcessed) {
            return
        }

        val parseResult = SmsParser.parse(smsBody)

        if (!parseResult.isFinancial) {
            return
        }

        val notification = SmsParser.toSmsNotification(smsBody, parseResult)

        val savedId = try {
            smsNotificationRepository.insertSmsNotification(notification)
        } catch (_: Exception) {
            -1L
        }

        if (savedId == -1L) {
            return
        }

        try {
            showTransactionNotification(savedId, parseResult)
        } catch (_: Exception) {
        }
    }

    private fun showTransactionNotification(notificationId: Long, result: SmsParser.ParseResult) {
        val systemNotifId = notificationId.toInt()
        val typeStr = if (result.type == TransactionType.CREDIT) "Credited" else "Debited"
        val amountStr = "₹%.2f".format(result.amount)

        val tapIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_screen", "notifications")
        }
        val tapPendingIntent = PendingIntent.getActivity(
            this, systemNotifId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val confirmIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_CONFIRM
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationActionReceiver.EXTRA_SYSTEM_NOTIF_ID, systemNotifId)
        }
        val confirmPendingIntent = PendingIntent.getBroadcast(
            this, systemNotifId * 2, confirmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_DISMISS
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationActionReceiver.EXTRA_SYSTEM_NOTIF_ID, systemNotifId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            this, systemNotifId * 2 + 1, dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_EXPENSE)
            .setContentTitle("$typeStr $amountStr")
            .setContentText(result.description)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(tapPendingIntent)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(R.drawable.ic_add, "Add", confirmPendingIntent)
            .addAction(R.drawable.ic_close, "Dismiss", dismissPendingIntent)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(systemNotifId, notification)

    }

    private fun buildForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID_SERVICE)
            .setContentTitle("Processing SMS")
            .setContentText("Analyzing transaction...")
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannels() {
        val expenseChannel = NotificationChannel(
            CHANNEL_ID_EXPENSE,
            "Transaction Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for SMS-detected transactions"
        }

        val serviceChannel = NotificationChannel(
            CHANNEL_ID_SERVICE,
            "Background Processing",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Used while processing SMS"
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(expenseChannel)
        manager.createNotificationChannel(serviceChannel)
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}