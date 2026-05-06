package com.smishing.detector.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.smishing.detector.service.SmishingDetectionService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            context.startForegroundService(
                Intent(context, SmishingDetectionService::class.java)
            )
        }
    }
}
