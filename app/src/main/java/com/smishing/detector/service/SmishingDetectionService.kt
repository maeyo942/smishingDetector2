package com.smishing.detector.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smishing.detector.R
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.data.ScannedMessage
import com.smishing.detector.model.LanguageDetector
import com.smishing.detector.model.SmishingClassifier
import com.smishing.detector.receiver.SmsReceiver
import com.smishing.detector.ui.MainActivity
import com.smishing.detector.ui.MessageDetailActivity
import com.smishing.detector.util.ContactResolver
import com.smishing.detector.util.SpoofDetector
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicInteger

class SmishingDetectionService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var classifier: SmishingClassifier
    private val notifCounter = AtomicInteger(2000)

    companion object {
        private const val TAG = "SmishingService"
        const val CHANNEL_FOREGROUND = "smishing_fg"
        const val CHANNEL_ALERTS     = "smishing_alerts"
        const val CHANNEL_QUARANTINE = "smishing_quarantine"
        const val NOTIF_FG_ID        = 1001

        private const val PREFS = "smishing_prefs"
        private const val KEY_AUTO_QUARANTINE = "auto_quarantine"
        private const val QUARANTINE_THRESHOLD = 0.90f
    }

    override fun onCreate() {
        super.onCreate()
        createChannels()
        startForeground(NOTIF_FG_ID, buildFgNotification())
        classifier = SmishingClassifier(applicationContext)
        serviceScope.launch { classifier.load() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val sender  = intent?.getStringExtra(SmsReceiver.EXTRA_SENDER)
        val message = intent?.getStringExtra(SmsReceiver.EXTRA_MESSAGE)

        if (!sender.isNullOrBlank() && !message.isNullOrBlank()) {
            serviceScope.launch {
                processSms(sender, message)
                stopSelf(startId)
            }
        }
        return START_STICKY
    }

    private suspend fun processSms(sender: String, message: String) {
        try {
            // Wait for model if still loading
            var waited = 0
            while (!classifier.isLoaded && waited < 5000) {
                delay(200); waited += 200
            }

            // 1. Run ML classification (includes language detection)
            val result = classifier.predict(message)
            Log.d(TAG, "[${result.label}] ${result.confidence} — $sender — ${result.detectedLanguage}")

            // 2. Resolve contact name
            val contactName = ContactResolver.resolveName(applicationContext, sender)

            // 3. Check for sender ID spoofing
            val spoofResult = SpoofDetector.checkSender(sender)
            if (spoofResult.isSuspicious) {
                Log.w(TAG, "Possible sender spoofing: ${spoofResult.reason}")
            }

            // 4. Determine quarantine status
            val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
            val autoQuarantine = prefs.getBoolean(KEY_AUTO_QUARANTINE, true)
            val scamProbability = if (result.isScam) result.confidence else (1f - result.confidence)
            val shouldQuarantine = autoQuarantine && result.isScam && scamProbability >= QUARANTINE_THRESHOLD

            // 5. Save to database
            val db = AppDatabase.getDatabase(applicationContext)
            val displayName = contactName ?: sender
            val row = ScannedMessage(
                sender = sender,
                messageBody = message,
                isScam = result.isScam,
                confidence = result.confidence,
                isQuarantined = shouldQuarantine,
                detectedLanguage = result.detectedLanguage,
                contactName = contactName
            )
            val id = db.scannedMessageDao().insert(row).toInt()

            // 6. Handle auto-delete
            handleAutoDelete(db)

            // 7. Send notifications
            val langFlag = LanguageDetector.getFlagEmoji(result.detectedLanguage)
            val langName = LanguageDetector.getLanguageName(result.detectedLanguage)

            if (shouldQuarantine) {
                notifyQuarantined(displayName, message, result.confidence, id, langFlag, spoofResult)
                // Attempt to suppress native SMS notification
                try {
                    val nm = notificationManager()
                    // Cancel recent notifications from the SMS app (best-effort)
                    // Note: This only cancels our own notifications — full suppression requires NotificationListenerService
                } catch (e: Exception) {
                    Log.w(TAG, "Could not suppress SMS notification: ${e.message}")
                }
            } else if (result.isScam) {
                notifyScam(displayName, message, result.confidence, id, langFlag, langName, spoofResult)
            } else {
                notifySafe(displayName, id, langFlag)
            }

        } catch (e: Exception) {
            Log.e(TAG, "processSms error: ${e.message}", e)
        }
    }

    private suspend fun handleAutoDelete(db: AppDatabase) {
        try {
            val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
            val autoDeleteDays = prefs.getString("auto_delete_days", "never") ?: "never"
            if (autoDeleteDays != "never") {
                val days = autoDeleteDays.toIntOrNull() ?: return
                val cutoff = System.currentTimeMillis() - (days.toLong() * 24 * 60 * 60 * 1000)
                db.scannedMessageDao().deleteOlderThan(cutoff)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Auto-delete failed: ${e.message}")
        }
    }

    private fun notifyQuarantined(sender: String, body: String, conf: Float, id: Int,
                                   langFlag: String, spoofResult: SpoofDetector.SpoofResult) {
        val pct = (conf * 100).toInt()
        val preview = body.take(80) + if (body.length > 80) "…" else ""
        val pi = detailPendingIntent(id)

        val spoofWarning = if (spoofResult.isSuspicious)
            "\n⚠️ ${spoofResult.reason}" else ""

        val n = NotificationCompat.Builder(this, CHANNEL_QUARANTINE)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle("🚫 Message Quarantined")
            .setContentText("$langFlag From: $sender • $pct% threat")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$langFlag From: $sender\n\n\"$preview\"\n\nAuto-quarantined: $pct% threat confidence$spoofWarning"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setColor(Color.parseColor("#B71C1C"))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        notificationManager().notify(notifCounter.getAndIncrement(), n)
    }

    private fun notifyScam(sender: String, body: String, conf: Float, id: Int,
                           langFlag: String, langName: String,
                           spoofResult: SpoofDetector.SpoofResult) {
        val pct     = (conf * 100).toInt()
        val preview = body.take(100) + if (body.length > 100) "…" else ""
        val pi      = detailPendingIntent(id)

        val spoofWarning = if (spoofResult.isSuspicious)
            "\n⚠️ ${spoofResult.reason}" else ""

        val n = NotificationCompat.Builder(this, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle(getString(R.string.notif_scam_title))
            .setContentText("$langFlag From: $sender  •  $pct% threat confidence")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$langFlag From: $sender\nLanguage: $langName\n\n\"$preview\"\n\nThreat confidence: $pct%$spoofWarning"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setColor(Color.parseColor("#D32F2F"))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .addAction(R.drawable.ic_warning, getString(R.string.notif_view_details), pi)
            .build()

        notificationManager().notify(notifCounter.getAndIncrement(), n)
    }

    private fun notifySafe(sender: String, id: Int, langFlag: String) {
        val n = NotificationCompat.Builder(this, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_check)
            .setContentTitle(getString(R.string.notif_safe_title))
            .setContentText("$langFlag From: $sender — no threat detected")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(detailPendingIntent(id))
            .build()

        notificationManager().notify(notifCounter.getAndIncrement(), n)
    }

    private fun detailPendingIntent(msgId: Int): PendingIntent {
        val i = Intent(this, MessageDetailActivity::class.java).apply {
            putExtra(MessageDetailActivity.EXTRA_MESSAGE_ID, msgId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this, msgId, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildFgNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_FOREGROUND)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(getString(R.string.notif_fg_title))
            .setContentText(getString(R.string.notif_fg_text))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = notificationManager()
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_FOREGROUND, "Background Protection",
                    NotificationManager.IMPORTANCE_MIN).apply {
                    description = "Keeps detector running"; setShowBadge(false)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ALERTS, "Smishing Alerts",
                    NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts for detected scam SMS"
                    enableLights(true); lightColor = Color.RED
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 400, 200, 400)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_QUARANTINE, "Quarantined Messages",
                    NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Notifications for auto-quarantined scam SMS"
                    enableLights(true); lightColor = Color.RED
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 600, 200, 600)
                }
            )
        }
    }

    private fun notificationManager() =
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
