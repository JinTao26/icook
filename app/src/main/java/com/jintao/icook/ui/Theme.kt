package com.jintao.icook.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * 全局配色：二次元 / 手游 UI 的暖奶油 + 玫瑰金底色，取自图标立绘的配色。
 * 奶油白打底，樱粉做主色，薄荷青和星金做点缀，正文是深梅色而不是纯黑。
 */
object C {
    val bg = Color(0xFFFFF7F0)
    val bgTop = Color(0xFFFFEDDD)
    val bgMid = Color(0xFFFFF6EE)
    val bgBottom = Color(0xFFFBE6EC)

    val ink = Color(0xFF3B2531)
    val ink2 = Color(0xFF513743)
    val muted = Color(0xFF9C8792)
    val faint = Color(0xFFC6B0B9)
    val line = Color(0xFFF7DFD4)
    val card = Color(0xFFFFFFFF)
    val accent = Color(0xFFE5447A)
    val accentDark = Color(0xFF992D5A)
    val accentSoft = Color(0xFFFFE3EC)
    val softBg = Color(0xFFFDF1EF)
    val track = Color(0xFFF6E2E6)

    // 点缀色
    val gold = Color(0xFFE9A63E)
    val mint = Color(0xFF3FBDB8)
    val lavender = Color(0xFFA98BDB)

    val protein = Color(0xFFE8677F)
    val carb = Color(0xFFE9A63E)
    val fat = Color(0xFFA98BDB)
    val sodium = Color(0xFFE08A5A)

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