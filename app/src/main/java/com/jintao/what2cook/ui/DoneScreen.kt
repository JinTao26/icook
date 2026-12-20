package com.jintao.what2cook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.Dish
import com.jintao.what2cook.data.SeedData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoneScreen(state: AppState, dish: Dish, onOpenK: (String) -> Unit) {
    BackHandler { state.openHome() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(C.bg)
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 52.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(84.dp).clip(CircleShape).background(C.goodBg), contentAlignment = Alignment.Center) {
            Text("✓", fontSize = 38.sp, color = C.good, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text("${dish.name}，成了", fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.ink)
        Spacer(Modifier.height(8.dp))
        Text("从「我有什么」到端上桌，\n这一顿又学会了几件事。", fontSize = 13.5.sp, lineHeight = 22.sp, color = C.muted, textAlign = TextAlign.Center)

        Spacer(Modifier.height(22.dp))
        SectionCard {
            Text("这顿你学会了", fontSize = 12.sp, color = C.muted, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                dish.learn.forEach { k ->
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(C.goodBg).clickable { onOpenK(k) }.padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(SeedData.knowledge(k).title, fontSize = 12.5.sp, color = C.good, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        SectionCard {
            Text("本道菜 · 每份营养", fontSize = 12.sp, color = C.muted, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                DoneStat("${dish.kcal}", "千卡")
                DoneStat("${dish.p}%", "蛋白质")
                DoneStat("${dish.c}%", "碳水")
                DoneStat("${dish.f}%", "脂肪")
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton("回到图鉴，再做一道") { state.openHome() }
        Spacer(Modifier.height(10.dp))
        GhostButton("去「学一学」答一道题") {
            state.doneId = null
            state.cookId = null
            state.detailId = null
            state.tab = "learn"
        }
    }
}

@Composable
private fun DoneStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = Serif, fontSize = 20.sp, fontWeight = FontWeight.Black, color = C.ink)
        Text(label, fontSize = 11.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
    }
}