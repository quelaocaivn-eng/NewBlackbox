package com.quelaocai.songsong.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.quelaocai.songsong.R

/** Quyền quản lý tệp mà lõi vỏ ảo cần để ứng dụng bên trong (Zalo) khởi động được. */
object StorageAccess {
    fun granted(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 30) Environment.isExternalStorageManager()
        else ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            PackageManager.PERMISSION_GRANTED

    /** Nếu chưa có quyền thì hỏi; trả về true khi đã có quyền và có thể mở ngay. */
    fun ensure(activity: Activity, onLater: () -> Unit): Boolean {
        if (granted(activity)) return true
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.storage_title)
            .setMessage(R.string.storage_body)
            .setPositiveButton(R.string.storage_ok) { _, _ -> open(activity) }
            .setNegativeButton(R.string.storage_later) { _, _ -> onLater() }
            .show()
        return false
    }

    private fun open(activity: Activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            val direct = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                .setData(Uri.parse("package:${activity.packageName}"))
            runCatching { activity.startActivity(direct) }.onFailure {
                runCatching { activity.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
            }
        } else {
            activity.requestPermissions(
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), 41
            )
        }
    }
}
