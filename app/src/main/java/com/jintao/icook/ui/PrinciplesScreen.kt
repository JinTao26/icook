package com.jintao.icook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import com.jintao.icook.data.Principles
import com.jintao.icook.data.SeedData

private val CAT_HINT = mapOf(
    "反应" to "加热和微生物让食材发生了什么",
    "火候" to "温度、时间、水分怎么决定口感",
    "质地" to "嫩、脆、糯、弹是怎么来的",
    "调味" to "咸酸甜辣怎么互相平衡"
)

private val CAT_MARK = mapOf("反应" to "✦", "火候" to "火", "质地" to "质", "调味" to "味")

/**
 * 原理页：三层，不让人一直滑。
 * 第一层是分类卡片（4 个厨房原理分类 + 健康摄入百科）；点分类看该类的词条列表；
 * 点某一条再弹出词条详情（沿用原来的弹层）。
 */
@Composable
fun PrinciplesScreen(state: AppState, onOpenPrinciple: (String) -> Unit) {
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = cat != null) { cat = null }

    val current = cat
    if (current == null) {
        CatOverview(state, onPick = { cat = it })
    } else {
        CatList(state, current, onBack = { cat = null }, onOpenPrinciple = onOpenPrinciple)
    }
}

@Composable
private fun CatOverview(state: AppState, onPick: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp)
    ) {
        item {
            ScreenTitle("原理", "${SeedData.PRINCIPLES.size} 条厨房「为什么」· 挑一类看")
            Spacer(Modifier.height(14.dp))
        }

        // 健康摄入百科入口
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
                    Text("按体重算每天吃多少 · 减脂 · 水果 · 烟酒 · 致癌风险", fontSize = 11.sp, color = C.accentDark.copy(alpha = 0.75f), modifier = Modifier.padding(top = 2.dp))
                }
                Text("→", fontSize = 15.sp, color = C.accentDark)
            }
        }

        items(Principles.CATS) { c ->
            val list = remember(c) { SeedData.principlesOf(c) }
            val seen = list.count { it.id in state.learned }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
                    .clip(RoundedCornerShape(22.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(22.dp))
                    .clickable { onPick(c) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        CAT_MARK[c] ?: "✦", fontSize = 13.sp, color = C.accent, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(c, fontFamily = Serif, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.weight(1f))
                    Text("${list.size} 条 · 已读 $seen →", fontSize = 12.5.sp, color = C.muted)
                }
                Text(CAT_HINT[c] ?: "", fontSize = 13.5.sp, color = C.ink2, modifier = Modifier.padding(top = 3.dp))
                Text(
                    list.take(3).joinToString(" · ") { it.title } + if (list.size > 3) " …" else "",
                    fontSize = 13.5.sp, lineHeight = 21.sp, color = C.ink2, modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        item {
            Text(
                "做菜时每条步骤下面都有「为什么这么做」，点开就是这里的词条。手上正冒烟的时候看，记得最牢。",
                fontSize = 12.sp, lineHeight = 20.sp, color = C.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.softBg)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun CatList(state: AppState, cat: String, onBack: () -> Unit, onOpenPrinciple: (String) -> Unit) {
    val list = remember(cat) { SeedData.principlesOf(cat) }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackCircle(onClick = onBack)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(cat, fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                    Text(CAT_HINT[cat] ?: "", fontSize = 13.sp, color = C.muted)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        items(list) { p ->
            val seen = p.id in state.learned
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.card)
                    .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
                    .clickable { onOpenPrinciple(p.id) }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(p.title, fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = C.ink, lineHeight = 25.sp)
                    Text(p.sub, fontSize = 14.sp, color = C.ink2, lineHeight = 21.sp, modifier = Modifier.padding(top = 3.dp))
                }
                if (seen) Text("已读", fontSize = 12.sp, color = C.good, modifier = Modifier.padding(start = 8.dp))
                Text("→", fontSize = 14.sp, color = C.accent, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
