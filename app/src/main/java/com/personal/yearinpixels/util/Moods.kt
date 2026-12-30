package com.personal.yearinpixels.util

import android.content.Context
import androidx.core.content.ContextCompat
import com.personal.yearinpixels.R

/** The scale: 1 rough (red), 2 low, 3 meh (blue), 4 good, 5 great (green). Index 0 is unused. */
object Moods {
    val colorRes = intArrayOf(0, R.color.mood_1, R.color.mood_2, R.color.mood_3, R.color.mood_4, R.color.mood_5)
    val nameRes = intArrayOf(0, R.string.mood_1, R.string.mood_2, R.string.mood_3, R.string.mood_4, R.string.mood_5)

    /** The lighter chips take a dark check mark. */
    private val darkCheck = booleanArrayOf(false, false, false, false, true, true)

    fun color(context: Context, mood: Int): Int = ContextCompat.getColor(context, colorRes[mood])
    fun name(context: Context, mood: Int): String = context.getString(nameRes[mood])
    fun checkColor(context: Context, mood: Int): Int =
        ContextCompat.getColor(context, if (darkCheck[mood]) R.color.check_dark else R.color.check_light)
}
