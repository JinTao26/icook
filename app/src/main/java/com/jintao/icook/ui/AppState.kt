package com.jintao.icook.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Match
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Store

/**
 * 全局状态。一个实例挂在 Activity 上，页面之间靠它切换，数据改动同步落盘。
 */
class AppState(private val store: Store) {

    // ---------- 导航 ----------
    var tab by mutableStateOf("home")
    var detailId by mutableStateOf<String?>(null)
    var cookId by mutableStateOf<String?>(null)
    var doneId by mutableStateOf<String?>(null)
    var principlesOpen by mutableStateOf(false)

    // ---------- 弹层 ----------
    var storyId by mutableStateOf<String?>(null)
    var kSheet by mutableStateOf<String?>(null)
    var scoreSheet by mutableStateOf(false)

    // ---------- 筛选 ----------
    var cuisine by mutableStateOf<String?>(null)
    var timeFilter by mutableStateOf(0)
    var filterPanel by mutableStateOf<String?>(null)
    var pantryTab by mutableStateOf(0)

    // ---------- 我的数据 ----------
    var learned by mutableStateOf(store.loadSet("learned", emptySet()))

    var cooked by mutableStateOf(store.loadSet("cooked", emptySet()))

    var favs by mutableStateOf(store.loadSet("favs", emptySet()))

    var pantry by mutableStateOf(store.loadSet("pantry", emptySet()))

    var season by mutableStateOf(store.loadSet("season", SeedData.DEFAULT_SEASONINGS))

    var gear by mutableStateOf(store.loadSet("gear", SeedData.DEFAULT_GEARS))

    // ---------- 更新 ----------
    var checking by mutableStateOf(false)
    var updateInfo by mutableStateOf<UpdateInfo?>(null)
    var updateError by mutableStateOf<String?>(null)

    // ---------- 导航动作 ----------
    fun openDish(id: String) {
        detailId = id
        cookId = null
        doneId = null
        storyId = null
    }

    fun startCook(id: String) {
        cookId = id
        detailId = null
        doneId = null
    }

    fun finishCook(id: String) {
        cooked = cooked + id
        store.saveSet("cooked", cooked)
        cookId = null
        doneId = id
    }

    fun backHome() {
        detailId = null
        cookId = null
        doneId = null
        storyId = null
        principlesOpen = false
    }

    fun openPrinciples() {
        principlesOpen = true
    }

    fun openPrinciple(id: String) {
        learned = learned + id
        store.saveSet("learned", learned)
        kSheet = id
    }

    fun dish(id: String): Dish? = SeedData.dishOf(id)

    // ---------- 收藏 ----------
    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        store.saveSet("favs", favs)
    }

    fun markLearned(id: String) {
        learned = learned + id
        store.saveSet("learned", learned)
    }

    // ---------- 家里有什么 ----------
    fun togglePantry(id: String) {
        pantry = if (id in pantry) pantry - id else pantry + id
        store.saveSet("pantry", pantry)
    }

    fun toggleSeason(id: String) {
        season = if (id in season) season - id else season + id
        store.saveSet("season", season)
    }

    fun toggleGear(id: String) {
        gear = if (id in gear) gear - id else gear + id
        store.saveSet("gear", gear)
    }

    fun clearPantry() {
        pantry = emptySet()
        store.saveSet("pantry", pantry)
    }

    fun resetSeason() {
        season = SeedData.DEFAULT_SEASONINGS
        store.saveSet("season", season)
    }

    fun resetGear() {
        gear = SeedData.DEFAULT_GEARS
        store.saveSet("gear", gear)
    }

    // ---------- 匹配 ----------
    fun matches(): List<Match> =
        Logic.matches(SeedData.DISHES, pantry, season, gear).sortedWith(
            compareByDescending<Match> { it.ready }.thenByDescending { it.near }
                .thenBy { it.missingIng.size + it.missingSeason.size }
        )

    fun cookableCount(): Int = matches().count { it.ready }

    // ---------- 更新 ----------
    fun setUpdateChecking() {
        checking = true
        updateInfo = null
        updateError = null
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
