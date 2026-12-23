package com.jintao.icook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Health
import kotlinx.coroutines.launch

private val WARN_FG = Color(0xFFC7425E)
private val WARN_DEEP = Color(0xFF9E1B3A)
private val WARN_BG = Color(0xFFFFE4EA)
private val GOOD_FG = Color(0xFF1F8F6B)
private val GOOD_BG = Color(0xFFE6F6EF)

/** 主题卡片上的一句话钩子：用户先扫一眼，感兴趣再点进去。 */
private val HOOKS: Map<String, String> = mapOf(
    "daily" to "不管胖瘦都先看：盐 5 克、油 30 克、糖 25 克",
    "body" to "偏瘦想长肉：热量、蛋白、碳水各吃多少",
    "cut" to "每天少吃 300～500 千卡，一周掉 0.5～1 公斤",
    "fruit" to "哪些水果别一吃一大盆，果汁为什么不算",
    "cancer" to "加工肉、烫饮、发霉坚果……按致癌等级列清楚",
    "smoke" to "中国每年 100 多万人死于吸烟相关疾病",
    "drink" to "「每天一杯红酒养生」是站不住的",
    "water" to "水、膳食纤维、含糖饮料，最容易忽略"
)

/** 正文里要突出加粗的内容：数字 + 单位（含范围），以及风险关键词 */
private val HL = Regex(
    "(\\d+(?:\\.\\d+)?(?:\\s*[~～-]\\s*\\d+(?:\\.\\d+)?)?\\s*(?:毫升|千卡|公斤|毫克|克|小时|分钟|天|年|岁|倍|%|℃|类|周|支|两|罐|瓶|块|勺|颗|瓣|把|口|种|步|份|片))|(致癌物|致癌|死亡|致命|没有安全量|不存在|最安全|别|不要|不能|必须|超标|上限)"
)

/** 给长辈看的健康正文排版：数字和风险词用强调色加粗，其余保持常规字重 */
@Composable
private fun Hl(text: String, base: Color, emph: Color): AnnotatedString = buildAnnotatedString {
    var last = 0
    for (m in HL.findAll(text)) {
        if (m.range.first > last) append(text.substring(last, m.range.first))
        withStyle(SpanStyle(color = emph, fontWeight = FontWeight.Bold)) { append(m.value) }
        last = m.range.last + 1
    }
    if (last < text.length) append(text.substring(last))
}

/**
 * 健康摄入科普：两层结构。
 * 第一层是主题列表（每个一句话），点进去只看这一个主题；系统返回键回到列表。
 */
@Composable
fun HealthScreen(state: AppState, onBack: () -> Unit) {
    var topic by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = topic != null) { topic = null }

    val block = topic?.let { id -> Health.BLOCKS.firstOrNull { it.key == id } }
    if (block != null) {
        HealthDetail(state, block) { topic = null }
    } else {
        HealthTopics(state, onBack) { topic = it }
    }
}

@Composable
private fun HealthTopics(state: AppState, onBack: () -> Unit, onPick: (String) -> Unit) {
    val kg = state.weight
    val t = remember(kg) { Health.targets(kg) }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 36.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackCircle(onClick = onBack)
                Spacer(Modifier.width(10.dp))
                Text("健康摄入", fontFamily = Serif, fontSize = 25.sp, fontWeight = FontWeight.Black, color = C.accentDark)
            }
            Spacer(Modifier.height(10.dp))
        }

        // 顶部：体重 + 三个数，一眼看完
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x26FF8FB8), spotColor = Color(0x26FF8FB8))
                    .clip(RoundedCornerShape(24.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("按体重算", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                    WeightStep("−") { state.updateWeight(kg - 1) }
                    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.Bottom) {
                        Text("$kg", fontFamily = Serif, fontSize = 23.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 23.sp)
                        Text(" kg", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 2.dp))
                    }
                    WeightStep("+") { state.updateWeight(kg + 1) }
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat("维持", "${t.kcal}", "千卡", C.ink, Modifier.weight(1f))
                    MiniStat("想长肉", "${t.kcalUp}", "千卡", C.accentDark, Modifier.weight(1f))
                    MiniStat("减脂", "${t.kcalCutLo}～${t.kcalCutHi}", "千卡", C.good, Modifier.weight(1f))
                }
            }
        }

        items(Health.BLOCKS) { b ->
            val warn = b.key == "smoke" || b.key == "drink" || b.key == "cancer"
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 7.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (warn) WARN_BG else C.card)
                    .border(1.5.dp, if (warn) Color(0xFFFFC2CF) else C.line, RoundedCornerShape(18.dp))
                    .clickable { onPick(b.key) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        b.title, fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        color = if (warn) WARN_FG else C.ink
                    )
                    Text(
                        HOOKS[b.key] ?: b.sub, fontSize = 11.sp, lineHeight = 15.sp,
                        color = if (warn) WARN_DEEP else C.muted,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("→", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (warn) WARN_FG else C.accent)
            }
        }

    }
}

@Composable
private fun HealthDetail(state: AppState, b: Health.Block, onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }
    val warnBlock = b.key == "smoke" || b.key == "drink" || b.key == "cancer"
    val emph = if (warnBlock) WARN_DEEP else Color(0xFFB0245E)

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 36.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BackCircle(onClick = onBack)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(b.title, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                        Text(b.sub, fontSize = 11.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (b.key == "smoke") {
                item { SmokeHabitEntry(state); Spacer(Modifier.height(12.dp)) }
            }

            if (b.key == "body") {
                item { WeightTargetsCard(state); Spacer(Modifier.height(12.dp)) }
            }
            if (b.key == "cut") {
                item { WeightCutCard(state); Spacer(Modifier.height(12.dp)) }
            }

            // 普通段落：大字宽松行距，数字和风险词加粗变色
            items(b.paras.filter { !it.startsWith("!") }) { p ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(C.card)
                        .border(1.5.dp, C.line, RoundedCornerShape(16.dp))
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Text(Hl(p, C.ink, emph), fontSize = 13.sp, lineHeight = 22.sp, color = C.ink)
                }
            }
            // 警示段落：红底 + ⚠
            items(b.paras.filter { it.startsWith("!") }) { p ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(WARN_BG)
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Text("⚠ 重点提醒", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WARN_FG, letterSpacing = 1.sp)
                    Text(
                        Hl(p.removePrefix("!"), WARN_DEEP, Color(0xFF7E1028)),
                        fontSize = 13.sp, lineHeight = 22.sp, color = WARN_DEEP, fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // 条目：一条一张卡，标题加粗，正文大字
            items(b.rows) { (k, v) ->
                val warn = v.startsWith("!")
                val body = v.removePrefix("!")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (warn) WARN_BG else C.card)
                        .border(1.5.dp, if (warn) Color(0xFFFFC2CF) else C.line, RoundedCornerShape(16.dp))
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(if (warn) WARN_FG else Color(0xFF5CC89A))
                    )
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Text(
                            if (warn) "⚠ $k" else k,
                            fontSize = 14.5.sp, fontWeight = FontWeight.Bold,
                            color = if (warn) WARN_FG else C.ink, lineHeight = 21.sp
                        )
                        Text(
                            Hl(body, if (warn) WARN_DEEP else C.ink2, if (warn) Color(0xFF7E1028) else emph),
                            fontSize = 13.sp, lineHeight = 21.sp,
                            color = if (warn) WARN_DEEP else C.ink2,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }

            item {
                Text(Health.SOURCE, fontSize = 10.sp, lineHeight = 16.sp, color = C.faint, modifier = Modifier.padding(top = 4.dp))
            }
        }

        if (showTop) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = Color(0x33E5447A), spotColor = Color(0x33E5447A))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.96f))
                    .border(1.dp, C.line, RoundedCornerShape(50))
                    .clickable { scope.launch { listState.animateScrollToItem(0) } }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("回到顶部", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
            }
        }
    }
}

/** 「长肉」主题顶部：按体重的各项克数 */
@Composable
private fun WeightTargetsCard(state: AppState) {
    val kg = state.weight
    val t = remember(kg) { Health.targets(kg) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Text("$kg 公斤 · 每天该吃多少", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.0.sp)
        TargetRow("维持体重", "${t.kcal} 千卡", "久坐、轻体力活动")
        TargetRow("想长肉", "${t.kcalUp} 千卡", "比维持多吃 300～500 千卡", C.accentDark)
        TargetRow("蛋白质", "${t.proteinLo}～${t.proteinHi} 克", "1.6～2.0 g/kg，分三餐", C.protein)
        TargetRow("碳水", "${t.carbLo}～${t.carbHi} 克", "4～6 g/kg，训练的能量", C.carb)
        TargetRow("脂肪", "${t.fatLo}～${t.fatHi} 克", "0.8～1.0 g/kg，别低于 0.6", C.fat)
        TargetRow("水", "${t.waterMl} 毫升", "30～35 ml/kg，训练日再加", C.mint)
    }
}

/** 「减脂」主题顶部：缺口和下限 */
@Composable
private fun WeightCutCard(state: AppState) {
    val kg = state.weight
    val t = remember(kg) { Health.targets(kg) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(GOOD_BG)
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Text("$kg 公斤 · 减脂期每天吃", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GOOD_FG, letterSpacing = 1.0.sp)
        Text("${t.kcalCutLo}～${t.kcalCutHi} 千卡", fontFamily = Serif, fontSize = 25.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 3.dp))
        Text(
            "比维持（${t.kcal} 千卡）少 300～500 千卡 · 蛋白 ${(kg * 1.6).toInt()}～${(kg * 2.2).toInt()} 克",
            fontSize = 12.5.sp, lineHeight = 19.sp, color = C.ink2, modifier = Modifier.padding(top = 3.dp)
        )
        Text("别低于 1500 千卡（男）/ 1200 千卡（女）", fontSize = 12.5.sp, color = WARN_FG, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun WeightStep(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .width(30.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .background(C.accentSoft)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
    }
}

@Composable
private fun MiniStat(name: String, value: String, unit: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(C.softBg)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name, fontSize = 11.sp, color = C.muted)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = color, modifier = Modifier.padding(top = 2.dp), maxLines = 1)
        Text(unit, fontSize = 10.sp, color = C.faint)
    }
}

@Composable
private fun TargetRow(name: String, value: String, note: String, valueColor: Color = C.ink) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.width(66.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = valueColor)
        }
        Text(note, fontSize = 11.sp, lineHeight = 15.sp, color = C.muted, modifier = Modifier.padding(start = 66.dp))
    }
}
/** 吸烟：本周就看这一块，页内能记，桌面和通知栏各有一个开关 */
@Composable
private fun SmokeHabitEntry(state: AppState) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { state.reloadSmoke() }
    val week = state.smokeWeek()
    val total = state.smokeWeekTotal()
    var tick by remember { mutableStateOf(0) }
    val ask = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) state.enableSmokeNotif(true)
    }
    val pinned = remember(tick) {
        android.appwidget.AppWidgetManager.getInstance(ctx)
            .getAppWidgetIds(
                android.content.ComponentName(ctx, com.jintao.icook.widget.SmokeWidgetProvider::class.java)
            ).isNotEmpty()
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(C.card)
            .border(1.5.dp, Color(0xFFFFC2CF), RoundedCornerShape(18.dp))
            .padding(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("本周 ${total} 支", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF9E1B3A))
                if (total > 0) WeekDots(week, Color(0xFFC7425E), Modifier.padding(top = 7.dp))
            }
            TinyPill(if (pinned) "已在桌面" else "放桌面") {
                com.jintao.icook.widget.SmokeWidgetProvider.pin(ctx)
                tick++
            }
            Spacer(Modifier.width(6.dp))
            TinyPill(if (state.smokeNotif) "已在通知栏" else "放通知栏") {
                if (state.smokeNotif) {
                    state.enableSmokeNotif(false)
                } else {
                    val need = android.os.Build.VERSION.SDK_INT >= 33 &&
                        ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (need) ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    else {
                        state.enableSmokeNotif(true)
                        if (!com.jintao.icook.widget.SmokeNotifier.canPost(ctx)) {
                            android.widget.Toast.makeText(ctx, "通知被系统关了，去设置里打开 iCook 的通知", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "记一支", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .weight(1f).clip(RoundedCornerShape(50)).background(Color(0xFFC7425E))
                    .clickable { state.logSmoke(1) }
                    .padding(vertical = 8.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "撤一支", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC7425E),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .weight(1f).clip(RoundedCornerShape(50))
                    .border(1.2.dp, Color(0xFFFFC2CF), RoundedCornerShape(50))
                    .clickable { state.logSmoke(-1) }
                    .padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun TinyPill(text: String, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC7425E), maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.2.dp, Color(0xFFFFC2CF), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    )
}

