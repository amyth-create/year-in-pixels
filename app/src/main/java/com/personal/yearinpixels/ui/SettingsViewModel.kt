package com.personal.yearinpixels.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.yearinpixels.data.AppDatabase
import com.personal.yearinpixels.data.Repository
import com.personal.yearinpixels.util.Moods
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(AppDatabase.getDatabase(app))

    /** Every colored day as CSV: date, mood (1 to 5), its name, the note. Empty when nothing is colored. */
    fun buildCsv(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val days = repo.allDays()
            if (days.isEmpty()) {
                onReady("")
                return@launch
            }
            val csv = StringBuilder("date,mood,label,note\n")
            for (day in days) {
                val label = if (day.mood in 1..5) Moods.name(getApplication(), day.mood) else ""
                csv.append(day.date).append(',').append(day.mood).append(',').append(label).append(',')
                    .append('"').append(day.note.replace("\"", "\"\"")).append('"').append('\n')
            }
            onReady(csv.toString())
        }
    }
}
