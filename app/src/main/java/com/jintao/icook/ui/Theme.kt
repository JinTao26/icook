package com.jintao.icook.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * 全局配色：二次元 / 手游 UI 的樱花奶油底色。
 * 奶油白打底，樱粉做主色，薄荷青和星金做点缀，正文是深梅色而不是纯黑。
 */
object C {
    val bg = Color(0xFFFFF5F4)
    val bgTop = Color(0xFFFFE9F2)
    val bgMid = Color(0xFFFFF7F2)
    val bgBottom = Color(0xFFF1EEFF)

    val ink = Color(0xFF3A2A3C)
    val ink2 = Color(0xFF4E3B52)
    val muted = Color(0xFF9A869B)
    val faint = Color(0xFFBFADC2)
    val line = Color(0xFFF7DDE9)
    val card = Color(0xFFFFFFFF)
    val accent = Color(0xFFF4568F)
    val accentDark = Color(0xFFC73370)
    val accentSoft = Color(0xFFFFE1EE)
    val softBg = Color(0xFFFBF0F8)
    val track = Color(0xFFF5E3EE)

    // 点缀色
    val gold = Color(0xFFF2B544)
    val mint = Color(0xFF3FBDB8)
    val lavender = Color(0xFF9B8CFF)

    val protein = Color(0xFFFF7E9E)
    val carb = Color(0xFFF4BC55)
    val fat = Color(0xFF9B8CFF)

    val good = Color(0xFF2FA37F)
    val goodBg = Color(0xFFE2F6EE)

    fun gradeFg(g: String): Color = when (g) {
        "A" -> Color(0xFF1F9A78)
        "B" -> Color(0xFFB07A12)
        "C" -> Color(0xFFD46A3C)
        else -> Color(0xFFC7425E)
    }

    fun gradeBg(g: String): Color = when (g) {
        "A" -> Color(0xFFDDF6EB)
        "B" -> Color(0xFFFFF1D6)
        "C" -> Color(0xFFFFE6DA)
        else -> Color(0xFFFFE0E9)
    }
}

/** 标题字体：圆润的无衬线黑体（系统自带），比衬线更贴二次元 UI */
val Serif = FontFamily.SansSerif
val Sans = FontFamily.Default