@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.jintao.icook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Extras
import com.jintao.icook.data.Gears
import com.jintao.icook.data.Intakes
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Scenes
import com.jintao.icook.data.SeedData
import kotlin.math.roundToInt

@Composable
fun DetailScreen(state: AppState, dish: Dish, openPrinciple: (String) -> Unit, onToast: (String) -> Unit) {
    val ctx = LocalContext.current
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    val match = Logic.evaluate(dish, state.pantry, state.seasons, state.gears)
    val lite = Logic.lite(dish)
    // 自己加的那几样（多补点蛋白、加口菜或加个主食）
    var extraIds by remember(dish.id) { mutableStateOf(setOf<String>()) }
    val addOns = remember(extraIds) { extraIds.mapNotNull { Extras.byId(it) } }
    val suggestions = remember(dish.id) { Extras.suggest(dish) }
    // 默认按「实际吃到」算：油盐会留在锅底、盘底和汤汁里；也可以切回配料表口径
    val intake = remember(dish.id, extraIds) { Intakes.of(dish, addOns) }
    var light by remember(dish.id) { mutableStateOf(false) }
    var raw by remember(dish.id) { mutableStateOf(false) }
    val kcal = when {
        light -> lite.kcal
        raw -> dish.kcal
        else -> intake.kcal
    }
    val pPct = when {
        light -> lite.p
        raw -> dish.p
        else -> intake.p
    }
    val cPct = when {
        light -> lite.c
        raw -> dish.c
        else -> intake.c
    }
    val fPct = when {
        light -> lite.f
        raw -> dish.f
        else -> intake.f
    }
    // 每 100 克：同食品包装的营养成分表口径，靠配料总重折算
    val per = SeedData.per100Of(dish.id)
    val weight = per?.first ?: 0
    val naTotal = per?.second ?: 0
    val has100 = weight > 0
    val naLevel = when {
        light -> lite.sodium
        raw -> dish.sodium
        has100 -> Logic.sodiumLevel(intake.na100)
        else -> dish.sodium
    }
    val pG = Logic.proteinGrams(kcal, pPct)
    val cG = Logic.carbGrams(kcal, cPct)
    val fG = Logic.fatGrams(kcal, fPct)
    val naShown = when {
        light -> if (has100) (naTotal * 0.75).roundToInt() else 0
        raw -> naTotal
        else -> intake.naMg
    }
    val k100 = if (has100) kcal * 100.0 / weight else 0.0
    val p100 = if (has100) pG * 100 / weight else 0.0
    val c100 = if (has100) cG * 100 / weight else 0.0
    val f100 = if (has100) fG * 100 / weight else 0.0
    val na100 = if (has100) naShown * 100.0 / weight else 0.0

    Box(Modifier.fillMaxSize()) {
    LazyColumn(contentPadding = PaddingValues(bottom = 118.dp)) {
        item {
            Box {
                DishCover(dish, Modifier.fillMaxWidth().height(216.dp), showGrade = false)
                BackCircle(onClick = { state.detailId = null }, modifier = Modifier.padding(16.dp))
                Row(
                    Modifier.align(Alignment.TopEnd).padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoundIcon(onClick = { shareDish(ctx, dish) }) {
                        Icon(Icons.Filled.Share, "分享", tint = C.ink, modifier = Modifier.size(18.dp))
                    }
                    RoundIcon(onClick = {
                        state.toggleFav(dish.id)
                        onToast(if (dish.id in state.favs) "已收藏" else "已取消收藏")
                    }) {
                        Icon(
                            if (dish.id in state.favs) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            "收藏",
                            tint = if (dish.id in state.favs) C.accent else C.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                Text(dish.name, fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(cuisine.color).copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("${cuisine.name} · ${cuisine.motto}", fontSize = 11.sp, color = Color(cuisine.color), fontWeight = FontWeight.Medium)
                    }
                }
                Row(Modifier.padding(top = 12.dp)) {
                    Fact("${dish.time} 分钟", "总耗时")
                    Fact("${dish.active} 分钟", "要动手")
                    Fact(dish.diff, "难度")
                    Fact(dish.wash, "洗碗量")
                }
            }
        }

        item {
            SectionCard(Modifier.padding(horizontal = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("每 100 克", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    MiniChip("少油版", light) { light = !light }
                    Spacer(Modifier.size(6.dp))
                    MiniChip("看配方", raw) { raw = !raw }
                }
                if (has100) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                                Text("${k100.roundToInt()}", fontFamily = Serif, fontSize = 34.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
                                Text(" 千卡 / 100 克", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp))
                            }
                            Text(
                                if (light) "一整份约 $weight 克 · 少油少盐后 $kcal 千卡"
                                else if (raw) "一整份约 $weight 克 · 配料表合计 $kcal 千卡"
                                else "一整份约 $weight 克 · 吃到约 $kcal 千卡（配料表 ${dish.kcal} 千卡）",
                                fontSize = 10.5.sp, color = C.faint, modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        MacroRing(p100.roundToInt(), c100.roundToInt(), f100.roundToInt(), Modifier.size(88.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    MacroRow(
                        listOf(
                            Triple("蛋白", p100, C.protein),
                            Triple("碳水", c100, C.carb),
                            Triple("脂肪", f100, C.fat)
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(C.sodium))
                        Text(
                            " 钠 ${na100.roundToInt()} mg / 100 克 · 整份 ${naShown} mg",
                            fontSize = 11.5.sp, color = C.ink2
                        )
                    }
                    if (!light && !raw && (intake.oilLeftG >= 1 || intake.naLeftMg >= 20)) {
                        Text(
                            "${intake.cook}法折算：用油 ${intake.oilG.roundToInt()} 克，约 ${intake.oilLeftG.roundToInt()} 克留在盘底锅里没吃进" +
                                if (intake.naLeftMg >= 20) "；盐跟汤汁剩 ${intake.naLeftMg} mg" else "",
                            fontSize = 10.sp, lineHeight = 15.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                        Text("$kcal", fontFamily = Serif, fontSize = 34.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
                        Text(" 千卡 / 一份", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                val tags = when {
                    light -> Logic.liteTags(dish)
                    raw -> Logic.healthTags(dish)
                    else -> Logic.tagsOf(intake.p, intake.f, intake.kcal, naLevel, dish.fiber)
                }
                if (tags.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.forEach { t ->
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFE2F7F3))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(t, fontSize = 10.5.sp, color = C.good, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LevelItem(
                        "钠",
                        if (has100) Logic.sodiumLevel(na100) else naLevel,
                        if (has100) "每 100 克 ${na100.roundToInt()} mg" else "越低越好",
                        Modifier.weight(1f)
                    )
                    LevelItem("膳食纤维", dish.fiber, "越高越好", Modifier.weight(1f))
                }
                if (light) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(C.goodBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("少油少盐版（估算）", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = C.good)
                        Logic.liteTips(dish).forEach { tip ->
                            Text("· $tip", fontSize = 11.sp, lineHeight = 18.sp, color = C.ink2, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("怎么吃更合适", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    Text("按标准做法 · 看你在哪种场景", fontSize = 10.sp, color = C.faint)
                }
                Scenes.order.forEach { pair ->
                    val s = dish.scenes[pair.first]
                    if (s != null) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                            GradeBox(s.grade, s.label)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(pair.second, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = C.ink)
                                Text(s.text, fontSize = 12.sp, lineHeight = 20.sp, color = C.ink2, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                val total = dish.ing.size + dish.season.size + dish.gear.size
                val haveCount = dish.ing.count { it.id in state.pantry } +
                    dish.season.count { it.id in state.seasons } +
                    dish.gear.count { it in state.gears }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("材料", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    if (haveCount < total) {
                        Text(
                            "全部就绪",
                            fontSize = 11.5.sp, color = C.accent, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(C.accentSoft)
                                .clickable {
                                    state.setAllPantry(dish.ing.map { it.id }, true)
                                    state.setAllSeasons(dish.season.map { it.id }, true)
                                    state.setAllGears(dish.gear, true)
                                    onToast("已全部标为就绪")
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                    }
                    Text("已就绪 $haveCount/$total", fontSize = 11.sp, color = if (haveCount == total) C.good else C.accent)
                }
                Text(
                    match.summary,
                    fontSize = 11.5.sp, fontWeight = FontWeight.Medium,
                    color = if (match.ready) C.good else C.accentDark,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    "点一下切换：买到了点成就绪，用完了点回未就绪",
                    fontSize = 10.5.sp, color = C.faint,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Spacer(Modifier.height(4.dp))
                dish.ing.forEach { a ->
                    AmountRow(a.name, a.amt, have = a.id in state.pantry) { state.togglePantry(a.id) }
                }
                if (dish.season.isNotEmpty()) {
                    Text(
                        "调料",
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                    dish.season.forEach { a ->
                        AmountRow(a.name, a.amt, have = a.id in state.seasons) { state.toggleSeason(a.id) }
                    }
                }
                if (suggestions.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "可以再加（可选）",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (addOns.isNotEmpty()) {
                            Text(
                                "已加 +${addOns.sumOf { it.kcal }} 千卡 · 蛋白 ${fmt1(addOns.sumOf { it.proteinG })} 克",
                                fontSize = 10.sp, color = C.accent, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    FlowRow(
                        Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestions.forEach { e ->
                            val on = e.id in extraIds
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (on) C.goodBg else C.softBg)
                                    .clickable {
                                        extraIds = if (on) extraIds - e.id else extraIds + e.id
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    (if (on) "✓ " else "+ ") + e.name + " " + e.amt,
                                    fontSize = 11.5.sp,
                                    color = if (on) C.good else C.ink2,
                                    fontWeight = if (on) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                Text(
                    "设备与道具",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dish.gear.forEach { gid ->
                        val on = Logic.hasGear(gid, state.gears)
                        val alt = Gears.altHint(gid)
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (on) C.goodBg else C.accentSoft)
                                .clickable { state.toggleGear(gid) }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Text(
                                (if (on) "✓ " else "") + Gears.name(gid) + alt,
                                fontSize = 11.5.sp,
                                color = if (on) C.good else C.accentDark,
                                fontWeight = if (on) FontWeight.Medium else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        if (dish.principles.isNotEmpty()) {
            item {
                SectionCard(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                    Text("知其所以然", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.padding(bottom = 10.dp))
                    dish.principles.forEach { pid ->
                        val p = SeedData.principleOf(pid)
                        if (p != null) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 7.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(C.softBg)
                                    .clickable { openPrinciple(pid) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.cat, fontSize = 9.5.sp, color = C.accent, fontWeight = FontWeight.Bold)
                                Text(p.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = C.ink, modifier = Modifier.padding(start = 8.dp).weight(1f))
                                Text("→", fontSize = 13.sp, color = C.faint)
                            }
                        }
                    }
                }
            }
        }

        item {
            Box(
                Modifier
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(C.card)
                    .clickable { state.sheet = AppState.Sheet.Story(dish.id) }
                    .padding(16.dp)
            ) {
                Column {
                    Text("它的来历", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                    Text(
                        "「${dish.name}」来自${dish.story.sub}",
                        fontFamily = Serif, fontSize = 15.sp, color = C.ink, lineHeight = 24.sp,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                    Text("看看来历", fontSize = 11.5.sp, color = C.accent, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
                GhostButton("把菜谱分享给朋友") { shareDish(ctx, dish) }
            }
        }
    }

    // 固定在底部的开始按钮：不用滑到底也能开做
    Column(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0x00FFF7F0), C.bgBottom, C.bgBottom)))
            .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 18.dp)
    ) {
        PrimaryButton("开始做这道菜 · 约 ${dish.time} 分钟") { state.openCook(dish.id) }
    }
    }
}

@Composable
private fun MiniChip(label: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (on) C.accent else C.track)
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 3.5.dp)
    ) {
        Text(
            label, fontSize = 10.sp,
            color = if (on) Color.White else C.ink2,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun RoundIcon(onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xE6FFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { icon() }
}

@Composable
private fun Fact(value: String, label: String) {
    Column(Modifier.padding(end = 20.dp)) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.ink)
        Text(label, fontSize = 10.5.sp, color = C.faint, modifier = Modifier.padding(top = 2.dp))
    }
}

/** 三大营养素「营养素参考值%」的三段圆环 */
@Composable
fun MacroRing(p: Int, c: Int, f: Int, modifier: Modifier = Modifier) {
    val gap = 3f
    Canvas(modifier) {
        val stroke = size.minDimension * 0.13f
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        val total = (p + c + f).coerceAtLeast(1).toFloat()
        var start = -90f
        listOf(p to C.protein, c to C.carb, f to C.fat).forEach { pair ->
            val sweep = 360f * pair.first / total
            if (sweep > 0f) {
                drawArc(
                    color = pair.second,
                    startAngle = start + gap / 2,
                    sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                )
            }
            start += sweep
        }
    }
}

@Composable
private fun MacroRow(items: List<Triple<String, Double, Color>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { t ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(t.third))
                Text(" ${t.first} ${"%.1f".format(t.second)} g", fontSize = 11.5.sp, color = C.ink2)
            }
        }
    }
}

@Composable
private fun LevelItem(name: String, level: Int, hint: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(C.softBg)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = C.ink)
            Spacer(Modifier.weight(1f))
            LevelDots(level, if (name == "钠") Color(0xFFD46A3C) else C.good)
        }
        Text(hint, fontSize = 10.sp, color = C.faint, modifier = Modifier.padding(top = 4.dp))
    }
}

private fun fmt1(v: Double): String {
    val r = kotlin.math.round(v * 10) / 10.0
    return if (r == r.toInt().toDouble()) r.toInt().toString() else r.toString()
}

@Composable
private fun AmountRow(name: String, amt: String, have: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (have) C.good else Color.Transparent)
                .then(if (have) Modifier else Modifier.border(1.5.dp, C.faint, CircleShape)),
            contentAlignment = Alignment.Center
        ) {
            if (have) {
                Icon(Icons.Filled.Check, "已就绪", tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
        Text(
            name,
            fontSize = 13.sp,
            color = if (have) C.ink2 else C.ink,
            fontWeight = if (have) FontWeight.Normal else FontWeight.SemiBold,
            modifier = Modifier.padding(start = 9.dp).weight(1f)
        )
        Text(amt, fontSize = 12.5.sp, color = C.muted, modifier = Modifier.padding(end = 8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(if (have) C.goodBg else C.accentSoft)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                if (have) "已就绪" else "未就绪",
                fontSize = 10.sp,
                color = if (have) C.good else C.accentDark,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
