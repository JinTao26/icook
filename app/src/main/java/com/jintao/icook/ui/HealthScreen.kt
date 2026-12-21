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
import androidx.compose.runtime.Composable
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
    "daily" to "盐 5 克、油 30 克、糖 25 克……每天的上限就这几个数",
    "body" to "偏瘦想长肉：蛋白、碳水、脂肪各吃多少",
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
                Column {
                    Text("健康摄入", fontFamily = Serif, fontSize = 26.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                    Text("挑感兴趣的看，点进去只讲这一件事", fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // 顶部：体重 + 三个数，一眼看完
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x26FF8FB8), spotColor = Color(0x26FF8FB8))
                    .clip(RoundedCornerShape(24.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("按体重算", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                    WeightStep("−") { state.updateWeight(kg - 1) }
                    Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.Bottom) {
                        Text("$kg", fontFamily = Serif, fontSize = 26.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 26.sp)
                        Text(" kg", fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(bottom = 2.dp))
                    }
                    WeightStep("+") { state.updateWeight(kg + 1) }
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (warn) WARN_BG else C.card)
                    .border(1.5.dp, if (warn) Color(0xFFFFC2CF) else C.line, RoundedCornerShape(20.dp))
                    .clickable { onPick(b.key) }
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        b.title, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        color = if (warn) WARN_FG else C.ink
                    )
                    Text(
                        HOOKS[b.key] ?: b.sub, fontSize = 13.5.sp, lineHeight = 20.sp,
                        color = if (warn) WARN_DEEP else C.ink2.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("→", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (warn) WARN_FG else C.accent)
            }
        }

        item {
            Text(Health.SOURCE, fontSize = 11.sp, lineHeight = 18.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp))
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
                        Text(b.title, fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                        Text(b.sub, fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // 结论先行：大字 + 高对比底色，一眼先看答案
            if (b.concl.isNotBlank()) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x33C7425E), spotColor = Color(0x33C7425E))
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (warnBlock) Brush.horizontalGradient(listOf(Color(0xFFC7425E), Color(0xFFE06781)))
                                else Brush.horizontalGradient(listOf(Color(0xFF1F8F6B), Color(0xFF46B98F)))
                            )
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text("一句话结论", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f), letterSpacing = 1.4.sp)
                        Text(
                            b.concl, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp,
                            color = Color.White, modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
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
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(C.card)
                        .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 13.dp)
                ) {
                    Text(Hl(p, C.ink, emph), fontSize = 15.5.sp, lineHeight = 28.sp, color = C.ink)
                }
            }
            // 警示段落：红底 + ⚠
            items(b.paras.filter { it.startsWith("!") }) { p ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(WARN_BG)
                        .padding(horizontal = 16.dp, vertical = 13.dp)
                ) {
                    Text("⚠ 重点提醒", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WARN_FG, letterSpacing = 1.sp)
                    Text(
                        Hl(p.removePrefix("!"), WARN_DEEP, Color(0xFF7E1028)),
                        fontSize = 15.5.sp, lineHeight = 28.sp, color = WARN_DEEP, fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 6.dp)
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
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (warn) WARN_BG else C.card)
                        .border(1.5.dp, if (warn) Color(0xFFFFC2CF) else C.line, RoundedCornerShape(18.dp))
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(if (warn) WARN_FG else Color(0xFF5CC89A))
                    )
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            if (warn) "⚠ $k" else k,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            color = if (warn) WARN_FG else C.ink, lineHeight = 24.sp
                        )
                        Text(
                            Hl(body, if (warn) WARN_DEEP else C.ink2, if (warn) Color(0xFF7E1028) else emph),
                            fontSize = 15.sp, lineHeight = 26.sp,
                            color = if (warn) WARN_DEEP else C.ink2,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            item {
                Text(Health.SOURCE, fontSize = 11.sp, lineHeight = 18.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp))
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
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Text("$kg 公斤 · 每天", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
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
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(GOOD_BG)
            .padding(16.dp)
    ) {
        Text("$kg 公斤 · 减脂期每天吃", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GOOD_FG, letterSpacing = 1.2.sp)
        Text("${t.kcalCutLo}～${t.kcalCutHi} 千卡", fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 6.dp))
        Text(
            "比维持（${t.kcal} 千卡）少 300～500 千卡 · 蛋白 ${(kg * 1.6).toInt()}～${(kg * 2.2).toInt()} 克",
            fontSize = 14.sp, lineHeight = 22.sp, color = C.ink2, modifier = Modifier.padding(top = 4.dp)
        )
        Text("别低于 1500 千卡（男）/ 1200 千卡（女）", fontSize = 14.sp, color = WARN_FG, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun WeightStep(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .width(36.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(C.accentSoft)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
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
        Text(name, fontSize = 11.5.sp, color = C.muted)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = color, modifier = Modifier.padding(top = 2.dp), maxLines = 1)
        Text(unit, fontSize = 10.5.sp, color = C.faint)
    }
}

@Composable
private fun TargetRow(name: String, value: String, note: String, valueColor: Color = C.ink) {
    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.width(76.dp))
            Text(value, fontSize = 15.5.sp, fontWeight = FontWeight.Black, color = valueColor)
        }
        Text(note, fontSize = 12.5.sp, lineHeight = 19.sp, color = C.muted, modifier = Modifier.padding(start = 76.dp, top = 1.dp))
    }
}