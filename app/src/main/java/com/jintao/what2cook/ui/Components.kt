package com.jintao.what2cook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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

/** 首页 / 学一学的圆角胶囊筛选 */
@Composable
fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) C.accent else C.card)
            .border(1.dp, if (selected) C.accent else C.line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.White else Color(0xFF5C4E40),
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

/** 浅底橙字的胶囊（设备、分类标签） */
@Composable
fun SoftPill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) C.accentSoft else C.card)
            .border(1.dp, if (selected) Color(0xFFF5C6A6) else C.line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) C.accent else Color(0xFF5C4E40),
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** 右上角的小评级方块 */
@Composable
fun GradeBadge(grade: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(C.gradeBg(grade)),
        contentAlignment = Alignment.Center
    ) {
        Text(grade, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = C.gradeFg(grade))
    }
}

/** 详情页的大评级方块 */
@Composable
fun GradeBox(grade: String, label: String) {
    Column(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(C.gradeBg(grade)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(grade, fontFamily = Serif, fontWeight = FontWeight.Black, fontSize = 24.sp, color = C.gradeFg(grade), lineHeight = 24.sp)
        Text(label, fontSize = 10.sp, color = C.gradeFg(grade))
    }
}

/** 白底圆角卡片容器 */
@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(C.card)
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun ScreenTitle(title: String, sub: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.ink, lineHeight = 34.sp)
            if (sub != null) Text(sub, fontSize = 12.5.sp, color = C.muted, modifier = Modifier.padding(top = 4.dp))
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = C.accent, contentColor = Color.White, disabledContainerColor = Color(0xFFE8D9CC), disabledContentColor = Color.White),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = C.card, contentColor = Color(0xFF4A3D31)),
        border = androidx.compose.foundation.BorderStroke(1.dp, C.line),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

/** 圆形返回按钮 */
@Composable
fun BackCircle(onClick: () -> Unit, modifier: Modifier = Modifier, bg: Color = Color(0xE6FFFFFF), tint: Color = C.ink) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun CenterHint(text: String) {
    Text(text, color = C.muted, fontSize = 13.sp, lineHeight = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
}