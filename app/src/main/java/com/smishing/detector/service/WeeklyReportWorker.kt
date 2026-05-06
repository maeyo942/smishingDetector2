package com.smishing.detector.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smishing.detector.R
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.model.LanguageDetector
import com.smishing.detector.ui.MainActivity

/**
 * Runs every Monday to send a weekly security report notification
 * summarising the past 7 days of SMS protection activity.
 */
class WeeklyReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "WeeklyReport"
        const val CHANNEL_WEEKLY = "smishing_weekly_report"
        private const val NOTIF_ID = 3001
        const val WORK_NAME = "weekly_security_report"
    }

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)

            val totalScanned = db.scannedMessageDao().getTotalCountSince(sevenDaysAgo)
            val threatsBlocked = db.scannedMessageDao().getScamCountSince(sevenDaysAgo)
            val safeMessages = db.scannedMessageDao().getSafeCountSince(sevenDaysAgo)
            val quarantined = db.scannedMessageDao().getQuarantinedCountSince(sevenDaysAgo)
            val langBreakdown = db.scannedMessageDao().getLanguageBreakdownSince(sevenDaysAgo)

            // Build language summary
            val langSummary = if (langBreakdown.isNotEmpty()) {
                langBreakdown.joinToString(", ") { lc ->
                    "${LanguageDetector.getFlagEmoji(lc.detectedLanguage)} ${LanguageDetector.getLanguageName(lc.detectedLanguage)}: ${lc.count}"
                }
            } else {
                "No messages scanned"
            }

            // Create notification
            createReportChannel()

            val pi = PendingIntent.getActivity(
                applicationContext, 0,
                Intent(applicationContext, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )

            val title = "\uD83D\uDEE1\uFE0F Weekly Security Report"
            val shortText = "$totalScanned scanned • $threatsBlocked threats blocked"
            val fullText = buildString {
                append("📊 This Week's Protection Summary\n\n")
                append("✅ Messages scanned: $totalScanned\n")
                append("🔴 Threats detected: $threatsBlocked\n")
                append("🟢 Safe messages: $safeMessages\n")
                if (quarantined > 0) {
                    append("🚫 Auto-quarantined: $quarantined\n")
                }
                append("\n📍 Languages detected:\n$langSummary\n")
                append("\nSmishGuard is protecting you 24/7.")
            }

            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_WEEKLY)
                .setSmallIcon(R.drawable.ic_shield)
                .setContentTitle(title)
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setColor(Color.parseColor("#1B2A4A"))
                .build()

            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, notification)

            Log.d(TAG, "Weekly report sent: $totalScanned scanned, $threatsBlocked threats")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Weekly report failed: ${e.message}", e)
            Result.retry()
        }
    }

    private fun createReportChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_WEEKLY) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_WEEKLY, "Weekly Security Reports",
                        NotificationManager.IMPORTANCE_DEFAULT).apply {
                        description = "Weekly summary of SMS protection activity"
                    }
                )
            }
        }
    }
}
