package com.jintao.what2cook.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.Dish
import com.jintao.what2cook.data.Logic
import com.jintao.what2cook.data.SeedData

@Composable
fun HomeScreen(state: AppState, onOpenDish: (String) -> Unit, onOpenPantry: () -> Unit) {
    val list = remember(state.cuisine, state.timeFilter) {
        SeedData.DISHES.filter { Logic.passesFilter(it, state.cuisine, state.timeFilter) }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // ---------- 顶部标题与筛选 ----------
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 18.dp, bottom = 4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Text("今晚吃什么", fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.ink)
                    Spacer(Modifier.weight(1f))
                    Text("${SeedData.DISHES.size} 道菜 · 新手向", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp))
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterButton(
                        label = "菜系", value = if (state.cuisine == "全部") null else state.cuisine,
                        active = state.filterPanel == "cuisine",
                        modifier = Modifier.weight(1f)
                    ) { state.filterPanel = if (state.filterPanel == "cuisine") null else "cuisine" }

                    FilterButton(
                        label = "有啥", value = "${state.pantry.size} 样", active = false,
                        arrow = "›", modifier = Modifier.weight(1f)
                    ) { onOpenPantry() }

                    FilterButton(
                        label = "时间", value = if (state.timeFilter == "全部") null else state.timeFilter,
                        active = state.filterPanel == "time",
                        modifier = Modifier.weight(1f)
                    ) { state.filterPanel = if (state.filterPanel == "time") null else "time" }
                }
                if (state.filterPanel == "cuisine") {
                    ChipPanel(items = SeedData.CUISINES, selected = state.cuisine) { state.cuisine = it }
                }
                if (state.filterPanel == "time") {
                    ChipPanel(items = SeedData.TIME_FILTERS, selected = state.timeFilter) { state.timeFilter = it }
                }
            }
        }

        // ---------- 菜品卡片 ----------
        if (list.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CenterHint("这个条件下暂时没有菜。\n换个菜系或放宽时间试试。")
            }
        } else {
            items(list, key = { it.id }) { dish ->
                DishCard(dish) { onOpenDish(dish.id) }
            }
        }
    }
}

@Composable
private fun FilterButton(
    label: String,
    value: String?,
    active: Boolean,
    modifier: Modifier = Modifier,
    arrow: String = "▾",
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) androidx.compose.ui.graphics.Color(0xFFFFF8F2) else C.card)
            .border(1.dp, if (active) androidx.compose.ui.graphics.Color(0xFFF0C3A6) else C.line, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (active) C.accent else androidx.compose.ui.graphics.Color(0xFF4A3D31))
        if (value != null) {
            Text(" $value", fontSize = 11.sp, color = if (arrow == "▾") C.muted else C.muted, maxLines = 1)
        }
        Text(" $arrow", fontSize = 12.sp, color = if (active) C.accent else C.muted)
    }
}

@Composable
private fun ChipPanel(items: List<String>, selected: String, onPick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(C.card)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            SoftPill(item, item == selected) { onPick(item) }
        }
    }
}

@Composable
private fun DishCard(dish: Dish, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(C.card)
            .clickable(onClick = onClick)
    ) {
        Box {
            Image(
                painter = painterResource(dish.res),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.06f)
            )
            GradeBadge(dish.scenes.getValue("daily").grade, Modifier.align(Alignment.TopEnd).padding(9.dp))
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)) {
            Text(dish.name, fontFamily = Serif, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(dish.cuisine, fontSize = 11.5.sp, color = C.muted)
                Dot()
                Text("${dish.time} 分钟", fontSize = 11.5.sp, color = C.muted)
            }
        }
    }
}

@Composable
fun Dot() {
    Box(
        Modifier
            .padding(horizontal = 5.dp)
            .size(3.dp)
            .clip(CircleShape)
            .background(androidx.compose.ui.graphics.Color(0xFFC9BBAA))
    )
}