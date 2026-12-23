package com.jintao.icook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import com.jintao.icook.data.Remote
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jintao.icook.data.Dish
import com.jintao.icook.data.gradeAdvice
import com.jintao.icook.data.labelOfGrade
import com.jintao.icook.data.SeedData

/** 浅底胶囊（菜系、分类） */
@Composable
fun SoftPill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) C.accentSoft else C.card)
            .border(1.2.dp, if (selected) Color(0xFFFF9FC6) else C.line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) C.accent else C.ink2,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun GradeBadge(grade: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(C.gradeBg(grade))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(labelOfGrade(grade), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = C.gradeFg(grade))
    }
}

/** 场景推荐度：直接用中文「推荐 / 适量 / 偶尔 / 解馋」，不用 A/B/C/D */
@Composable
fun GradeBox(grade: String, label: String) {
    Column(
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(C.gradeBg(grade))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(labelOfGrade(grade), fontWeight = FontWeight.Black, fontSize = 17.sp, color = C.gradeFg(grade), lineHeight = 22.sp)
        Text(gradeAdvice(grade), fontSize = 10.5.sp, color = C.gradeFg(grade), modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x26FF8FB8), spotColor = Color(0x26FF8FB8))
            .clip(RoundedCornerShape(24.dp))
            .background(C.card)
            .border(1.5.dp, C.line, RoundedCornerShape(24.dp))
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun ScreenTitle(title: String, sub: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦", fontSize = 18.sp, color = C.gold, modifier = Modifier.padding(end = 6.dp))
                Text(title, fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.accentDark, lineHeight = 34.sp)
            }
            if (sub != null) Text(sub, fontSize = 12.5.sp, color = C.muted, modifier = Modifier.padding(top = 5.dp))
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .then(if (enabled) Modifier.shadow(10.dp, shape, ambientColor = Color(0x66FF6FA5), spotColor = Color(0x66FF6FA5)) else Modifier)
            .clip(shape)
            .background(
                if (enabled) Brush.horizontalGradient(listOf(Color(0xFFE5447A), Color(0xFFF08A5F)))
                else Brush.horizontalGradient(listOf(Color(0xFFF4E0DE), Color(0xFFF4E0DE)))
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = Color.White)
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = C.card, contentColor = C.ink2),
        border = BorderStroke(1.5.dp, C.line),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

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

/** 菜系主色的排版封面：图片没到之前、或干脆没有图的时候用 */
@Composable
private fun CoverTint(dish: Dish, cuisine: String, color: Color) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(color.copy(alpha = 0.94f), color.copy(alpha = 0.66f))))
    )
    Text(
        dish.name.take(1),
        fontFamily = Serif,
        fontSize = 96.sp,
        fontWeight = FontWeight.Black,
        color = Color(0x22FFFFFF),
        modifier = Modifier.padding(end = 8.dp)
    )
}

/** 菜品封面：线上图 > 内置实拍 > 菜系主色排版封面 */
@Composable
fun DishCover(dish: Dish, modifier: Modifier = Modifier, showGrade: Boolean = true, badgeText: String? = null) {
    val cuisine = SeedData.cuisineOf(dish.cuisine)
    val tint = Color(cuisine.color)
    val ctx = LocalContext.current
    val rel = SeedData.photoOf(dish)
    // 本机已经有的图（随包解开或同步下来）直接用，永远不会因为网络缺图
    val local = remember(dish.id, rel) { rel?.let { Remote.localImage(ctx, it) } }
    val urls = if (rel != null && local == null) Remote.imgUrls(rel) else emptyList()
    // 当前试到第几个源；某个源失败就自动换下一个
    var attempt by remember(dish.id, urls) { mutableIntStateOf(0) }
    // Coil 认 File 和 Uri，给纯路径字符串会加载失败
    val model: Any? = local ?: urls.getOrNull(attempt)?.let { android.net.Uri.parse(it) }
    val hasPhoto = local != null || urls.isNotEmpty() || dish.res != null

    Box(modifier = modifier.clip(RoundedCornerShape(20.dp))) {
        when {
            model != null -> SubcomposeAsyncImage(
                model = model,
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    if (dish.res != null) {
                        Image(
                            painter = painterResource(dish.res!!),
                            contentDescription = dish.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize().background(tint.copy(alpha = 0.14f)))
                    }
                },
                error = {
                    if (attempt < urls.lastIndex) {
                        LaunchedEffect(model) { attempt += 1 }
                        Box(Modifier.fillMaxSize().background(tint.copy(alpha = 0.14f)))
                    } else if (dish.res != null) {
                        Image(
                            painter = painterResource(dish.res!!),
                            contentDescription = dish.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CoverTint(dish, cuisine.name, tint)
                    }
                },
                success = {
                    Image(
                        painter = painter,
                        contentDescription = dish.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )

            dish.res != null -> Image(
                painter = painterResource(dish.res!!),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            else -> Box(Modifier.fillMaxSize()) { CoverTint(dish, cuisine.name, tint) }
        }

        if (hasPhoto) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x66000000))))
            )
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(dish.name, fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(cuisine.name, fontSize = 10.5.sp, color = Color(0xE6FFFFFF))
            }
        } else {
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(cuisine.name, fontSize = 10.sp, color = Color(0xCCFFFFFF), letterSpacing = 1.sp)
                Text(dish.name, fontFamily = Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).clip(RoundedCornerShape(50)).background(Color(0xFFDDF6EB)).padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(badgeText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F9A78))
            }
        } else if (showGrade) {
            GradeBadge(dish.scenes["daily"]?.grade ?: "B", Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
    }
}

/** 三级圆点（钠 / 纤维） */
@Composable
fun LevelDots(level: Int, tint: Color, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(3) { i ->
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (i < level) tint else C.track)
            )
        }
    }
}

/** 健康摄入百科的大入口横幅：首页和原理页共用，够大够显眼 */
@Composable
fun HealthBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x552FA37F), spotColor = Color(0x552FA37F))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF2FA37F), Color(0xFF5CC89A))))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Text("♥", fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Black)
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text("健康摄入百科", fontFamily = Serif, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 32.sp)
        }
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("去看看", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF237A5E))
        }
    }
}

/** 一周七格：格子越深表示那天次数越多；未来的日子留浅框 */
@Composable
fun WeekDots(counts: List<Int>, color: Color, modifier: Modifier = Modifier) {
    val labels = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (i in labels.indices) {
            val c = counts.getOrElse(i) { -1 }
            val future = i >= counts.size
            val alpha = when {
                future -> 0f
                c <= 0 -> 0.08f
                c == 1 -> 0.30f
                c == 2 -> 0.50f
                c == 3 -> 0.68f
                else -> 0.88f
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (future) C.track.copy(alpha = 0.5f) else color.copy(alpha = alpha))
                        .border(1.dp, if (future) C.line else color.copy(alpha = 0.18f), RoundedCornerShape(5.dp))
                )
                Text(
                    labels[i], fontSize = 9.5.sp, color = if (future) C.faint else C.muted,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}
