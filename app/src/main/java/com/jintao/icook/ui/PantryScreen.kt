package com.jintao.icook.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Gears
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Pantry
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Seasonings

@Composable
fun PantryScreen(state: AppState, onOpenDish: (String) -> Unit) {
    var seg by remember { mutableStateOf("ing") }

    val matches = remember(state.pantry, state.seasons, state.gears) {
        Logic.evaluateAll(SeedData.DISHES, state.pantry, state.seasons, state.gears)
    }
    val ready = matches.filter { it.ready }
    val near = matches.filter { it.near }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp)
    ) {
        item {
            ScreenTitle("我有什么", "勾一下，缺什么会直接列出来")
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "ing" to "食材 ${state.pantry.size}",
                    "season" to "调料 ${state.seasons.size}",
                    "gear" to "设备 ${state.gears.size}"
                ).forEach { pair ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (seg == pair.first) C.accent else C.card)
                            .clickable { seg = pair.first }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            pair.second,
                            fontSize = 12.5.sp,
                            fontWeight = if (seg == pair.first) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (seg == pair.first) Color.White else C.ink2
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x26FF8FB8), spotColor = Color(0x26FF8FB8))
                    .clip(RoundedCornerShape(24.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("能做 ", fontSize = 12.5.sp, color = C.muted)
                        Text("${ready.size}", fontFamily = Serif, fontSize = 26.sp, fontWeight = FontWeight.Black, color = C.good)
                        Text(" 道，差一两样 ", fontSize = 12.5.sp, color = C.muted)
                        Text("${near.size}", fontFamily = Serif, fontSize = 26.sp, fontWeight = FontWeight.Black, color = C.accent)
                        Text(" 道", fontSize = 12.5.sp, color = C.muted)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "不用全勾，勾多少算多少，缺的东西会直接列出来。",
                        fontSize = 11.sp, color = C.faint
                    )
                    Spacer(Modifier.height(10.dp))
                    if (ready.isEmpty() && near.isEmpty()) {
                        CenterHint("还没勾食材。往下滑，把冰箱里有的点一遍就行。")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            (ready + near).take(10).forEach { m ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (m.ready) C.accentSoft else C.softBg)
                                        .clickable { onOpenDish(m.dish.id) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        m.dish.name, fontSize = 12.5.sp, fontWeight = FontWeight.Medium,
                                        color = if (m.ready) C.accentDark else C.ink, maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        if (m.ready) "现在就能做" else "缺 " + m.missIng.joinToString("、") { it.name },
                                        fontSize = 11.sp,
                                        color = if (m.ready) C.good else C.muted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        when (seg) {
            "ing" -> {
                items(Pantry.CATS) { cat ->
                    val list = SeedData.PANTRY.filter { it.cat == cat }
                    val allOn = list.all { it.id in state.pantry }
                    Column(Modifier.padding(bottom = 4.dp)) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cat, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text(
                                if (allOn) "清空" else "全选",
                                fontSize = 11.5.sp,
                                color = C.accent,
                                modifier = Modifier.clickable { state.setAllPantry(list.map { it.id }, !allOn) }
                            )
                        }
                        FlowCheck(list.map { it.id to it.name }, state.pantry) { state.togglePantry(it) }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            "season" -> {
                item {
                    Text(
                        "标「常备」的默认算你有；缺调料不影响能不能做，只影响味道。",
                        fontSize = 12.sp, lineHeight = 20.sp, color = C.muted, modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                item {
                    FlowCheck(
                        Seasonings.ITEMS.map { it.id to (if (it.core) "${it.name} · 常备" else it.name) },
                        state.seasons
                    ) { state.toggleSeason(it) }
                }
            }

            else -> {
                item {
                    Text(
                        "没有某样设备，对应的菜会被标成「缺设备」。有些可以替代，比如没有蒸锅，用深锅加蒸架也一样。",
                        fontSize = 12.sp, lineHeight = 20.sp, color = C.muted, modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                items(Gears.CATS) { cat ->
                    val list = Gears.ITEMS.filter { it.cat == cat }
                    val allOn = list.all { it.id in state.gears }
                    Column(Modifier.padding(bottom = 8.dp)) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cat, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                            Text(
                                if (allOn) "清空" else "全选",
                                fontSize = 11.5.sp,
                                color = C.accent,
                                modifier = Modifier.clickable { state.setAllGears(list.map { it.id }, !allOn) }
                            )
                        }
                        FlowCheck(list.map { it.id to it.name }, state.gears) { state.toggleGear(it) }
                    }
                }
            }
        }
    }
}

/** 自动换行勾选块：每行两个 */
@Composable
private fun FlowCheck(items: List<Pair<String, String>>, selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEach { pair ->
                    val on = pair.first in selected
                    Row(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (on) C.accentSoft else C.card)
                            .border(1.dp, if (on) Color(0xFFFFB0D0) else C.line, RoundedCornerShape(12.dp))
                            .clickable { onToggle(pair.first) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(15.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (on) C.accent else Color.White)
                                .border(1.dp, if (on) C.accent else C.line, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
                        }
                        Spacer(Modifier.width(7.dp))
                        Text(pair.second, fontSize = 12.sp, color = if (on) C.accentDark else C.ink2, maxLines = 1)
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
