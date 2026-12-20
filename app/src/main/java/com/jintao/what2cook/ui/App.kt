package com.jintao.what2cook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.what2cook.data.SeedData

@Composable
fun CookApp(state: AppState, onToast: (String) -> Unit) {
    val openK: (String) -> Unit = { id ->
        val isNew = state.learn(id)
        state.sheet = AppState.Sheet.Knowledge(id)
        if (isNew) onToast("学会新词条「${SeedData.knowledge(id).title}」")
    }

    val dishDone = state.doneId?.let { SeedData.dish(it) }
    val dishCook = state.cookId?.let { SeedData.dish(it) }
    val dishDetail = state.detailId?.let { SeedData.dish(it) }

    Box(Modifier.fillMaxSize().background(C.bg)) {
        when {
            dishDone != null -> DoneScreen(state, dishDone, openK)
            dishCook != null -> CookScreen(state, dishCook, openK, onToast)
            dishDetail != null -> DetailScreen(state, dishDetail, openK)
            else -> MainTabs(state, openK)
        }
        state.sheet?.let { sheet ->
            SheetContent(sheet, onDismiss = { state.sheet = null }, onOpenK = openK)
        }
    }
}

// ======================================================
// 底部导航 + 四个主页面
// ======================================================
@Composable
private fun MainTabs(state: AppState, openK: (String) -> Unit) {
    Scaffold(
        containerColor = C.bg,
        bottomBar = { TabBar(state.tab) { state.tab = it } }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            when (state.tab) {
                "home" -> HomeScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) },
                    onOpenPantry = { state.tab = "pantry" }
                )
                "pantry" -> PantryScreen(state = state, onOpenDish = { state.openDish(it) })
                "learn" -> LearnScreen(state = state, onOpenK = openK)
                else -> MeScreen(
                    state = state,
                    onOpenDish = { state.openDish(it) },
                    onOpenK = openK
                )
            }
        }
    }
}

@Composable
private fun TabBar(current: String, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(C.card)) {
        HorizontalDivider(color = C.line)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp, start = 6.dp, end = 6.dp)) {
            TabItem("home", "图鉴", Icons.Filled.List, current, onPick, Modifier.weight(1f))
            TabItem("pantry", "有啥", Icons.Filled.ShoppingCart, current, onPick, Modifier.weight(1f))
            TabItem("learn", "学一学", Icons.Filled.Star, current, onPick, Modifier.weight(1f))
            TabItem("me", "我的", Icons.Filled.Person, current, onPick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TabItem(key: String, label: String, icon: ImageVector, current: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val on = key == current
    Column(
        modifier = modifier.clickable { onPick(key) }.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (on) C.accent else Color(0xFFA3937F), modifier = Modifier.size(22.dp))
        Text(label, fontSize = 10.5.sp, color = if (on) C.accent else Color(0xFFA3937F), fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 3.dp))
    }
}

// ======================================================
// 底部弹出层：知识卡 / 来历 / 评分说明
// ======================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetContent(sheet: AppState.Sheet, onDismiss: () -> Unit, onOpenK: (String) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = C.bg,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0xFFDCCEBB)) }
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 28.dp)) {
            when (sheet) {
                is AppState.Sheet.Knowledge -> {
                    val k = SeedData.knowledge(sheet.id)
                    Text("${k.cat} · 词条", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 1.6.sp)
                    Text(k.title, fontFamily = Serif, fontSize = 23.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 6.dp))
                    Text(k.sub, fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(top = 4.dp))
                    Text(k.body, fontSize = 14.5.sp, lineHeight = 28.sp, color = C.ink2, modifier = Modifier.padding(top = 14.dp))
                    Box(Modifier.fillMaxWidth().padding(top = 14.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFF3E6)).padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Text(k.foot, fontSize = 12.5.sp, lineHeight = 21.sp, color = Color(0xFF7A5330))
                    }
                    val usedIn = SeedData.DISHES.filter { sheet.id in it.learn }
                    if (usedIn.isNotEmpty()) {
                        Text(
                            "出现在：${usedIn.joinToString("、") { it.name }}",
                            fontSize = 11.5.sp, color = C.faint, modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    Spacer(Modifier.padding(top = 16.dp))
                    GhostButton("知道了") { onDismiss() }
                }

                is AppState.Sheet.Story -> {
                    val d = SeedData.dish(sheet.dishId)
                    Text("${d.name} · 来历", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 1.6.sp)
                    Text(d.story.title, fontFamily = Serif, fontSize = 23.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 6.dp))
                    Text(d.story.sub, fontSize = 13.sp, color = C.muted, modifier = Modifier.padding(top = 4.dp))
                    Text(d.story.body, fontSize = 14.5.sp, lineHeight = 28.sp, color = C.ink2, modifier = Modifier.padding(top = 14.dp))
                    Spacer(Modifier.padding(top = 16.dp))
                    GhostButton("回去做菜") { onDismiss() }
                }

                AppState.Sheet.Score -> {
                    Text("健康推荐度", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = C.accent, letterSpacing = 1.6.sp)
                    Text("不评“好不好”，看“合不合适”", fontFamily = Serif, fontSize = 22.sp, fontWeight = FontWeight.Black, color = C.ink, modifier = Modifier.padding(top = 6.dp))
                    Text(SeedData.SCORE_EXPLAIN, fontSize = 14.5.sp, lineHeight = 28.sp, color = C.ink2, modifier = Modifier.padding(top = 14.dp))
                    Spacer(Modifier.padding(top = 16.dp))
                    GhostButton("明白了") { onDismiss() }
                }
            }
        }
    }
}