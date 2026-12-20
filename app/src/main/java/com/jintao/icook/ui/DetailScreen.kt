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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.jintao.icook.data.Amount
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Gears
import com.jintao.icook.data.Scenes
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Seasonings

/**
 * 详情页：先让你看懂这是什么菜（菜系 + 故事 + 营养），再看要做的事（料、具、步骤、原理）。
 */
@Composable
fun DetailScreen(
    state: AppState,
    dish: Dish,
    onOpenPrinciple: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val ctx = LocalContext.current
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    val cooked = dish.id in state.cooked
    val fav = dish.id in state.favs

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                Box {
                    DishCover(
                        dish = dish,
                        modifier = Modifier.fillMaxWidth().height(238.dp),
                        showGrade = false
                    )
                    Box(Modifier.padding(14.dp)) {
                        BackCircle(onClick = { state.backHome() })
                    }
                    Row(
                        Modifier.align(Alignment.TopEnd).padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoundIcon(if (fav) "♥" else "♡", fav) { state.toggleFav(dish.id) }
                        RoundIcon("↗", false) { shareDish(ctx, dish) }
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 18.dp).padding(top = 16.dp)) {
                    // 菜系是谁、什么风格 —— 让新手知道自己在吃什么
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            cuisine.name,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(cuisine.color),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(cuisine.color).copy(alpha = 0.12f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(cuisine.region, fontSize = 10.5.sp, color = C.faint)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        dish.name,
                        fontFamily = Serif,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = C.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        cuisine.motto,
                        fontSize = 12.5.sp,
                        color = C.muted
                    )
                    Spacer(Modifier.height(11.dp))

                    // 四个事实
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Fact("总共", "${dish.time} 分")
                        Fact("动手", "${dish.active} 分")
                        Fact("难度", dish.diff)
                        Fact("洗锅", dish.wash)
                    }
                    Spacer(Modifier.height(12.dp))

                    GhostButton("这道菜是怎么来的 · ${dish.story.title}", Modifier.fillMaxWidth()) {
                        state.storyId = dish.id
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            // 营养
            item {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("一份的营养", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                            Spacer(Modifier.weight(1f))
                            Text("${dish.kcal} 千卡", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.accent)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MacroRing(dish.p, dish.c, dish.f)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                MacroLegend("蛋白质", dish.p, C.protein)
                                Spacer(Modifier.height(6.dp))
                                MacroLegend("碳水", dish.c, C.carb)
                                Spacer(Modifier.height(6.dp))
                                MacroLegend("脂肪", dish.f, C.fat)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("钠", fontSize = 11.sp, color = C.muted)
                                    Spacer(Modifier.width(6.dp))
                                    LevelDots(dish.sodium, C.accent)
                                    Spacer(Modifier.width(12.dp))
                                    Text("纤维", fontSize = 11.sp, color = C.muted)
                                    Spacer(Modifier.width(6.dp))
                                    LevelDots(dish.fiber, C.good)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "供能比，按一人份估算 · 钠与纤维：● 少 ●● 中 ●●● 多",
                            fontSize = 10.sp,
                            color = C.faint
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // 健康推荐
            item {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("健康推荐度", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "怎么评的",
                                fontSize = 10.5.sp,
                                color = C.muted,
                                modifier = Modifier.clickable { state.scoreSheet = true }
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Scenes.order.forEach { (key, name) ->
                            val s = dish.scenes[key] ?: return@forEach
                            Row(
                                Modifier.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                GradeBadge(s.grade, Modifier.padding(top = 1.dp))
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("$name · ${s.label}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = C.ink)
                                    Text(s.text, fontSize = 11.sp, lineHeight = 18.sp, color = C.muted)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // 用料
            item {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    SectionCard {
                        Text("要买的", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                        Spacer(Modifier.height(2.dp))
                        Text("在「有啥」里勾过的会亮，缺的会灰，点一下就能改", fontSize = 10.5.sp, color = C.faint)
                        Spacer(Modifier.height(8.dp))
                        dish.ing.forEach { a -> AmountRow(a, a.id in state.pantry) { state.togglePantry(a.id) } }

                        if (dish.season.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text("调料", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                            Spacer(Modifier.height(4.dp))
                            dish.season.forEach { a -> AmountRow(a, a.id in state.season) { state.toggleSeason(a.id) } }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("要用到的", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            dish.gear.forEach { g ->
                                val has = g in state.gear
                                Text(
                                    Gears.name(g),
                                    fontSize = 11.sp,
                                    color = if (has) C.ink2 else C.faint,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (has) C.softBg else C.bg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // 步骤预览 + 原理
            item {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    SectionCard {
                        Text("${dish.steps.size} 步，一步一步来", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                        Spacer(Modifier.height(8.dp))
                        dish.steps.take(3).forEachIndexed { i, s ->
                            Row(Modifier.padding(vertical = 4.dp)) {
                                Text(
                                    "${i + 1}",
                                    fontSize = 10.sp,
                                    color = C.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .size(17.dp)
                                        .clip(CircleShape)
                                        .background(C.accentSoft)
                                        .padding(top = 2.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(s.t, fontSize = 12.5.sp, color = C.ink2)
                            }
                        }
                        if (dish.steps.size > 3) {
                            Spacer(Modifier.height(4.dp))
                            Text("…剩下的在做菜模式里逐条讲", fontSize = 10.5.sp, color = C.faint)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            if (dish.principles.isNotEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 18.dp)) {
                        SectionCard {
                            Text("这道菜的所以然", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                            Spacer(Modifier.height(2.dp))
                            Text("做的时候会跳出来，现在先看看也行", fontSize = 10.5.sp, color = C.faint)
                            Spacer(Modifier.height(9.dp))
                            dish.principles.forEach { pid ->
                                val p = SeedData.principleOf(pid) ?: return@forEach
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenPrinciple(pid) }
                                        .padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(p.title, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = C.ink)
                                        Text(p.sub, fontSize = 10.5.sp, color = C.faint)
                                    }
                                    Text("›", fontSize = 15.sp, color = C.faint)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }

        // 底部开始做
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xF7FBF7F0))
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            PrimaryButton(if (cooked) "再做一次 · 开始" else "开始做这道菜") {
                state.startCook(dish.id)
            }
        }
    }
}

@Composable
private fun RoundIcon(text: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (on) C.accent else Color(0xE6FFFFFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 15.sp, color = if (on) Color.White else C.ink)
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(
        Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(C.softBg)
            .padding(horizontal = 11.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 9.5.sp, color = C.faint)
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.ink)
    }
}

@Composable
private fun MacroRing(p: Int, c: Int, f: Int) {
    val total = (p + c + f).coerceAtLeast(1)
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 13f
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            var start = -90f
            listOf(p to C.protein, c to C.carb, f to C.fat).forEach { (v, color) ->
                val sweep = 360f * v / total
                drawArc(
                    color = color,
                    startAngle = start,
                    sweepAngle = sweep - 2f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                )
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Text("供能比", fontSize = 9.sp, color = C.faint)
        }
    }
}

@Composable
private fun MacroLegend(name: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(name, fontSize = 11.5.sp, color = C.muted)
        Spacer(Modifier.weight(1f))
        Text("$value%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.ink)
    }
}

@Composable
private fun AmountRow(a: Amount, has: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle() }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (has) C.good else C.track),
            contentAlignment = Alignment.Center
        ) {
            if (has) Text("✓", fontSize = 9.sp, color = Color.White)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            a.name,
            fontSize = 12.5.sp,
            color = if (has) C.ink2 else C.faint
        )
        Spacer(Modifier.weight(1f))
        Text(
            a.amt,
            fontSize = 11.5.sp,
            color = if (has) C.muted else C.faint
        )
    }
}
