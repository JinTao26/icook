package com.jintao.what2cook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.Dish
import com.jintao.what2cook.data.SeedData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(state: AppState, dish: Dish, onOpenK: (String) -> Unit) {
    var scene by remember(dish.id) { mutableStateOf("daily") }
    BackHandler { state.detailId = null }

    Column(Modifier.fillMaxSize().background(C.bg)) {
        LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)) {
            // ---------- 成品图 ----------
            item {
                Box(Modifier.fillMaxWidth().height(300.dp)) {
                    Image(
                        painter = painterResource(dish.res),
                        contentDescription = dish.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                0f to Color(0x55000000),
                                0.30f to Color.Transparent,
                                0.70f to Color.Transparent,
                                1f to C.bg
                            )
                        )
                    )
                    BackCircle(onClick = { state.detailId = null }, modifier = Modifier.align(Alignment.TopStart).padding(16.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xD9FFFFFF))
                            .clickable { state.toggleFav(dish.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (dish.id in state.favs) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "收藏",
                            tint = if (dish.id in state.favs) C.accent else C.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // ---------- 正文 ----------
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dish.name, fontFamily = Serif, fontSize = 27.sp, fontWeight = FontWeight.Black, color = C.ink)
                        Spacer(Modifier.size(10.dp))
                        val kCuisine = if (dish.cuisine == "本帮菜") "benbang" else "jiachang"
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(C.accentSoft)
                                .border(1.dp, Color(0xFFF5D2BA), RoundedCornerShape(50))
                                .clickable { onOpenK(kCuisine) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("${dish.cuisine} ›", fontSize = 12.sp, color = C.accent, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaChip("${dish.time} 分钟 · 动手 ${dish.active} 分钟")
                        MetaChip(dish.diff)
                        MetaChip(dish.wash)
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---------- 营养成分 ----------
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("营养成分", fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text("每 1 人份估算", fontSize = 11.sp, color = C.muted)
                        }
                        Text("${dish.kcal} 千卡", fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 8.dp))
                        Text("按三大营养素供能比折算", fontSize = 11.sp, color = C.muted)
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            RingItem(dish.p, C.protein, "蛋白质")
                            RingItem(dish.c, C.carb, "碳水")
                            RingItem(dish.f, C.fat, "脂肪")
                        }
                        HorizontalDivider(color = C.line, modifier = Modifier.padding(top = 12.dp))
                        LevelRow("钠", dish.sodium)
                        LevelRow("膳食纤维", dish.fiber)
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---------- 健康推荐度 ----------
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("健康推荐度", fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text("换个视角看", fontSize = 11.sp, color = C.muted)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(C.softBg).padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SeedData.SCENES.forEach { (key, label) ->
                                val on = scene == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (on) C.card else Color.Transparent)
                                        .clickable { scene = key }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, fontSize = 12.5.sp, color = if (on) C.ink else Color(0xFF7A6A59), fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                                }
                            }
                        }
                        val sc = dish.scenes.getValue(scene)
                        Row(Modifier.padding(top = 14.dp)) {
                            GradeBox(sc.grade, sc.label)
                            Text(sc.text, fontSize = 13.sp, lineHeight = 22.sp, color = Color(0xFF4A3D31), modifier = Modifier.weight(1f).padding(start = 12.dp))
                        }
                        Text(
                            "评分怎么算的？  ${SeedData.GRADE_MEANING}",
                            fontSize = 11.sp, color = C.muted,
                            modifier = Modifier.padding(top = 12.dp).clickable { state.sheet = AppState.Sheet.Score }
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---------- 材料 ----------
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("材料", fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text("1 人份 · 调料家里都有", fontSize = 11.sp, color = C.muted)
                        }
                        Spacer(Modifier.height(6.dp))
                        dish.ing.forEachIndexed { i, a ->
                            val has = a.id in state.pantry
                            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(if (has) Color(0xFF6BA57B) else Color(0xFFE4D7C4)))
                                Text(a.name, fontSize = 13.5.sp, color = C.ink, modifier = Modifier.weight(1f).padding(start = 8.dp))
                                Text(a.amt, fontSize = 12.5.sp, color = C.muted)
                                if (!has) Text(" · 家里没有", fontSize = 12.5.sp, color = C.accentDark, fontWeight = FontWeight.Medium)
                            }
                            if (i != dish.ing.lastIndex) HorizontalDivider(color = Color(0xFFF5EFE5))
                        }
                        Text("另需：${dish.season}", fontSize = 11.5.sp, color = C.muted, modifier = Modifier.padding(top = 8.dp))
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---------- 来历 ----------
                    SectionCard(modifier = Modifier.clickable { state.sheet = AppState.Sheet.Story(dish.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(dish.story.title, fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink)
                                Text(dish.story.sub, fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(top = 3.dp))
                            }
                            Text("›", fontSize = 22.sp, color = Color(0xFFC9BBAA))
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---------- 能学到什么 ----------
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("做完这顿，你能学到", fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text("${dish.learn.size} 个词条", fontSize = 11.sp, color = C.muted)
                        }
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            dish.learn.forEach { k ->
                                val done = k in state.learned
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (done) C.goodBg else C.softBg)
                                        .clickable { onOpenK(k) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        (if (done) "✓ " else "＋ ") + SeedData.knowledge(k).title,
                                        fontSize = 12.sp,
                                        color = if (done) C.good else Color(0xFF6A5A49)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------- 底部按钮 ----------
        Box(Modifier.fillMaxWidth().background(C.bg).padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton("开始做 · 共 ${dish.steps.size} 步") { state.startCook(dish.id) }
        }
    }
}

@Composable
private fun MetaChip(text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(C.card)
            .border(1.dp, C.line, RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, fontSize = 12.5.sp, color = Color(0xFF5C4E40))
    }
}

@Composable
private fun RingItem(pct: Int, color: Color, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
        Box(Modifier.size(78.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = C.track, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke)
                )
                drawArc(
                    color = color, startAngle = -90f, sweepAngle = 360f * pct / 100f, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Text("$pct%", fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.ink)
        }
        Text(label, fontSize = 12.5.sp, color = Color(0xFF5C4E40), modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun LevelRow(name: String, level: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontSize = 12.5.sp, color = Color(0xFF5C4E40), modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { i ->
                val filled = i < level
                val dotColor = when (level) {
                    1 -> Color(0xFFE9A15C)
                    2 -> Color(0xFFD9772F)
                    else -> Color(0xFFC24B2C)
                }
                Box(Modifier.padding(end = 4.dp).size(7.dp).clip(CircleShape).background(if (filled) dotColor else C.line))
            }
            Text(when (level) { 1 -> "低"; 2 -> "中"; else -> "高" }, fontSize = 12.sp, color = Color(0xFF5C4E40), modifier = Modifier.padding(start = 2.dp))
        }
    }
}