package com.smishing.detector.ui.chart

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * Custom donut chart view for displaying scan result distribution.
 * Renders an animated donut/ring chart with customizable segments.
 */
class DonutChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    data class Segment(val value: Float, val color: Int, val label: String)

    private val segments = mutableListOf<Segment>()
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#1A1D26")
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#9298A5")
    }
    private val rectF = RectF()
    private var animationProgress = 0f
    private var centerText = ""
    private var centerLabel = ""

    fun setData(data: List<Segment>, center: String = "", label: String = "") {
        segments.clear()
        segments.addAll(data)
        centerText = center
        centerLabel = label
        animateIn()
    }

    private fun animateIn() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animationProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (segments.isEmpty()) return

        val size = minOf(width, height).toFloat()
        val strokeWidth = size * 0.15f
        arcPaint.strokeWidth = strokeWidth

        val padding = strokeWidth / 2f + 8f
        rectF.set(
            (width - size) / 2f + padding,
            (height - size) / 2f + padding,
            (width + size) / 2f - padding,
            (height + size) / 2f - padding
        )

        val total = segments.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0) return

        var startAngle = -90f
        for (segment in segments) {
            val sweepAngle = (segment.value / total) * 360f * animationProgress
            arcPaint.color = segment.color
            arcPaint.strokeCap = Paint.Cap.ROUND
            canvas.drawArc(rectF, startAngle, sweepAngle, false, arcPaint)
            startAngle += sweepAngle
        }

        // Center text
        if (centerText.isNotEmpty()) {
            textPaint.textSize = size * 0.18f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(centerText, width / 2f, height / 2f + textPaint.textSize * 0.1f, textPaint)
        }
        if (centerLabel.isNotEmpty()) {
            labelPaint.textSize = size * 0.08f
            canvas.drawText(centerLabel, width / 2f, height / 2f + textPaint.textSize * 0.8f, labelPaint)
        }
    }
}
