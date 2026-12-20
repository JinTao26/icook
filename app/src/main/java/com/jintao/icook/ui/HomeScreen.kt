package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData

/** 图鉴：按菜系看菜，抬头就能知道这是什么菜系什么风格 */
@Composable
fun HomeScreen(state: AppState, onOpenDish: (String) -> Unit, onOpenPantry: () -> Unit) {
    val list = remember(state.cuisine, state.timeFilter) {
        SeedData.DISHES.filter { Logic.passesFilter(it, state.cuisine, state.timeFilter) }
    }
    val ready = remember(list, state.pantry, state.season, state.gear) {
        Logic.matches(list, state.pantry, state.season, state.gear)
            .filter { it.ready }
            .map { it.dish.id }
            .toSet()
    }

    LazyColumn(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 22.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp).padding(top = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "爱厨",
                            fontFamily = Serif,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = C.ink
                        )
                        Text(
                            "iCook · 看懂一道菜，再动手",
                            fontSize = 11.sp,
                            color = C.faint,
                            letterSpacing = 0.6.sp
                        )
                    }
                    val n = state.cookableCount()
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(C.accentSoft)
                            .clickable { onOpenPantry() }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$n", fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
                        Text("家里能做", fontSize = 9.5.sp, color = C.accentDark)
                    }
                }
                Spacer(Modifier.height(14.dp))

                // 菜系
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Pill("全部菜系", state.cuisine == null) { state.cuisine = null }
                    }
                    items(SeedData.CUISINES) { c ->
                        Pill(c.name, state.cuisine == c.id) { state.cuisine = c.id }
                    }
                }
                Spacer(Modifier.height(10.dp))

                // 时间
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SoftPill("不限时间", state.timeFilter == 0) { state.timeFilter = 0 }
                    SoftPill("20 分钟内", state.timeFilter == 20) { state.timeFilter = 20 }
                    SoftPill("45 分钟内", state.timeFilter == 45) { state.timeFilter = 45 }
                }
                Spacer(Modifier.height(12.dp))

                val c = state.cuisine?.let { SeedData.cuisineOf(it) }
                if (c != null) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(C.softBg)
                            .padding(13.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.name, fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(c.color))
                                Spacer(Modifier.width(8.dp))
                                Text(c.region, fontSize = 10.5.sp, color = C.faint)
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(c.motto, fontSize = 12.sp, color = C.ink2, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(3.dp))
                            Text(c.desc, fontSize = 11.5.sp, lineHeight = 19.sp, color = C.muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                } else {
                    Spacer(Modifier.height(2.dp))
                }

                Text(
                    "${list.size} 道菜" + if (ready.isEmpty()) "" else " · 其中 ${ready.size} 道现在就能做",
                    fontSize = 11.5.sp,
                    color = C.faint
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        items(list.chunked(2)) { pair ->
            Row(Modifier.padding(horizontal = 18.dp, vertical = 5.dp)) {
                pair.forEachIndexed { i, d ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(C.card)
                            .clickable { onOpenDish(d.id) }
                    ) {
                        DishCover(
                            dish = d,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1.28f),
                            showGrade = true
                        )
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                            Text(
                                "${d.time} 分钟 · ${d.diff}",
                                fontSize = 11.sp,
                                color = C.muted
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (d.id in ready) "现在能做" else "缺料也能看",
                                    fontSize = 10.sp,
                                    color = if (d.id in ready) C.good else C.faint
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "${d.kcal} 千卡",
                                    fontSize = 10.sp,
                                    color = C.faint
                                )
                            }
                        }
                    }
                    if (i == 0) Spacer(Modifier.width(10.dp))
                }
                if (pair.size == 1) Spacer(Modifier.width(1.dp).weight(1f))
            }
        }
    }
}
