package com.smishing.detector.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import androidx.work.*
import com.smishing.detector.R
import com.smishing.detector.databinding.ActivitySplashBinding
import com.smishing.detector.service.WeeklyReportWorker
import com.smishing.detector.util.BiometricLockManager
import java.util.concurrent.TimeUnit

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate splash elements
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in).apply { duration = 600 }
        binding.ivSplashIcon.startAnimation(fadeIn)
        binding.tvSplashStatus.startAnimation(fadeIn)

        // Schedule weekly report worker (idempotent — uses unique work name)
        scheduleWeeklyReport()

        Handler(Looper.getMainLooper()).postDelayed({
            proceedAfterSplash()
        }, 2000)
    }

    private fun proceedAfterSplash() {
        val prefs = getSharedPreferences("smishing_prefs", MODE_PRIVATE)
        val onboarded = prefs.getBoolean("onboarded", false)

        if (!onboarded) {
            navigateTo(OnboardingActivity::class.java)
            return
        }

        // Check if biometric lock is enabled
        if (BiometricLockManager.isEnabled(this)) {
            BiometricLockManager.authenticate(
                activity = this as FragmentActivity,
                onSuccess = {
                    navigateTo(MainActivity::class.java)
                },
                onFailure = {
                    // Authentication failed — close the app
                    finishAffinity()
                }
            )
        } else {
            navigateTo(MainActivity::class.java)
        }
    }

    private fun navigateTo(activityClass: Class<*>) {
        startActivity(Intent(this, activityClass))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun scheduleWeeklyReport() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<WeeklyReportWorker>(
            7, TimeUnit.DAYS
        ).setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.DAYS)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            WeeklyReportWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
