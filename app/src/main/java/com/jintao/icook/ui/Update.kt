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
    val pageUrl: String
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

    private const val API = "https://api.github.com/repos/${SeedData.REPO}/releases/latest"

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
                    onError("暂时连不上 GitHub（$code），可以稍后再试")
                    return@Thread
                }
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(text)
                val tag = json.optString("tag_name").ifBlank { "v0" }
                var body = json.optString("body").ifBlank { "新版本已经发布。" }
                if (body.length > 600) body = body.take(600) + "…"
                onResult(
                    UpdateInfo(
                        latest = tag,
                        current = SeedData.VERSION_NAME,
                        notes = body,
                        pageUrl = "https://github.com/${SeedData.REPO}/releases/latest"
                    )
                )
            } catch (e: Exception) {
                onError("网络不通：${e.message ?: "未知错误"}")
            }
        }.start()
    }
}

/** 分享一道菜的「菜谱卡片」，对方没装 App 也能照着做 */
fun shareDish(context: Context, dish: Dish) {
    val ing = dish.ing.joinToString("、") { "${it.name} ${it.amt}" }
    val seasoning = dish.season.joinToString("、") { "${it.name} ${it.amt}" }
    val steps = dish.steps.mapIndexed { i, s -> "${i + 1}. ${s.t}：${s.d}" }.joinToString("\n")
    val text = buildString {
        appendLine("【${dish.name}】${SeedData.cuisineOf(dish.cuisine).name} · ${dish.time} 分钟")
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
