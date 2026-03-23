package com.expensetracker.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.expensetracker.domain.usecase.ProcessSmsNotificationUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CONFIRM = "com.expensetracker.ACTION_CONFIRM"
        const val ACTION_DISMISS = "com.expensetracker.ACTION_DISMISS"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_SYSTEM_NOTIF_ID = "system_notif_id"
    }

    @Inject
    lateinit var processUseCase: ProcessSmsNotificationUseCase

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {

        val notificationId = intent.getLongExtra(EXTRA_NOTIFICATION_ID, -1L)
        val systemNotifId = intent.getIntExtra(EXTRA_SYSTEM_NOTIF_ID, -1)

        if (notificationId == -1L) {
            return
        }

        if (systemNotifId != -1) {
            try {
                val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notifManager.cancel(systemNotifId)
            } catch (_: Exception) {
            }
        }

        scope.launch {
            try {
                when (intent.action) {
                    ACTION_CONFIRM -> {
                        processUseCase.confirmTransaction(notificationId)
                    }
                    ACTION_DISMISS -> {
                        processUseCase.dismissTransaction(notificationId)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }
}