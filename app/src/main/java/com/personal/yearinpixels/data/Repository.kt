package com.personal.yearinpixels.data

import kotlinx.coroutines.flow.Flow

class Repository(private val db: AppDatabase) {

    // Reads
    fun getYear(year: Int): Flow<List<DayEntry>> = db.dayEntryDao().observeYear("$year-%")
    fun getDay(date: String): Flow<DayEntry?> = db.dayEntryDao().observeDay(date)
    suspend fun dayNow(date: String): DayEntry? = db.dayEntryDao().getDay(date)
    suspend fun allDays(): List<DayEntry> = db.dayEntryDao().getAll()

    // Writes
    suspend fun saveDay(entry: DayEntry) = db.dayEntryDao().upsert(entry)
    suspend fun clearDay(date: String) = db.dayEntryDao().deleteByDate(date)
}
