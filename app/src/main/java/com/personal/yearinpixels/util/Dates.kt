package com.personal.yearinpixels.util

import android.content.Context
import com.personal.yearinpixels.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Days are stored and passed around as ISO dates, such as 2027-03-14, so they sort as text. */
object Dates {

    fun today(): String = LocalDate.now().toString()

    fun key(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun parse(key: String): LocalDate = LocalDate.parse(key)

    /** "Sunday 14 March" */
    fun longDate(key: String): String =
        parse(key).format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))

    /** "Today", "Yesterday", "3 days ago", "In 2 days" */
    fun relative(context: Context, key: String): String {
        val diff = ChronoUnit.DAYS.between(LocalDate.now(), parse(key)).toInt()
        return when {
            diff == 0 -> context.getString(R.string.today)
            diff == -1 -> context.getString(R.string.yesterday)
            diff == 1 -> context.getString(R.string.tomorrow)
            diff < 0 -> context.getString(R.string.days_ago, -diff)
            else -> context.getString(R.string.in_days, diff)
        }
    }
}
