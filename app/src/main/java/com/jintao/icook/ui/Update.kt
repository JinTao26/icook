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
    val apkUrl: String = ""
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
 * 应用内检查更新：读 GitHub Release 的最新版号，和本地版本比。
 * 只在用户点「检查更新」时联网，平时完全离线。
 */
object Updater {

    private const val API = "https://api.github.com/repos/" + SeedData.REPO + "/releases/latest"

    /** GitHub 直连下载慢或不通时，依次换这些镜像 */
    private val APK_MIRRORS = listOf(
        "https://ghproxy.net/https://github.com/" + SeedData.REPO + "/releases/download/",
        "https://gh-proxy.com/https://github.com/" + SeedData.REPO + "/releases/download/",
        "https://ghfast.top/https://github.com/" + SeedData.REPO + "/releases/download/"
    )

    fun check(onResult: (UpdateInfo) -> Unit, onError: (String) -> Unit) {
        Thread {
            try {
                val conn = (URL(API).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "iCook-Android")
                }
                val code = conn.responseCode
                if (code != 200) {
                    onError("暂时连不上更新服务（$code），稍后再试")
                    return@Thread
                }
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(text)
                val tag = json.optString("tag_name").ifBlank { "v0" }
                var body = json.optString("body").ifBlank { "新版本已经发布。" }
                if (body.length > 600) body = body.take(600) + "…"
                // Release 资产：优先找 apk
                var direct = ""
                var assetName = "app-debug.apk"
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val n = a.optString("name")
                        if (n.endsWith(".apk", ignoreCase = true)) {
                            direct = a.optString("browser_download_url")
                            assetName = n
                            break
                        }
                    }
                }
                val apkCandidates = buildList {
                    if (direct.isNotBlank()) add(direct)
                    APK_MIRRORS.forEach { add(it + tag + "/" + assetName) }
                }
                onResult(
                    UpdateInfo(
                        latest = tag,
                        current = SeedData.VERSION_NAME,
                        notes = body,
                        pageUrl = "https://github.com/" + SeedData.REPO + "/releases/latest",
                        apkUrl = apkCandidates.joinToString("|")
                    )
                )
            } catch (e: Exception) {
                onError("网络不通：${e.message ?: "未知错误"}")
            }
        }.start()
    }
}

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
        append("—— 来自 iCook（${SeedData.REPO}）")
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
        "下载：https://github.com/${SeedData.REPO}/releases/latest"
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

fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
    } catch (_: Exception) {
    }
}

/**
 * 应用内下载安装包：优先 GitHub 直链，连不上自动换镜像，
 * 下完用 FileProvider 唤起系统安装器，不用跳浏览器。
 */
object ApkDownloader {

    private fun apkFile(context: Context): java.io.File =
        java.io.File(context.filesDir, "update/icook-update.apk").also { it.parentFile?.mkdirs() }

    fun hasDownloaded(context: Context): Boolean = apkFile(context).let { it.exists() && it.length() > 1024 }

    fun download(
        context: Context,
        candidates: String,
        onProgress: (Int) -> Unit,
        onDone: (java.io.File) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            val targets = candidates.split('|').filter { it.isNotBlank() }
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
                    val apk = apkFile(context)
                    if (tmp.length() < 1024) {
                        tmp.delete()
                        last = "下载到的文件不完整"
                        continue
                    }
                    tmp.renameTo(apk)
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
