package com.personal.yearinpixels.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.personal.yearinpixels.util.Prefs

/** Alarms do not survive a restart or an app update: set the reminder again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        if (Prefs(context).reminderOn) ReminderScheduler.schedule(context)
    }
}
