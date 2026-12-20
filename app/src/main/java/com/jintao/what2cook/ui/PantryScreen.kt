package com.jintao.what2cook.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.Ingredient
import com.jintao.what2cook.data.Logic
import com.jintao.what2cook.data.Match
import com.jintao.what2cook.data.SeedData

@Composable
fun PantryScreen(state: AppState, onOpenDish: (String) -> Unit) {
    val matches = remember(state.pantry, state.equip) {
        Logic.evaluate(SeedData.DISHES, state.pantry, state.equip)
    }
    val ready = matches.filter { it.ready }
    val near = matches.filter { it.near }
    val others = matches.filter { !it.ready && !it.near }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            ScreenTitle("我有什么", "勾上家里现成的，没勾的按「差几样」帮你排。")
            Spacer(Modifier.height(16.dp))
        }

        // ---------- 食材 ----------
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("食材 · 已选 ${state.pantry.size} 样", fontSize = 12.sp, color = C.muted, modifier = Modifier.weight(1f))
                Text("全选", fontSize = 12.sp, color = C.accent, modifier = Modifier.clickable { state.setPantry(true) }.padding(horizontal = 6.dp))
                Text("清空", fontSize = 12.sp, color = C.accent, modifier = Modifier.clickable { state.setPantry(false) }.padding(start = 6.dp))
            }
        }
        items(SeedData.ING.chunked(4)) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { ing ->
                    IngTile(ing, ing.id in state.pantry, Modifier.weight(1f)) { state.togglePantry(ing.id) }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        // ---------- 设备 ----------
        item {
            Spacer(Modifier.height(8.dp))
            Text("设备 · 你有的厨具", fontSize = 12.sp, color = C.muted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SeedData.EQUIPS.forEach { e ->
                    SoftPill(e, e in state.equip) { state.toggleEquip(e) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(SeedData.STOCK_NOTE, fontSize = 11.5.sp, color = C.muted)
            Spacer(Modifier.height(10.dp))
        }

        // ---------- 结果概览 ----------
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFFEFE2))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("能做 ${ready.size} 道", fontFamily = Serif, fontSize = 20.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                        Text("  + 差 1 样 ${near.size} 道", fontSize = 12.sp, color = Color(0xFF9A6A48))
                    }
                    Text(
                        if (ready.isNotEmpty()) "材料齐全，照着做就行" else "先勾几样食材吧",
                        fontSize = 11.5.sp, color = Color(0xFF9A6A48), modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text("🍳", fontSize = 20.sp)
            }
            Spacer(Modifier.height(4.dp))
        }

        // ---------- 结果列表 ----------
        items(ready, key = { "ready_${it.dish.id}" }) { m -> MatchRow(m) { onOpenDish(m.dish.id) } }
        items(near, key = { "near_${it.dish.id}" }) { m -> MatchRow(m) { onOpenDish(m.dish.id) } }
        if (others.isNotEmpty()) {
            item {
                Text(
                    if (ready.isNotEmpty() || near.isNotEmpty()) "还想吃别的" else "暂时做不了",
                    fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(start = 2.dp, top = 8.dp, bottom = 2.dp)
                )
            }
            items(others, key = { "other_${it.dish.id}" }) { m -> MatchRow(m) { onOpenDish(m.dish.id) } }
        }
    }
}

@Composable
private fun IngTile(ing: Ingredient, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (on) Color(0xFFFFF5EC) else C.card)
            .border(1.5.dp, if (on) Color(0xFFF1B58E) else C.line, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(ing.name, fontSize = 13.sp, color = if (on) C.accentDark else Color(0xFF4A3D31), fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
            Text(ing.em, fontSize = 9.5.sp, color = if (on) Color(0xFFC98258) else C.faint)
        }
        if (on) {
            Text("✓", fontSize = 10.sp, color = C.accent, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 5.dp))
        }
    }
}

@Composable
private fun MatchRow(m: Match, onClick: () -> Unit) {
    val dim = !m.equipOk
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(C.card)
            .border(1.dp, C.line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(start = 9.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(m.dish.res),
            contentDescription = m.dish.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
        )
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 6.dp)) {
            Text(m.dish.name, fontFamily = Serif, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Text("${m.dish.cuisine} · ${m.dish.time} 分钟 · ${m.dish.kcal} 千卡/份", fontSize = 11.5.sp, color = C.muted)
        }
        Text(
            m.summary,
            fontSize = 11.5.sp,
            fontWeight = if (m.ready) FontWeight.Medium else FontWeight.Normal,
            color = when {
                m.ready -> C.good
                m.near -> C.accentDark
                else -> C.muted
            },
            maxLines = 1
        )
    }
}