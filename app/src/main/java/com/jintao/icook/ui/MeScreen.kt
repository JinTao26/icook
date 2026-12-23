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

        // 这周：做饭和烟各一行，格子越深那天越多
        item {
            val wk = state.cookWeek()
            val smokeWk = state.smokeWeek()
            val cookDays = state.weekCookDays()
            val cookN = wk.sum()
            val fresh = state.newDishesThisWeek()
            SectionCard(Modifier.padding(bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("这周", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (cookN > 0) "$cookDays 天 · $cookN 道菜" else "还没开火",
                        fontSize = 11.5.sp, color = if (cookN > 0) C.good else C.muted
                    )
                }
                Spacer(Modifier.height(7.dp))
                WeekDots(wk, C.good)
                if (cookN > 0) {
                    Text(
                        if (fresh >= 2) "其中 $fresh 道是第一次做" else "换着菜系做，营养更全",
                        fontSize = 11.sp, color = C.muted, modifier = Modifier.padding(top = 6.dp)
                    )
                }
                if (smokeWk.any { it > 0 }) {
                    Spacer(Modifier.height(11.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("烟", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp, modifier = Modifier.weight(1f))
                        Text("${smokeWk.sum()} 支", fontSize = 11.5.sp, color = Color(0xFFC7425E))
                    }
                    Spacer(Modifier.height(7.dp))
                    WeekDots(smokeWk, Color(0xFFC7425E))
                }
            }
        }

        // 收藏和最近做过：各用一排横滑小胶囊，不再一条条往下铺
        item {
            SectionCard(Modifier.padding(bottom = 10.dp)) {
                Text("收藏的菜 · ${state.favs.size}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp)
                Spacer(Modifier.height(6.dp))
                if (state.favs.isEmpty()) {
                    Text("还没有收藏，点开菜谱右上角就能收藏。", fontSize = 11.5.sp, color = C.muted)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.favs.toList()) { id ->
                            val d = state.dish(id)
                            if (d != null) {
                                Text(
                                    d.name, fontSize = 12.sp, color = C.accentDark, maxLines = 1,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50)).background(C.accentSoft)
                                        .clickable { onOpenDish(d.id) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("最近做过的 · ${state.cooked.size}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp)
                Spacer(Modifier.height(6.dp))
                if (state.cooked.isEmpty()) {
                    Text("还没有做完的菜。", fontSize = 11.5.sp, color = C.muted)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.cooked.toList()) { id ->
                            val d = state.dish(id)
                            if (d != null) {
                                Text(
                                    d.name, fontSize = 12.sp, color = C.ink2, maxLines = 1,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50)).background(C.softBg)
                                        .clickable { onOpenDish(d.id) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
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