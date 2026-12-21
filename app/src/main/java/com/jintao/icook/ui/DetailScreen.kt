package com.jintao.icook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Gears
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Scenes
import com.jintao.icook.data.SeedData

@Composable
fun DetailScreen(state: AppState, dish: Dish, openPrinciple: (String) -> Unit, onToast: (String) -> Unit) {
    val ctx = LocalContext.current
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    val match = Logic.evaluate(dish, state.pantry, state.seasons, state.gears)

    LazyColumn(contentPadding = PaddingValues(bottom = 30.dp)) {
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
                            .clickable { state.sheet = AppState.Sheet.Cuisine(cuisine.id) }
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
                    Column(Modifier.weight(1f)) {
                        Text("一份的营养", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                            Text("${dish.kcal}", fontFamily = Serif, fontSize = 34.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
                            Text(" 千卡", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                    MacroRing(dish.p, dish.c, dish.f, Modifier.size(88.dp))
                }
                Spacer(Modifier.height(14.dp))
                LegendRow(dish.p, dish.c, dish.f)
                val tags = Logic.healthTags(dish)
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
                    LevelItem("钠", dish.sodium, "越低越好", Modifier.weight(1f))
                    LevelItem("膳食纤维", dish.fiber, "越高越好", Modifier.weight(1f))
                }
            }
        }

        item {
            SectionCard(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                Text("健康推荐度", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.padding(bottom = 12.dp))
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("材料", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    Text(match.summary, fontSize = 11.sp, color = if (match.ready) C.good else C.accent)
                }
                Spacer(Modifier.height(10.dp))
                dish.ing.forEach { a -> AmountRow(a.name, a.amt, have = a.id in state.pantry) }
                if (dish.season.isNotEmpty()) {
                    Text(
                        "调料",
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                    )
                    dish.season.forEach { a -> AmountRow(a.name, a.amt, have = a.id in state.seasons) }
                }
                Text(
                    "设备与道具",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dish.gear.take(4).forEach { gid ->
                        val on = gid in state.gears
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (on) C.softBg else Color(0xFFFFE9F2))
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Text(Gears.name(gid), fontSize = 11.5.sp, color = if (on) C.ink2 else Color(0xFFC7425E))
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
                PrimaryButton("开始做这道菜") { state.openCook(dish.id) }
                Spacer(Modifier.height(10.dp))
                GhostButton("把菜谱分享给朋友") { shareDish(ctx, dish) }
            }
        }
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

/** 三大营养素供能比的三段圆环 */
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
private fun LegendRow(p: Int, c: Int, f: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf(Triple("蛋白", p, C.protein), Triple("碳水", c, C.carb), Triple("脂肪", f, C.fat)).forEach { t ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(t.third))
                Text(" ${t.first} ${t.second}%", fontSize = 11.5.sp, color = C.ink2)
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

@Composable
private fun AmountRow(name: String, amt: String, have: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (have) C.good else Color(0xFFD9C9DD))
        )
        Text(name, fontSize = 13.sp, color = C.ink2, modifier = Modifier.padding(start = 9.dp).weight(1f))
        if (!have) Text("缺", fontSize = 10.sp, color = Color(0xFFC7425E), modifier = Modifier.padding(end = 8.dp))
        Text(amt, fontSize = 12.5.sp, color = C.muted)
    }
}
