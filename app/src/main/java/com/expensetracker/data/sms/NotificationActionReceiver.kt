package com.expensetracker.data.sms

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

        const val ACTION_ADD = "com.expensetracker.ACTION_ADD"
        const val ACTION_DISMISS = "com.expensetracker.ACTION_DISMISS"

        const val EXTRA_NOTIFICATION_ID = "notification_entity_id"
        const val EXTRA_SYSTEM_NOTIF_ID = "system_notif_id"
    }

    @Inject
    lateinit var processSmsNotificationUseCase: ProcessSmsNotificationUseCase

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {

        val entityId = intent.getStringExtra(EXTRA_NOTIFICATION_ID)
        val systemNotifId = intent.getIntExtra(EXTRA_SYSTEM_NOTIF_ID, -1)


        if (entityId == null) {
            return
        }

        if (systemNotifId != -1) {
            runCatching {
                context.getSystemService(NotificationManager::class.java)
                    .cancel(systemNotifId)
            }
        }

        when (intent.action) {
            ACTION_ADD -> {

                scope.launch {
                    runCatching {
                        processSmsNotificationUseCase.saveTransaction(entityId)
                    }
                }
            }

            ACTION_DISMISS -> {

                scope.launch {
                    runCatching {
                        processSmsNotificationUseCase.dismissNotification(entityId)
                    }
                }
            }

            else -> {
            }
        }
    }
}