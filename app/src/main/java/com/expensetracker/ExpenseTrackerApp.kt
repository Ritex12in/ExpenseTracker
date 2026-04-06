package com.expensetracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.expensetracker.data.sms.SmsProcessingWorker
import com.expensetracker.data.sync.DataSyncManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ExpenseTrackerApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var auth: FirebaseAuth

    @Inject
    lateinit var dataSyncManager: DataSyncManager

    override val workManagerConfiguration: Configuration
        get() {
            return Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()
        }

    override fun onCreate() {
        super.onCreate()

        createNotificationChannels()

        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid

            if (uid != null) {
                dataSyncManager.startAll(uid)
            } else {
                dataSyncManager.stopAll()
            }
        }
    }

    private fun createNotificationChannels() {

        val nm = getSystemService(NotificationManager::class.java)

        nm.createNotificationChannel(
            NotificationChannel(
                SmsProcessingWorker.CHANNEL_ID_ALERTS,
                "Transaction Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for SMS-detected transactions"
                enableVibration(true)
            }
        )

        nm.createNotificationChannel(
            NotificationChannel(
                SmsProcessingWorker.CHANNEL_ID_SERVICE,
                "Background Processing",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shown briefly while processing SMS"
            }
        )

    }
}