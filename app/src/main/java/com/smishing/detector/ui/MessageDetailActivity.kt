package com.smishing.detector.ui

import android.animation.ObjectAnimator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.smishing.detector.R
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.databinding.ActivityMessageDetailBinding
import com.smishing.detector.model.LanguageDetector
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MessageDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessageDetailBinding

    companion object {
        const val EXTRA_MESSAGE_ID = "extra_message_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessageDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val id = intent.getIntExtra(EXTRA_MESSAGE_ID, -1)
        if (id == -1) { finish(); return }

        lifecycleScope.launch {
            val dao = AppDatabase.getDatabase(applicationContext).scannedMessageDao()
            val msg = dao.getById(id) ?: run { finish(); return@launch }
            dao.markAsRead(id)

            runOnUiThread {
                val pct = (msg.confidence * 100).toInt()
                val sdf = SimpleDateFormat("MMMM d, yyyy 'at' HH:mm:ss", Locale.getDefault())

                // Contact name resolution display
                val displaySender = if (msg.contactName != null) {
                    "${msg.contactName} (${msg.sender})"
                } else {
                    "${msg.sender} (not in contacts)"
                }
                binding.tvSender.text = displaySender
                binding.tvTimestamp.text = sdf.format(Date(msg.timestamp))
                binding.tvMessageBody.text = msg.messageBody
                binding.tvConfidenceValue.text = "$pct%"

                // Language display
                val langCode = msg.detectedLanguage
                val flagEmoji = LanguageDetector.getFlagEmoji(langCode)
                val langName = LanguageDetector.getLanguageName(langCode)
                binding.tvLanguage.text = "$flagEmoji $langName"
                binding.languageRow.visibility = if (langCode != "unknown") View.VISIBLE else View.GONE

                // Animate progress bar
                val animation = ObjectAnimator.ofInt(binding.progressConfidence, "progress", 0, pct)
                animation.duration = 800
                animation.interpolator = DecelerateInterpolator()
                animation.start()

                // Quarantine banner
                if (msg.isQuarantined) {
                    binding.quarantineBanner.visibility = View.VISIBLE
                    binding.btnReleaseQuarantine.visibility = View.VISIBLE
                    binding.btnReleaseQuarantine.setOnClickListener {
                        lifecycleScope.launch {
                            dao.updateQuarantine(id, false)
                            runOnUiThread {
                                binding.quarantineBanner.visibility = View.GONE
                                binding.btnReleaseQuarantine.visibility = View.GONE
                                Toast.makeText(
                                    this@MessageDetailActivity,
                                    "Message released from quarantine",
                                    Toast.LENGTH_SHORT
                                ).show()
                                // Send a "released" notification
                                sendReleaseNotification(msg.contactName ?: msg.sender)
                            }
                        }
                    }
                } else {
                    binding.quarantineBanner.visibility = View.GONE
                    binding.btnReleaseQuarantine.visibility = View.GONE
                }

                if (msg.isScam) {
                    supportActionBar?.title = getString(R.string.detail_scam_title)
                    binding.bannerLayout.setBackgroundResource(R.drawable.bg_banner_scam)
                    binding.ivVerdictIcon.setImageResource(R.drawable.ic_warning_filled)
                    binding.tvVerdict.text = getString(R.string.verdict_scam)
                    binding.tvVerdict.setTextColor(ContextCompat.getColor(this@MessageDetailActivity, R.color.scam_red))
                    binding.tvVerdictDescription.text = getString(R.string.verdict_scam_desc)
                    binding.progressConfidence.progressDrawable = ContextCompat.getDrawable(this@MessageDetailActivity, R.drawable.bg_progress_scam)
                    binding.tvConfidenceLabel.text = getString(R.string.label_scam_confidence)
                    binding.tvConfidenceValue.setTextColor(ContextCompat.getColor(this@MessageDetailActivity, R.color.scam_red))

                    // Show report button
                    binding.btnReport.visibility = View.VISIBLE
                    binding.btnReport.setOnClickListener {
                        Toast.makeText(this@MessageDetailActivity,
                            "Message reported. Thank you for helping improve detection.",
                            Toast.LENGTH_LONG).show()
                    }
                } else {
                    supportActionBar?.title = getString(R.string.detail_safe_title)
                    binding.bannerLayout.setBackgroundResource(R.drawable.bg_banner_safe)
                    binding.ivVerdictIcon.setImageResource(R.drawable.ic_shield_check)
                    binding.tvVerdict.text = getString(R.string.verdict_safe)
                    binding.tvVerdict.setTextColor(ContextCompat.getColor(this@MessageDetailActivity, R.color.safe_green))
                    binding.tvVerdictDescription.text = getString(R.string.verdict_safe_desc)
                    binding.progressConfidence.progressDrawable = ContextCompat.getDrawable(this@MessageDetailActivity, R.drawable.bg_progress_safe)
                    binding.tvConfidenceLabel.text = getString(R.string.label_safe_confidence)
                    binding.tvConfidenceValue.setTextColor(ContextCompat.getColor(this@MessageDetailActivity, R.color.safe_green))

                    binding.btnReport.visibility = View.GONE
                }
            }
        }
    }

    private fun sendReleaseNotification(senderName: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (nm.getNotificationChannel("smishing_released") == null) {
                nm.createNotificationChannel(
                    NotificationChannel("smishing_released", "Released Messages",
                        NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
        }
        val n = NotificationCompat.Builder(this, "smishing_released")
            .setSmallIcon(R.drawable.ic_check)
            .setContentTitle(" Safe — Released")
            .setContentText("Message from $senderName has been released from quarantine")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        nm.notify(4001, n)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }
        return super.onOptionsItemSelected(item)
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, R.anim.slide_out_down)
    }
}
