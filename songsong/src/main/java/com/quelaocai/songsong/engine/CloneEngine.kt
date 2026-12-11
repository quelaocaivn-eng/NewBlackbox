package com.quelaocai.songsong.engine

import android.app.Application

/**
 * Mọi lệnh tới lõi vỏ ảo đi qua giao diện này, để có thể thay lõi
 * (NewBlackbox hoặc lõi khác) mà không phải sửa phần giao diện.
 *
 * userId: số thứ tự "không gian" trong vỏ ảo. Cùng một ứng dụng ở hai
 * userId khác nhau là hai bản riêng, hai tài khoản riêng.
 */
interface CloneEngine {
    /** Lõi đã sẵn sàng chạy ứng dụng chưa (false nếu chưa gắn lõi). */
    val isAvailable: Boolean

    fun attach(app: Application) {}
    fun onCreate(app: Application) {}

    /** Có phải tiến trình giao diện chính của Song Song không (không phải tiến trình con của vỏ ảo). */
    fun isMainProcess(app: Application): Boolean = true

    /** Cài ứng dụng đã có trên máy vào vỏ ảo ở không gian userId. */
    fun install(packageName: String, userId: Int): Result<Unit>

    fun uninstall(packageName: String, userId: Int): Result<Unit>

    fun isInstalled(packageName: String, userId: Int): Boolean

    /** Mở ứng dụng trong vỏ ảo. */
    fun launch(packageName: String, userId: Int): Result<Unit>
}

/** Dùng khi chưa có tệp lõi trong app/libs: giao diện chạy được nhưng không mở được app. */
object NoEngine : CloneEngine {
    override val isAvailable = false
    private val missing = IllegalStateException("Chưa gắn lõi vỏ ảo")
    override fun install(packageName: String, userId: Int) = Result.success(Unit)
    override fun uninstall(packageName: String, userId: Int) = Result.success(Unit)
    override fun isInstalled(packageName: String, userId: Int) = false
    override fun launch(packageName: String, userId: Int) = Result.failure<Unit>(missing)
}

object Engines {
    private val engine: CloneEngine by lazy {
        // Nếu có lõi NewBlackbox thì dùng, không thì dùng NoEngine.
        runCatching {
            Class.forName("com.quelaocai.songsong.engine.BlackBoxEngine")
                .getDeclaredField("INSTANCE").get(null) as CloneEngine
        }.getOrDefault(NoEngine)
    }
    fun get(): CloneEngine = engine
}
