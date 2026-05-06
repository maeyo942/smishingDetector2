package com.smishing.detector.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smishing.detector.R
import com.smishing.detector.data.ScannedMessage
import com.smishing.detector.databinding.ItemMessageBinding
import com.smishing.detector.model.LanguageDetector
import java.text.SimpleDateFormat
import java.util.*

class MessageAdapter(
    private val onClick: (ScannedMessage) -> Unit
) : ListAdapter<ScannedMessage, MessageAdapter.VH>(Diff) {

    inner class VH(private val b: ItemMessageBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(m: ScannedMessage) {
            val ctx = b.root.context

            // Display contact name if available, otherwise show sender number
            val displayName = m.contactName ?: m.sender
            b.tvSender.text = displayName

            b.tvPreview.text = m.messageBody.take(120).let { if (m.messageBody.length > 120) "$it…" else it }
            b.tvTime.text    = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(m.timestamp))

            // Language flag badge
            val flag = LanguageDetector.getFlagEmoji(m.detectedLanguage)
            b.tvLanguageFlag.text = flag
            b.tvLanguageFlag.visibility = if (m.detectedLanguage != "unknown") View.VISIBLE else View.GONE

            val pct = (m.confidence * 100).toInt()

            // Quarantine styling takes priority
            if (m.isQuarantined) {
                b.labelBadge.text = ctx.getString(R.string.badge_quarantine)
                b.labelBadge.setBackgroundResource(R.drawable.bg_status_badge_scam)
                b.labelBadge.setTextColor(ContextCompat.getColor(ctx, R.color.scam_red))
                b.statusIndicator.setBackgroundColor(ContextCompat.getColor(ctx, R.color.quarantine_red))
                b.cardView.strokeColor = ContextCompat.getColor(ctx, R.color.quarantine_stroke)
                b.cardView.strokeWidth = 2
                b.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.quarantine_bg))
                b.tvConfidence.text = ctx.getString(R.string.confidence_quarantine, pct)
                b.tvConfidence.setTextColor(ContextCompat.getColor(ctx, R.color.scam_red))
            } else if (m.isScam) {
                b.labelBadge.text = ctx.getString(R.string.badge_scam)
                b.labelBadge.setBackgroundResource(R.drawable.bg_status_badge_scam)
                b.labelBadge.setTextColor(ContextCompat.getColor(ctx, R.color.scam_red))
                b.statusIndicator.setBackgroundColor(ContextCompat.getColor(ctx, R.color.indicator_scam))
                b.cardView.strokeColor = ContextCompat.getColor(ctx, R.color.card_stroke_scam)
                b.cardView.strokeWidth = 1
                b.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface))
                b.tvConfidence.text = ctx.getString(R.string.confidence_scam, pct)
                b.tvConfidence.setTextColor(ContextCompat.getColor(ctx, R.color.scam_red))
            } else {
                b.labelBadge.text = ctx.getString(R.string.badge_safe)
                b.labelBadge.setBackgroundResource(R.drawable.bg_status_badge_safe)
                b.labelBadge.setTextColor(ContextCompat.getColor(ctx, R.color.safe_green))
                b.statusIndicator.setBackgroundColor(ContextCompat.getColor(ctx, R.color.indicator_safe))
                b.cardView.strokeColor = ContextCompat.getColor(ctx, R.color.card_stroke_safe)
                b.cardView.strokeWidth = 0
                b.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface))
                b.tvConfidence.text = ctx.getString(R.string.confidence_safe, pct)
                b.tvConfidence.setTextColor(ContextCompat.getColor(ctx, R.color.safe_green))
            }
            b.root.setOnClickListener { onClick(m) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    fun getItemAt(pos: Int): ScannedMessage = getItem(pos)

    companion object Diff : DiffUtil.ItemCallback<ScannedMessage>() {
        override fun areItemsTheSame(a: ScannedMessage, b: ScannedMessage) = a.id == b.id
        override fun areContentsTheSame(a: ScannedMessage, b: ScannedMessage) = a == b
    }
}
