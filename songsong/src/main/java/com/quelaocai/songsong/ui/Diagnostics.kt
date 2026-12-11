package com.quelaocai.songsong.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import com.quelaocai.songsong.BuildConfig
import com.quelaocai.songsong.R
import com.quelaocai.songsong.data.CloneStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Gom nhật ký kỹ thuật của T&J và các bản nhân (cùng tài khoản hệ thống với T&J,
 * nên không cần quyền đặc biệt) vào một tệp để anh tự chọn gửi đi. Không tự gửi đâu cả.
 */
object Diagnostics {
    fun collectAndShare(activity: Activity) {
        Thread {
            val result = runCatching { collect(activity) }
            activity.runOnUiThread {
                result.onSuccess { file -> share(activity, file) }
                    .onFailure {
                        Toast.makeText(activity, activity.getString(R.string.log_failed, it.message ?: ""), Toast.LENGTH_LONG).show()
                    }
            }
        }.start()
    }

    private fun collect(activity: Activity): File {
        val dir = File(activity.cacheDir, "logs").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
        val file = File(dir, "TJ-nhat-ky-$stamp.txt")
        val header = buildString {
            appendLine("T&J ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Máy: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
            appendLine("Quản lý tệp: ${StorageAccess.granted(activity)}")
            appendLine("Bản nhân: " + CloneStore(activity).all().joinToString { "${it.packageName}#${it.userId}" })
            appendLine("----")
        }
        file.writeText(header)
        val p = ProcessBuilder("logcat", "-d", "-v", "threadtime", "-t", "4000")
            .redirectErrorStream(true).start()
        p.inputStream.use { input -> file.appendBytes(input.readBytes()) }
        p.waitFor()
        return file
    }

    private fun share(activity: Activity, file: File) {
        val uri = FileProvider.getUriForFile(activity, activity.packageName + ".logs", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, file.name)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        activity.startActivity(Intent.createChooser(send, activity.getString(R.string.log_share_title)))
    }
}
