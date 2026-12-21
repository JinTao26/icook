package com.jintao.icook.ui

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.R
import com.jintao.icook.data.SeedData

@Composable
fun MeScreen(state: AppState, onOpenDish: (String) -> Unit) {
    val ctx = LocalContext.current
    val main = Handler(Looper.getMainLooper())

    LaunchedEffect(state.checking) {
        if (state.checking) {
            Updater.check(
                onResult = { info -> main.post { state.setUpdateResult(info) } },
                onError = { msg -> main.post { state.setUpdateFailed(msg) } }
            )
        }
    }

    if (state.updateInfo != null || state.updateError != null) {
        val info = state.updateInfo
        AlertDialog(
            onDismissRequest = { state.dismissUpdate() },
            containerColor = Color(0xFFFFF8FA),
            title = {
                Text(
                    if (info == null) "检查更新" else if (info.hasNew) "有新版本 ${info.latest}" else "已经是最新的",
                    fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = C.ink
                )
            },
            text = {
                Column {
                    Text(
                        when {
                            info == null -> state.updateError ?: "未知错误"
                            info.hasNew -> "${info.notes}\n\n当前版本 ${info.current}，新版本 ${info.latest}。"
                            else -> "当前已是最新版本 ${info.current}。"
                        },
                        fontSize = 13.sp, lineHeight = 22.sp, color = C.ink2
                    )
                    val p = state.downloadProgress
                    if (p >= 0) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { p / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = C.accent,
                            trackColor = C.track
                        )
                        Text(
                            if (p >= 100) "下载完成，正在打开安装器…" else "正在下载 $p%",
                            fontSize = 11.5.sp, color = C.accentDark, modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    state.downloadMsg?.takeIf { p < 0 }?.let { m ->
                        Text(m, fontSize = 11.5.sp, color = C.accentDark, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (info?.hasNew == true) {
                        state.downloadUpdate { file ->
                            ApkDownloader.install(
                                ctx, file,
                                onNeedPermission = {
                                    state.reportDownload("需要允许「安装未知应用」，请在设置里打开后回来重试")
                                    runCatching {
                                        ctx.startActivity(
                                            Intent(
                                                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                                android.net.Uri.parse("package:" + ctx.packageName)
                                            )
                                        )
                                    }
                                },
                                onError = { m -> state.reportDownload(m) }
                            )
                        }
                    } else {
                        state.dismissUpdate()
                    }
                }) {
                    Text(
                        when {
                            info?.hasNew != true -> "好"
                            state.downloadProgress >= 0 -> "下载中…"
                            else -> "下载并安装"
                        },
                        color = C.accent
                    )
                }
            },
            dismissButton = if (info?.hasNew == true) {
                { TextButton(onClick = { state.dismissUpdate() }) { Text("稍后", color = C.muted) } }
            } else null
        )
    }

    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp)) {
        item {
            ScreenTitle("我的", "v${SeedData.VERSION_NAME}") {
                Image(
                    painter = painterResource(R.drawable.chef_avatar),
                    contentDescription = "厨娘头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("${state.cooked.size}", "做过的菜", C.accent, Modifier.weight(1f))
                StatTile("${state.favs.size}", "收藏", C.gold, Modifier.weight(1f))
                StatTile("${state.learned.size}/${SeedData.PRINCIPLES.size}", "读过的原理", C.lavender, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
        }

        item {
            SectionCard {
                Text("收藏的菜", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
                if (state.favs.isEmpty()) {
                    CenterHint("还没有收藏，点开菜谱右上角就能收藏。")
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.favs.toList()) { id ->
                            val d = state.dish(id)
                            if (d != null) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(C.accentSoft)
                                        .clickable { onOpenDish(d.id) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) { Text(d.name, fontSize = 12.5.sp, color = C.accentDark) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("最近做过的", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
                if (state.cooked.isEmpty()) {
                    CenterHint("还没有做完的菜。")
                } else {
                    state.cooked.toList().forEach { id ->
                        val d = state.dish(id)
                        if (d != null) {
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpenDish(d.id) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(d.name, fontSize = 13.sp, color = C.ink2, modifier = Modifier.weight(1f))
                                Text("${d.time} 分钟 · ${SeedData.cuisineOf(d.cuisine).name}", fontSize = 11.sp, color = C.faint)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            SectionCard {
                Text("线上菜谱", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(4.dp))
                MenuRow(
                    if (state.syncing) "正在同步…" else "同步线上菜谱",
                    when {
                        state.syncing -> state.syncMsg ?: "正在连接…"
                        state.syncError != null -> "上次失败：${state.syncError}"
                        state.remoteOnly > 0 -> "已同步 ${state.remoteOnly} 道新菜 · 共 ${SeedData.DISHES.size} 道" +
                            if (state.contentVersion.isBlank()) "" else " · 版本 ${state.contentVersion}"
                        else -> "联网获取更多菜谱和图片"
                    }
                ) {
                    if (!state.syncing) state.syncContent(onDone = { msg ->
                        if (msg.isNotBlank()) android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                    })
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "只下载有变化的部分，下载过的下次直接用；断网也能用内置的 ${SeedData.BASE_DISHES.size} 道。",
                    fontSize = 11.sp, lineHeight = 19.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            SectionCard {
                Text("分享与更新", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(4.dp))
                MenuRow("健康摄入百科", "每天吃多少、水果、烟酒和致癌风险") { state.openHealth() }
                MenuRow("把 iCook 分享给朋友", "发一条带下载地址的邀请") { shareApp(ctx) }
                MenuRow("检查更新", if (state.checking) "正在检查…" else "看看有没有新版本") {
                    if (!state.checking) state.setUpdateChecking()
                }
                MenuRow("恢复随包菜谱", "数据或图片不对时点一下，重新解一遍") {
                    state.resetContent { msg ->
                        android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.softBg)
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        "菜谱数据：${SeedData.DISHES.size} 道 · 内容版本 ${state.contentVersion.ifBlank { "随包" }}",
                        fontSize = 11.5.sp, color = C.faint
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("关于营养数据", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                    Text(
                        "按配方用量和食材成分表逐道算出来的每份（人均）估算值，是便于比较的近似，不能当医学建议。健康推荐度分「日常 / 减脂 / 增肌」三种场景，理由写在每道菜里。",
                        fontSize = 12.5.sp, lineHeight = 21.sp, color = Color(0xFF5C4B60), modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
            .clip(RoundedCornerShape(20.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(20.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Black, color = tint)
        Text(label, fontSize = 10.5.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun MenuRow(title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.5.sp, color = C.ink, fontWeight = FontWeight.Medium)
            Text(sub, fontSize = 11.sp, color = C.faint, modifier = Modifier.padding(top = 2.dp))
        }
        Text("→", fontSize = 13.sp, color = C.faint)
    }
}
