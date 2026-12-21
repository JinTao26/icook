package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Health
import kotlinx.coroutines.launch

private val WARN_FG = Color(0xFFC7425E)
private val WARN_BG = Color(0xFFFFE4EA)

/**
 * 健康摄入科普：按体重估每日目标 + 通用每日量 + 水果、致癌风险、烟酒。
 * 从「原理」页顶部的入口或「我的」进入。
 */
@Composable
fun HealthScreen(state: AppState, onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }
    val kg = state.weight
    val t = remember(kg) { Health.targets(kg) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 36.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BackCircle(onClick = onBack)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("健康摄入", fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Black, color = C.accentDark)
                        Text("每天该吃多少、什么别多吃", fontSize = 11.5.sp, color = C.muted)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // ---------- 按体重算 ----------
            item {
                SectionCard {
                    Column(Modifier.padding(16.dp)) {
                        Text("按你的体重算", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                        Row(
                            Modifier.fillMaxWidth().padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WeightStep("−") { state.updateWeight(kg - 1) }
                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                                Text("$kg", fontFamily = Serif, fontSize = 34.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
                                Text(" 公斤", fontSize = 12.sp, color = C.muted, modifier = Modifier.padding(bottom = 4.dp))
                            }
                            WeightStep("+") { state.updateWeight(kg + 1) }
                        }
                        Spacer(Modifier.height(12.dp))
                        TargetRow("维持体重", "约 ${t.kcal} 千卡", "坐办公室、轻体力活动", C.ink)
                        TargetRow("想长肉", "约 ${t.kcalUp} 千卡", "在上面基础上每天多吃 300～500 千卡", C.accentDark)
                        TargetRow("蛋白质", "${t.proteinLo}～${t.proteinHi} 克", "1.6～2.0 g/kg，长肌肉的原料，分三餐吃", C.protein)
                        TargetRow("碳水", "${t.carbLo}～${t.carbHi} 克", "4～6 g/kg，训练的能量来源，别戒主食", C.carb)
                        TargetRow("脂肪", "${t.fatLo}～${t.fatHi} 克", "0.8～1.0 g/kg，别低于 0.6", C.fat)
                        TargetRow("水", "${t.waterMl} 毫升", "30～35 ml/kg，训练日再加 500 以上", C.mint)
                        TargetRow("膳食纤维", "25～30 克", "不按体重算，所有人都一样", C.good)
                        Text(
                            "乘以 4 千卡/克蛋白或碳水、9 千卡/克脂肪，就是各自占的热量。这个估算适合普通健康成年人，有基础病请听医生的。",
                            fontSize = 10.5.sp, lineHeight = 16.sp, color = C.faint, modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            items(Health.BLOCKS) { b ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x22FF8FB8), spotColor = Color(0x22FF8FB8))
                        .clip(RoundedCornerShape(22.dp))
                        .background(C.card)
                        .border(1.5.dp, C.line, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Text(b.sub, fontSize = 10.5.sp, color = C.accent, fontWeight = FontWeight.Bold)
                    Text(b.title, fontFamily = Serif, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.padding(top = 4.dp))
                    b.paras.forEach { p ->
                        val warn = p.startsWith("!")
                        val text = p.removePrefix("!")
                        if (warn) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WARN_BG)
                                    .padding(horizontal = 11.dp, vertical = 9.dp)
                            ) {
                                Text(text, fontSize = 12.5.sp, lineHeight = 21.sp, color = WARN_FG)
                            }
                        } else {
                            Text(text, fontSize = 12.5.sp, lineHeight = 21.sp, color = C.ink2, modifier = Modifier.padding(top = 10.dp))
                        }
                    }
                    b.rows.forEach { (k, v) ->
                        val warn = v.startsWith("!")
                        val body = v.removePrefix("!")
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (warn) WARN_BG else C.softBg)
                                .padding(horizontal = 11.dp, vertical = 9.dp)
                        ) {
                            Text(k, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = if (warn) WARN_FG else C.ink)
                            Text(body, fontSize = 12.sp, lineHeight = 19.sp, color = if (warn) WARN_FG else C.ink2, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }

            item {
                Text(Health.SOURCE, fontSize = 10.5.sp, lineHeight = 17.sp, color = C.faint, modifier = Modifier.padding(top = 4.dp))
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

@Composable
private fun WeightStep(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .width(44.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(C.accentSoft)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
    }
}

@Composable
private fun TargetRow(name: String, value: String, note: String, valueColor: Color) {
    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.ink, modifier = Modifier.width(72.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = valueColor)
        }
        Text(note, fontSize = 11.sp, lineHeight = 17.sp, color = C.muted, modifier = Modifier.padding(start = 72.dp, top = 1.dp))
    }
}