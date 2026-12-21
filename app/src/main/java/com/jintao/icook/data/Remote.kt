package com.jintao.icook.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * 线上内容。
 *
 * 菜谱不写死在 App 里，而是放在仓库的 content/ 目录：
 *   content/index.json          版本号 + 分片清单
 *   content/dishes/<菜系>.json  每个菜系一个分片，一个数组，元素见 content/README.md
 *   content/photos.json         菜谱 id → 图片路径（内置菜和线上菜共用一张图库）
 *   content/img/<菜名>.jpg      图片，靠 CDN 拉
 *
 * 同步时只下载版本号变了的分片，落地到内部存储，下次开 App 直接读缓存。
 * 三个源按顺序试：jsDelivr → ghproxy 镜像 → raw.githubusercontent。
 */
object Remote {

    const val BRANCH = "main"

    /** 文本 JSON 的下载源，按顺序试 */
    val BASES: List<String> = listOf(
        "https://gcore.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://testingcf.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://gh-proxy.com/https://raw.githubusercontent.com/${SeedData.REPO}/$BRANCH/content/",
        "https://fastly.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://cdn.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://raw.githubusercontent.com/${SeedData.REPO}/$BRANCH/content/"
    )

    /**
     * 图片单独一组源：
     * cdn / fastly 节点对仓库里的图片会 301 跳到 raw.githubusercontent.com（国内打不开），实测只有
     * gcore 和 testingcf 两个 jsDelivr 节点会直接返回图片；后面再用 gh-proxy 和 raw 兜底，
     * 界面会按顺序自动重试。
     */
    val IMG_BASES: List<String> = listOf(
        "https://gcore.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://testingcf.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://gh-proxy.com/https://raw.githubusercontent.com/${SeedData.REPO}/$BRANCH/content/",
        "https://fastly.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://cdn.jsdelivr.net/gh/${SeedData.REPO}@$BRANCH/content/",
        "https://raw.githubusercontent.com/${SeedData.REPO}/$BRANCH/content/"
    )

    /** 一张图的全部候选地址，按可用性排序 */
    fun imgUrls(rel: String): List<String> = IMG_BASES.map { it + rel }
    fun imgUrl(rel: String): String = IMG_BASES[0] + rel

    /** 随包图片落盘文件名：img/xxx.jpg → xxx.jpg */
    fun imgFileName(rel: String): String = rel.substringAfterLast('/')

    /**
     * 已经落到本机的图（随包解出来的或同步下来的），优先用它，永远不依赖网络。
     * 万一批量解压漏了某张，这里按需从随包资源补一张。
     */
    fun localImage(context: Context, rel: String): File? {
        val f = File(File(context.filesDir, "content/img"), imgFileName(rel))
        if (f.exists() && f.length() > 1024) return f
        return runCatching {
            f.parentFile?.mkdirs()
            context.assets.open("content/$rel").use { input ->
                f.outputStream().use { output -> input.copyTo(output) }
            }
            f.takeIf { it.length() > 1024 }
        }.getOrNull()
    }
}

/** 同步结果 */
data class SyncResult(
    val version: String,
    val added: Int,
    val total: Int,
    /** 这次真的下载了几个分片；0 表示和线上一致 */
    val fetched: Int
)

class ContentSync(context: Context) {

    private val app = context.applicationContext
    private val dir = File(app.filesDir, "content").apply { mkdirs() }
    private val sp = app.getSharedPreferences("icook_content", Context.MODE_PRIVATE)

    fun cachedVersion(): String = sp.getString("version", "") ?: ""

    /**
     * 把随包自带的 content/ 解到内部存储（菜谱 JSON + 全部图片）。
     * 装完 App 第一次打开就有一整套菜和图，不联网也不缺图；
     * 之后线上版本号变了再按分片覆盖。
     */
    fun seedFromAssets(onStep: (String) -> Unit = {}): Boolean {
        val assets = app.assets
        val assetVersion = runCatching {
            JSONObject(assets.open("content/index.json").bufferedReader().use { it.readText() }).optString("version")
        }.getOrDefault("")
        if (assetVersion.isBlank()) return false
        val seeded = sp.getString("assets_ver", "") == assetVersion &&
            sp.getString("version", "") == assetVersion &&
            File(dir, "photos.json").exists() &&
            (File(dir, "img").listFiles()?.size ?: 0) > 0
        if (seeded) return false

        onStep("正在准备菜谱和图片…")
        runCatching {
            val names = assets.list("content/dishes").orEmpty()
            names.forEach { n ->
                assets.open("content/dishes/$n").use { input ->
                    File(dir, n).outputStream().use { input.copyTo(it) }
                }
                sp.edit().putString("shard_$n", assetVersion).apply()
            }
            assets.open("content/photos.json").use { input ->
                File(dir, "photos.json").outputStream().use { input.copyTo(it) }
            }
            runCatching {
                assets.open("content/nutrition.json").use { input ->
                    File(dir, "nutrition.json").outputStream().use { input.copyTo(it) }
                }
            }
            val imgs = assets.list("content/img").orEmpty()
            val imgDir = File(dir, "img").apply { mkdirs() }
            imgs.forEach { n ->
                val out = File(imgDir, n)
                if (out.exists() && out.length() > 1024) return@forEach
                assets.open("content/img/$n").use { input ->
                    out.outputStream().use { input.copyTo(it) }
                }
            }
            sp.edit()
                .putString("version", assetVersion)
                .putString("photos_ver", assetVersion)
                .putString("assets_ver", assetVersion)
                .apply()
        }.onFailure { return false }
        return true
    }

    /** 菜谱 id → 图片相对路径；没同步过就是空表 */
    fun loadPhotos(): Map<String, String> {
        val f = File(dir, "photos.json")
        if (!f.exists()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        runCatching {
            val o = JSONObject(f.readText())
            o.keys().forEach { k -> out[k] = o.optString(k) }
        }
        return out
    }

    /**
     * 每道菜的成品总重与总钠（克 / 毫克），用来算「每 100 克」。
     * 先读内部存储，没有再读随包那份。
     */
    fun loadNutrition(): Map<String, Pair<Int, Int>> {
        val text = runCatching { File(dir, "nutrition.json").takeIf { it.exists() }?.readText() }.getOrNull()
            ?: runCatching { app.assets.open("content/nutrition.json").bufferedReader().use { it.readText() } }.getOrNull()
            ?: return emptyMap()
        val out = LinkedHashMap<String, Pair<Int, Int>>()
        runCatching {
            val o = JSONObject(text)
            o.keys().forEach { k ->
                val d = o.optJSONObject(k) ?: return@forEach
                out[k] = d.optInt("w") to d.optInt("na")
            }
        }
        return out
    }

    /** 上次同步下来的菜，启动时秒开，不联网 */
    fun loadCached(): List<Dish> {
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: return emptyList()
        val out = ArrayList<Dish>()
        files.sortedBy { it.name }.forEach { f ->
            runCatching { out += parseShard(f.readText()) }
        }
        return out
    }

    /** 手动「恢复随包菜谱」：清掉本地缓存的旧内容，重新从安装包里解一遍 */
    fun resetAndSeed(): Boolean {
        runCatching {
            dir.listFiles()?.forEach { f -> if (f.isFile) f.delete() }
            File(dir, "img").listFiles()?.forEach { it.delete() }
            sp.edit().clear().apply()
        }
        return seedFromAssets()
    }

    /**
     * 拉一次 index，只下载变化的分片。
     * 失败抛异常，调用方把 message 显示给用户。
     */
    fun sync(onStep: (String) -> Unit = {}): SyncResult {
        onStep("正在读菜谱目录…")
        val indexText = get("index.json")
        val index = JSONObject(indexText)
        val version = index.optString("version").ifBlank { "unknown" }
        val shards = index.optJSONArray("shards") ?: JSONArray()

        var fetched = 0
        val local = HashMap<String, String>() // 分片名 -> 内容
        for (i in 0 until shards.length()) {
            val name = shards.optString(i)
            if (name.isBlank() || name.contains('/') || name.contains("..")) continue
            val f = File(dir, name)
            val cachedVer = sp.getString("shard_$name", null)
            if (f.exists() && cachedVer == version) {
                local[name] = f.readText()
                continue
            }
            onStep("正在同步 ${name.replace(".json", "")}…")
            val text = get("dishes/$name")
            f.writeText(text)
            sp.edit().putString("shard_$name", version).apply()
            local[name] = text
            fetched++
        }

        // 清掉不再出现的分片
        dir.listFiles { f -> f.isFile && f.name.endsWith(".json") && f.name !in local.keys && f.name != "photos.json" && f.name != "nutrition.json" }
            ?.forEach { it.delete() }

        // 图库索引：每次版本变了才重新拉
        if (sp.getString("photos_ver", "") != version) {
            runCatching {
                val text = get("photos.json")
                File(dir, "photos.json").writeText(text)
                sp.edit().putString("photos_ver", version).apply()
            }
        }

        val all = ArrayList<Dish>()
        local.toSortedMap().values.forEach { all += parseShard(it) }
        sp.edit().putString("version", version).apply()

        val builtin = SeedData.BASE_DISHES.map { it.id }.toSet()
        val added = all.count { it.id !in builtin }
        return SyncResult(version = version, added = added, total = all.size, fetched = fetched)
    }

    private fun get(path: String): String {
        var last: Exception? = null
        for (base in Remote.BASES) {
            try {
                val conn = (URL(base + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "iCook-Android")
                }
                val code = conn.responseCode
                if (code == 200) {
                    return conn.inputStream.bufferedReader().use { it.readText() }
                }
                last = IllegalStateException("HTTP $code")
            } catch (e: Exception) {
                last = e
            }
        }
        throw IllegalStateException("连不上内容服务器（${last?.message ?: "网络不通"}）")
    }

    // ---------------- JSON → Dish ----------------

    private fun parseShard(text: String): List<Dish> {
        val arr = runCatching { JSONArray(text) }.getOrNull() ?: return emptyList()
        val out = ArrayList<Dish>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            runCatching { parseDish(o) }.getOrNull()?.let { out += it }
        }
        return out
    }

    private fun parseDish(o: JSONObject): Dish? {
        val id = o.optString("id")
        val name = o.optString("name")
        val cuisine = o.optString("cuisine")
        if (id.isBlank() || name.isBlank() || cuisine.isBlank()) return null

        val ing = amounts(o.optJSONArray("ing"), isIng = true)
        val sea = amounts(o.optJSONArray("sea"), isIng = false)
        val gear = arrayOfStrings(o.optJSONArray("gear"))
        if (ing.isEmpty()) return null

        val sc = o.optJSONObject("scenes")
        fun scene(key: String, fallback: String): Scene {
            val a = sc?.optJSONArray(key)
            val g = a?.optString(0)?.ifBlank { null } ?: fallback
            return Scene(g, labelOfGrade(g), a?.optString(1) ?: "")
        }
        val daily = scene(Scenes.DAILY, "B")
        val cut = scene(Scenes.CUT, daily.grade)
        val gain = scene(Scenes.GAIN, daily.grade)

        val storyArr = o.optJSONArray("story")
        val story = if (storyArr != null && storyArr.length() >= 3) {
            Story(storyArr.optString(0), storyArr.optString(1), storyArr.optString(2))
        } else {
            Story(name, cuisine, "")
        }

        val stepsArr = o.optJSONArray("steps") ?: JSONArray()
        val steps = ArrayList<Step>(stepsArr.length())
        for (i in 0 until stepsArr.length()) {
            val a = stepsArr.optJSONArray(i) ?: continue
            val t = a.optString(0)
            if (t.isBlank()) continue
            steps += Step(
                t = t,
                d = a.optString(1),
                tip = a.optString(2).ifBlank { null },
                timer = if (a.length() > 3 && !a.isNull(3)) a.optInt(3).takeIf { it > 0 } else null,
                term = if (a.length() > 4) a.optString(4).ifBlank { null } else null
            )
        }
        if (steps.isEmpty()) return null

        val p = o.optInt("p", 0)
        val c = o.optInt("c", 0)
        val f = o.optInt("f", 0)
        val sum = p + c + f
        if (sum <= 0) return null
        val np = p * 100 / sum
        val nc = c * 100 / sum

        return Dish(
            id = id,
            name = name,
            res = null,
            cuisine = cuisine,
            time = o.optInt("time", 30).coerceAtLeast(1),
            active = o.optInt("active", 20).coerceAtMost(o.optInt("time", 30)),
            diff = o.optString("diff").ifBlank { "中等" },
            wash = o.optString("wash").ifBlank { "洗 1 个锅" },
            ing = ing,
            season = sea,
            gear = gear,
            kcal = o.optInt("kcal", 0),
            p = np,
            c = nc,
            f = 100 - np - nc,
            sodium = o.optInt("na", 2).coerceIn(1, 3),
            fiber = o.optInt("fi", 2).coerceIn(1, 3),
            scenes = mapOf(Scenes.DAILY to daily, Scenes.CUT to cut, Scenes.GAIN to gain),
            story = story,
            principles = arrayOfStrings(o.optJSONArray("principles")),
            steps = steps,
            photo = o.optString("photo").ifBlank { null }
        )
    }

    private fun amounts(arr: JSONArray?, isIng: Boolean): List<Amount> {
        if (arr == null) return emptyList()
        val out = ArrayList<Amount>(arr.length())
        for (i in 0 until arr.length()) {
            val a = arr.optJSONArray(i) ?: continue
            val id = a.optString(0)
            if (id.isBlank()) continue
            val amt = a.optString(1)
            val name = if (isIng) Pantry.name(id) else Seasonings.name(id)
            out += Amount(id, name, amt)
        }
        return out
    }

    private fun arrayOfStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i)
            if (s.isNotBlank()) out += s
        }
        return out
    }
}
