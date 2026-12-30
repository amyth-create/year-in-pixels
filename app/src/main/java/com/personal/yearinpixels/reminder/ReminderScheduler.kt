package com.personal.yearinpixels.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.personal.yearinpixels.util.Prefs
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * One alarm for the next reminder time. The receiver sets the following one when it fires,
 * so the reminder follows the clock through time zone and daylight saving changes.
 * The alarm is inexact (no special permission): the phone may deliver it a few minutes late.
 */
object ReminderScheduler {

    private fun pending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 100, Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(context: Context) {
        val minutes = Prefs(context).reminderMinutes
        var next = LocalDate.now().atTime(minutes / 60, minutes % 60)
        if (!next.isAfter(LocalDateTime.now())) next = next.plusDays(1)
        val at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context))
    }

    fun cancel(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.cancel(pending(context))
    }
}
