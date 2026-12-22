@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.jintao.icook.ui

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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.jintao.icook.data.Match
import com.jintao.icook.data.Pantry
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Seasonings

@Composable
fun PantryScreen(state: AppState, onOpenDish: (String) -> Unit) {
    var seg by rememberSaveable { mutableStateOf("ing") }
    var cat by rememberSaveable { mutableStateOf(Pantry.CATS.first()) }
    var gcat by rememberSaveable { mutableStateOf(Gears.CATS.first()) }
    var seasonTab by rememberSaveable { mutableStateOf("core") }
    /** 最近勾上的那样食材：含它的菜排到最前，点「西冷牛排」就能立刻看到牛排 */
    var lastIng by rememberSaveable { mutableStateOf("") }
    var nearLimit by rememberSaveable { mutableStateOf(8) }
    /** 要不要把「食材齐了、只差一台设备」的菜也列出来 */
    var showNoGear by rememberSaveable { mutableStateOf(false) }

    // 只有停在「食材」页时，才按刚勾的食材排前
    val focusIng = if (seg == "ing") lastIng else ""
    val buckets = remember(state.pantry, state.seasons, state.gears, focusIng) {
        Logic.buckets(SeedData.DISHES, state.pantry, state.seasons, state.gears, focusIng)
    }
    val ready = buckets.ready
    val near = buckets.near
    val far = buckets.far

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp)
    ) {
        item {
            ScreenTitle("我有什么") {
                Text(
                    "能做 ${ready.size} · 差一两样 ${near.size}",
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.accentDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50)).background(C.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "ing" to "食材 ${state.pantry.size}",
                    "season" to "调料 ${state.seasons.size}",
                    "gear" to "设备 ${state.gears.size}"
                ).forEach { pair ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (seg == pair.first) C.accent else C.card)
                            .border(1.dp, if (seg == pair.first) C.accent else C.line, RoundedCornerShape(12.dp))
                            .clickable { seg = pair.first }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            pair.second,
                            fontSize = 12.5.sp,
                            fontWeight = if (seg == pair.first) FontWeight.Bold else FontWeight.Normal,
                            color = if (seg == pair.first) Color.White else C.ink2
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        when (seg) {
            "ing" -> {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pantry.CATS.forEach { c ->
                            SoftPill(c, cat == c) { cat = c }
                        }
                    }
                    val list = SeedData.PANTRY.filter { it.cat == cat }
                    val allOn = list.all { it.id in state.pantry }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(cat, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                        Text(
                            if (allOn) "全部取消" else "全选这类",
                            fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = C.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50)).background(C.accentSoft)
                                .clickable { state.setAllPantry(list.map { it.id }, !allOn) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    FlowCheck(list.map { it.id to it.name }, state.pantry, cols = 3) {
                        // 勾上的那个食材记下来，下面的「能做的菜」里含它的排最前
                        lastIng = if (it !in state.pantry) it else ""
                        state.togglePantry(it)
                    }
                }
            }

            "season" -> {
                item {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SoftPill("常备（默认有）", seasonTab == "core") { seasonTab = "core" }
                        SoftPill("其他调料", seasonTab == "other") { seasonTab = "other" }
                    }
                    val core = Seasonings.ITEMS.filter { it.core }
                    val other = Seasonings.ITEMS.filter { !it.core }
                    val list = if (seasonTab == "core") core else other
                    FlowCheck(list.map { it.id to it.name }, state.seasons, cols = 3) { state.toggleSeason(it) }
                }
            }

            else -> {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Gears.CATS.forEach { c ->
                            SoftPill(c, gcat == c) { gcat = c }
                        }
                    }
                    val list = Gears.ITEMS.filter { it.cat == gcat }
                    val allOn = list.all { it.id in state.gears }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(gcat, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                        Text(
                            if (allOn) "全部取消" else "全选这类",
                            fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = C.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50)).background(C.accentSoft)
                                .clickable { state.setAllGears(list.map { it.id }, !allOn) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    FlowCheck(list.map { it.id to it.name }, state.gears, cols = 3) { state.toggleGear(it) }
                }
            }
        }
        // 能做 / 差一两样 / 再买几样：竖排换行铺开，不横滑
        item {
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "现在能做的菜",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f)
                )
                if (buckets.noGear.isNotEmpty()) {
                    Text(
                        "含缺设备 ${buckets.noGear.size}",
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        color = if (showNoGear) Color.White else C.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (showNoGear) C.accent else C.accentSoft)
                            .clickable { showNoGear = !showNoGear }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            if (focusIng.isNotBlank()) {
                val nm = SeedData.PANTRY.firstOrNull { it.id == focusIng }?.name ?: ""
                Text(
                    "含$nm 的菜排前面",
                    fontSize = 10.5.sp, color = C.accent, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(7.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (ready.isEmpty() && near.isEmpty() && far.isEmpty() && !(showNoGear && buckets.noGear.isNotEmpty())) {
                    Text("勾选后会列出能做的菜", fontSize = 11.5.sp, color = C.muted)
                } else {
                    Column {
                        if (ready.isNotEmpty()) {
                            MatchGroup("现在就能做", ready.take(12), true, onOpenDish)
                        }
                        if (near.isNotEmpty()) {
                            MatchGroup("差一两样", near.take(nearLimit), false, onOpenDish)
                            if (near.size > nearLimit) {
                                Text(
                                    "还有 ${near.size - nearLimit} 道差一两样 · 展开",
                                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = C.accent,
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(50)).background(C.accentSoft)
                                        .clickable { nearLimit += 12 }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (far.isNotEmpty()) {
                            MatchGroup("再买两三样也值得做", far.take(6), false, onOpenDish)
                        }
                        if (showNoGear && buckets.noGear.isNotEmpty()) {
                            MatchGroup("有食材，只差设备", buckets.noGear.take(8), false, onOpenDish, gearStyle = true)
                            Text(
                                "把设备加进「设备」页，这些菜就进「现在就能做」",
                                fontSize = 10.sp, color = C.faint,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 一组菜：第一行小标题 + 数量，下面竖排换行的 chips */
@Composable
private fun MatchGroup(
    title: String,
    list: List<Match>,
    readyStyle: Boolean,
    onOpen: (String) -> Unit,
    gearStyle: Boolean = false
) {
    if (list.isEmpty()) return
    Text(
        "$title · ${list.size} 道",
        fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
        color = if (readyStyle) C.good else C.muted,
        modifier = Modifier.padding(top = if (readyStyle) 0.dp else 8.dp, bottom = 6.dp)
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        list.forEach { m ->
            val miss = m.missIng
            val tail = when {
                gearStyle -> {
                    val gs = m.missGearIds.map { Gears.name(it) }
                    val gear = if (gs.size <= 2) gs.joinToString("、")
                    else gs.take(2).joinToString("、") + " 等 ${gs.size} 台"
                    " · 缺 " + gear
                }
                m.ready -> " · 能做"
                miss.size <= 2 -> " · 差 " + miss.joinToString("、") { it.name }
                else -> " · 差 " + miss.take(2).joinToString("、") { it.name } + " 等 ${miss.size} 样"
            }
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (m.ready) C.accentSoft else C.softBg)
                    .clickable { onOpen(m.dish.id) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    m.dish.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    color = if (m.ready) C.accentDark else C.ink, maxLines = 1
                )
                Text(
                    tail, fontSize = 10.sp, maxLines = 1,
                    color = if (m.ready) C.good else C.muted
                )
            }
        }
    }
}

/** 勾选块：默认每行 3 个，尽量一屏放下一个分类 */
@Composable
private fun FlowCheck(
    items: List<Pair<String, String>>,
    selected: Set<String>,
    cols: Int = 2,
    onToggle: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(cols).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEach { pair ->
                    val on = pair.first in selected
                    Row(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (on) C.accentSoft else C.card)
                            .border(1.dp, if (on) Color(0xFFFFB0D0) else C.line, RoundedCornerShape(10.dp))
                            .clickable { onToggle(pair.first) }
                            .padding(horizontal = 7.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (on) C.accent else Color.White)
                                .border(1.dp, if (on) C.accent else C.line, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(10.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(
                            pair.second,
                            fontSize = 11.5.sp,
                            color = if (on) C.accentDark else C.ink2,
                            fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
                repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}