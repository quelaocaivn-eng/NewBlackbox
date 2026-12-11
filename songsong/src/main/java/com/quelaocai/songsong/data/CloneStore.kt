package com.quelaocai.songsong.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Một bản nhân: ứng dụng gốc + không gian userId + tên anh đặt. */
data class CloneRecord(
    val packageName: String,
    val userId: Int,
    val label: String,
    val createdAt: Long,
) {
    val key: String get() = "$packageName#$userId"
}

/** Lưu danh sách bản nhân trong máy (SharedPreferences), không gửi đi đâu. */
class CloneStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("clones", Context.MODE_PRIVATE)

    fun all(): List<CloneRecord> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CloneRecord(
                    o.getString("pkg"), o.getInt("uid"),
                    o.getString("label"), o.optLong("at"),
                )
            }
        }.getOrDefault(emptyList()).sortedBy { it.createdAt }
    }

    fun find(packageName: String, userId: Int) =
        all().firstOrNull { it.packageName == packageName && it.userId == userId }

    /** userId nhỏ nhất chưa dùng cho ứng dụng này (bắt đầu từ 0). */
    fun nextUserId(packageName: String): Int {
        val used = all().filter { it.packageName == packageName }.map { it.userId }.toSet()
        return generateSequence(0) { it + 1 }.first { it !in used }
    }

    fun put(record: CloneRecord) = save(all().filterNot { it.key == record.key } + record)

    fun remove(packageName: String, userId: Int) =
        save(all().filterNot { it.packageName == packageName && it.userId == userId })

    fun rename(packageName: String, userId: Int, label: String) {
        find(packageName, userId)?.let { put(it.copy(label = label)) }
    }

    private fun save(list: List<CloneRecord>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("pkg", it.packageName).put("uid", it.userId)
                .put("label", it.label).put("at", it.createdAt))
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object { const val KEY = "list" }
}
