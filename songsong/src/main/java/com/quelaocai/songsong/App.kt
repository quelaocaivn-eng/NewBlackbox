package com.quelaocai.songsong

import android.app.Application
import android.content.Context
import android.util.Log
import com.quelaocai.songsong.engine.CloneEngine
import com.quelaocai.songsong.engine.Engines

class App : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Lõi vỏ ảo phải được nạp sớm, ở mọi tiến trình (cả tiến trình của app chạy bên trong).
        try {
            Engines.get().attach(this)
        } catch (e: Throwable) {
            Log.e("SongSong", "Không nạp được lõi vỏ ảo", e)
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            Engines.get().onCreate(this)
        } catch (e: Throwable) {
            Log.e("SongSong", "Lỗi khởi động lõi vỏ ảo", e)
        }
    }

    companion object {
        val engine: CloneEngine get() = Engines.get()
    }
}
