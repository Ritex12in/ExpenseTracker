package com.expensetracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.expensetracker.service.SmsProcessingService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ExpenseTrackerApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        val expenseChannel = NotificationChannel(
            SmsProcessingService.CHANNEL_ID_EXPENSE,
            "Transaction Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for SMS-detected transactions"
            enableVibration(true)
        }

        val serviceChannel = NotificationChannel(
            SmsProcessingService.CHANNEL_ID_SERVICE,
            "Background Processing",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Used briefly while processing SMS in background"
        }

        notificationManager.createNotificationChannel(expenseChannel)
        notificationManager.createNotificationChannel(serviceChannel)
    }
}
