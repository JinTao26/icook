package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.SeedData

/**
 * 根容器：先判断是不是在一个「流程」里（做菜 / 完成 / 详情 / 原理），
 * 不在流程里才显示三个 Tab。
 */
@Composable
fun CookApp(state: AppState, onToast: (String) -> Unit) {
    Surface(color = C.bg, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().statusBarsPadding()) {
            when {
                state.cookId != null && state.dish(state.cookId!!) != null ->
                    CookScreen(
                        state = state,
                        dish = state.dish(state.cookId!!)!!,
                        openPrinciple = { state.openPrinciple(it) },
                        onToast = onToast
                    )

                state.doneId != null && state.dish(state.doneId!!) != null ->
                    DoneScreen(
                        state = state,
                        dish = state.dish(state.doneId!!)!!,
                        openPrinciple = { state.openPrinciple(it) },
                        onToast = onToast
                    )

                state.detailId != null && state.dish(state.detailId!!) != null ->
                    DetailScreen(
                        state = state,
                        dish = state.dish(state.detailId!!)!!,
                        onOpenPrinciple = { state.openPrinciple(it) },
                        onToast = onToast
                    )

                state.principlesOpen ->
                    PrinciplesScreen(state = state, onOpenPrinciple = { state.openPrinciple(it) })

                else -> MainTabs(state = state, onToast = onToast)
            }

            state.storyId?.let { id ->
                val dish = state.dish(id)
                if (dish != null) {
                    StorySheet(dish = dish, onClose = { state.storyId = null })
                }
            }

            state.kSheet?.let { pid ->
                val p = SeedData.principleOf(pid)
                if (p != null) {
                    PrincipleSheet(p.id, p.title, p.sub, p.body, p.foot) { state.kSheet = null }
                }
            }

            if (state.scoreSheet) {
                ScoreSheet(onClose = { state.scoreSheet = false })
            }
        }
    }
}

@Composable
private fun MainTabs(state: AppState, onToast: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            when (state.tab) {
                "pantry" -> PantryScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) }
                )

                "me" -> MeScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) }
                )

                else -> HomeScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) },
                    onOpenPantry = { state.tab = "pantry" }
                )
            }
        }
        BottomNav(current = state.tab) { state.tab = it }
    }
}

@Composable
private fun BottomNav(current: String, onPick: (String) -> Unit) {
    val items = listOf(
        Triple("home", "▤", "图鉴"),
        Triple("pantry", "◍", "有啥"),
        Triple("me", "☺", "我的")
    )
    Row(
        Modifier
            .fillMaxWidth()
            .background(Color(0xF2FBF7F0))
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEach { (key, icon, label) ->
            val on = current == key
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onPick(key) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(icon, fontSize = 17.sp, color = if (on) C.accent else C.faint)
                Spacer(Modifier.height(2.dp))
                Text(
                    label,
                    fontSize = 11.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) C.ink else C.faint
                )
            }
        }
    }
}

/** 菜的故事：这道菜从哪来、名字怎么念、当地人怎么吃 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorySheet(dish: com.jintao.icook.data.Dish, onClose: () -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheet,
        containerColor = C.bg,
        dragHandle = null
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(top = 22.dp, bottom = 30.dp)
        ) {
            Text(
                SeedData.cuisineOf(dish.cuisine).name,
                fontSize = 11.sp,
                color = C.accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(dish.story.title, fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(4.dp))
            Text(dish.story.sub, fontSize = 12.sp, color = C.faint)
            Spacer(Modifier.height(14.dp))
            Text(dish.story.body, fontSize = 14.sp, lineHeight = 24.sp, color = C.ink2)
            Spacer(Modifier.height(18.dp))
            GhostButton("知道了", Modifier.fillMaxWidth()) { onClose() }
        }
    }
}

/** 厨房原理弹层 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipleSheet(
    id: String,
    title: String,
    sub: String,
    body: String,
    foot: String,
    onClose: () -> Unit
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheet,
        containerColor = C.bg,
        dragHandle = null
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(top = 22.dp, bottom = 30.dp)
        ) {
            val p = SeedData.principleOf(id)
            Text(
                p?.cat ?: "厨房原理",
                fontSize = 11.sp,
                color = C.accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(title, fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(4.dp))
            Text(sub, fontSize = 12.sp, color = C.faint)
            Spacer(Modifier.height(14.dp))
            Text(body, fontSize = 14.sp, lineHeight = 24.sp, color = C.ink2)
            if (foot.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(C.accentSoft)
                        .padding(12.dp)
                ) {
                    Text(foot, fontSize = 12.5.sp, lineHeight = 21.sp, color = C.accentDark)
                }
            }
            Spacer(Modifier.height(18.dp))
            GhostButton("明白了", Modifier.fillMaxWidth()) { onClose() }
        }
    }
}

/** 健康推荐度怎么来的 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreSheet(onClose: () -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheet,
        containerColor = C.bg,
        dragHandle = null
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(top = 22.dp, bottom = 30.dp)
        ) {
            Text("怎么评的", fontSize = 11.sp, color = C.accent, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(8.dp))
            Text("健康推荐度", fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.ink)
            Spacer(Modifier.height(12.dp))
            Text(
                "同一道菜，对不同的人意义不同。所以这里不给一个笼统的分数，而是按三种吃法分别给 A–D：",
                fontSize = 13.5.sp, lineHeight = 23.sp, color = C.ink2
            )
            Spacer(Modifier.height(12.dp))
            listOf(
                "A 推荐" to "营养结构好，可以常吃",
                "B 适量" to "没问题，但别天天吃",
                "C 偶尔" to "油盐或热量偏高，一周一次",
                "D 解馋" to "想吃就吃，别当日常"
            ).forEach { (k, v) ->
                Row(Modifier.padding(vertical = 4.dp)) {
                    Text(k, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.size(width = 62.dp, height = 22.dp))
                    Text(v, fontSize = 13.sp, color = C.muted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "判定看四项：三大营养素供能比是否失衡、钠含量、膳食纤维、单份热量。数据是一人份的估算，来自常见食材成分表，够用来做取舍，不等同于营养师处方。",
                fontSize = 12.sp, lineHeight = 20.sp, color = C.faint
            )
            Spacer(Modifier.height(18.dp))
            GhostButton("知道了", Modifier.fillMaxWidth()) { onClose() }
        }
    }
}
