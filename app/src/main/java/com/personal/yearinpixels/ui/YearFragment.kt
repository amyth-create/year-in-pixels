package com.personal.yearinpixels.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.personal.yearinpixels.R
import com.personal.yearinpixels.data.DayEntry
import com.personal.yearinpixels.databinding.FragmentYearBinding
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Moods
import java.time.LocalDate
import java.time.Year

class YearFragment : Fragment() {

    private var _binding: FragmentYearBinding? = null
    private val binding get() = _binding!!

    private val viewModel: YearViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentYearBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tallies = listOf(binding.tally1, binding.tally2, binding.tally3, binding.tally4, binding.tally5)
        tallies.forEachIndexed { index, item ->
            val mood = index + 1
            ViewCompat.setBackgroundTintList(item.vSwatch, ColorStateList.valueOf(Moods.color(requireContext(), mood)))
            item.tvName.setText(Moods.nameRes[mood])
        }

        binding.btnPrevYear.setOnClickListener { viewModel.shiftYear(-1) }
        binding.btnNextYear.setOnClickListener { viewModel.shiftYear(1) }
        binding.btnSettings.setOnClickListener { findNavController().navigate(R.id.action_year_to_settings) }
        binding.fabToday.setOnClickListener { openDay(Dates.today()) }
        binding.yearGrid.onDayClick = { date -> openDay(date) }

        viewModel.year.observe(viewLifecycleOwner) { year -> binding.tvYear.text = year.toString() }
        viewModel.entries.observe(viewLifecycleOwner) { entries ->
            val year = viewModel.year.value ?: LocalDate.now().year
            binding.yearGrid.setData(year, entries)
            showTally(year, entries)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.yearGrid.invalidate()   // the day may have changed while the app was away
    }

    private fun openDay(date: String) {
        findNavController().navigate(R.id.action_year_to_day, bundleOf("date" to date))
    }

    private fun showTally(year: Int, entries: List<DayEntry>) {
        val today = LocalDate.now()
        val todayKey = today.toString()
        val elapsed = when {
            year < today.year -> Year.of(year).length()
            year == today.year -> today.dayOfYear
            else -> 0
        }
        val colored = entries.filter { it.date <= todayKey }
        val counts = IntArray(6)
        colored.forEach { if (it.mood in 1..5) counts[it.mood]++ }

        // Nights in a row, counted back from today (or from yesterday while today is still blank).
        var streak = 0
        if (year == today.year) {
            val dates = colored.map { it.date }.toSet()
            var day = if (todayKey in dates) today else today.minusDays(1)
            while (day.year == year && day.toString() in dates) {
                streak++
                day = day.minusDays(1)
            }
        }

        binding.tvTally.text = if (streak >= 2) getString(R.string.tally_streak, colored.size, elapsed, streak)
        else getString(R.string.tally, colored.size, elapsed)
        listOf(binding.tally1, binding.tally2, binding.tally3, binding.tally4, binding.tally5)
            .forEachIndexed { index, item -> item.tvCount.text = counts[index + 1].toString() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
