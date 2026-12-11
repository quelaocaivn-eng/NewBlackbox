package com.quelaocai.songsong.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.quelaocai.songsong.App
import com.quelaocai.songsong.R
import com.quelaocai.songsong.data.CloneRecord
import com.quelaocai.songsong.data.CloneStore
import com.quelaocai.songsong.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var store: CloneStore
    private lateinit var adapter: CloneAdapter

    private val pickApp = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode != Activity.RESULT_OK) return@registerForActivityResult
        val pkg = res.data?.getStringExtra(PickerActivity.EXTRA_PKG) ?: return@registerForActivityResult
        val label = res.data?.getStringExtra(PickerActivity.EXTRA_LABEL) ?: pkg
        createClone(pkg, label)
    }

    private val askNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        store = CloneStore(this)

        b.toolbar.inflateMenu(R.menu.main)
        b.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_about -> startActivity(Intent(this, AboutActivity::class.java))
                R.id.action_battery -> openBatterySettings(fromMenu = true)
                R.id.action_logs -> Diagnostics.collectAndShare(this)
            }
            true
        }
        b.engineBanner.visibility = if (App.engine.isAvailable) View.GONE else View.VISIBLE

        adapter = CloneAdapter(
            onClick = { r -> if (StorageAccess.ensure(this) { CloneActions.launch(this, r) }) CloneActions.launch(this, r) },
            onLongClick = { r, v -> showMenu(r, v) },
        )
        b.list.layoutManager = GridLayoutManager(this, 4)
        b.list.adapter = adapter
        b.fab.setOnClickListener { pickApp.launch(Intent(this, PickerActivity::class.java)) }

        // Để Zalo trong vỏ ảo hiện được thông báo tin nhắn mới (Android 13 trở lên).
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun ignoringBattery(): Boolean {
        val pm = getSystemService(POWER_SERVICE) as android.os.PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    /** Hỏi một lần khi đã có bản nhân, để máy không chặn tin nhắn khi tắt màn hình. */
    private fun maybeAskBattery() {
        val prefs = getSharedPreferences("tj_ui", MODE_PRIVATE)
        if (ignoringBattery() || prefs.getBoolean("battery_asked", false) || store.all().isEmpty()) return
        prefs.edit().putBoolean("battery_asked", true).apply()
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.battery_title)
            .setMessage(R.string.battery_body)
            .setPositiveButton(R.string.battery_ok) { _, _ -> openBatterySettings(fromMenu = false) }
            .setNegativeButton(R.string.battery_later, null)
            .show()
    }

    @android.annotation.SuppressLint("BatteryLife")
    private fun openBatterySettings(fromMenu: Boolean) {
        if (ignoringBattery()) {
            if (fromMenu) android.widget.Toast.makeText(this, R.string.battery_already, android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val direct = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            .setData(android.net.Uri.parse("package:$packageName"))
        runCatching { startActivity(direct) }.onFailure {
            runCatching { startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
        maybeAskBattery()
    }

    private fun refresh() {
        val list = store.all()
        adapter.submit(list)
        b.empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun createClone(pkg: String, label: String) {
        val userId = store.nextUserId(pkg)
        val name = getString(R.string.clone_label, label, userId + 2)
        val progress = MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.cloning, label))
            .setCancelable(false)
            .show()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { App.engine.install(pkg, userId) }
            progress.dismiss()
            result.onSuccess {
                store.put(CloneRecord(pkg, userId, name, System.currentTimeMillis()))
                refresh()
                Toast.makeText(this@MainActivity, getString(R.string.clone_done, name), Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(this@MainActivity,
                    getString(R.string.clone_failed, it.message ?: it.javaClass.simpleName),
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showMenu(r: CloneRecord, anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, 1, 0, R.string.menu_shortcut)
        menu.menu.add(0, 2, 1, R.string.menu_rename)
        menu.menu.add(0, 3, 2, R.string.menu_delete)
        menu.setOnMenuItemClickListener {
            when (it.itemId) {
                1 -> CloneActions.pinShortcut(this, r)
                2 -> rename(r)
                3 -> confirmDelete(r)
            }
            true
        }
        menu.show()
    }

    private fun rename(r: CloneRecord) {
        val input = EditText(this).apply { setText(r.label); setSelection(text.length) }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.rename_title)
            .setView(input)
            .setPositiveButton(R.string.ok) { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) { store.rename(r.packageName, r.userId, newName); refresh() }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDelete(r: CloneRecord) {
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.delete_confirm, r.label))
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) { App.engine.uninstall(r.packageName, r.userId) }
                    store.remove(r.packageName, r.userId)
                    refresh()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
