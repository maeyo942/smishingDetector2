package com.smishing.detector.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.smishing.detector.service.SmishingDetectionService

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsReceiver"
        const val EXTRA_SENDER = "extra_sender"
        const val EXTRA_MESSAGE = "extra_message"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        // Merge multi-part messages by sender
        val grouped = linkedMapOf<String, StringBuilder>()
        for (sms in messages) {
            val sender = sms.originatingAddress ?: "Unknown"
            grouped.getOrPut(sender) { StringBuilder() }.append(sms.messageBody)
        }

        for ((sender, body) in grouped) {
            Log.d(TAG, "Received SMS from $sender")
            val serviceIntent = Intent(context, SmishingDetectionService::class.java).apply {
                putExtra(EXTRA_SENDER, sender)
                putExtra(EXTRA_MESSAGE, body.toString())
            }
            context.startForegroundService(serviceIntent)
        }
    }
}
