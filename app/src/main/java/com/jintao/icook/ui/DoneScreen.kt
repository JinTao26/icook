package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData

@Composable
fun DoneScreen(state: AppState, dish: Dish, openPrinciple: (String) -> Unit, onToast: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Text("做完了", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 2.sp)
        Text(dish.name, fontFamily = Serif, fontSize = 32.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 40.sp, modifier = Modifier.padding(top = 8.dp))
        val wk = state.weekCookDays()
        Text(
            if (wk >= 2) "已经做了 ${state.cooked.size} 道菜 · 这周下厨 $wk 天" else "已经做了 ${state.cooked.size} 道菜",
            fontSize = 13.sp, lineHeight = 22.sp, color = C.muted, modifier = Modifier.padding(top = 10.dp)
        )

        Spacer(Modifier.height(22.dp))
        Text("顺带学到的原理", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(10.dp))
        dish.principles.forEach { pid ->
            val p = SeedData.principleOf(pid)
            if (p != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(C.card)
                        .clickable { openPrinciple(pid) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(C.accentSoft)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) { Text(p.cat, fontSize = 9.5.sp, color = C.accent, fontWeight = FontWeight.Bold) }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(p.title, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = C.ink)
                        Text(p.sub, fontSize = 11.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text("→", fontSize = 13.sp, color = C.faint)
                }
            }
        }

        // 营养均衡推荐：这道菜缺什么，就搭一道补什么的；可以直接凑成一组
        val extras = Logic.companions(dish, SeedData.DISHES)
        if (extras.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("再搭一道，这一顿更均衡", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // 主菜
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(C.accentSoft).padding(10.dp)
                ) {
                    Text("已做", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = C.accent)
                    Text(dish.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = C.accentDark, modifier = Modifier.padding(top = 3.dp), maxLines = 2)
                }
                extras.forEach { c ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(C.card)
                            .border(1.5.dp, C.line, RoundedCornerShape(16.dp))
                            .clickable { state.openDish(c.id) }
                            .padding(10.dp)
                    ) {
                        Text(Logic.companionReason(dish, c), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = C.good)
                        Text(c.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.padding(top = 3.dp), maxLines = 2)
                        Text("${c.time} 分钟", fontSize = 10.5.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        PrimaryButton("再挑一道菜") { state.backHome(); state.tab = "home" }
        Spacer(Modifier.height(10.dp))
        GhostButton("把这道菜分享出去") { shareDish(ctx, dish) }
    }
}
