package com.jintao.what2cook.ui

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.SeedData

@Composable
fun LearnScreen(state: AppState, onOpenK: (String) -> Unit) {
    var cat by remember { mutableStateOf("菜系") }
    // 答题状态：换题时重置
    var pick by remember(state.quizIdx) { mutableStateOf<Int?>(null) }

    val list = SeedData.K_ORDER.filter { SeedData.knowledge(it).cat == cat }
    val learnedCount = SeedData.K_ORDER.count { it in state.learned }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            ScreenTitle("学一学", "做饭顺手认词条，比背百科记得牢") {
                Text(
                    "${learnedCount} / ${SeedData.K_ORDER.size} 已认识",
                    fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        // ---------- 分类 ----------
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeedData.CATS.forEach { c ->
                    val n = SeedData.K_ORDER.count { SeedData.knowledge(it).cat == c }
                    SoftPill("$c $n", c == cat) { cat = c }
                }
            }
        }

        // ---------- 词条卡片 ----------
        items(list, key = { it }) { id ->
            val k = SeedData.knowledge(id)
            val done = id in state.learned
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(C.card)
                    .border(1.dp, C.line, RoundedCornerShape(18.dp))
                    .clickable { onOpenK(id) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(k.title, fontFamily = Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.ink)
                    if (done) {
                        Spacer(Modifier.padding(start = 6.dp))
                        Box(Modifier.clip(RoundedCornerShape(50)).background(C.goodBg).padding(horizontal = 7.dp, vertical = 2.dp)) {
                            Text("已认识", fontSize = 10.sp, color = C.good, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("›", fontSize = 18.sp, color = Color(0xFFC9BBAA))
                }
                Text(k.sub, fontSize = 12.sp, color = C.accent, modifier = Modifier.padding(top = 2.dp))
                Text(
                    k.body, fontSize = 12.5.sp, lineHeight = 21.sp, color = Color(0xFF7A6A59),
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // ---------- 小测验 ----------
        item {
            val q = SeedData.QUIZ[state.quizIdx % SeedData.QUIZ.size]
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF33281E))
                    .padding(18.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("小测验 · ${state.quizIdx % SeedData.QUIZ.size + 1} / ${SeedData.QUIZ.size}", fontSize = 11.sp, color = Color(0xFFE8B58B), fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Text("已答对 ${state.quizRight} 题", fontSize = 11.sp, color = Color(0xFFE8B58B))
                }
                Text(q.q, fontFamily = Serif, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 25.sp, modifier = Modifier.padding(top = 10.dp))
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    q.opts.forEachIndexed { i, opt ->
                        val isRight = pick != null && i == q.right
                        val isWrong = pick != null && pick == i && i != q.right
                        val bg = when {
                            isRight -> Color(0x4062B478)
                            isWrong -> Color(0x38C85A46)
                            else -> Color(0x14FFFFFF)
                        }
                        val border = when {
                            isRight -> Color(0xFF6FB98A)
                            isWrong -> Color(0xFFC86A5A)
                            else -> Color(0x1FFFFFFF)
                        }
                        val fg = when {
                            isRight -> Color(0xFFD8F3DF)
                            isWrong -> Color(0xFFF7D9D2)
                            else -> Color(0xFFF3E9DE)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(13.dp))
                                .clickable(enabled = pick == null) {
                                    pick = i
                                    state.submitQuiz(i == q.right)
                                }
                                .padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(opt, fontSize = 13.5.sp, color = fg, modifier = Modifier.weight(1f))
                            if (isRight) Text("✓", fontSize = 13.5.sp, color = fg)
                            else if (isWrong) Text("✕", fontSize = 13.5.sp, color = fg)
                        }
                    }
                }
                if (pick != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        (if (pick == q.right) "答对了。" else "没关系。") + q.why,
                        fontSize = 12.5.sp, lineHeight = 21.sp, color = Color(0xFFE9D9C7),
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x0FFFFFFF)).padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFF3C79F)).clickable {
                            state.nextQuiz()
                        }.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("下一题 →", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E241B))
                    }
                }
            }
        }
    }
}