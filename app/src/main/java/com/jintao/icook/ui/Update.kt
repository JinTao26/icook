package com.jintao.icook.ui

import android.content.Context
import android.content.Intent
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latest: String,
    val current: String,
    val notes: String,
    val pageUrl: String,
    /** Release 里 apk 资产的直链，没有就用镜像兜底 */
    val apkUrl: String = "",
    /** update.json 里写的安装包字节数，用来校验下载是否完整；0 表示不知道 */
    val apkSize: Long = 0L
) {
    val hasNew: Boolean get() = compareVersion(latest, current) > 0
}

/** 0.2.0 与 v0.10.1 这类版本号比较 */
fun compareVersion(a: String, b: String): Int {
    val pa = a.trimStart('v', 'V').split('.', '-').map { it.toIntOrNull() ?: 0 }
    val pb = b.trimStart('v', 'V').split('.', '-').map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val x = pa.getOrElse(i) { 0 }
        val y = pb.getOrElse(i) { 0 }
        if (x != y) return x.compareTo(y)
    }
    return 0
}

/**
 * 应用内检查更新。
 *
 * 以前直接问 api.github.com，国内经常被限流（403）或连不上，就会误报「已是最新」。
 * 现在改成优先读仓库根目录的 update.json（带发布说明），走多个镜像并发抢答，
 * 谁先返回用谁；GitHub API 只作最后的兜底。
 */
object Updater {

    private const val RAW = "https://raw.githubusercontent.com/JinTao26/icook/main/update.json"
    private const val API = "https://api.github.com/repos/JinTao26/icook/releases/latest"

    /** 并发去问这些地址，先拿到有效结果的胜出 */
    private val META_URLS = listOf(
        "https://gitee.com/jituiking/icook/raw/master/update.json",
        "https://gh-proxy.com/" + RAW,
        "https://ghproxy.net/" + RAW,
        "https://gh.llkk.cc/" + RAW,
        "https://ghfast.top/" + RAW,
        "https://cdn.jsdelivr.net/gh/JinTao26/icook@main/update.json",
        "https://gcore.jsdelivr.net/gh/JinTao26/icook@main/update.json",
        "https://raw.githubusercontent.com/JinTao26/icook/main/update.json"
    )

    /** Release 里 apk 资产的镜像前缀；实际会用前并发测速再定顺序 */
    private val APK_MIRRORS = listOf(
        "https://gh-proxy.com/https://github.com/JinTao26/icook/releases/download/",
        "https://ghproxy.net/https://github.com/JinTao26/icook/releases/download/"
    )

    private fun httpText(url: String, connectMs: Int = 5000, readMs: Int = 5000): String? = try {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = connectMs
            readTimeout = readMs
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json, */*")
            setRequestProperty("User-Agent", "iCook-Android")
        }
        if (conn.responseCode == 200) conn.inputStream.bufferedReader().use { it.readText() } else null
    } catch (_: Exception) {
        null
    }

    /** 把 update.json 或 GitHub API 的返回统一成同一种结构 */
    private fun parseMeta(text: String, fromApi: Boolean): JSONObject? = try {
        val j = JSONObject(text)
        if (fromApi) {
            var body = j.optString("body").ifBlank { "新版本已经发布。" }
            val assets = j.optJSONArray("assets")
            var name = "app-debug.apk"
            if (assets != null) for (i in 0 until assets.length()) {
                val n = assets.optJSONObject(i)?.optString("name") ?: continue
                if (n.endsWith(".apk", ignoreCase = true)) { name = n; break }
            }
            JSONObject().put("version", j.optString("tag_name")).put("notes", body).put("asset", name)
        } else {
            if (j.optString("version").isBlank()) null else j
        }
    } catch (_: Exception) {
        null
    }

    fun check(onResult: (UpdateInfo) -> Unit, onError: (String) -> Unit) {
        Thread {
            val queue = java.util.concurrent.LinkedBlockingQueue<JSONObject>()
            for (u in META_URLS) Thread {
                httpText(u)?.let { parseMeta(it, fromApi = false) }?.let { queue.offer(it) }
            }.start()
            Thread {
                httpText(API, 4000, 4000)?.let { parseMeta(it, fromApi = true) }?.let { queue.offer(it) }
            }.start()

            val meta = try {
                queue.poll(11, java.util.concurrent.TimeUnit.SECONDS)
            } catch (_: Exception) {
                null
            }
            if (meta == null) {
                onError("连不上更新服务，检查网络后再试")
                return@Thread
            }
            var tag = meta.optString("version").ifBlank { "v0" }
            if (!tag.startsWith("v") && !tag.startsWith("V")) tag = "v$tag"
            var body = meta.optString("notes").ifBlank { "新版本已经发布。" }
            if (body.length > 600) body = body.take(600) + "…"
            var assetName = meta.optString("asset").ifBlank { "app-debug.apk" }
            if (!assetName.endsWith(".apk", ignoreCase = true)) assetName = "app-debug.apk"

            val direct = "https://github.com/JinTao26/icook/releases/download/$tag/$assetName"

            // update.json 里可以写国内直链（apkUrl，可用 | 分隔多个）和镜像前缀（mirrors 数组），
            // 有就排在最前面——国内 CDN 比 GitHub 代理快得多；没写也不影响，靠内置镜像兜底。
            val custom = ArrayList<String>()
            meta.optString("apkUrl").split('|').forEach { u ->
                val t = u.trim()
                if (t.startsWith("http")) custom.add(t)
            }
            meta.optJSONArray("mirrors")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val t = arr.optString(i).trim()
                    if (t.startsWith("http")) custom.add(t)
                }
            }
            val apkCandidates = (custom + APK_MIRRORS.map { it + tag + "/" + assetName } + direct)
                .distinct()
            val size = meta.optLong("size", 0L).coerceAtLeast(0L)

            onResult(
                UpdateInfo(
                    latest = tag,
                    current = SeedData.VERSION_NAME,
                    notes = body,
                    pageUrl = "https://github.com/JinTao26/icook/releases/latest",
                    apkUrl = apkCandidates.joinToString("|"),
                    apkSize = size
                )
            )
        }.start()
    }
}

/** 分享用的安装包直链：打开就能下载最新版（镜像优先，GitHub 直链兜底） */
private const val APK_DL_MIRROR = "https://gh-proxy.com/https://github.com/JinTao26/icook/releases/latest/download/app-debug.apk"
private const val APK_DL_DIRECT = "https://github.com/JinTao26/icook/releases/latest/download/app-debug.apk"

/** 分享一道菜的菜谱，对方没装 App 也能照着做 */
fun shareDish(context: Context, dish: Dish) {
    val ing = dish.ing.joinToString("、") { "${it.name} ${it.amt}" }
    val seasoning = dish.season.joinToString("、") { "${it.name} ${it.amt}" }
    val steps = dish.steps.mapIndexed { i, s -> "${i + 1}. ${s.t}：${s.d}" }.joinToString("\n")
    val text = buildString {
        appendLine("【${dish.name}】${Logic.cuisineName(dish)} · ${dish.time} 分钟")
        appendLine()
        appendLine("食材：$ing")
        if (seasoning.isNotBlank()) appendLine("调料：$seasoning")
        appendLine()
        appendLine(steps)
        appendLine()
        append("—— 来自 iCook 做菜 App，下载直接安装：$APK_DL_MIRROR")
    }
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, dish.name)
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "分享这道菜"
        )
    )
}

/** 分享 App 本身 */
fun shareApp(context: Context) {
    val text = "我在用 iCook 学做菜：${SeedData.DISHES.size} 道菜、${SeedData.CUISINES.size} 个菜系，" +
        "能按家里有的食材和锅具找菜，还有每道菜的营养和健康建议。\n" +
        "下载直接安装：$APK_DL_MIRROR\n（打不开用这个：$APK_DL_DIRECT）"
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "分享 iCook"
        )
    )
}

/**
 * 应用内下载安装包：优先 GitHub 直链，连不上自动换镜像，
 * 下完用 FileProvider 唤起系统安装器，不用跳浏览器。
 */
object ApkDownloader {

    private fun apkFile(context: Context): java.io.File =
        java.io.File(context.filesDir, "update/icook-update.apk").also { it.parentFile?.mkdirs() }

    /** 只抓前 256KB，量一下这条线路到底能跑多快（KB/s），0 表示不可用 */
    private fun probe(url: String): Int = try {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 4000
            readTimeout = 7000
            instanceFollowRedirects = true
            setRequestProperty("Range", "bytes=0-262143")
            setRequestProperty("User-Agent", "iCook-Android")
        }
        val code = conn.responseCode
        if (code != 200 && code != 206) 0 else {
            var sum = 0L
            var r = 0
            val buf = ByteArray(16 * 1024)
            val t0 = System.currentTimeMillis()
            conn.inputStream.use { input ->
                while (sum < 262144 && input.read(buf).also { r = it } > 0) sum += r
            }
            val ms = (System.currentTimeMillis() - t0).coerceAtLeast(1)
            ((sum * 1000) / ms / 1024).toInt()
        }
    } catch (_: Exception) {
        0
    }

    /** 所有线路并发测速，快的排前面；测不出速度的按原顺序垫后，不丢线路 */
    private fun rank(targets: List<String>): List<String> {
        if (targets.size <= 1) return targets
        val scores = arrayOfNulls<Int>(targets.size)
        val done = java.util.concurrent.CountDownLatch(targets.size)
        targets.forEachIndexed { i, u ->
            Thread {
                scores[i] = probe(u)
                done.countDown()
            }.apply { isDaemon = true }.start()
        }
        done.await(9, java.util.concurrent.TimeUnit.SECONDS)
        val fast = targets.indices.filter { (scores[it] ?: 0) > 0 }.sortedByDescending { scores[it] ?: 0 }
        val slow = targets.indices.filter { (scores[it] ?: 0) <= 0 }
        return (fast + slow).map { targets[it] }
    }

    fun download(
        context: Context,
        candidates: String,
        expectBytes: Long = 0L,
        onProgress: (Int) -> Unit,
        onDone: (java.io.File) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            val raw = candidates.split('|').filter { it.isNotBlank() }
            if (raw.isEmpty()) {
                onError("没有可用的下载地址")
                return@Thread
            }
            val targets = rank(raw)
            var last: String? = null
            for (url in targets) {
                try {
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 12000
                        readTimeout = 20000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "iCook-Android")
                    }
                    val code = conn.responseCode
                    if (code != 200) {
                        last = "HTTP $code"
                        continue
                    }
                    val total = conn.contentLengthLong
                    val tmp = java.io.File(apkFile(context).parentFile, "icook-update.tmp")
                    if (tmp.exists()) tmp.delete()
                    conn.inputStream.use { input ->
                        tmp.outputStream().use { output ->
                            val buf = ByteArray(64 * 1024)
                            var read: Int
                            var sum = 0L
                            while (input.read(buf).also { read = it } > 0) {
                                output.write(buf, 0, read)
                                sum += read
                                if (total > 0) onProgress(((sum * 100) / total).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                    val got = tmp.length()
                    val sizeOk = when {
                        got < 1024 * 512 -> false
                        // update.json 给了字节数就核对，允许 1% 误差（不同线路 head 可能差几十字节）
                        expectBytes > 0 -> got >= expectBytes * 99 / 100 && got <= expectBytes * 101 / 100
                        total > 0 -> got >= total
                        else -> true
                    }
                    if (!sizeOk) {
                        tmp.delete()
                        last = if (expectBytes > 0) "文件不完整（$got/$expectBytes 字节）" else "文件不完整"
                        continue
                    }
                    val apk = apkFile(context)
                    if (apk.exists()) apk.delete()
                    if (!tmp.renameTo(apk)) {
                        tmp.delete()
                        last = "保存失败"
                        continue
                    }
                    onDone(apk)
                    return@Thread
                } catch (e: Exception) {
                    last = e.message ?: "网络错误"
                }
            }
            onError("下载失败：${last ?: "网络不通"}")
        }.start()
    }

    /** 唤起系统安装器；没有「安装未知应用」权限时先跳到设置页 */
    fun install(context: Context, file: java.io.File, onNeedPermission: () -> Unit, onError: (String) -> Unit) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                onNeedPermission()
                return
            }
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context, context.packageName + ".fileprovider", file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            onError("打不开安装器：${e.message ?: "未知错误"}")
        }
    }
}
