package com.personal.yearinpixels.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.personal.yearinpixels.R
import com.personal.yearinpixels.data.DayEntry
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Moods
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min

/** The year on one page: 12 months across, 31 days down, one square per day. */
class YearGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    /** Called with the ISO date of the square that was tapped. */
    var onDayClick: ((String) -> Unit)? = null

    private var year = LocalDate.now().year
    private var moods: Map<String, Int> = emptyMap()

    private val labelWidth = dp(24f)
    private val headerHeight = dp(24f)
    private val gap = dp(3f)
    private val radius = dp(4f)
    private var cell = dp(24f)
    private var gridLeft = 0f

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f) }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = dp(2f); color = ContextCompat.getColor(context, R.color.text_primary)
    }
    private val dayText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary); textSize = sp(11f); textAlign = Paint.Align.RIGHT
    }
    private val monthText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary); textSize = sp(12f)
        textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD
    }
    private val emptyColor = ContextCompat.getColor(context, R.color.border)
    private val futureColor = ContextCompat.getColor(context, R.color.border_faint)
    private val rect = RectF()
    private val monthLetters = Month.values().map { it.getDisplayName(TextStyle.NARROW, Locale.getDefault()) }

    fun setData(year: Int, entries: List<DayEntry>) {
        this.year = year
        moods = entries.associate { it.date to it.mood }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val room = width - paddingLeft - paddingRight - labelWidth - 11 * gap
        cell = min(dp(30f), room / 12f)
        val height = paddingTop + paddingBottom + headerHeight + 31 * cell + 30 * gap
        setMeasuredDimension(width, height.toInt() + 1)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val gridWidth = labelWidth + 12 * cell + 11 * gap
        gridLeft = paddingLeft + (width - paddingLeft - paddingRight - gridWidth) / 2f + labelWidth
        val top = paddingTop + headerHeight
        val today = Dates.today()

        for (month in 0 until 12) {
            val x = gridLeft + month * (cell + gap)
            canvas.drawText(monthLetters[month], x + cell / 2f, paddingTop + headerHeight - dp(8f), monthText)
        }
        for (day in 1..31) {
            val y = top + (day - 1) * (cell + gap)
            canvas.drawText(day.toString(), gridLeft - dp(6f), y + cell / 2f + dayText.textSize * 0.36f, dayText)
            for (month in 0 until 12) {
                if (day > YearMonth.of(year, month + 1).lengthOfMonth()) continue
                val key = Dates.key(year, month + 1, day)
                val x = gridLeft + month * (cell + gap)
                rect.set(x, y, x + cell, y + cell)
                val mood = moods[key]
                if (mood != null && mood in 1..5) {
                    fill.color = Moods.color(context, mood)
                    canvas.drawRoundRect(rect, radius, radius, fill)
                } else {
                    outline.color = if (key > today) futureColor else emptyColor
                    rect.inset(outline.strokeWidth / 2f, outline.strokeWidth / 2f)
                    canvas.drawRoundRect(rect, radius, radius, outline)
                }
                if (key == today) {
                    rect.set(x - dp(2.5f), y - dp(2.5f), x + cell + dp(2.5f), y + cell + dp(2.5f))
                    canvas.drawRoundRect(rect, radius + dp(2f), radius + dp(2f), ring)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) return true
        if (event.action != MotionEvent.ACTION_UP) return super.onTouchEvent(event)
        val month = ((event.x - gridLeft) / (cell + gap)).toInt()
        val day = ((event.y - paddingTop - headerHeight) / (cell + gap)).toInt() + 1
        if (event.x < gridLeft || event.y < paddingTop + headerHeight || month !in 0..11 || day !in 1..31) return true
        if (day > YearMonth.of(year, month + 1).lengthOfMonth()) return true
        performClick()
        onDayClick?.invoke(Dates.key(year, month + 1, day))
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun dp(value: Float) = value * resources.displayMetrics.density
    private fun sp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
