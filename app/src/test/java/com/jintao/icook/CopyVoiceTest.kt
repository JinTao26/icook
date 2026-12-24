package com.jintao.icook

import com.jintao.icook.widget.Scene
import com.jintao.icook.widget.SmokeWidgetProvider
import org.junit.Assert.assertTrue
import org.junit.Test

/** 文案库兜底检查：不出现客服腔，句子别长到桌件放不下 */
class CopyVoiceTest {

    private val banned = listOf("您", "加油", "坚持", "每一次", "都能", "相信自己", "！", "!", "😊", "～")

    @Test
    fun noCustomerServiceWords() {
        val bad = mutableListOf<String>()
        for (total in 0..30) for (today in 0..8) for (prev in 0..30) for (yest in 0..8) {
            for (hour in listOf(2, 9, 20)) for (gap in listOf(0, 0, 5)) for (entries in listOf(0, 1, 9)) {
                val s = Scene(total, today, prev, yest, if (today > 0) 3 else 0, gap, entries, hour,
                    total * 31 + today * 7 + yest * 3)
                for (praise in listOf(true, false)) {
                    val t = SmokeWidgetProvider.lineOf(s) { praise }
                    banned.forEach { if (t.contains(it)) bad += t }
                    if (t.length > 24) bad += "too long: $t"
                }
            }
        }
        assertTrue("发现客服腔或过长文案: ${bad.distinct().take(10)}", bad.isEmpty())
    }
}
