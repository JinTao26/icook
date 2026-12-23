@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.jintao.icook.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.R
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData

@Composable
fun HomeScreen(state: AppState, onOpenDish: (String) -> Unit, onOpenPantry: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var cuisineExpanded by rememberSaveable { mutableStateOf(false) }
    var pickTick by remember { mutableIntStateOf(0) }
    val dishes = remember(state.cuisine, state.timeFilter, state.health, state.contentVersion, query) {
        val q = query.trim()
        SeedData.DISHES.filter { d ->
            Logic.passesFilter(d, state.cuisine, state.timeFilter, state.health) && (q.isEmpty() ||
                d.name.contains(q, true) ||
                d.ing.any { it.name.contains(q, true) } ||
                Logic.cuisineName(d).contains(q, true))
        }
    }
    val cuisine = SeedData.cuisineOf(state.cuisine)
    // 筛选状态下卡片角标显示命中的健康标签，不再显示与筛选无关的「适量 / 偶尔」
    val filterBadge = when {
        "lowfat" in state.health -> "低脂"
        "lowsodium" in state.health -> "低钠"
        "highprotein" in state.health -> "高蛋白"
        "highfiber" in state.health -> "高纤维"
        else -> null
    }

    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(state.topSignal) {
        if (state.topSignal > 0) gridState.animateScrollToItem(0)
    }
    val showTop by remember { derivedStateOf { gridState.firstVisibleItemIndex > 4 } }

    Box(Modifier.fillMaxSize()) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                // 顶部：厨娘按时段打招呼
                GreetingHeader(state)
                Spacer(Modifier.height(10.dp))

                // 搜索：菜名、食材、菜系都能搜
                SearchBar(query = query, onChange = { query = it })
                Spacer(Modifier.height(10.dp))

                // 今天吃什么：随机推荐，可换一道
                TodayPickCard(
                    dishes = dishes,
                    tick = pickTick,
                    badgeText = filterBadge,
                    onShuffle = { pickTick++ },
                    onOpen = onOpenDish
                )
                Spacer(Modifier.height(14.dp))
                Text("要多少时间", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val times = listOf("all" to "不限", "15" to "15 分钟", "30" to "半小时", "60" to "1 小时")
                    items(times) { pair ->
                        SoftPill(pair.second, state.timeFilter == pair.first) { state.timeFilter = pair.first }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("吃得健康点", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    if (state.health.isNotEmpty()) {
                        Text("清空", fontSize = 11.5.sp, color = C.accent, modifier = Modifier.clickable { state.health = emptySet() })
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Logic.HEALTH_FILTERS) { pair ->
                        SoftPill(pair.second, pair.first in state.health) { state.toggleHealth(pair.first) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("菜系", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            // 菜系折叠：默认两行内，点「展开全部」再看其他
            val shown = if (cuisineExpanded) SeedData.CUISINES else SeedData.CUISINES.take(6)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SoftPill("全部", state.cuisine == "all") { state.cuisine = "all" }
                shown.forEach { c ->
                    SoftPill(c.name, state.cuisine == c.id) { state.cuisine = c.id }
                }
                SoftPill(if (cuisineExpanded) "收起 ▴" else "展开全部 ▾", false) { cuisineExpanded = !cuisineExpanded }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 16.dp, bottom = 2.dp)) {
                if (state.cuisine == "all") {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            when {
                                query.isNotBlank() -> "搜索「${query.trim()}」"
                                state.health.isNotEmpty() -> "筛选结果"
                                else -> "全部菜谱"
                            },
                            fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.ink, maxLines = 1
                        )
                        Text("  ${dishes.size} 道", fontSize = 12.sp, color = C.muted)
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(cuisine.color).copy(alpha = 0.10f))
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
                            Text(cuisine.region, fontSize = 11.sp, color = C.faint, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }

        items(dishes) { dish ->
            DishTile(dish, badgeText = filterBadge, onClick = { onOpenDish(dish.id) })
        }
    }

        // 划到很下面时，一键回到顶部；点当前这个 Tab 也能回顶
        if (showTop) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = Color(0x33E5447A), spotColor = Color(0x33E5447A))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.96f))
                    .border(1.dp, C.line, RoundedCornerShape(50))
                    .clickable { scope.launch { gridState.animateScrollToItem(0) } }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("回到顶部", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
            }
        }
    }
}

@Composable
private fun DishTile(dish: Dish, badgeText: String? = null, onClick: () -> Unit) {
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    Column(
        Modifier
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
            .clip(RoundedCornerShape(22.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        DishCover(dish, Modifier.fillMaxWidth().height(112.dp), badgeText = badgeText)
        Column(Modifier.padding(start = 11.dp, end = 11.dp, top = 9.dp, bottom = 11.dp)) {
            Text(dish.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = C.ink, maxLines = 1)
            Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(5.dp).clip(RoundedCornerShape(50)).background(Color(cuisine.color)))
                Text(" ${cuisine.name} · ${dish.time} 分钟", fontSize = 10.5.sp, color = C.muted)
            }
            val tags = Logic.healthTags(dish).take(2)
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (tags.isEmpty()) {
                    Text("${dish.wash} · 原理 ${dish.principles.size} 条", fontSize = 10.sp, color = C.faint, maxLines = 1)
                } else {
                    tags.forEach { t ->
                        Box(
                            Modifier
                                .padding(end = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(C.softBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(t, fontSize = 9.5.sp, color = C.good, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** 看板娘按时段打招呼：早上/中午/下午/晚上/深夜各一句 */
@Composable
private fun GreetingHeader(state: AppState) {
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val (hello, line) = when (hour) {
        in 5..9 -> "早上好呀～" to "早餐别凑合，下面给你挑了一道快的"
        in 10..13 -> "中午好～" to "午饭吃什么？看看下面这道"
        in 14..16 -> "下午好～" to "有点饿的话，下面这道 20 分钟内能搞定"
        in 17..20 -> "晚上好～" to "辛苦一天啦，做顿好的犒劳自己"
        else -> "夜深了～" to "别吃太撑，来道清淡好消化的"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.chef_mascot),
            contentDescription = "iCook 厨娘",
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(82.dp)
        )
        Column(
            Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color(0x33FF8FB8), spotColor = Color(0x33FF8FB8))
                .clip(RoundedCornerShape(18.dp))
                .background(C.card)
                .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(hello, fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.Black, color = C.accentDark)
            Text(line, fontSize = 12.sp, color = C.ink2, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
            val wk = state.weekCookDays()
            if (wk >= 2) {
                Text(
                    "这周已经下厨 $wk 天",
                    fontSize = 10.5.sp, color = C.faint, modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

/** 搜索框：按菜名、食材、菜系即时筛选 */
@Composable
private fun SearchBar(query: String, onChange: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", fontSize = 17.sp, color = C.accent, fontWeight = FontWeight.Bold)
        Box(Modifier.weight(1f).padding(start = 8.dp)) {
            if (query.isEmpty()) {
                Text("搜菜名、食材，比如 番茄、鸡蛋、土豆", fontSize = 13.5.sp, color = C.faint)
            }
            BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = C.ink, fontWeight = FontWeight.Medium),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Text("✕", fontSize = 14.sp, color = C.muted, modifier = Modifier.clickable { onChange("") }.padding(start = 8.dp))
        }
    }
}

/** 今天吃什么：每天默认推一道，点「换一道」轮换当前筛选结果里的菜；按时段优先推快手菜 */
@Composable
private fun TodayPickCard(dishes: List<Dish>, tick: Int, badgeText: String? = null, onShuffle: () -> Unit, onOpen: (String) -> Unit) {
    if (dishes.isEmpty()) return
    val cal = remember { java.util.Calendar.getInstance() }
    val day = cal.get(java.util.Calendar.DAY_OF_YEAR)
    val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
    val maxTime = when (hour) { in 5..9, in 14..16, 22, 23, 0, 1, 2, 3, 4 -> 20; else -> 999 }
    val pool = dishes.filter { it.time <= maxTime }.ifEmpty { dishes }
    // 洗牌袋随机：把当前菜池随机洗一遍按顺序发，发完一轮再重洗；
    // 轮内每道菜必出现一次，不会总在那几道里打转，也不会连着重样
    val poolKey = remember(pool) { pool.joinToString("|") { it.id } }
    var currentId by rememberSaveable(poolKey) { mutableStateOf("") }
    val deck = remember(poolKey) { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(poolKey, tick) {
        val validIds = pool.map { it.id }.toSet()
        var d = deck.value.filter { it in validIds }
        if (d.isEmpty()) {
            val fresh = pool.map { it.id }.shuffled().toMutableList()
            if (fresh.size > 1 && fresh.first() == currentId) {
                // 新一轮第一道不跟上一轮最后一道重复
                val first = fresh.removeAt(0)
                fresh.add(first)
            }
            d = fresh
        }
        val nextId = d.first()
        deck.value = d.drop(1)
        currentId = nextId
    }
    val dish = pool.firstOrNull { it.id == currentId } ?: pool.first()
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x33FF8FB8), spotColor = Color(0x33FF8FB8))
            .clip(RoundedCornerShape(24.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(24.dp))
            .clickable { onOpen(dish.id) }
    ) {
        Box {
            DishCover(dish, Modifier.fillMaxWidth().height(120.dp), badgeText = badgeText)
            Box(
                Modifier
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("今天吃什么", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dish.name, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Black, color = C.ink, maxLines = 1)
                Text("${cuisine.name} · 约 ${dish.time} 分钟 · ${dish.wash}", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(C.accentSoft)
                    .clickable(onClick = onShuffle)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("换一道", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
            }
        }
    }
}
