package com.expensetracker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.expensetracker.service.SmsProcessingService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {


    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) {
            return
        }
        val sender = messages.firstOrNull()?.originatingAddress ?: "UNKNOWN"
        val smsBody = messages.joinToString("") { it.messageBody ?: "" }

        if (smsBody.isBlank()) {
            return
        }

        try {
            val serviceIntent = Intent(context, SmsProcessingService::class.java).apply {
                putExtra(SmsProcessingService.EXTRA_SMS_BODY, smsBody)
                putExtra(SmsProcessingService.EXTRA_SMS_SENDER, sender)
            }
            context.startForegroundService(serviceIntent)
        } catch (_: Exception) {
        }
    }
}