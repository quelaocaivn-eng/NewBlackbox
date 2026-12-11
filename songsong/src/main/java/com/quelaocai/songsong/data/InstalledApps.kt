package com.quelaocai.songsong.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isSystem: Boolean,
)

object InstalledApps {
    /** Các ứng dụng có biểu tượng trên màn hình chính, trừ chính Song Song. */
    fun load(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != context.packageName }
            .map {
                InstalledApp(
                    packageName = it.packageName,
                    label = it.loadLabel(pm).toString(),
                    icon = it.loadIcon(pm),
                    isSystem = it.flags and ApplicationInfo.FLAG_SYSTEM != 0 &&
                        it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP == 0,
                )
            }
            .sortedWith(compareBy<InstalledApp> { it.isSystem }
                .thenBy { !it.packageName.startsWith("com.zing.zalo") }
                .thenBy { it.label.lowercase() })
    }

    fun icon(context: Context, packageName: String): Drawable? =
        runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()

    fun label(context: Context, packageName: String): String? = runCatching {
        val pm = context.packageManager
        pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString()
    }.getOrNull()
}
