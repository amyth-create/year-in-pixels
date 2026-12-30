package com.personal.yearinpixels.util

import android.content.Context

/** The reminder setting of this phone. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var reminderOn: Boolean
        get() = sp.getBoolean("reminder_on", false)
        set(value) = sp.edit().putBoolean("reminder_on", value).apply()

    /** Minutes after midnight. 21:00 by default. */
    var reminderMinutes: Int
        get() = sp.getInt("reminder_minutes", 21 * 60)
        set(value) = sp.edit().putInt("reminder_minutes", value).apply()
}
