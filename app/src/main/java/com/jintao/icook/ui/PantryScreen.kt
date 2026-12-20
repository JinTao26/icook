package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Gears
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Pantry
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Seasonings

/** 有啥：对着冰箱勾，勾完下面就是今晚能做的菜 */
@Composable
fun PantryScreen(state: AppState, onOpenDish: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 22.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp).padding(top = 14.dp)) {
                ScreenTitle("家里有什么", "勾一下，剩下的交给它算")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("食材 ${state.pantry.size}", state.pantryTab == 0) { state.pantryTab = 0 }
                    Pill("调料 ${state.season.size}", state.pantryTab == 1) { state.pantryTab = 1 }
                    Pill("厨具 ${state.gear.size}", state.pantryTab == 2) { state.pantryTab = 2 }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        when (state.pantryTab) {
            0 -> {
                items(Pantry.CATS) { cat ->
                    val items = remember(cat) { Pantry.ITEMS.filter { it.cat == cat } }
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        Text(
                            cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = C.faint,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.height(7.dp))
                        ChipFlow(items.map { it.id to it.name }, state.pantry) { state.togglePantry(it) }
                    }
                }
            }

            1 -> {
                item {
                    Column(Modifier.padding(horizontal = 18.dp)) {
                        Text(
                            "常备调料默认算「有」，点一下可以取消",
                            fontSize = 11.5.sp,
                            color = C.faint
                        )
                        Spacer(Modifier.height(9.dp))
                        ChipFlow(Seasonings.ITEMS.map { it.id to it.name }, state.season) { state.toggleSeason(it) }
                        Spacer(Modifier.height(10.dp))
                        GhostButton("恢复默认常备调料", Modifier.fillMaxWidth()) { state.resetSeason() }
                    }
                }
            }

            else -> {
                items(Gears.CATS) { cat ->
                    val items = remember(cat) { Gears.ITEMS.filter { it.cat == cat } }
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        Text(
                            cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = C.faint,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.height(7.dp))
                        ChipFlow(items.map { it.id to it.name }, state.gear) { state.toggleGear(it) }
                    }
                }
                item {
                    Box(Modifier.padding(horizontal = 18.dp).padding(top = 8.dp)) {
                        GhostButton("恢复默认常用厨具", Modifier.fillMaxWidth()) { state.resetGear() }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.padding(horizontal = 18.dp)) {
                SectionCard {
                    val ms = remember(state.pantry, state.season, state.gear) { state.matches() }
                    val ready = ms.filter { it.ready }
                    val near = ms.filter { it.near }.take(4)
                    Text(
                        "今晚可以做",
                        fontFamily = Serif,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = C.ink
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (ready.isEmpty()) "现有食材还拼不出一整道菜，先看看「差一样」的" else "${ready.size} 道现在就能做，不用再买菜",
                        fontSize = 11.5.sp,
                        color = C.faint
                    )
                    Spacer(Modifier.height(10.dp))
                    if (ready.isEmpty()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(C.softBg)
                                .clickable { state.tab = "home" }
                                .padding(14.dp)
                        ) {
                            Text("先去图鉴看看菜，或者把冰箱里的东西多勾几样", fontSize = 12.5.sp, color = C.muted)
                        }
                    } else {
                        ready.take(5).forEach { m ->
                            MiniDishRow(m.dish.name, "${m.dish.time} 分钟 · ${SeedData.cuisineOf(m.dish.cuisine).name}", "现在能做") {
                                onOpenDish(m.dish.id)
                            }
                        }
                    }
                    if (near.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("差一样东西", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(6.dp))
                        near.forEach { m ->
                            MiniDishRow(m.dish.name, m.summary, "还差") { onOpenDish(m.dish.id) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipFlow(items: List<Pair<String, String>>, picked: Set<String>, onToggle: (String) -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items.forEach { (id, name) ->
            SoftPill(name, id in picked) { onToggle(id) }
        }
    }
}

@Composable
private fun MiniDishRow(title: String, sub: String, tag: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Serif, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = C.ink)
            Text(sub, fontSize = 10.5.sp, color = C.faint)
        }
        Text(tag, fontSize = 10.sp, color = C.accent, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(6.dp))
        Text("›", fontSize = 15.sp, color = C.faint)
    }
}
