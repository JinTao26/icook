package com.jintao.icook.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jintao.icook.data.Dish
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Store

/**
 * 整个 App 的唯一状态源。所有改动都会立即写进 SharedPreferences。
 */
class AppState(private val store: Store) {

    // ---------- 当前页面栈 ----------
    var tab by mutableStateOf("home")
    var detailId by mutableStateOf<String?>(null)
    var cookId by mutableStateOf<String?>(null)
    var doneId by mutableStateOf<String?>(null)

    // ---------- 弹出层 ----------
    sealed class Sheet {
        data class Principle(val id: String) : Sheet()
        data class Story(val dishId: String) : Sheet()
        data class Cuisine(val id: String) : Sheet()
    }
    var sheet by mutableStateOf<Sheet?>(null)

    // ---------- 持久化数据 ----------
    var learned by mutableStateOf(store.learned()); private set
    var cooked by mutableStateOf(store.cooked()); private set
    var favs by mutableStateOf(store.favs()); private set
    var pantry by mutableStateOf(store.pantry()); private set
    var seasons by mutableStateOf(store.seasons()); private set
    var gears by mutableStateOf(store.gears()); private set

    // ---------- 首页筛选 ----------
    var cuisine by mutableStateOf("all")
    var timeFilter by mutableStateOf("all")

    // ---------- 更新检查 ----------
    var checking by mutableStateOf(false); private set
    var updateInfo by mutableStateOf<UpdateInfo?>(null); private set
    var updateError by mutableStateOf<String?>(null); private set

    // ---------- 行为 ----------
    fun openDish(id: String) {
        detailId = id
        sheet = null
    }

    fun openCook(id: String) {
        cookId = id
        detailId = null
    }

    fun finishCook(id: String) {
        cooked = cooked + id
        store.saveCooked(cooked)
        doneId = id
        cookId = null
    }

    fun backHome() {
        doneId = null
        cookId = null
        detailId = null
    }

    /** 看到原理就记一笔，用于「我的」里的学习进度 */
    fun learn(id: String) {
        if (id in learned) return
        learned = learned + id
        store.saveLearned(learned)
    }

    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        store.saveFavs(favs)
    }

    fun togglePantry(id: String) {
        pantry = if (id in pantry) pantry - id else pantry + id
        store.savePantry(pantry)
    }

    fun toggleSeason(id: String) {
        seasons = if (id in seasons) seasons - id else seasons + id
        store.saveSeasons(seasons)
    }

    fun toggleGear(id: String) {
        gears = if (id in gears) gears - id else gears + id
        store.saveGears(gears)
    }

    fun setAllPantry(ids: Collection<String>, on: Boolean) {
        pantry = if (on) pantry + ids else pantry - ids
        store.savePantry(pantry)
    }

    fun setAllGears(ids: Collection<String>, on: Boolean) {
        gears = if (on) gears + ids else gears - ids
        store.saveGears(gears)
    }

    fun setAllSeasons(ids: Collection<String>, on: Boolean) {
        seasons = if (on) seasons + ids else seasons - ids
        store.saveSeasons(seasons)
    }

    fun dish(id: String): Dish? = SeedData.dishOf(id)

    fun setUpdateChecking() {
        checking = true
        updateError = null
        updateInfo = null
    }

    fun setUpdateResult(info: UpdateInfo) {
        checking = false
        updateInfo = info
    }

    fun setUpdateFailed(msg: String) {
        checking = false
        updateError = msg
    }

    fun dismissUpdate() {
        updateInfo = null
        updateError = null
    }
}
