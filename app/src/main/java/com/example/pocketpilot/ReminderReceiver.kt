package com.example.pocketpilot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationHelper = ReminderNotificationHelper(context)
        notificationHelper.showReminderNotification()
    }
}
