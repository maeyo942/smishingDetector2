package com.smishing.detector.ui

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.smishing.detector.R
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.databinding.ActivitySettingsBinding
import com.smishing.detector.util.BiometricLockManager
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    companion object {
        private const val PREFS = "smishing_prefs"
        private const val KEY_PROTECTION = "protection_enabled"
        private const val KEY_AUTOSTART = "autostart_enabled"
        private const val KEY_THREAT_ALERTS = "threat_alerts"
        private const val KEY_SAFE_ALERTS = "safe_alerts"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_AUTO_QUARANTINE = "auto_quarantine"
        private const val KEY_AUTO_DELETE = "auto_delete_days"
        private const val KEY_BIOMETRIC = "biometric_lock_enabled"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        // Load saved states — Protection
        binding.switchProtection.isChecked = prefs.getBoolean(KEY_PROTECTION, true)
        binding.switchAutoStart.isChecked = prefs.getBoolean(KEY_AUTOSTART, true)

        // Notifications
        binding.switchThreatAlerts.isChecked = prefs.getBoolean(KEY_THREAT_ALERTS, true)
        binding.switchSafeAlerts.isChecked = prefs.getBoolean(KEY_SAFE_ALERTS, false)

        // Security
        binding.switchAutoQuarantine.isChecked = prefs.getBoolean(KEY_AUTO_QUARANTINE, true)
        binding.switchBiometric.isChecked = prefs.getBoolean(KEY_BIOMETRIC, false)

        // Appearance
        val darkMode = prefs.getInt(KEY_DARK_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        updateDarkModeLabel(darkMode)

        // Privacy
        val autoDelete = prefs.getString(KEY_AUTO_DELETE, "never") ?: "never"
        updateAutoDeleteLabel(autoDelete)

        // ═══ Switch listeners ═══

        binding.switchProtection.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_PROTECTION, checked).apply()
        }

        binding.switchAutoStart.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_AUTOSTART, checked).apply()
        }

        binding.switchThreatAlerts.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_THREAT_ALERTS, checked).apply()
        }

        binding.switchSafeAlerts.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_SAFE_ALERTS, checked).apply()
        }

        binding.switchAutoQuarantine.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_AUTO_QUARANTINE, checked).apply()
        }

        binding.switchBiometric.setOnCheckedChangeListener { _, checked ->
            if (checked && !BiometricLockManager.isAvailable(this)) {
                Toast.makeText(this, "Biometric / device lock not available on this device", Toast.LENGTH_LONG).show()
                binding.switchBiometric.isChecked = false
                return@setOnCheckedChangeListener
            }
            BiometricLockManager.setEnabled(this, checked)
        }

        // ═══ Row click listeners ═══

        binding.rowDarkMode.setOnClickListener { showDarkModeDialog() }

        binding.rowAutoDelete.setOnClickListener { showAutoDeleteDialog() }

        binding.rowClearHistory.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.clear_title)
                .setMessage(R.string.clear_message)
                .setPositiveButton(R.string.clear_confirm) { _, _ ->
                    lifecycleScope.launch {
                        AppDatabase.getDatabase(applicationContext)
                            .scannedMessageDao().deleteAll()
                    }
                }
                .setNegativeButton(R.string.clear_cancel, null)
                .show()
        }

        binding.rowStatistics.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }

        binding.rowEducation.setOnClickListener {
            startActivity(Intent(this, EducationActivity::class.java))
        }

        binding.rowAbout.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_about, null)
            AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton(R.string.about_dismiss, null)
                .show()
        }
    }

    private fun showDarkModeDialog() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val current = prefs.getInt(KEY_DARK_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val options = arrayOf(
            getString(R.string.settings_dark_mode_system),
            getString(R.string.settings_dark_mode_on),
            getString(R.string.settings_dark_mode_off)
        )
        val modes = intArrayOf(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_NO
        )
        val checkedIndex = modes.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(R.string.dark_mode_title)
            .setSingleChoiceItems(options, checkedIndex) { dialog, which ->
                val mode = modes[which]
                prefs.edit().putInt(KEY_DARK_MODE, mode).apply()
                AppCompatDelegate.setDefaultNightMode(mode)
                updateDarkModeLabel(mode)
                dialog.dismiss()
            }
            .show()
    }

    private fun showAutoDeleteDialog() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val current = prefs.getString(KEY_AUTO_DELETE, "never") ?: "never"
        val options = arrayOf("7 days", "30 days", "90 days", "Never")
        val values = arrayOf("7", "30", "90", "never")
        val checkedIndex = values.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(R.string.settings_auto_delete_title)
            .setSingleChoiceItems(options, checkedIndex) { dialog, which ->
                val value = values[which]
                prefs.edit().putString(KEY_AUTO_DELETE, value).apply()
                updateAutoDeleteLabel(value)
                dialog.dismiss()
            }
            .show()
    }

    private fun updateDarkModeLabel(mode: Int) {
        binding.tvDarkModeValue.text = when (mode) {
            AppCompatDelegate.MODE_NIGHT_YES -> getString(R.string.settings_dark_mode_on)
            AppCompatDelegate.MODE_NIGHT_NO -> getString(R.string.settings_dark_mode_off)
            else -> getString(R.string.settings_dark_mode_system)
        }
    }

    private fun updateAutoDeleteLabel(value: String) {
        binding.tvAutoDeleteValue.text = when (value) {
            "7" -> "7 days"
            "30" -> "30 days"
            "90" -> "90 days"
            else -> "Never"
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
