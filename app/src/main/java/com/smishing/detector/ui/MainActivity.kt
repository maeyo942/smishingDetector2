package com.smishing.detector.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.smishing.detector.R
import com.smishing.detector.databinding.ActivityMainBinding
import com.smishing.detector.service.SmishingDetectionService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var vm: MainViewModel
    private lateinit var adapter: MessageAdapter
    private var isFirstLoad = true

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.RECEIVE_SMS] == true) startDetectionService()
        else showRationale()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Restore dark mode preference before super.onCreate
        val prefs = getSharedPreferences("smishing_prefs", MODE_PRIVATE)
        val darkMode = prefs.getInt("dark_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(darkMode)

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        vm = ViewModelProvider(this)[MainViewModel::class.java]
        setupList()
        setupChips()
        observe()
        requestPermissions()
    }

    private fun setupList() {
        adapter = MessageAdapter { msg ->
            startActivity(Intent(this, MessageDetailActivity::class.java)
                .putExtra(MessageDetailActivity.EXTRA_MESSAGE_ID, msg.id))
            overridePendingTransition(R.anim.slide_in_up, 0)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            // Apply item enter animation
            layoutAnimation = AnimationUtils.loadLayoutAnimation(
                this@MainActivity, R.anim.layout_animation_fall_down
            )
        }
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val msg = adapter.getItemAt(vh.adapterPosition)
                vm.delete(msg)
                Snackbar.make(binding.root, R.string.deleted_message, Snackbar.LENGTH_SHORT).show()
            }
        }).attachToRecyclerView(binding.recyclerView)
    }

    private fun setupChips() {
        binding.chipAll.setOnClickListener        { vm.setFilter(FilterMode.ALL) }
        binding.chipScam.setOnClickListener       { vm.setFilter(FilterMode.SCAM) }
        binding.chipSafe.setOnClickListener       { vm.setFilter(FilterMode.SAFE) }
        binding.chipQuarantine.setOnClickListener { vm.setFilter(FilterMode.QUARANTINE) }
    }

    private fun observe() {
        vm.messages.observe(this) { list ->
            adapter.submitList(list) {
                // Replay layout animation only on the very first data load
                if (isFirstLoad && list.isNotEmpty()) {
                    binding.recyclerView.scheduleLayoutAnimation()
                    isFirstLoad = false
                }
            }
            binding.emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        vm.scamCount.observe(this)  { binding.statScam.text  = it.toString() }
        vm.totalCount.observe(this) { binding.statTotal.text = it.toString() }
        vm.safeCount.observe(this)  { binding.statSafe.text  = it.toString() }
        vm.quarantinedCount.observe(this) { binding.statBlocked.text = it.toString() }

        vm.filterMode.observe(this) { mode ->
            updateChipState(binding.chipAll,        mode == FilterMode.ALL)
            updateChipState(binding.chipScam,       mode == FilterMode.SCAM)
            updateChipState(binding.chipSafe,       mode == FilterMode.SAFE)
            updateChipState(binding.chipQuarantine, mode == FilterMode.QUARANTINE)
        }
    }

    private fun updateChipState(chip: android.widget.TextView, selected: Boolean) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected)
            chip.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_default)
            chip.setTextColor(ContextCompat.getColor(this, R.color.chip_default_text))
        }
    }

    private fun requestPermissions() {
        val needed = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        ).also { list ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                list.add(Manifest.permission.POST_NOTIFICATIONS)
            // Request contacts permission for contact name resolution
            list.add(Manifest.permission.READ_CONTACTS)
        }.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isEmpty()) startDetectionService()
        else permLauncher.launch(needed.toTypedArray())
    }

    private fun startDetectionService() =
        startForegroundService(Intent(this, SmishingDetectionService::class.java))

    private fun showRationale() {
        AlertDialog.Builder(this)
            .setTitle(R.string.perm_title)
            .setMessage(R.string.perm_message)
            .setPositiveButton(R.string.perm_grant) { _, _ -> requestPermissions() }
            .setNegativeButton(R.string.perm_cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)

        // Setup SearchView
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as? SearchView
        searchView?.apply {
            queryHint = getString(R.string.search_hint)
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?) = false
                override fun onQueryTextChange(newText: String?): Boolean {
                    vm.setSearchQuery(newText.orEmpty())
                    return true
                }
            })
        }
        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean = true
            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                vm.setSearchQuery("")
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.action_settings -> {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(R.anim.slide_in_up, 0)
            true
        }
        R.id.action_statistics -> {
            startActivity(Intent(this, StatisticsActivity::class.java))
            overridePendingTransition(R.anim.slide_in_up, 0)
            true
        }
        R.id.action_education -> {
            startActivity(Intent(this, EducationActivity::class.java))
            overridePendingTransition(R.anim.slide_in_up, 0)
            true
        }
        R.id.action_clear -> {
            AlertDialog.Builder(this)
                .setTitle(R.string.clear_title)
                .setMessage(R.string.clear_message)
                .setPositiveButton(R.string.clear_confirm) { _, _ -> vm.clearAll() }
                .setNegativeButton(R.string.clear_cancel, null).show(); true
        }
        R.id.action_about -> {
            val dialogView = layoutInflater.inflate(R.layout.dialog_about, null)
            AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton(R.string.about_dismiss, null)
                .show(); true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
