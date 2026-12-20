package com.jintao.icook.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 全部用户数据都存在这台手机里，不联网、不上传。
 * 一个 key 存一串 id，逗号分隔。
 */
class Store(context: Context) {

    private val p: SharedPreferences =
        context.getSharedPreferences("icook", Context.MODE_PRIVATE)

    fun loadSet(key: String, fallback: Set<String>): Set<String> {
        val raw = p.getString(key, null) ?: return fallback
        if (raw.isBlank()) return emptySet()
        return raw.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun saveSet(key: String, ids: Set<String>) {
        p.edit().putString(key, ids.joinToString(",")).apply()
    }
}
