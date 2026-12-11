package com.quelaocai.songsong.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.quelaocai.songsong.BuildConfig
import com.quelaocai.songsong.R
import com.quelaocai.songsong.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        b.version.text = getString(R.string.version_fmt, BuildConfig.VERSION_NAME)
        b.website.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://quelaocai.com")))
        }
    }
}
