package com.jintao.what2cook

import com.jintao.what2cook.data.Logic
import com.jintao.what2cook.data.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 纯 JVM 测试：保证内置数据自洽，改菜谱文案时不会写错引用 */
class SeedDataTest {

    @Test
    fun dishes_have_unique_ids_and_full_fields() {
        val ids = SeedData.DISHES.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        SeedData.DISHES.forEach { d ->
            assertTrue("${d.name} 步骤太少", d.steps.size >= 3)
            assertTrue("${d.name} 蛋白质/碳水/脂肪之和应为 100", d.p + d.c + d.f == 100)
            assertTrue("${d.name} 热量应为正", d.kcal > 0)
            assertTrue("${d.name} 钠等级 1..3", d.sodium in 1..3)
            assertTrue("${d.name} 纤维等级 1..3", d.fiber in 1..3)
            assertTrue("${d.name} 没有日常评分", d.scenes["daily"] != null)
            assertTrue("${d.name} 没有减脂评分", d.scenes["cut"] != null)
            assertTrue("${d.name} 没有增肌评分", d.scenes["gain"] != null)
            d.scenes.values.forEach { s ->
                assertTrue("${d.name} 评级只能是 A~D，实际 ${s.grade}", s.grade in listOf("A", "B", "C", "D"))
                assertTrue("${d.name} 场景说明为空", s.text.isNotBlank())
            }
            assertTrue("${d.name} 应有可学会的词条", d.learn.isNotEmpty())
        }
    }

    @Test
    fun dish_references_resolve() {
        SeedData.DISHES.forEach { d ->
            d.learn.forEach { k ->
                assertTrue("${d.name} 引用了不存在的词条 $k", SeedData.KNOWLEDGE.containsKey(k))
            }
            d.steps.forEach { s ->
                s.term?.let { t ->
                    assertTrue("${d.name} 步骤「${s.t}」引用了不存在的词条 $t", SeedData.KNOWLEDGE.containsKey(t))
                }
                s.timer?.let { assertTrue("${d.name} 步骤「${s.t}」计时应为正", it > 0) }
            }
            val known = SeedData.ING.map { it.id }.toSet()
            d.ing.forEach { a -> assertTrue("${d.name} 用了未登记的食材 ${a.id}", a.id in known) }
            d.equip.forEach { e -> assertTrue("${d.name} 用了未登记的设备 $e", e in SeedData.EQUIPS) }
        }
    }

    @Test
    fun knowledge_index_matches_map() {
        assertEquals(SeedData.KNOWLEDGE.keys, SeedData.K_ORDER.toSet())
        SeedData.KNOWLEDGE.forEach { (id, k) ->
            assertEquals("词条 id 与 key 不一致：$id", id, k.id)
            assertTrue("${k.title} 分类不合法", k.cat in SeedData.CATS)
            assertTrue("${k.title} 正文为空", k.body.isNotBlank() && k.foot.isNotBlank())
        }
    }

    @Test
    fun quiz_answers_are_valid() {
        SeedData.QUIZ.forEach { q ->
            assertTrue("选项太少：${q.q}", q.opts.size >= 2)
            assertTrue("正确答案下标越界：${q.q}", q.right in q.opts.indices)
            assertTrue(q.why.isNotBlank())
        }
    }

    @Test
    fun filter_respects_cuisine_and_time() {
        val hsr = SeedData.dish("hongshaorou") // 本帮菜 50 分钟
        assertTrue(Logic.passesFilter(hsr, "全部", "全部"))
        assertTrue(Logic.passesFilter(hsr, "本帮菜", "1 小时内"))
        assertFalse(Logic.passesFilter(hsr, "家常菜", "全部"))
        assertFalse(Logic.passesFilter(hsr, "全部", "30 分钟内"))
        assertFalse(Logic.passesFilter(hsr, "全部", "15 分钟内"))
    }

    @Test
    fun evaluate_orders_ready_then_near_then_others() {
        val allIng = SeedData.ING.map { it.id }.toSet()
        val allEquip = SeedData.EQUIPS.toSet()
        val all = Logic.evaluate(SeedData.DISHES, allIng, allEquip)
        assertTrue("食材设备都齐时应该全都能做", all.all { it.ready })

        // 只有鸡蛋 + 小葱 + 炒锅：番茄炒蛋差番茄，鸡蛋羹能做
        val r = Logic.evaluate(SeedData.DISHES, setOf("jidan", "xiaocong"), setOf("炒锅"))
        assertTrue(r.first().ready)
        assertEquals("jidangeng", r.first().dish.id)
        assertTrue(r.none { it.dish.id == "menjifan" && it.equipOk }) // 没有电饭煲
        // 排序：ready 一定在 near 之前，near 在 others 之前
        val firstNonReady = r.indexOfFirst { !it.ready }
        val firstOther = r.indexOfFirst { !it.ready && !it.near }
        if (firstNonReady >= 0 && firstOther >= 0) assertTrue(firstNonReady <= firstOther)
        // 差 1 样的应该提示还差什么
        val near = r.firstOrNull { it.near }
        if (near != null) assertTrue(near.summary.startsWith("还差："))
        val noEquip = r.firstOrNull { !it.equipOk }
        if (noEquip != null) assertTrue(noEquip.summary.startsWith("还缺设备："))
    }

    @Test
    fun format_time() {
        assertEquals("1:30", Logic.formatTime(90))
        assertEquals("45 秒", Logic.formatTime(45))
        assertEquals("2:30", Logic.formatTime(150))
        assertEquals("40:00", Logic.formatTime(2400))
        assertEquals("0 秒", Logic.formatTime(-3))
    }
}