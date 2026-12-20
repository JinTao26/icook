package com.jintao.what2cook.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.SeedData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeScreen(state: AppState, onOpenDish: (String) -> Unit, onOpenK: (String) -> Unit) {
    val total = SeedData.K_ORDER.size
    val learnedList = SeedData.K_ORDER.filter { it in state.learned }
    val cookedDishes = SeedData.DISHES.filter { it.id in state.cooked }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item { ScreenTitle("我的", "你在厨房里攒下的东西") }

        // ---------- 厨房档案 ----------
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF33281E), Color(0xFF4C3928))))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFE8935B)), contentAlignment = Alignment.Center) {
                    Text("厨", fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF3A2415))
                }
                Column(Modifier.padding(start = 16.dp)) {
                    Text("厨房新手 · 第 1 周", fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        "已认识 ${learnedList.size} 个词条 · 学会 ${cookedDishes.size} 道菜",
                        fontSize = 12.sp, color = Color(0xFFD8C4B0), modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
        }

        // ---------- 三个统计 ----------
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("${learnedList.size}", "认识词条", Modifier.weight(1f))
                StatBox("${cookedDishes.size}", "做完的菜", Modifier.weight(1f))
                StatBox("${state.quizRight}", "答对题数", Modifier.weight(1f))
            }
        }

        // ---------- 知识进度 ----------
        item {
            Spacer(Modifier.height(8.dp))
            Text("知识进度", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(4.dp))
        }
        item {
            Column {
                SeedData.CATS.forEach { cat ->
                    val all = SeedData.K_ORDER.count { SeedData.knowledge(it).cat == cat }
                    val got = SeedData.K_ORDER.count { SeedData.knowledge(it).cat == cat && it in state.learned }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(cat, fontSize = 12.5.sp, color = Color(0xFF5C4E40), modifier = Modifier.weight(1f))
                        Text("$got / $all", fontSize = 12.5.sp, color = Color(0xFF5C4E40))
                    }
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(C.track)) {
                        if (all > 0 && got > 0) {
                            Box(Modifier.fillMaxWidth(got.toFloat() / all).fillMaxHeight().background(C.accent))
                        }
                    }
                }
            }
        }

        // ---------- 最近学会 ----------
        item {
            Spacer(Modifier.height(8.dp))
            Text("最近学会", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(10.dp))
            if (learnedList.isEmpty()) {
                CenterHint("还没有。去做一道菜、或者点开步骤里带 ✦ 的词条，就会记在这里。")
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    learnedList.reversed().take(8).forEach { k ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(C.goodBg).clickable { onOpenK(k) }.padding(horizontal = 11.dp, vertical = 6.dp)
                        ) { Text(SeedData.knowledge(k).title, fontSize = 12.5.sp, color = C.good, fontWeight = FontWeight.Medium) }
                    }
                }
            }
        }

        // ---------- 做过的菜 ----------
        item {
            Spacer(Modifier.height(8.dp))
            Text("做过的菜", fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(2.dp))
        }
        if (cookedDishes.isEmpty()) {
            item { CenterHint("还没做过菜。去「图鉴」挑一道，跟着做完就会出现在这里。") }
        } else {
            items(cookedDishes.size, key = { "cooked_${cookedDishes[it].id}" }) { i ->
                val d = cookedDishes[i]
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(C.card)
                        .border(1.dp, C.line, RoundedCornerShape(16.dp))
                        .clickable { onOpenDish(d.id) }
                        .padding(start = 9.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(d.res), contentDescription = d.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(d.name, fontFamily = Serif, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = C.ink)
                        Text("${d.cuisine} · ${d.time} 分钟", fontSize = 11.5.sp, color = C.muted)
                    }
                    Text("再做一次 ›", fontSize = 11.5.sp, color = C.accentDark, fontWeight = FontWeight.Medium)
                }
            }
        }

        item {
            Text(
                "当前版本 ${com.jintao.what2cook.BuildConfig.VERSION_NAME} · 内置 ${SeedData.DISHES.size} 道菜 · $total 个词条",
                fontSize = 11.sp, color = C.faint, modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(C.card)
            .border(1.dp, C.line, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Black, color = C.ink)
        Text(label, fontSize = 11.5.sp, color = C.muted, modifier = Modifier.padding(top = 3.dp))
    }
}