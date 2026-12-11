package com.quelaocai.songsong.engine

import android.app.Application
import android.content.Context
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File

/** Nối T&J với lõi vỏ ảo NewBlackbox (Apache 2.0). */
object BlackBoxEngine : CloneEngine {

    override val isAvailable = true

    private val core: BlackBoxCore get() = BlackBoxCore.get()

    override fun attach(app: Application) {
        val base: Context = app.baseContext
        runCatching { core.closeCodeInit() }
        runCatching { core.onBeforeMainApplicationAttach(app, base) }
        core.doAttachBaseContext(base, object : ClientConfiguration() {
            override fun getHostPackageName(): String = base.packageName
            override fun isHideRoot(): Boolean = false
            // Giữ lõi luôn chạy nền để Zalo mở nhanh, phản hồi mượt hơn và nhận tin kịp thời.
            override fun isEnableDaemonService(): Boolean = true
            override fun isUseVpnNetwork(): Boolean = false
            override fun isDisableFlagSecure(): Boolean = false
            override fun requestInstallPackage(file: File?, userId: Int): Boolean = false

            // Lõi gốc mặc định tự gửi nhật ký máy (logcat) lên máy chủ của tác giả
            // khi có lỗi. Trả về chuỗi rỗng để TẮT hẳn việc gửi này.
            override fun getLogSenderChatId(): String = ""
        })
        runCatching { core.onAfterMainApplicationAttach(app, base) }
    }

    override fun onCreate(app: Application) {
        core.doCreate()
    }

    override fun isMainProcess(app: Application): Boolean = core.isMainProcess

    override fun install(packageName: String, userId: Int): Result<Unit> = runCatching {
        val r = core.installPackageAsUser(packageName, userId)
        if (!r.success) error(r.msg ?: "lỗi không rõ")
    }

    override fun uninstall(packageName: String, userId: Int): Result<Unit> = runCatching {
        core.uninstallPackageAsUser(packageName, userId)
    }

    override fun isInstalled(packageName: String, userId: Int): Boolean =
        runCatching { core.isInstalled(packageName, userId) }.getOrDefault(false)

    override fun launch(packageName: String, userId: Int): Result<Unit> = runCatching {
        if (!core.launchApk(packageName, userId)) error("không mở được")
    }
}
