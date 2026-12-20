package com.jintao.what2cook.data

import android.content.Context

/** 本地持久化：只存用户的勾选、进度和收藏，内容本身都在 SeedData 里 */
class Store(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("what2cook", Context.MODE_PRIVATE)

    fun learned(): Set<String> = sp.getStringSet(KEY_LEARNED, emptySet())!!.toSet()
    fun saveLearned(v: Set<String>) = sp.edit().putStringSet(KEY_LEARNED, v).apply()

    fun cooked(): Set<String> = sp.getStringSet(KEY_COOKED, emptySet())!!.toSet()
    fun saveCooked(v: Set<String>) = sp.edit().putStringSet(KEY_COOKED, v).apply()

    fun favs(): Set<String> = sp.getStringSet(KEY_FAVS, setOf("hongshaorou"))!!.toSet()
    fun saveFavs(v: Set<String>) = sp.edit().putStringSet(KEY_FAVS, v).apply()

    fun pantry(): Set<String> = sp.getStringSet(
        KEY_PANTRY, setOf("jidan", "fanqie", "xiaocong", "qingcai", "dasuan", "dami", "jitui", "xianggu")
    )!!.toSet()
    fun savePantry(v: Set<String>) = sp.edit().putStringSet(KEY_PANTRY, v).apply()

    fun equip(): Set<String> = sp.getStringSet(KEY_EQUIP, setOf("炒锅", "电饭煲"))!!.toSet()
    fun saveEquip(v: Set<String>) = sp.edit().putStringSet(KEY_EQUIP, v).apply()

    fun quizIdx(): Int = sp.getInt(KEY_QUIZ_IDX, 0)
    fun saveQuizIdx(v: Int) = sp.edit().putInt(KEY_QUIZ_IDX, v).apply()

    fun quizRight(): Int = sp.getInt(KEY_QUIZ_RIGHT, 0)
    fun saveQuizRight(v: Int) = sp.edit().putInt(KEY_QUIZ_RIGHT, v).apply()

    private companion object {
        const val KEY_LEARNED = "learned"
        const val KEY_COOKED = "cooked"
        const val KEY_FAVS = "favs"
        const val KEY_PANTRY = "pantry"
        const val KEY_EQUIP = "equip"
        const val KEY_QUIZ_IDX = "quiz_idx"
        const val KEY_QUIZ_RIGHT = "quiz_right"
    }
}