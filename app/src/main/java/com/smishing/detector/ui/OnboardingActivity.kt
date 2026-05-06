package com.smishing.detector.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.smishing.detector.R
import com.smishing.detector.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var currentPage = 0

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Permissions requested; proceed regardless of result
        completeOnboarding()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pages = listOf(
            OnboardingPage(
                R.drawable.ic_shield_check,
                getString(R.string.onboard_page1_title),
                getString(R.string.onboard_page1_desc),
                listOf(
                    getString(R.string.onboard_feature_1),
                    getString(R.string.onboard_feature_2),
                    getString(R.string.onboard_feature_3)
                )
            ),
            OnboardingPage(
                R.drawable.ic_shield,
                getString(R.string.onboard_page2_title),
                getString(R.string.onboard_page2_desc),
                listOf(
                    getString(R.string.onboard_page2_f1),
                    getString(R.string.onboard_page2_f2),
                    getString(R.string.onboard_page2_f3)
                )
            ),
            OnboardingPage(
                R.drawable.ic_check,
                getString(R.string.onboard_page3_title),
                getString(R.string.onboard_page3_desc),
                listOf(
                    getString(R.string.onboard_page3_f1),
                    getString(R.string.onboard_page3_f2),
                    getString(R.string.onboard_page3_f3)
                )
            )
        )

        binding.viewPager.adapter = OnboardingAdapter(pages)
        setupDotIndicators(pages.size)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
                updateDotIndicators(position, pages.size)

                if (position == pages.size - 1) {
                    binding.btnNext.text = getString(R.string.onboard_cta)
                    binding.tvSkip.visibility = View.GONE
                } else {
                    binding.btnNext.text = getString(R.string.onboard_next)
                    binding.tvSkip.visibility = View.VISIBLE
                }
            }
        })

        binding.btnNext.setOnClickListener {
            if (currentPage < pages.size - 1) {
                binding.viewPager.currentItem = currentPage + 1
            } else {
                requestPermissionsAndFinish()
            }
        }

        binding.tvSkip.setOnClickListener {
            binding.viewPager.currentItem = pages.size - 1
        }
    }

    private fun requestPermissionsAndFinish() {
        val needed = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_CONTACTS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val notGranted = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isEmpty()) {
            completeOnboarding()
        } else {
            permLauncher.launch(notGranted.toTypedArray())
        }
    }

    private fun completeOnboarding() {
        getSharedPreferences("smishing_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("onboarded", true)
            .apply()

        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun setupDotIndicators(count: Int) {
        binding.dotsLayout.removeAllViews()
        for (i in 0 until count) {
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(24, 24).apply {
                    marginStart = if (i == 0) 0 else 16
                }
                background = ContextCompat.getDrawable(this@OnboardingActivity, R.drawable.bg_dot_inactive)
            }
            binding.dotsLayout.addView(dot)
        }
        if (count > 0) {
            binding.dotsLayout.getChildAt(0)?.background =
                ContextCompat.getDrawable(this, R.drawable.bg_dot_active)
        }
    }

    private fun updateDotIndicators(position: Int, count: Int) {
        for (i in 0 until count) {
            val dot = binding.dotsLayout.getChildAt(i)
            dot?.background = ContextCompat.getDrawable(
                this,
                if (i == position) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
            )
        }
    }

    data class OnboardingPage(
        val iconRes: Int,
        val title: String,
        val description: String,
        val features: List<String>
    )

    inner class OnboardingAdapter(
        private val pages: List<OnboardingPage>
    ) : RecyclerView.Adapter<OnboardingAdapter.PageVH>() {

        inner class PageVH(view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.ivPageIcon)
            val title: TextView = view.findViewById(R.id.tvPageTitle)
            val desc: TextView = view.findViewById(R.id.tvPageDesc)
            val featuresContainer: LinearLayout = view.findViewById(R.id.featuresContainer)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageVH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_onboarding_page, parent, false)
            return PageVH(view)
        }

        override fun onBindViewHolder(holder: PageVH, position: Int) {
            val page = pages[position]
            holder.icon.setImageResource(page.iconRes)
            holder.title.text = page.title
            holder.desc.text = page.description

            holder.featuresContainer.removeAllViews()
            for (feature in page.features) {
                val featureView = LayoutInflater.from(holder.itemView.context)
                    .inflate(R.layout.item_onboarding_feature, holder.featuresContainer, false)
                featureView.findViewById<TextView>(R.id.tvFeatureText).text = feature
                holder.featuresContainer.addView(featureView)
            }
        }

        override fun getItemCount() = pages.size
    }
}
