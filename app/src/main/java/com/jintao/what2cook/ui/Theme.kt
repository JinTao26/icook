package com.jintao.what2cook.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** 全局配色，和设计稿一一对应 */
object C {
    val bg = Color(0xFFFBF7F0)
    val ink = Color(0xFF2A2118)
    val ink2 = Color(0xFF3F3327)
    val muted = Color(0xFF8C7C6C)
    val faint = Color(0xFFB5A694)
    val line = Color(0xFFEDE4D6)
    val card = Color.White
    val accent = Color(0xFFE2601F)
    val accentDark = Color(0xFFB5480F)
    val accentSoft = Color(0xFFFCEBDD)
    val softBg = Color(0xFFF6EFE6)
    val track = Color(0xFFF1E8DB)

    val protein = Color(0xFFD2603A)
    val carb = Color(0xFFE0A458)
    val fat = Color(0xFF8C9A6B)

    val good = Color(0xFF3E8E5A)
    val goodBg = Color(0xFFE7F2EA)

    fun gradeFg(g: String): Color = when (g) {
        "A" -> Color(0xFF3E8E5A)
        "B" -> Color(0xFFA8781F)
        "C" -> Color(0xFFC0622A)
        else -> Color(0xFFB04A3A)
    }

    fun gradeBg(g: String): Color = when (g) {
        "A" -> Color(0xFFE7F2EA)
        "B" -> Color(0xFFF8EFD8)
        "C" -> Color(0xFFFBE8DA)
        else -> Color(0xFFF9E1DC)
    }
}

/** 标题用衬线体（Android 自带 Noto Serif CJK），正文用默认无衬线 */
val Serif = FontFamily.Serif
val Sans = FontFamily.Default