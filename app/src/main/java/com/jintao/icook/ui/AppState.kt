package com.jintao.icook.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jintao.icook.data.ContentSync
import com.jintao.icook.data.Dish
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Store

/**
 * 整个 App 的唯一状态源。所有改动都会立即写进 SharedPreferences。
 */
class AppState(private val store: Store, private val appCtx: Context) {

    private val main = Handler(Looper.getMainLooper())

    /** 桌件/通知栏改了数字要立刻反映到界面，不能等 onResume */
    private val smokeWatcher = store.watchSmoke {
        main.post { smoke = store.smoke() }
    }

    // ---------- 当前页面栈 ----------
    var tab by mutableStateOf("home")
    var detailId by mutableStateOf<String?>(null)
    var cookId by mutableStateOf<String?>(null)
    var doneId by mutableStateOf<String?>(null)
    var healthOpen by mutableStateOf(false)

    // ---------- 弹出层 ----------
    sealed class Sheet {
        data class Principle(val id: String) : Sheet()
        data class Story(val dishId: String) : Sheet()
    }
    var sheet by mutableStateOf<Sheet?>(null)

    // ---------- 持久化数据 ----------
    var learned by mutableStateOf(store.learned()); private set
    var cooked by mutableStateOf(store.cooked()); private set
    var favs by mutableStateOf(store.favs()); private set
    var pantry by mutableStateOf(store.pantry()); private set
    var seasons by mutableStateOf(store.seasons()); private set
    var gears by mutableStateOf(store.gears()); private set
    var weight by mutableStateOf(store.weight()); private set
    var cookDays by mutableStateOf(store.cookDays()); private set
    var smoke by mutableStateOf(store.smoke()); private set
    var cookLog by mutableStateOf(store.cookLog()); private set

    fun updateWeight(v: Int) {
        val w = v.coerceIn(35, 150)
        weight = w
        store.saveWeight(w)
    }

    fun openHealth() {
        healthOpen = true
        sheet = null
    }

    fun closeHealth() {
        healthOpen = false
    }

    // ---------- 首页筛选 ----------
    var cuisine by mutableStateOf("all")
    var timeFilter by mutableStateOf("all")
    /** 点同一个 Tab 或点「回到顶部」时递增，列表据此滚回顶部 */
    var topSignal by mutableStateOf(0); private set

    fun scrollToTop() {
        topSignal += 1
    }

    /** 健康标签筛选，可多选（同时满足） */
    var health by mutableStateOf(setOf<String>())

    fun toggleHealth(id: String) {
        health = if (id in health) health - id else health + id
    }

    // ---------- 更新检查 ----------
    var checking by mutableStateOf(false); private set
    var updateInfo by mutableStateOf<UpdateInfo?>(null); private set
    var updateError by mutableStateOf<String?>(null); private set
    /** 下载安装包的进度，-1 表示没在下 */
    var downloadProgress by mutableStateOf(-1); private set
    var downloadMsg by mutableStateOf<String?>(null); private set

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
        val day = todayKey()
        if (day !in cookDays) {
            cookDays = cookDays + day
            store.saveCookDays(cookDays)
        }
        cookLog = cookLog + "$day#$id"
        store.saveCookLog(cookLog)
        doneId = id
        cookId = null
    }

    fun backHome() {
        doneId = null
        cookId = null
        detailId = null
    }

    /** 系统返回键：先关弹层，再沿 做完了 → 跟着做 → 详情 逐级退，回到 Tab 页后退回首页 Tab */
    fun canGoBack(): Boolean = sheet != null || healthOpen || doneId != null || cookId != null || detailId != null || tab != "home"

    fun goBack() {
        when {
            sheet != null -> sheet = null
            healthOpen -> healthOpen = false
            doneId != null -> { detailId = doneId; doneId = null }
            cookId != null -> { detailId = cookId; cookId = null }
            detailId != null -> detailId = null
            tab != "home" -> tab = "home"
        }
    }

    /** 看到原理就记一笔，用于「我的」里的学习进度 */
    fun learn(id: String) {
        if (id in learned) return
        learned = learned + id
        store.saveLearned(learned)
    }

    /** 记一次烟 / 一次酒；delta 传 -1 就是撤销 */
    fun logSmoke(delta: Int = 1) {
        smoke = com.jintao.icook.data.Logic.bumpDay(smoke, todayKey(), delta)
        store.saveSmoke(smoke)
        com.jintao.icook.widget.SmokeWidgetProvider.refresh(appCtx)
        if (smokeNotif) com.jintao.icook.widget.SmokeNotifier.show(appCtx)
    }


    /** 本周的日期键（周一 → 今天） */
    fun weekKeys(): List<String> = com.jintao.icook.data.Logic.weekKeys(java.util.Calendar.getInstance())

    fun smokeTotal(): Int = com.jintao.icook.data.Logic.totalOf(smoke)

    fun smokeDays(): Int = com.jintao.icook.data.Logic.loggedDays(smoke)

    /** 近 8 周每周合计，最早的在前 */
    fun smokeWeeks(): List<Int> = com.jintao.icook.data.Logic.weekTotals(smoke, java.util.Calendar.getInstance(), 8)

    /** 本周合计，和磁贴/通知同一口径 */
    fun smokeWeekTotal(): Int = com.jintao.icook.data.Logic.weekTotal(smoke, java.util.Calendar.getInstance())

    /** 今天几支 */
    fun smokeToday(): Int = com.jintao.icook.data.Logic.dayCount(smoke, todayKey())

    fun smokeWeek(): List<Int> = com.jintao.icook.data.Logic.weekCounts(smoke, weekKeys())

    /** 本周每天做了几道（按不重复的菜算） */
    fun cookWeek(): List<Int> {
        val keys = weekKeys()
        return keys.map { d ->
            cookLog.count { it.startsWith("$d#") }
        }
    }

    var smokeNotif by mutableStateOf(store.smokeNotif()); private set

    /** 开/关通知栏那条记录 */
    fun enableSmokeNotif(on: Boolean) {
        smokeNotif = on
        store.saveSmokeNotif(on)
        if (on) com.jintao.icook.widget.SmokeNotifier.show(appCtx)
        else com.jintao.icook.widget.SmokeNotifier.hide(appCtx)
    }

    /** 桌面小插件可能改过记录，回到界面时重读一次 */
    fun reloadSmoke() {
        smoke = store.smoke()
    }

    /** 本周做过的菜（去重） */
    fun weekDishIds(): List<String> {
        val keys = weekKeys().toSet()
        return cookLog.filter { it.substringBefore('#') in keys }
            .map { it.substringAfter('#', "") }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    fun weekDishes(): List<com.jintao.icook.data.Dish> = weekDishIds().mapNotNull { SeedData.dishOf(it) }

    fun weekCuisineCount(): Int = weekDishes().map { it.cuisine }.distinct().size

    fun weekLowFat(): Int = weekDishes().count { com.jintao.icook.data.Logic.isLowFatBase(it) }
    fun weekHighProtein(): Int = weekDishes().count { com.jintao.icook.data.Logic.isHighProtein(it) }
    fun weekLowSodium(): Int = weekDishes().count { com.jintao.icook.data.Logic.isLowSodiumBase(it) }

    /** 本周做过的菜里，有多少道是第一次做 */
    fun newDishesThisWeek(): Int {
        val keys = weekKeys().toSet()
        val firstSeen = HashMap<String, String>()
        cookLog.forEach {
            val d = it.substringBefore('#')
            val id = it.substringAfter('#', "")
            if (id.isNotEmpty()) {
                val old = firstSeen[id]
                if (old == null || d < old) firstSeen[id] = d
            }
        }
        return firstSeen.count { (_, d) -> d in keys }
    }

    /** 这周（周一起算）自己开火的天数 */
    fun weekCookDays(): Int {
        val cal = java.util.Calendar.getInstance()
        val monday = cal.clone() as java.util.Calendar
        val dow = cal.get(java.util.Calendar.DAY_OF_WEEK)
        monday.add(java.util.Calendar.DAY_OF_MONTH, -((dow + 5) % 7))
        var n = 0
        val cur = monday.clone() as java.util.Calendar
        while (true) {
            val d = String.format(
                "%04d-%02d-%02d",
                cur.get(java.util.Calendar.YEAR), cur.get(java.util.Calendar.MONTH) + 1, cur.get(java.util.Calendar.DAY_OF_MONTH)
            )
            if (d in cookDays) n++
            if (cur.get(java.util.Calendar.DAY_OF_MONTH) == cal.get(java.util.Calendar.DAY_OF_MONTH) &&
                cur.get(java.util.Calendar.MONTH) == cal.get(java.util.Calendar.MONTH)
            ) break
            cur.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        return n
    }

    private fun todayKey(): String {
        val c = java.util.Calendar.getInstance()
        return String.format("%04d-%02d-%02d", c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1, c.get(java.util.Calendar.DAY_OF_MONTH))
    }

    /** 从「收藏」里拿掉 */
    fun removeFav(id: String) {
        favs = favs - id
        store.saveFavs(favs)
    }

    /** 从「做过的」里拿掉，连同它的下厨记录一起清掉，周统计跟着变 */
    fun removeCooked(id: String) {
        cooked = cooked - id
        store.saveCooked(cooked)
        cookLog = cookLog.filterNot { it.substringAfter('#', "") == id }.toSet()
        store.saveCookLog(cookLog)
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
        downloadMsg = null
        downloadProgress = -1
    }

    /** 应用内直接下载新版本，不改跳浏览器 */
    fun downloadUpdate(install: (java.io.File) -> Unit) {
        val info = updateInfo ?: return
        if (downloadProgress >= 0) return
        downloadProgress = 0
        downloadMsg = "正在下载…"
        ApkDownloader.download(
            appCtx,
            info.apkUrl,
            expectBytes = info.apkSize,
            onProgress = { p -> main.post { downloadProgress = p } },
            onDone = { f ->
                main.post {
                    downloadProgress = 100
                    downloadMsg = "下载完成，正在打开安装器…"
                    install(f)
                }
            },
            onError = { msg -> main.post { downloadProgress = -1; downloadMsg = msg } }
        )
    }

    fun reportDownload(msg: String) {
        downloadMsg = msg
        downloadProgress = -1
    }

    // ---------- 线上菜谱 ----------
    var syncing by mutableStateOf(false); private set
    var syncMsg by mutableStateOf<String?>(null); private set
    var syncError by mutableStateOf<String?>(null); private set
    var contentVersion by mutableStateOf(""); private set
    var remoteOnly by mutableStateOf(0); private set

    private var sync: ContentSync? = null

    private fun sync0(): ContentSync {
        return sync ?: ContentSync(appCtx).also { sync = it }
    }

    /** 启动时先读上次同步的缓存，不联网 */
    fun loadCachedContent() {
        Thread {
            runCatching { sync0().seedFromAssets() }
            val cached = runCatching { sync0().loadCached() }.getOrDefault(emptyList())
            if (cached.isEmpty()) return@Thread
            val photos = runCatching { sync0().loadPhotos() }.getOrDefault(emptyMap())
            val per = runCatching { sync0().loadNutrition() }.getOrDefault(emptyMap())
            main.post {
                SeedData.PER100 = per
                SeedData.applyRemote(cached, sync0().cachedVersion())
                if (photos.isNotEmpty()) SeedData.applyPhotos(photos)
                contentVersion = SeedData.CONTENT_VERSION
                remoteOnly = SeedData.REMOTE_ONLY
            }
        }.start()
    }

    /** 启动：先挂缓存，再从没同步过的机器上静默拉一次 */
    fun bootstrap() {
        loadCachedContent()
        if (runCatching { sync0().cachedVersion() }.getOrDefault("").isBlank()) {
            syncContent(silent = true)
        }
    }

    /** 手动恢复随包内容：清缓存后重新解一遍，专门用来修「数据/图片没生效」 */
    fun resetContent(onDone: (String) -> Unit = {}) {
        Thread {
            val ok = runCatching { sync0().resetAndSeed() }.getOrDefault(false)
            val cached = if (ok) runCatching { sync0().loadCached() }.getOrDefault(emptyList()) else emptyList()
            val photos = if (ok) runCatching { sync0().loadPhotos() }.getOrDefault(emptyMap()) else emptyMap()
            main.post {
                if (cached.isNotEmpty()) {
                    SeedData.applyRemote(cached, sync0().cachedVersion())
                    SeedData.applyPhotos(photos)
                    SeedData.PER100 = runCatching { sync0().loadNutrition() }.getOrDefault(emptyMap())
                    contentVersion = SeedData.CONTENT_VERSION
                    remoteOnly = SeedData.REMOTE_ONLY
                    onDone("已恢复随包菜谱：共 ${SeedData.DISHES.size} 道")
                } else {
                    onDone("恢复失败，请重装一次")
                }
            }
        }.start()
    }

    /** 用户点「同步菜谱」或首次启动静默同步 */
    fun syncContent(silent: Boolean = false, onDone: (String) -> Unit = {}) {
        if (syncing) return
        if (!silent) {
            syncing = true
            syncError = null
            syncMsg = "正在读菜谱目录…"
        }
        Thread {
            try {
                val r = sync0().sync(onStep = { msg -> if (!silent) main.post { syncMsg = msg } })
                val cached = sync0().loadCached()
                val photos = sync0().loadPhotos()
                main.post {
                    SeedData.applyRemote(cached, r.version)
                    SeedData.applyPhotos(photos)
                    contentVersion = r.version
                    remoteOnly = SeedData.REMOTE_ONLY
                    syncing = false
                    syncMsg = null
                    val msg = if (r.fetched == 0) {
                        "内容已是最新：共 ${SeedData.DISHES.size} 道"
                    } else {
                        "同步完成：+${r.added} 道，共 ${SeedData.DISHES.size} 道"
                    }
                    onDone(msg)
                }
            } catch (e: Exception) {
                main.post {
                    syncing = false
                    syncMsg = null
                    if (!silent) syncError = e.message ?: "同步失败"
                    onDone(if (silent) "" else (e.message ?: "同步失败"))
                }
            }
        }.start()
    }
}
