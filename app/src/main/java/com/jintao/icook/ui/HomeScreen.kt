package com.jintao.icook.ui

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData

@Composable
fun HomeScreen(state: AppState, onOpenDish: (String) -> Unit, onOpenPantry: () -> Unit) {
    val dishes = remember(state.cuisine, state.timeFilter) {
        SeedData.DISHES.filter { Logic.passesFilter(it, state.cuisine, state.timeFilter) }
    }
    val ready = remember(state.pantry, state.seasons, state.gears) {
        SeedData.DISHES.count { Logic.evaluate(it, state.pantry, state.seasons, state.gears).ready }
    }
    val cuisine = SeedData.cuisineOf(state.cuisine)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                ScreenTitle(
                    "iCook",
                    "${SeedData.DISHES.size} 道菜 · ${SeedData.CUISINES.size} 个菜系 · 每道都标了营养和原理"
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(C.accentSoft)
                        .clickable(onClick = onOpenPantry)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (ready > 0) "用你勾的食材，现在能做 $ready 道" else "还没勾食材，先去「我有什么」看看",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = C.accentDark
                            )
                            Text(
                                "勾一下冰箱里有什么，菜谱会自己算缺哪样",
                                fontSize = 11.5.sp,
                                color = Color(0xFF96603A),
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        Text("→", fontSize = 18.sp, color = C.accent)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("要多少时间", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val times = listOf("all" to "不限", "15" to "15 分钟", "30" to "半小时", "60" to "1 小时")
                    items(times) { pair ->
                        SoftPill(pair.second, state.timeFilter == pair.first) { state.timeFilter = pair.first }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("菜系", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SoftPill("全部", state.cuisine == "all") { state.cuisine = "all" } }
                items(SeedData.CUISINES) { c ->
                    SoftPill(c.name, state.cuisine == c.id) { state.cuisine = c.id }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 16.dp, bottom = 2.dp)) {
                if (state.cuisine == "all") {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("全部菜谱", fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.ink)
                        Text("  ${dishes.size} 道", fontSize = 12.sp, color = C.muted)
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(cuisine.color).copy(alpha = 0.10f))
                            .clickable { state.sheet = AppState.Sheet.Cuisine(cuisine.id) }
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(cuisine.name, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Black, color = C.ink)
                            Text(cuisine.motto, fontSize = 12.5.sp, color = Color(cuisine.color), modifier = Modifier.padding(top = 3.dp))
                            Text(
                                cuisine.desc,
                                fontSize = 12.5.sp, lineHeight = 21.sp, color = C.ink2, maxLines = 2,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text("${cuisine.region} · 点开看完整介绍", fontSize = 11.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }

        items(dishes) { dish ->
            DishTile(dish, onClick = { onOpenDish(dish.id) })
        }
    }
}

@Composable
private fun DishTile(dish: Dish, onClick: () -> Unit) {
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    Column(
        Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(C.card)
            .clickable(onClick = onClick)
    ) {
        DishCover(dish, Modifier.fillMaxWidth().height(112.dp))
        Column(Modifier.padding(start = 11.dp, end = 11.dp, top = 9.dp, bottom = 11.dp)) {
            Text(dish.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = C.ink, maxLines = 1)
            Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(5.dp).clip(RoundedCornerShape(50)).background(Color(cuisine.color)))
                Text(" ${cuisine.name} · ${dish.time} 分钟", fontSize = 10.5.sp, color = C.muted)
            }
            Text(
                "原理 ${dish.principles.size} 条 · ${dish.wash}",
                fontSize = 10.sp, color = C.faint, modifier = Modifier.padding(top = 3.dp), maxLines = 1
            )
        }
    }
}
