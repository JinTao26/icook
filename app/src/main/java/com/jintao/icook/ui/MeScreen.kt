package com.jintao.icook.ui

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.ui.text.style.TextAlign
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 18.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("我的", fontFamily = Serif, fontSize = 27.sp, fontWeight = FontWeight.Black, color = C.accentDark, modifier = Modifier.weight(1f))
                Text("v${SeedData.VERSION_NAME}", fontSize = 11.5.sp, color = C.muted, modifier = Modifier.padding(end = 10.dp))
                Image(
                    painter = painterResource(R.drawable.chef_avatar),
                    contentDescription = "厨娘头像",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("${state.cooked.size}", "做过的菜", C.accent, Modifier.weight(1f))
                StatTile("${state.favs.size}", "收藏", C.gold, Modifier.weight(1f))
                StatTile("${state.learned.size}/${SeedData.PRINCIPLES.size}", "读过的原理", C.lavender, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }

        // 这周做了什么：菜数、菜系、健康的几档，用数字看，不写建议
        item {
            val wk = state.cookWeek()
            val cookN = wk.sum()
            val cookDays = state.weekCookDays()
            SectionCard(Modifier.padding(bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("这周", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (cookN > 0) "$cookN 道 · $cookDays 天" else "还没下厨",
                        fontSize = 11.5.sp, color = if (cookN > 0) C.good else C.muted
                    )
                }
                Spacer(Modifier.height(7.dp))
                WeekDots(wk, C.good)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniWeek("${state.weekCuisineCount()}", "菜系", C.lavender, Modifier.weight(1f))
                    MiniWeek("${state.weekLowFat()}", "低脂", C.good, Modifier.weight(1f))
                    MiniWeek("${state.weekHighProtein()}", "高蛋白", C.protein, Modifier.weight(1f))
                    MiniWeek("${state.weekLowSodium()}", "低钠", C.sodium, Modifier.weight(1f))
                }
            }
        }

        // 戒烟：开过（桌面/通知栏/记过）就一直在，按周看，附一句话
        item {
            LaunchedEffect(Unit) { state.reloadSmoke() }
            val smokeTotal = state.smokeTotal()
            val onDesk = remember {
                android.appwidget.AppWidgetManager.getInstance(ctx)
                    .getAppWidgetIds(
                        android.content.ComponentName(ctx, com.jintao.icook.widget.SmokeWidgetProvider::class.java)
                    ).isNotEmpty()
            }
            if (state.smokeNotif || onDesk || smokeTotal > 0) {
                val weeks = state.smokeWeeks()
                val peak = (weeks.maxOrNull() ?: 0).coerceAtLeast(1)
                SectionCard(Modifier.padding(bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "累计 $smokeTotal 支",
                                fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF9E1B3A)
                            )
                            Text(
                                "记录 ${state.smokeDays()} 天 · 本周 ${weeks.lastOrNull() ?: 0} 支",
                                fontSize = 10.5.sp, color = C.faint, modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(52.dp)
                        ) {
                            weeks.forEach { w ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text(
                                        if (w > 0) "$w" else "",
                                        fontSize = 8.sp, color = C.faint
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        Modifier
                                            .width(13.dp)
                                            .height((3 + 22f * w / peak).dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                if (w == 0) C.softBg
                                                else Color(0xFFC7425E).copy(alpha = (0.35f + 0.65f * w / peak))
                                            )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        com.jintao.icook.widget.SmokeWidgetProvider.line(
                            weeks.lastOrNull() ?: 0,
                            weeks.dropLast(1).lastOrNull() ?: 0
                        ),
                        fontSize = 11.sp, color = Color(0xFF9E1B3A)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "记一支",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFC7425E))
                                .clickable { state.logSmoke(1) }
                                .padding(vertical = 8.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "撤一支",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC7425E),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .border(1.2.dp, Color(0xFFFFC2CF), RoundedCornerShape(50))
                                .clickable { state.logSmoke(-1) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 收藏和最近做过：各用一排横滑小胶囊，不再一条条往下铺
        item {
            SectionCard(Modifier.padding(bottom = 10.dp)) {
                Text("收藏的菜 · ${state.favs.size}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp)
                Spacer(Modifier.height(6.dp))
                if (state.favs.isEmpty()) {
                    Text("还没有收藏", fontSize = 11.5.sp, color = C.muted)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.favs.mapNotNull { state.dish(it) }.sortedBy { it.name }) { d ->
                            Row(
                                Modifier.clip(RoundedCornerShape(50)).background(C.accentSoft),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    d.name, fontSize = 12.sp, color = C.accentDark, maxLines = 1,
                                    modifier = Modifier
                                        .clickable { onOpenDish(d.id) }
                                        .padding(start = 11.dp, end = 7.dp, top = 6.dp, bottom = 6.dp)
                                )
                                Text(
                                    "×", fontSize = 15.sp, color = C.accentDark.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .clickable { state.removeFav(d.id) }
                                        .padding(end = 10.dp, start = 2.dp, top = 3.dp, bottom = 3.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("做过的菜 · ${state.cooked.size}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp)
                Spacer(Modifier.height(6.dp))
                if (state.cooked.isEmpty()) {
                    Text("还没有做过的菜", fontSize = 11.5.sp, color = C.muted)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.cooked.mapNotNull { state.dish(it) }.sortedBy { it.name }) { d ->
                            Row(
                                Modifier.clip(RoundedCornerShape(50)).background(C.softBg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    d.name, fontSize = 12.sp, color = C.ink2, maxLines = 1,
                                    modifier = Modifier
                                        .clickable { onOpenDish(d.id) }
                                        .padding(start = 11.dp, end = 7.dp, top = 6.dp, bottom = 6.dp)
                                )
                                Text(
                                    "×", fontSize = 15.sp, color = C.muted.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .clickable { state.removeCooked(d.id) }
                                        .padding(end = 10.dp, start = 2.dp, top = 3.dp, bottom = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 所有功能收进一张卡，行距收紧
        item {
            SectionCard(Modifier.padding(bottom = 8.dp)) {
                MenuRow(
                    if (state.syncing) "正在同步线上菜谱…" else "同步线上菜谱",
                    when {
                        state.syncing -> state.syncMsg ?: "正在连接…"
                        state.syncError != null -> "上次失败：${state.syncError}"
                        state.remoteOnly > 0 -> "已同步 ${state.remoteOnly} 道 · 共 ${SeedData.DISHES.size} 道"
                        else -> ""
                    }
                ) {
                    if (!state.syncing) state.syncContent(onDone = { msg ->
                        if (msg.isNotBlank()) android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                    })
                }
                MenuRow("把 iCook 分享给朋友", "") { shareApp(ctx) }
                MenuRow("检查更新", if (state.checking) "正在检查…" else "") {
                    if (!state.checking) state.setUpdateChecking()
                }
                MenuRow("恢复随包菜谱", "") {
                    state.resetContent { msg ->
                        android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniWeek(value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(C.softBg).padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = tint)
        Text(label, fontSize = 9.5.sp, color = C.muted)
    }
}

@Composable
private fun StatTile(value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
            .clip(RoundedCornerShape(16.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(16.dp))
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Black, color = tint)
        Text(label, fontSize = 10.sp, color = C.muted, modifier = Modifier.padding(top = 1.dp))
    }
}

@Composable
private fun MenuRow(title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.5.sp, color = C.ink, fontWeight = FontWeight.SemiBold)
            if (sub.isNotBlank()) Text(sub, fontSize = 10.5.sp, color = C.faint, modifier = Modifier.padding(top = 1.dp))
        }
        Text("›", fontSize = 16.sp, color = C.faint)
    }
}