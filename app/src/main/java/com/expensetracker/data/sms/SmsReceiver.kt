package com.expensetracker.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var auth: FirebaseAuth

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) {
            return
        }

        val sender = messages.firstOrNull()?.originatingAddress ?: ""
        val smsBody = messages.joinToString("") { it.messageBody ?: "" }


        if (smsBody.isBlank()) {
            return
        }

        val looksFinancial = SmsParser.looksFinancial(smsBody)

        if (!looksFinancial) {
            return
        }

        val userId = auth.currentUser?.uid ?: return

        SmsProcessingWorker.enqueue(context, userId, smsBody, sender)
    }
}