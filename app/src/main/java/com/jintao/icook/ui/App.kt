package com.jintao.icook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.SeedData

@Composable
fun CookApp(state: AppState, onToast: (String) -> Unit) {
    val openPrinciple: (String) -> Unit = { id ->
        state.learn(id)
        state.sheet = AppState.Sheet.Principle(id)
    }

    // 系统返回键：逐级返回，而不是直接退出 App
    BackHandler(enabled = state.canGoBack()) { state.goBack() }

    val dishDone = state.doneId?.let { state.dish(it) }
    val dishCook = state.cookId?.let { state.dish(it) }
    val dishDetail = state.detailId?.let { state.dish(it) }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(C.bgTop, C.bgMid, C.bgMid, C.bgBottom))
        )
    ) {
        when {
            state.healthOpen -> HealthScreen(state) { state.closeHealth() }
            dishDone != null -> DoneScreen(state, dishDone, openPrinciple, onToast)
            dishCook != null -> CookScreen(state, dishCook, openPrinciple, onToast)
            dishDetail != null -> DetailScreen(state, dishDetail, openPrinciple, onToast)
            else -> MainTabs(state, openPrinciple)
        }

        state.sheet?.let { sheet ->
            SheetContent(state, sheet, onDismiss = { state.sheet = null }, onOpenPrinciple = openPrinciple)
        }
    }
}

@Composable
private fun MainTabs(state: AppState, openPrinciple: (String) -> Unit) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            TabBar(state.tab) { key ->
                if (key == state.tab) state.scrollToTop() else state.tab = key
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            when (state.tab) {
                "home" -> HomeScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) },
                    onOpenPantry = { state.tab = "pantry" }
                )
                "pantry" -> PantryScreen(state = state, onOpenDish = { state.openDish(it) })
                "principles" -> PrinciplesScreen(state = state, onOpenPrinciple = openPrinciple)
                else -> MeScreen(state = state, onOpenDish = { state.openDish(it) })
            }
        }
    }
}

@Composable
private fun TabBar(current: String, onPick: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 2.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x40FF8FB8), spotColor = Color(0x40FF8FB8))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(1.5.dp, C.line, RoundedCornerShape(28.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            TabItem("home", "菜谱", Icons.Filled.List, current, onPick, Modifier.weight(1f))
            TabItem("pantry", "我有什么", Icons.Filled.ShoppingCart, current, onPick, Modifier.weight(1f))
            TabItem("principles", "原理", Icons.Filled.Star, current, onPick, Modifier.weight(1f))
            TabItem("me", "我的", Icons.Filled.Person, current, onPick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TabItem(key: String, label: String, icon: ImageVector, current: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val on = key == current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .then(
                if (on) Modifier.background(
                    Brush.horizontalGradient(listOf(Color(0xFFE5447A), Color(0xFFF08A5F)))
                ) else Modifier
            )
            .clickable { onPick(key) }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (on) Color.White else C.faint, modifier = Modifier.size(21.dp))
        Text(
            label,
            fontSize = 10.5.sp,
            color = if (on) Color.White else C.muted,
            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ======================================================
// 底部弹出层：原理 / 来历 / 菜系
// ======================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetContent(
    state: AppState,
    sheet: AppState.Sheet,
    onDismiss: () -> Unit,
    onOpenPrinciple: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFFFF8FA),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = C.faint) }
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 28.dp)
        ) {
            when (sheet) {
                is AppState.Sheet.Principle -> {
                    val k = SeedData.principleOf(sheet.id)
                    if (k != null) {
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(C.accentSoft)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("${k.cat} · 厨房原理", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.accentDark)
                        }
                        Text(k.title, fontFamily = Serif, fontSize = 27.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp, modifier = Modifier.padding(top = 10.dp))
                        Text(k.sub, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = C.accentDark.copy(alpha = 0.8f), lineHeight = 24.sp, modifier = Modifier.padding(top = 6.dp))
                        if (k.key.isNotBlank()) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 14.dp).clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFFE6EE)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.width(6.dp).height(IntrinsicSize.Min).fillMaxHeight().background(Color(0xFFB0245E)))
                                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Text("一句话结论", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB0245E), letterSpacing = 1.2.sp)
                                    Text(k.key, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E1B4A), lineHeight = 30.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                        Text("发生了什么", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.faint, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 18.dp))
                        Text(RichText(k.body), fontSize = 17.sp, lineHeight = 31.sp, color = C.ink, modifier = Modifier.padding(top = 6.dp))
                        Column(
                            Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(16.dp))
                                .background(C.softBg).padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text("厨房里怎么做", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 1.2.sp)
                            Text(RichText(k.foot), fontSize = 16.sp, lineHeight = 29.sp, color = Color(0xFF6E2B52), modifier = Modifier.padding(top = 4.dp))
                        }
                        val usedIn = SeedData.DISHES.filter { sheet.id in it.principles || it.steps.any { s -> s.term == sheet.id } }
                        if (usedIn.isNotEmpty()) {
                            Text(
                                "会用到它的菜：${usedIn.take(6).joinToString("、") { it.name }}${if (usedIn.size > 6) " 等 ${usedIn.size} 道" else ""}",
                                fontSize = 13.sp, lineHeight = 21.sp, color = C.muted, modifier = Modifier.padding(top = 14.dp)
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        GhostButton("知道了") { onDismiss() }
                    }
                }

                is AppState.Sheet.Story -> {
                    val d = state.dish(sheet.dishId)
                    if (d != null) {
                        Text("${d.story.title} · 来历", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 1.6.sp)
                        Text(d.name, fontFamily = Serif, fontSize = 23.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 6.dp))
                        Text(d.story.sub, fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(top = 4.dp))
                        Text(d.story.body, fontSize = 14.5.sp, lineHeight = 28.sp, color = C.ink2, modifier = Modifier.padding(top = 14.dp))
                        Spacer(Modifier.height(16.dp))
                        GhostButton("知道了") { onDismiss() }
                    }
                }

            }
        }
    }
}

/** 原理正文里要突出的：温度、时间、百分比等数字，以及「」括起来的关键词 */
private val HIGHLIGHT = Regex("(\\d+(?:\\.\\d+)?(?:\\s*[~～-]\\s*\\d+(?:\\.\\d+)?)?\\s*(?:℃|°C|%|分钟|小时|秒|克|倍|种|成|次|层))|(「[^」]{1,14}」)")

/**
 * 给长辈看的正文排版：数字和关键词用深玫红加粗，其余保持正常字重，
 * 这样扫一眼就能抓到「多少度、多久、什么词」。
 */
@Composable
private fun RichText(text: String): AnnotatedString = buildAnnotatedString {
    var last = 0
    for (m in HIGHLIGHT.findAll(text)) {
        if (m.range.first > last) append(text.substring(last, m.range.first))
        withStyle(SpanStyle(color = Color(0xFFB0245E), fontWeight = FontWeight.Bold)) {
            append(m.value)
        }
        last = m.range.last + 1
    }
    if (last < text.length) append(text.substring(last))
}
