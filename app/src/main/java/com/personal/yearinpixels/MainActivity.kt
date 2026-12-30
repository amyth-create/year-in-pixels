package com.personal.yearinpixels

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import com.personal.yearinpixels.databinding.ActivityMainBinding
import com.personal.yearinpixels.reminder.Notifications
import com.personal.yearinpixels.reminder.ReminderScheduler
import com.personal.yearinpixels.util.Prefs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Notifications.ensureChannel(this)
        if (Prefs(this).reminderOn) ReminderScheduler.schedule(this)   // keeps the alarm alive
        if (savedInstanceState == null) openDayFrom(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        openDayFrom(intent)
    }

    /** A tap on the reminder or on the widget's head opens that day's editor. */
    private fun openDayFrom(intent: Intent?) {
        val date = intent?.getStringExtra(EXTRA_OPEN_DATE) ?: return
        intent.removeExtra(EXTRA_OPEN_DATE)
        val host = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val nav = host.navController
        if (nav.currentDestination?.id == R.id.dayFragment) nav.popBackStack()
        nav.navigate(R.id.dayFragment, bundleOf("date" to date))
    }

    companion object {
        const val EXTRA_OPEN_DATE = "open_date"
    }
}
