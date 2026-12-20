package com.jintao.what2cook.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jintao.what2cook.data.SeedData
import com.jintao.what2cook.data.Store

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
        data class Knowledge(val id: String) : Sheet()
        data class Story(val dishId: String) : Sheet()
        object Score : Sheet()
    }
    var sheet by mutableStateOf<Sheet?>(null)

    // ---------- 持久化数据 ----------
    var learned by mutableStateOf(store.learned()); private set
    var cooked by mutableStateOf(store.cooked()); private set
    var favs by mutableStateOf(store.favs()); private set
    var pantry by mutableStateOf(store.pantry()); private set
    var equip by mutableStateOf(store.equip()); private set
    var quizIdx by mutableStateOf(store.quizIdx()); private set
    var quizRight by mutableStateOf(store.quizRight()); private set

    // ---------- 首页筛选 ----------
    var cuisine by mutableStateOf("全部")
    var timeFilter by mutableStateOf("全部")
    var filterPanel by mutableStateOf<String?>(null)

    // ---------- 行为 ----------
    fun learn(id: String): Boolean {
        if (id in learned) return false
        learned = learned + id
        store.saveLearned(learned)
        return true
    }

    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        store.saveFavs(favs)
    }

    fun togglePantry(id: String) {
        pantry = if (id in pantry) pantry - id else pantry + id
        store.savePantry(pantry)
    }

    fun setPantry(all: Boolean) {
        pantry = if (all) SeedData.ING.map { it.id }.toSet() else emptySet()
        store.savePantry(pantry)
    }

    fun toggleEquip(e: String) {
        equip = if (e in equip) equip - e else equip + e
        store.saveEquip(equip)
    }

    fun markCooked(id: String) {
        if (id !in cooked) {
            cooked = cooked + id
            store.saveCooked(cooked)
        }
    }

    /** 答题后记一次结果 */
    fun submitQuiz(correct: Boolean) {
        if (correct) {
            quizRight += 1
            store.saveQuizRight(quizRight)
        }
    }

    fun nextQuiz() {
        quizIdx += 1
        store.saveQuizIdx(quizIdx)
    }

    fun openDish(id: String) {
        detailId = id
    }

    fun startCook(id: String) {
        cookId = id
    }

    /** 「开始做」走完最后一步：记下做完的菜，并把这道菜挂的词条全部学会 */
    fun finishCook(id: String) {
        markCooked(id)
        val dish = SeedData.dish(id)
        var changed = false
        var set = learned
        dish.learn.forEach { if (it !in set) { set = set + it; changed = true } }
        if (changed) {
            learned = set
            store.saveLearned(set)
        }
    }

    fun openHome() {
        doneId = null; cookId = null; detailId = null; tab = "home"
    }
}