package com.quelaocai.songsong.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.content.ContextCompat
import com.quelaocai.songsong.App
import com.quelaocai.songsong.R
import com.quelaocai.songsong.data.CloneRecord
import com.quelaocai.songsong.data.InstalledApps

object CloneActions {
    const val ACTION_LAUNCH = "com.quelaocai.songsong.LAUNCH_CLONE"
    const val EXTRA_PKG = "pkg"
    const val EXTRA_UID = "uid"

    fun launch(context: Context, record: CloneRecord): Boolean {
        val result = App.engine.launch(record.packageName, record.userId)
        if (result.isFailure) {
            val msg = if (!App.engine.isAvailable) context.getString(R.string.engine_missing)
            else context.getString(R.string.launch_failed, record.label)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
        return result.isSuccess
    }

    fun pinShortcut(context: Context, record: CloneRecord) {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            Toast.makeText(context, R.string.shortcut_unsupported, Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(ACTION_LAUNCH)
            .setPackage(context.packageName)
            .putExtra(EXTRA_PKG, record.packageName)
            .putExtra(EXTRA_UID, record.userId)
        val icon = InstalledApps.icon(context, record.packageName)
            ?.let { IconCompat.createWithBitmap(badged(context, it, record.userId)) }
            ?: IconCompat.createWithResource(context, R.mipmap.ic_launcher)
        val info = ShortcutInfoCompat.Builder(context, record.key)
            .setShortLabel(record.label)
            .setIcon(icon)
            .setIntent(intent)
            .build()
        ShortcutManagerCompat.requestPinShortcut(context, info, null)
        Toast.makeText(context, R.string.shortcut_added, Toast.LENGTH_SHORT).show()
    }

    /** Vẽ biểu tượng gốc kèm chấm xanh có số thứ tự, để phân biệt với app thật. */
    private fun badged(context: Context, src: Drawable, userId: Int): Bitmap {
        val size = 192
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        src.setBounds(0, 0, size, size)
        src.draw(c)
        val r = size * 0.2f
        val cx = size - r
        val cy = size - r
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = ContextCompat.getColor(context, R.color.white)
        c.drawCircle(cx, cy, r + 6, paint)
        paint.color = ContextCompat.getColor(context, R.color.leaf)
        c.drawCircle(cx, cy, r, paint)
        paint.color = ContextCompat.getColor(context, R.color.white)
        paint.textSize = r * 1.2f
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = true
        c.drawText((userId + 2).toString(), cx, cy + r * 0.42f, paint)
        return bmp
    }
}
