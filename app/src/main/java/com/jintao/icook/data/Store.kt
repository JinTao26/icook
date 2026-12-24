package com.jintao.icook.data

import android.content.Context
import android.content.SharedPreferences

/** 本地持久化：只存用户的勾选、进度和收藏，内容本身都在 SeedData 里 */
class Store(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("icook", Context.MODE_PRIVATE)

    /** 看过的原理词条 */
    fun learned(): Set<String> = sp.getStringSet(KEY_LEARNED, emptySet())!!.toSet()
    fun saveLearned(v: Set<String>) = sp.edit().putStringSet(KEY_LEARNED, v).apply()

    fun cooked(): Set<String> = sp.getStringSet(KEY_COOKED, emptySet())!!.toSet()
    fun saveCooked(v: Set<String>) = sp.edit().putStringSet(KEY_COOKED, v).apply()

    fun favs(): Set<String> = sp.getStringSet(KEY_FAVS, setOf("hongshaorou"))!!.toSet()
    fun saveFavs(v: Set<String>) = sp.edit().putStringSet(KEY_FAVS, v).apply()

    fun pantry(): Set<String> = sp.getStringSet(
        KEY_PANTRY, setOf("jidan", "fanqie", "xiaocong", "dasuan", "dami", "jitui", "xianggu", "tudou")
    )!!.toSet()
    fun savePantry(v: Set<String>) = sp.edit().putStringSet(KEY_PANTRY, v).apply()

    fun seasons(): Set<String> = sp.getStringSet(KEY_SEASON, SeedData.DEFAULT_SEASONINGS)!!.toSet()
    fun saveSeasons(v: Set<String>) = sp.edit().putStringSet(KEY_SEASON, v).apply()

    fun gears(): Set<String> = sp.getStringSet(KEY_GEAR, SeedData.DEFAULT_GEARS)!!.toSet()
    fun saveGears(v: Set<String>) = sp.edit().putStringSet(KEY_GEAR, v).apply()

    /** 自己做过的日期（yyyy-MM-dd），只用来算「这周下厨几天」，不做打卡页 */
    fun cookDays(): Set<String> = sp.getStringSet(KEY_COOK_DAYS, emptySet())!!.toSet()
    fun saveCookDays(v: Set<String>) = sp.edit().putStringSet(KEY_COOK_DAYS, v).apply()

    /** 吸烟、喝酒的次数：一天一条 "yyyy-MM-dd#次数" */
    fun smokeNotif(): Boolean = sp.getBoolean(KEY_SMOKE_NOTIF, false)
    fun saveSmokeNotif(v: Boolean) = sp.edit().putBoolean(KEY_SMOKE_NOTIF, v).apply()

    fun smoke(): Set<String> = sp.getStringSet(KEY_SMOKE, emptySet())!!.toSet()
    fun saveSmoke(v: Set<String>) = sp.edit().putStringSet(KEY_SMOKE, v).apply()

    /** 桌件/通知栏在别处改了 smoke 时通知界面重读（同一个 SharedPreferences 实例） */
    fun watchSmoke(cb: () -> Unit): SharedPreferences.OnSharedPreferenceChangeListener {
        val l = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_SMOKE) cb()
        }
        sp.registerOnSharedPreferenceChangeListener(l)
        return l
    }

    /** 下厨流水：一天一条 "yyyy-MM-dd#菜 id" */
    fun cookLog(): Set<String> = sp.getStringSet(KEY_COOK_LOG, emptySet())!!.toSet()
    fun saveCookLog(v: Set<String>) = sp.edit().putStringSet(KEY_COOK_LOG, v).apply()

    /** 夸奖有配额：一周最多两句像样的话，其余时候只报数 */
    fun praiseAllowed(weekKey: String, cap: Int = 2): Boolean {
        val w = sp.getString(KEY_PRAISE_WEEK, "") ?: ""
        var c = if (w == weekKey) sp.getInt(KEY_PRAISE_COUNT, 0) else 0
        if (c >= cap) return false
        c += 1
        sp.edit().putString(KEY_PRAISE_WEEK, weekKey).putInt(KEY_PRAISE_COUNT, c).apply()
        return true
    }

    /** 体重（公斤），用来在健康页估每日摄入，默认 60 */
    fun weight(): Int = sp.getInt(KEY_WEIGHT, 60)
    fun saveWeight(v: Int) = sp.edit().putInt(KEY_WEIGHT, v).apply()

    private companion object {
        const val KEY_COOK_DAYS = "cookDays"
        const val KEY_SMOKE = "smoke"
        const val KEY_SMOKE_NOTIF = "smokeNotif"
        const val KEY_COOK_LOG = "cookLog"
        const val KEY_WEIGHT = "weight"
        const val KEY_PRAISE_WEEK = "praiseWeek"
        const val KEY_PRAISE_COUNT = "praiseCount"
        const val KEY_LEARNED = "learned"
        const val KEY_COOKED = "cooked"
        const val KEY_FAVS = "favs"
        const val KEY_PANTRY = "pantry"
        const val KEY_SEASON = "season"
        const val KEY_GEAR = "gear"
    }
}
