package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
        Text(
            "已经做了 ${state.cooked.size} 道菜。一道菜真正的收获，是下次不看菜谱也知道为什么这么做。",
            fontSize = 13.sp, lineHeight = 22.sp, color = C.muted, modifier = Modifier.padding(top = 10.dp)
        )

        Spacer(Modifier.height(22.dp))
        Text("这道菜你顺带学到的原理", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.4.sp)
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

        Spacer(Modifier.height(20.dp))
        PrimaryButton("再挑一道菜") { state.backHome(); state.tab = "home" }
        Spacer(Modifier.height(10.dp))
        GhostButton("把这道菜分享出去") { shareDish(ctx, dish) }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(C.softBg)
                .padding(14.dp)
        ) {
            Column {
                Text("下次可以试试", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                val next = SeedData.DISHES.filter { it.cuisine == dish.cuisine && it.id != dish.id }.take(2)
                if (next.isEmpty()) {
                    Text("换个菜系逛逛", fontSize = 13.sp, color = C.ink2, modifier = Modifier.padding(top = 5.dp))
                } else {
                    next.forEach { d ->
                        Text(
                            "${d.name} · ${d.time} 分钟",
                            fontSize = 13.sp, color = C.accent,
                            modifier = Modifier.padding(top = 5.dp).clickable { state.openDish(d.id) }
                        )
                    }
                }
            }
        }
    }
}
