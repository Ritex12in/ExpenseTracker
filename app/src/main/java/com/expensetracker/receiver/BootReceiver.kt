package com.expensetracker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // SMS receiver is registered in manifest, so it auto-starts on boot
        // This is here for any additional initialization if needed
        Log.d("BootReceiver", "Device booted - SMS receiver is active")
    }
}
