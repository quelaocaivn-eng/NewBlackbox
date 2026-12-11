package com.quelaocai.songsong.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.quelaocai.songsong.data.InstalledApps
import com.quelaocai.songsong.databinding.ActivityPickerBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Danh sách ứng dụng trên máy để chọn ứng dụng cần nhân bản. */
class PickerActivity : AppCompatActivity() {

    private lateinit var b: ActivityPickerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPickerBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }

        val adapter = AppAdapter { app ->
            setResult(Activity.RESULT_OK, Intent()
                .putExtra(EXTRA_PKG, app.packageName)
                .putExtra(EXTRA_LABEL, app.label))
            finish()
        }
        b.list.layoutManager = LinearLayoutManager(this)
        b.list.adapter = adapter
        b.search.doAfterTextChanged { adapter.filter(it?.toString().orEmpty()) }

        lifecycleScope.launch {
            val apps = withContext(Dispatchers.IO) { InstalledApps.load(this@PickerActivity) }
            adapter.submit(apps)
            b.progress.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_PKG = "pkg"
        const val EXTRA_LABEL = "label"
    }
}
