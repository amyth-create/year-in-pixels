package com.personal.yearinpixels.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DayEntryDao {

    // Reactive reads for the screens
    @Query("SELECT * FROM day_entries WHERE date LIKE :yearPrefix ORDER BY date")
    fun observeYear(yearPrefix: String): Flow<List<DayEntry>>

    @Query("SELECT * FROM day_entries WHERE date = :date LIMIT 1")
    fun observeDay(date: String): Flow<DayEntry?>

    // One-shot reads for the reminder, the widget and the CSV export
    @Query("SELECT * FROM day_entries WHERE date = :date LIMIT 1")
    suspend fun getDay(date: String): DayEntry?

    @Query("SELECT * FROM day_entries ORDER BY date")
    suspend fun getAll(): List<DayEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DayEntry)

    @Query("DELETE FROM day_entries WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
