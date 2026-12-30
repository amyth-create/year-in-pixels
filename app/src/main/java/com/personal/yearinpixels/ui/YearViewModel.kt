package com.personal.yearinpixels.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import com.personal.yearinpixels.data.AppDatabase
import com.personal.yearinpixels.data.DayEntry
import com.personal.yearinpixels.data.Repository
import java.time.LocalDate

class YearViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(AppDatabase.getDatabase(app))

    private val _year = MutableLiveData(LocalDate.now().year)
    val year: LiveData<Int> = _year

    /** The colored days of the year on screen. */
    val entries: LiveData<List<DayEntry>> = _year.switchMap { repo.getYear(it).asLiveData() }

    fun shiftYear(by: Int) {
        _year.value = (_year.value ?: LocalDate.now().year) + by
    }
}
