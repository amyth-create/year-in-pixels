package com.personal.yearinpixels.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.personal.yearinpixels.R
import com.personal.yearinpixels.databinding.FragmentSettingsBinding
import com.personal.yearinpixels.reminder.Notifications
import com.personal.yearinpixels.reminder.ReminderScheduler
import com.personal.yearinpixels.util.Dates
import com.personal.yearinpixels.util.Prefs
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var prefs: Prefs

    // Android 13 and later ask the person before an app may notify.
    private val askToNotify = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) turnOn() else {
            _binding?.swReminder?.isChecked = false
            _binding?.tvReminderNote?.setText(R.string.reminder_blocked_note)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.swReminder.isChecked = prefs.reminderOn && Notifications.allowed(requireContext())
        binding.swReminder.setOnCheckedChangeListener { _, checked ->
            when {
                !checked -> turnOff()
                Notifications.allowed(requireContext()) -> turnOn()
                Build.VERSION.SDK_INT >= 33 -> askToNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> {
                    binding.swReminder.isChecked = false
                    binding.tvReminderNote.setText(R.string.reminder_blocked_note)
                }
            }
        }

        binding.btnTime.setOnClickListener { pickTime() }
        binding.btnTest.setOnClickListener {
            if (Notifications.allowed(requireContext())) Notifications.showReminder(requireContext(), Dates.today(), test = true)
            else Toast.makeText(requireContext(), R.string.test_blocked, Toast.LENGTH_LONG).show()
        }
        binding.btnExport.setOnClickListener { export() }
        render()
    }

    private fun turnOn() {
        prefs.reminderOn = true
        ReminderScheduler.schedule(requireContext())
        render()
    }

    private fun turnOff() {
        prefs.reminderOn = false
        ReminderScheduler.cancel(requireContext())
        render()
    }

    private fun pickTime() {
        val minutes = prefs.reminderMinutes
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(if (DateFormat.is24HourFormat(requireContext())) TimeFormat.CLOCK_24H else TimeFormat.CLOCK_12H)
            .setHour(minutes / 60)
            .setMinute(minutes % 60)
            .setTitleText(R.string.reminder_time)
            .build()
        picker.addOnPositiveButtonClickListener {
            prefs.reminderMinutes = picker.hour * 60 + picker.minute
            if (prefs.reminderOn) ReminderScheduler.schedule(requireContext())
            render()
        }
        picker.show(childFragmentManager, "reminder_time")
    }

    private fun render() {
        val minutes = prefs.reminderMinutes
        val time = LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
        binding.btnTime.text = time
        binding.tvReminderNote.text =
            if (binding.swReminder.isChecked) getString(R.string.reminder_on_note, time)
            else getString(R.string.reminder_off_note)
    }

    private fun export() {
        viewModel.buildCsv { csv ->
            if (_binding == null) return@buildCsv
            if (csv.isEmpty()) {
                Toast.makeText(requireContext(), R.string.export_empty, Toast.LENGTH_SHORT).show()
                return@buildCsv
            }
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                .putExtra(Intent.EXTRA_TEXT, csv)
            startActivity(Intent.createChooser(send, getString(R.string.export)))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
