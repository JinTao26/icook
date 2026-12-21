package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import com.jintao.icook.data.Principles
import com.jintao.icook.data.SeedData

private val CAT_HINT = mapOf(
    "反应" to "加热与微生物让食材发生了什么",
    "火候" to "温度、时间、水分怎么决定口感",
    "质地" to "嫩、脆、糯、弹是怎么来的",
    "调味" to "咸酸甜辣怎么互相平衡"
)

@Composable
fun PrinciplesScreen(state: AppState, onOpenPrinciple: (String) -> Unit) {
    var cat by remember { mutableStateOf("all") }
    val list = remember(cat) {
        if (cat == "all") SeedData.PRINCIPLES else SeedData.principlesOf(cat)
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(state.topSignal) { if (state.topSignal > 0) listState.animateScrollToItem(0) }
    val showTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp)
    ) {
        item {
            ScreenTitle("原理", "${SeedData.PRINCIPLES.size} 条厨房「为什么」")
            Spacer(Modifier.height(14.dp))
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
                    .clip(RoundedCornerShape(20.dp))
                    .background(C.accentSoft)
                    .clickable { state.openHealth() }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("健康摄入百科", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
                    Text("按体重算每天吃多少 · 水果 · 烟酒 · 致癌风险", fontSize = 11.sp, color = C.accentDark.copy(alpha = 0.75f), modifier = Modifier.padding(top = 2.dp))
                }
                Text("→", fontSize = 15.sp, color = C.accentDark)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SoftPill("全部", cat == "all") { cat = "all" } }
                items(Principles.CATS) { c -> SoftPill(c, cat == c) { cat = c } }
            }
            if (cat != "all") {
                Text(CAT_HINT[cat] ?: "", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(top = 10.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
        items(list) { p ->
            val seen = p.id in state.learned
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
                    .clip(RoundedCornerShape(22.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(22.dp))
                    .clickable { onOpenPrinciple(p.id) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(C.accentSoft)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) { Text(p.cat, fontSize = 9.5.sp, color = C.accent, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.weight(1f))
                    if (seen) Text("已读", fontSize = 10.sp, color = C.good)
                }
                Text(p.title, fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.padding(top = 8.dp))
                Text(p.sub, fontSize = 11.5.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                Text(
                    p.body,
                    fontSize = 12.5.sp, lineHeight = 21.sp, color = C.ink2, maxLines = 3,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text("点开看怎么用 →", fontSize = 11.sp, color = C.accent, modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.softBg)
                    .padding(16.dp)
            ) {
                Column {
                    Text("怎么用这一页", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                    Text(
                        "做菜时每条步骤下面都会出现「为什么这么做」，点开就是这里的词条。" +
                            "先看一遍没有用，等你手上正在冒烟的时候再看，才记得住。",
                        fontSize = 12.5.sp, lineHeight = 21.sp, color = Color(0xFF5C4B60), modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }

        if (showTop) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = Color(0x33E5447A), spotColor = Color(0x33E5447A))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.96f))
                    .border(1.dp, C.line, RoundedCornerShape(50))
                    .clickable { scope.launch { listState.animateScrollToItem(0) } }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("回到顶部", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
            }
        }
    }
}
