package com.smishing.detector.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * Notification listener service that can suppress incoming SMS notifications
 * for quarantined senders. Requires the user to grant "Notification Access"
 * permission in device settings.
 */
class SmishingNotificationListener : NotificationListenerService() {

    companion object {
        private const val TAG = "SmishNotifListener"
        // Common SMS app package names
        private val SMS_PACKAGES = setOf(
            "com.google.android.apps.messaging",
            "com.android.mms",
            "com.samsung.android.messaging",
            "com.xiaomi.mms"
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        // Only monitor notifications from SMS apps
        if (sbn.packageName !in SMS_PACKAGES) return

        val prefs = getSharedPreferences("smishing_prefs", MODE_PRIVATE)
        val autoQuarantine = prefs.getBoolean("auto_quarantine", true)
        if (!autoQuarantine) return

        // Check if we should suppress this notification
        // The actual quarantine check happens in SmishingDetectionService,
        // which sets a flag before this notification listener fires.
        val suppressFlag = prefs.getBoolean("suppress_next_sms_notif", false)
        if (suppressFlag) {
            try {
                cancelNotification(sbn.key)
                prefs.edit().putBoolean("suppress_next_sms_notif", false).apply()
                Log.d(TAG, "Suppressed SMS notification from: ${sbn.packageName}")
            } catch (e: Exception) {
                Log.w(TAG, "Failed to cancel notification: ${e.message}")
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d(TAG, "Notification listener connected")
    }
}
