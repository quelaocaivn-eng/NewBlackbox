package com.quelaocai.songsong.ui

import android.app.Activity
import android.os.Bundle
import com.quelaocai.songsong.data.CloneStore

/** Nhận lệnh từ lối tắt ngoài màn hình chính rồi mở bản nhân. */
class LaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(CloneActions.EXTRA_PKG)
        val uid = intent.getIntExtra(CloneActions.EXTRA_UID, -1)
        val record = if (pkg != null && uid >= 0) CloneStore(this).find(pkg, uid) else null
        if (record != null) CloneActions.launch(this, record)
        finish()
    }
}
