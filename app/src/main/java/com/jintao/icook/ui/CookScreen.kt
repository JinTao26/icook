package com.jintao.icook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.jintao.icook.data.Dish
import com.jintao.icook.data.Logic
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.StepAmounts
import com.jintao.icook.data.StepWarnings
import kotlinx.coroutines.delay

@Composable
fun CookScreen(state: AppState, dish: Dish, openPrinciple: (String) -> Unit, onToast: (String) -> Unit) {
    val ctx = LocalContext.current
    var idx by remember { mutableStateOf(0) }
    val step = dish.steps[idx]
    val shownSteps = remember(dish.id, dish.steps) { StepAmounts.enrichDish(dish) }
    val shownText = shownSteps.getOrElse(idx) { step.d }
    val cuisine = SeedData.cuisineOf(dish.cuisine)

    // 计时按挂钟算剩余：切后台、锁屏、被系统回收再回来，都不会停也不会丢时间
    val total = step.timer ?: 0
    var left by rememberSaveable(dish.id, idx) { mutableStateOf(total) }
    var running by rememberSaveable(dish.id, idx) { mutableStateOf(false) }
    /** 计时结束的时刻（毫秒），0 表示没在走 */
    var endAt by rememberSaveable(dish.id, idx) { mutableStateOf(0L) }
    /** 已经到点但还没提示过（在后台到点的话，等回到前台再说） */
    var done by rememberSaveable(dish.id, idx) { mutableStateOf(false) }

    val owner = LocalLifecycleOwner.current
    val doneMsg by rememberUpdatedState("时间到了：${step.t}")

    LaunchedEffect(dish.id, idx, running, endAt) {
        if (!running) return@LaunchedEffect
        while (true) {
            if (!running) break
            val s = Logic.remainSec(endAt)
            left = s
            if (s <= 0) {
                running = false
                if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) onToast(doneMsg)
                else done = true
                break
            }
            delay(200)
        }
    }

    // 在后台到点就等回到前台再补一句，不会白走一趟
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && done) {
                onToast(doneMsg)
                done = false
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackCircle(onClick = { state.cookId = null; state.detailId = dish.id }, bg = C.softBg)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(dish.name, fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = C.ink)
                Text("${cuisine.name} · 第 ${idx + 1} / ${dish.steps.size} 步", fontSize = 11.5.sp, color = C.muted)
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(C.card)
                    .clickable { shareDish(ctx, dish) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) { Text("分享", fontSize = 11.5.sp, color = C.ink2) }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(dish.steps.size) { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i <= idx) C.accent else C.line)
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(C.accent)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("做菜步骤 · 第 ${idx + 1} 步（共 ${dish.steps.size} 步）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 0.6.sp)
            }
            Text(step.t, fontFamily = Serif, fontSize = 29.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 37.sp, modifier = Modifier.padding(top = 10.dp))
            Text(shownText, fontSize = 17.5.sp, lineHeight = 31.sp, color = C.ink, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 12.dp))

            // 「怎么算完成了」：绿底大卡，粗体大字，一眼看到标准
            if (step.tip != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFDDF6EB))
                        .border(1.5.dp, Color(0xFF8FD9BF), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("✓ 怎么算完成了", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14735A), letterSpacing = 0.8.sp)
                    Text(step.tip, fontSize = 16.5.sp, lineHeight = 28.sp, color = Color(0xFF0F4F3E), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
                }
            }

            // 新手别这样做：按步骤动作匹配，没把握的步骤不硬加
            val warn = StepWarnings.warnFor(step.t, step.d)
            if (warn != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFFFF3E6))
                        .border(1.5.dp, Color(0xFFFFC48A), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("✗ 新手别这样做", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309), letterSpacing = 0.6.sp)
                    Text(warn, fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF7C3B06), fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // 「为什么这么做」弱化：只留一行入口，想看原理再点
            val termId = step.term
            if (termId != null) {
                val p = SeedData.principleOf(termId)
                if (p != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(C.softBg)
                            .clickable { openPrinciple(termId) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("想看原理：${p.title}", fontSize = 12.sp, color = C.muted, modifier = Modifier.weight(1f))
                        Text("去看看 →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.accent)
                    }
                }
            }

            val others = dish.principles.filter { it != termId }
            if (others.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text("这道菜还会用到", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                others.forEach { pid ->
                    val p = SeedData.principleOf(pid)
                    if (p != null) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(C.card)
                                .clickable { openPrinciple(pid) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.cat, fontSize = 9.5.sp, color = C.accent, fontWeight = FontWeight.Bold)
                            Text(p.title, fontSize = 12.5.sp, color = C.ink, modifier = Modifier.padding(start = 8.dp).weight(1f))
                            Text(p.sub, fontSize = 10.5.sp, color = C.faint, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 18.dp)) {
            if (step.timer != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(C.card)
                        .clickable {
                            when {
                                running -> { // 暂停：把剩下的秒数记下来
                                    running = false
                                    left = Logic.remainSec(endAt)
                                    endAt = 0L
                                }
                                left <= 0 -> { // 走完了再点，从头开始
                                    left = total
                                    endAt = System.currentTimeMillis() + total * 1000L
                                    running = true
                                }
                                else -> {
                                    endAt = System.currentTimeMillis() + left * 1000L
                                    running = true
                                }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(if (running) C.accent else C.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (running) "Ⅱ" else "▶", fontSize = 12.sp, color = if (running) Color.White else C.accent)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(
                            if (left > 0) Logic.formatTime(left) else "计时结束",
                            fontFamily = Serif, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.ink
                        )
                        Text(
                            if (running) "后台、锁屏都在走，切回来接着看"
                            else "建议 ${Logic.formatTime(total)}，点一下开始／暂停",
                            fontSize = 10.5.sp, color = C.faint
                        )
                    }
                    Text(
                        "重置",
                        fontSize = 11.5.sp, color = C.muted,
                        modifier = Modifier.clickable {
                            left = total; running = false; endAt = 0L; done = false
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (idx > 0) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(C.card)
                            .border(1.5.dp, C.line, RoundedCornerShape(18.dp))
                            .clickable { idx -= 1 },
                        contentAlignment = Alignment.Center
                    ) { Text("上一步", fontSize = 14.sp, color = C.ink2) }
                }
                Box(
                    Modifier
                        .weight(if (idx > 0) 1.6f else 1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFE5447A), Color(0xFFF08A5F))))
                        .clickable {
                            if (idx < dish.steps.size - 1) idx += 1 else state.finishCook(dish.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (idx < dish.steps.size - 1) "下一步" else "做完了",
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White
                    )
                }
            }
        }
    }
}
