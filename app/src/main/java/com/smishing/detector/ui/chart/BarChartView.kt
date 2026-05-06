package com.smishing.detector.ui.chart

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * Custom bar chart view for displaying daily scan counts.
 * Renders animated grouped vertical bars (safe + threat) with labels and value counts.
 */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    data class Bar(val safeCount: Float, val threatCount: Float, val label: String,
                   val safeColor: Int, val threatColor: Int)

    private val bars = mutableListOf<Bar>()
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#9298A5")
        textSize = 28f
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private var animationProgress = 0f

    fun setData(data: List<Bar>) {
        bars.clear()
        bars.addAll(data)
        animateIn()
    }

    private fun animateIn() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800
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
        if (bars.isEmpty()) return

        val maxVal = bars.maxOf { it.safeCount + it.threatCount }.coerceAtLeast(1f)
        val barCount = bars.size
        val groupSpacing = 20f
        val barGap = 4f
        val availableWidth = width - (barCount + 1) * groupSpacing
        val groupWidth = (availableWidth / barCount).coerceAtLeast(24f)
        val singleBarWidth = (groupWidth - barGap) / 2f
        val bottomMargin = 48f
        val topMargin = 40f
        val chartHeight = height - bottomMargin - topMargin

        for (i in bars.indices) {
            val bar = bars[i]
            val groupX = groupSpacing + i * (groupWidth + groupSpacing)

            // Draw safe bar (left)
            val safeBarHeight = (bar.safeCount / maxVal) * chartHeight * animationProgress
            val safeTop = height - bottomMargin - safeBarHeight
            val safeBottom = height - bottomMargin
            barPaint.color = bar.safeColor
            val safeRect = RectF(groupX, safeTop, groupX + singleBarWidth, safeBottom)
            canvas.drawRoundRect(safeRect, 4f, 4f, barPaint)

            // Draw threat bar (right)
            val threatBarHeight = (bar.threatCount / maxVal) * chartHeight * animationProgress
            val threatX = groupX + singleBarWidth + barGap
            val threatTop = height - bottomMargin - threatBarHeight
            val threatBottom = height - bottomMargin
            barPaint.color = bar.threatColor
            val threatRect = RectF(threatX, threatTop, threatX + singleBarWidth, threatBottom)
            canvas.drawRoundRect(threatRect, 4f, 4f, barPaint)

            // Value labels on top of bars
            if (animationProgress > 0.5f) {
                valuePaint.textSize = (singleBarWidth * 0.45f).coerceIn(14f, 20f)

                // Safe count on top
                val safeVal = bar.safeCount.toInt()
                valuePaint.color = bar.safeColor
                canvas.drawText(
                    safeVal.toString(),
                    groupX + singleBarWidth / 2,
                    safeTop - 6f,
                    valuePaint
                )

                // Threat count on top
                val threatVal = bar.threatCount.toInt()
                valuePaint.color = bar.threatColor
                canvas.drawText(
                    threatVal.toString(),
                    threatX + singleBarWidth / 2,
                    threatTop - 6f,
                    valuePaint
                )
            }

            // Day label below
            textPaint.textSize = (groupWidth * 0.28f).coerceIn(16f, 26f)
            canvas.drawText(bar.label, groupX + groupWidth / 2, height - 12f, textPaint)
        }
    }
}
