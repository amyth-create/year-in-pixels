package com.personal.yearinpixels.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One colored day. [date] is an ISO date such as 2027-03-14; [mood] runs from 1 (rough) to 5 (great). */
@Entity(tableName = "day_entries")
data class DayEntry(
    @PrimaryKey val date: String,
    val mood: Int,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
