package com.personal.yearinpixels.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.personal.yearinpixels.data.AppDatabase
import com.personal.yearinpixels.data.DayEntry
import com.personal.yearinpixels.data.Repository
import com.personal.yearinpixels.widget.PixelWidgetProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DayViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(AppDatabase.getDatabase(app))

    fun entry(date: String): LiveData<DayEntry?> = repo.getDay(date).asLiveData()

    // NonCancellable: a save made while the screen closes must still reach the database.
    fun save(date: String, mood: Int, note: String) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                repo.saveDay(DayEntry(date, mood, note.trim().take(NOTE_MAX)))
                PixelWidgetProvider.refreshAll(getApplication())
            }
        }
    }

    fun clear(date: String) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                repo.clearDay(date)
                PixelWidgetProvider.refreshAll(getApplication())
            }
        }
    }

    companion object {
        const val NOTE_MAX = 160
    }
}
