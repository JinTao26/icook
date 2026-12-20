package com.jintao.what2cook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.Dish
import com.jintao.what2cook.data.Logic
import com.jintao.what2cook.data.SeedData
import kotlinx.coroutines.delay

@Composable
fun CookScreen(state: AppState, dish: Dish, onOpenK: (String) -> Unit, onToast: (String) -> Unit) {
    var idx by remember(dish.id) { mutableStateOf(0) }
    val step = dish.steps[idx]
    val total = dish.steps.size

    // 计时器：换成别的步骤时自动重置
    var left by remember(idx) { mutableStateOf(step.timer ?: 0) }
    var running by remember(idx) { mutableStateOf(false) }
    var timedOut by remember(idx) { mutableStateOf(false) }

    BackHandler { state.cookId = null }

    LaunchedEffect(running, idx) {
        if (running) {
            while (left > 0) {
                delay(1000)
                left -= 1
            }
            running = false
            timedOut = true
            onToast("时间到 ⏰")
        }
    }

    fun next() {
        if (idx < total - 1) {
            idx += 1
        } else {
            state.finishCook(dish.id)
            state.cookId = null
            state.doneId = dish.id
        }
    }

    Column(Modifier.fillMaxSize().background(C.bg)) {
        // ---------- 顶部大图 + 步骤序号 ----------
        Box(Modifier.fillMaxWidth().weight(0.46f)) {
            Image(
                painter = painterResource(dish.res),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0x80140C06),
                        0.40f to Color(0x26140C06),
                        1f to Color(0xB8140C06)
                    )
                )
            )
            // 关闭
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
                    .clickable { state.cookId = null },
                contentAlignment = Alignment.Center
            ) {
                Text("✕", color = Color.White, fontSize = 15.sp)
            }
            Text(dish.name, color = Color.White.copy(alpha = 0.9f), fontSize = 12.5.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 64.dp, top = 23.dp))

            Column(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(total) { k ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    when {
                                        k < idx -> Color.White
                                        k == idx -> Color(0xFFFFB27A)
                                        else -> Color(0x4DFFFFFF)
                                    }
                                )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${idx + 1}", fontFamily = Serif, fontSize = 52.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 52.sp)
                    Text(" / $total", fontFamily = Serif, fontSize = 20.sp, color = Color.White.copy(alpha = 0.65f), modifier = Modifier.padding(bottom = 4.dp))
                }
                Text(step.t, fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 6.dp))
            }
        }

        // ---------- 步骤内容 ----------
        Column(Modifier.weight(0.54f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 18.dp)) {
            Text(step.d, fontSize = 15.5.sp, lineHeight = 29.sp, color = Color(0xFF33291F))

            if (step.tip != null) {
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF6EA)).border(1.dp, Color(0xFFF8DEBF), RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF2B374)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("判断标准", fontSize = 11.sp, color = Color(0xFF5A3410), fontWeight = FontWeight.Medium)
                    }
                    Text(step.tip, fontSize = 13.sp, lineHeight = 22.sp, color = Color(0xFF6B4A28), modifier = Modifier.weight(1f).padding(start = 9.dp))
                }
            }

            if (step.timer != null) {
                Spacer(Modifier.height(16.dp))
                val started = running || timedOut || left < step.timer
                val circleBg = when {
                    timedOut -> C.good
                    running -> C.accent
                    started -> C.card
                    else -> C.accent
                }
                val circleFg = when {
                    timedOut || running || !started -> Color.White
                    else -> C.accent
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .then(if (started && !running && !timedOut) Modifier.border(2.dp, Color(0xFFF3C4A4), CircleShape) else Modifier)
                            .clickable {
                                when {
                                    timedOut -> next()
                                    !started -> running = true
                                    else -> running = !running
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(Logic.formatTime(left), fontFamily = Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = circleFg)
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            when {
                                timedOut -> "时间到，可以进行下一步"
                                running -> "计时中…"
                                started -> "已暂停，点一下继续"
                                else -> "建议计时 ${Logic.formatTime(step.timer)}"
                            },
                            fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4A3D31)
                        )
                        Text("点一下${if (running) "暂停" else "开始"}倒计时，不用自己盯表", fontSize = 12.5.sp, color = C.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }

            if (step.term != null) {
                Spacer(Modifier.height(14.dp))
                val k = SeedData.knowledge(step.term)
                val done = step.term in state.learned
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFF9F4))
                        .border(1.dp, Color(0xFFE7B48F), RoundedCornerShape(50))
                        .clickable { onOpenK(step.term) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("${if (done) "✓" else "✦"} ${k.title} · 这是什么？", fontSize = 13.sp, color = C.accentDark)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                if (idx == total - 1) "最后一步，收个尾就完成啦" else "做完这一步再点下一步",
                fontSize = 11.5.sp, color = C.faint, modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // ---------- 底部按钮 ----------
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (idx > 0) idx -= 1 },
                enabled = idx > 0,
                modifier = Modifier.width(96.dp).height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = C.card, contentColor = Color(0xFF5C4E40), disabledContainerColor = C.card, disabledContentColor = Color(0xFFCFC2B3)),
                border = androidx.compose.foundation.BorderStroke(1.dp, C.line),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) { Text("上一步", fontSize = 14.sp, fontWeight = FontWeight.Medium) }

            Button(
                onClick = { next() },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = C.accent, contentColor = Color.White),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) { Text(if (idx == total - 1) "完成了" else "下一步  ›", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}