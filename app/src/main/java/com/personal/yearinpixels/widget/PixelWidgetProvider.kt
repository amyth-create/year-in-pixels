package com.personal.yearinpixels.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.personal.yearinpixels.MainActivity
import com.personal.yearinpixels.R
import com.personal.yearinpixels.data.AppDatabase
import com.personal.yearinpixels.data.DayEntry
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Moods
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Home screen widget: today's color as a word and five chips. A tap on a chip colors today,
 * a second tap on the same chip takes the color off again (unless the day has a note).
 * A tap on the head opens today's editor in the app.
 */
class PixelWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                render(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_RATE) return
        val mood = intent.getIntExtra(EXTRA_MOOD, 0)
        if (mood !in 1..5) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getDatabase(context).dayEntryDao()
                val date = Dates.today()
                val current = dao.getDay(date)
                when {
                    current == null -> dao.upsert(DayEntry(date, mood))
                    current.mood != mood -> dao.upsert(current.copy(mood = mood, updatedAt = System.currentTimeMillis()))
                    current.note.isBlank() -> dao.deleteByDate(date)
                }
                render(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_RATE = "com.personal.yearinpixels.action.RATE"
        const val EXTRA_MOOD = "mood"
        private val CHIPS = intArrayOf(R.id.widget_m1, R.id.widget_m2, R.id.widget_m3, R.id.widget_m4, R.id.widget_m5)

        /** Call after the app changes a day, so the widget shows it. */
        fun refreshAll(context: Context) {
            val app = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch { render(app) }
        }

        private suspend fun render(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PixelWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val today = Dates.today()
            val entry = AppDatabase.getDatabase(context).dayEntryDao().getDay(today)
            val views = RemoteViews(context.packageName, R.layout.widget_pixels)
            views.setTextViewText(
                R.id.tv_widget_mood,
                if (entry != null) Moods.name(context, entry.mood) else context.getString(R.string.blank)
            )
            for (mood in 1..5) {
                val id = CHIPS[mood - 1]
                val picked = entry?.mood == mood
                views.setTextViewText(id, if (picked) "\u2713" else "")
                views.setContentDescription(
                    id, Moods.name(context, mood) + if (picked) ", " + context.getString(R.string.picked) else ""
                )
                val rate = Intent(context, PixelWidgetProvider::class.java)
                    .setAction(ACTION_RATE)
                    .putExtra(EXTRA_MOOD, mood)
                views.setOnClickPendingIntent(
                    id,
                    PendingIntent.getBroadcast(context, mood, rate, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
            }
            val open = Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_OPEN_DATE, today)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            views.setOnClickPendingIntent(
                R.id.widget_head,
                PendingIntent.getActivity(context, 300, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            manager.updateAppWidget(ids, views)
        }
    }
}
