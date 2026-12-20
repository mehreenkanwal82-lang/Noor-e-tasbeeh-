package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.ReminderEntity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 0)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Noor-e-Tasbeeh"
        val message = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE)
            ?: "Take a peaceful moment for your daily Zikr."
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, -1)

        ReminderScheduler.showNotification(context, id, title, message)

        // Reschedule for next day automatically
        if (hour in 0..23 && minute in 0..59) {
            ReminderScheduler.scheduleReminder(
                context,
                ReminderEntity(
                    id = id,
                    title = title,
                    message = message,
                    hour = hour,
                    minute = minute,
                    isEnabled = true
                )
            )
        }
    }
}
