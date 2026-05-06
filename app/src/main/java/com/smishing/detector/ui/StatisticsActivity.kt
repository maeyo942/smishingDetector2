package com.smishing.detector.ui

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.smishing.detector.R
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.databinding.ActivityStatisticsBinding
import com.smishing.detector.model.LanguageDetector
import com.smishing.detector.ui.chart.BarChartView
import com.smishing.detector.ui.chart.DonutChartView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        loadStatistics()
    }

    private fun loadStatistics() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val dao = db.scannedMessageDao()

            val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            val sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)

            // Overview stats
            val totalAll = dao.getTotalCountSince(0)
            val scamAll = dao.getScamCountSince(0)
            val safeAll = dao.getSafeCountSince(0)
            val quarantinedAll = dao.getQuarantinedCountSince(0)

            // This week stats
            val totalWeek = dao.getTotalCountSince(sevenDaysAgo)
            val scamWeek = dao.getScamCountSince(sevenDaysAgo)

            // Language breakdown
            val langBreakdown = dao.getLanguageBreakdownSince(0)

            // Daily counts for the last 7 days
            val messages = dao.getMessagesSince(sevenDaysAgo)
            val sdf = SimpleDateFormat("EEE", Locale.getDefault())
            val dailyCounts = mutableMapOf<String, Int>()
            val dailyScamCounts = mutableMapOf<String, Int>()

            // Initialize last 7 days
            val cal = Calendar.getInstance()
            for (i in 6 downTo 0) {
                cal.timeInMillis = System.currentTimeMillis() - (i * 24L * 60 * 60 * 1000)
                val dayLabel = sdf.format(cal.time)
                dailyCounts[dayLabel] = 0
                dailyScamCounts[dayLabel] = 0
            }

            for (msg in messages) {
                val dayLabel = sdf.format(Date(msg.timestamp))
                dailyCounts[dayLabel] = (dailyCounts[dayLabel] ?: 0) + 1
                if (msg.isScam) {
                    dailyScamCounts[dayLabel] = (dailyScamCounts[dayLabel] ?: 0) + 1
                }
            }

            runOnUiThread {
                // Overview numbers
                binding.tvTotalScanned.text = totalAll.toString()
                binding.tvThreatsDetected.text = scamAll.toString()
                binding.tvSafeMessages.text = safeAll.toString()
                binding.tvQuarantined.text = quarantinedAll.toString()
                binding.tvWeekScanned.text = totalWeek.toString()
                binding.tvWeekThreats.text = scamWeek.toString()

                // Donut chart — scam vs safe
                val scamColor = ContextCompat.getColor(this@StatisticsActivity, R.color.scam_red)
                val safeColor = ContextCompat.getColor(this@StatisticsActivity, R.color.safe_green)
                val quarantineColor = Color.parseColor("#B71C1C")

                if (totalAll > 0) {
                    binding.donutChart.setData(
                        listOf(
                            DonutChartView.Segment(scamAll.toFloat(), scamColor, "Threats"),
                            DonutChartView.Segment(safeAll.toFloat(), safeColor, "Safe"),
                            DonutChartView.Segment(quarantinedAll.toFloat(), quarantineColor, "Quarantined")
                        ),
                        center = totalAll.toString(),
                        label = "Total"
                    )
                }

                // Bar chart — daily activity (grouped safe + threat per day)
                val barData = dailyCounts.entries.map { (day, count) ->
                    val threatCount = dailyScamCounts[day] ?: 0
                    val safeCountDay = count - threatCount
                    BarChartView.Bar(
                        safeCount = safeCountDay.toFloat(),
                        threatCount = threatCount.toFloat(),
                        label = day,
                        safeColor = safeColor,
                        threatColor = scamColor
                    )
                }
                binding.barChart.setData(barData)

                // Language breakdown — donut
                if (langBreakdown.isNotEmpty()) {
                    val langColors = listOf(
                        Color.parseColor("#1B2A4A"),
                        Color.parseColor("#5C6BC0"),
                        Color.parseColor("#26A69A"),
                        Color.parseColor("#9298A5")
                    )
                    val langSegments = langBreakdown.mapIndexed { i, lc ->
                        val flag = LanguageDetector.getFlagEmoji(lc.detectedLanguage)
                        val name = LanguageDetector.getLanguageName(lc.detectedLanguage)
                        DonutChartView.Segment(
                            lc.count.toFloat(),
                            langColors[i % langColors.size],
                            "$flag $name"
                        )
                    }
                    binding.languageChart.setData(langSegments, center = langBreakdown.size.toString(), label = "Languages")

                    // Language legend
                    val legendText = langBreakdown.joinToString("\n") { lc ->
                        val flag = LanguageDetector.getFlagEmoji(lc.detectedLanguage)
                        val name = LanguageDetector.getLanguageName(lc.detectedLanguage)
                        "$flag $name: ${lc.count} messages"
                    }
                    binding.tvLanguageLegend.text = legendText
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }
        return super.onOptionsItemSelected(item)
    }
}
