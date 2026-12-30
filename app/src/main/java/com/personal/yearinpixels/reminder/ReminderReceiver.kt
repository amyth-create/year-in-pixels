package com.personal.yearinpixels.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.personal.yearinpixels.data.AppDatabase
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Fires at the reminder time: notifies only if today has no color yet, then sets tomorrow's alarm. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!Prefs(context).reminderOn) return
        ReminderScheduler.schedule(context)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = Dates.today()
                if (AppDatabase.getDatabase(context).dayEntryDao().getDay(today) == null) {
                    Notifications.showReminder(context, today)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
