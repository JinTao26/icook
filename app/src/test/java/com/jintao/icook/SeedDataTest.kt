package com.jintao.icook

import com.jintao.icook.data.Gears
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Pantry
import com.jintao.icook.data.Scenes
import com.jintao.icook.data.SeedData
import com.jintao.icook.data.Seasonings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 纯 JVM 测试：保证内置数据自洽，改菜谱文案时不会写错引用 */
class SeedDataTest {

    @Test
    fun day_counts_round_trip_and_never_go_negative() {
        var raw = emptySet<String>()
        raw = Logic.bumpDay(raw, "2026-12-23")
        raw = Logic.bumpDay(raw, "2026-12-23")
        assertEquals(2, Logic.dayCount(raw, "2026-12-23"))
        raw = Logic.bumpDay(raw, "2026-12-23", -1)
        assertEquals(1, Logic.dayCount(raw, "2026-12-23"))
        raw = Logic.bumpDay(raw, "2026-12-23", -5)
        assertEquals(0, Logic.dayCount(raw, "2026-12-23"))
        assertTrue(raw.isEmpty())
        assertEquals(0, Logic.dayCount(raw, "2026-12-24"))
    }

    @Test
    fun learn_stage_follows_progress_without_badge_talk() {
        val total = SeedData.PRINCIPLES.size
        assertEquals("还没开始，挑一条顺眼的看", Logic.learnStage(0, total))
        assertTrue(Logic.learnStage(1, total).contains("刚上手"))
        assertTrue(Logic.learnStage(total * 3 / 7, total).contains("火候"))
        assertTrue(Logic.learnStage(total * 3 / 5, total).contains("判断"))
        assertTrue(Logic.learnStage(total - 1, total).contains("大部分"))
        assertTrue(Logic.learnStage(total, total).contains("全看完了"))
        for (n in 0..total) {
            val t = Logic.learnStage(n, total)
            assertTrue("不该出现奖励口吻: $t", listOf("奖励", "成就", "解锁", "积分", "徽章").none { t.contains(it) })
        }
    }


    @Test
    fun dishes_are_unique_and_complete() {
        val ids = SeedData.DISHES.map { it.id }
        assertEquals("菜品 id 不能重复", ids.size, ids.toSet().size)
        SeedData.DISHES.forEach { d ->
            assertTrue("${d.name} 步骤太少", d.steps.size >= 3)
            assertTrue("${d.name} 用料为空", d.ing.isNotEmpty())
            assertTrue("${d.name} 没有挂原理", d.principles.isNotEmpty())
            assertTrue("${d.name} 时间应大于 0", d.time > 0)
            assertTrue("${d.name} 动手时间不能超过总时间", d.active <= d.time)
        }
    }

    @Test
    fun nutrition_numbers_are_sane() {
        SeedData.DISHES.forEach { d ->
            assertEquals("${d.name} 三大营养素之和应为 100", 100, d.p + d.c + d.f)
            assertTrue("${d.name} 热量应为正", d.kcal > 0)
            assertTrue("${d.name} 钠等级应为 1..3", d.sodium in 1..3)
            assertTrue("${d.name} 纤维等级应为 1..3", d.fiber in 1..3)
        }
    }

    @Test
    fun health_grades_cover_three_scenes() {
        val valid = setOf("A", "B", "C", "D")
        SeedData.DISHES.forEach { d ->
            Scenes.order.forEach { (key, _) ->
                val s = d.scenes[key]
                assertTrue("${d.name} 缺少场景 $key", s != null)
                assertTrue("${d.name} 的 $key 评级非法", s!!.grade in valid)
            }
        }
    }

    /** 核心引用检查：食材、调料、设备、原理、菜系都必须真实存在 */
    @Test
    fun all_references_resolve() {
        val pantryIds = Pantry.ITEMS.map { it.id }.toSet()
        val seasonIds = Seasonings.ITEMS.map { it.id }.toSet()
        val gearIds = Gears.ITEMS.map { it.id }.toSet()
        val principleIds = SeedData.PRINCIPLES.map { it.id }.toSet()
        val cuisineIds = SeedData.CUISINES.map { it.id }.toSet()

        SeedData.DISHES.forEach { d ->
            assertTrue("${d.name} 的菜系 ${d.cuisine} 不存在", d.cuisine in cuisineIds)
            d.ing.forEach {
                assertTrue("${d.name} 用到未知食材：${it.id}（显示名 ${it.name}）", it.id in pantryIds)
            }
            d.season.forEach {
                assertTrue("${d.name} 用到未知调料：${it.id}（显示名 ${it.name}）", it.id in seasonIds)
            }
            d.gear.forEach {
                assertTrue("${d.name} 用到未知设备：$it", it in gearIds)
            }
            d.principles.forEach {
                assertTrue("${d.name} 引用未知原理：$it", it in principleIds)
            }
            d.steps.forEach { s ->
                val t = s.term
                if (t != null) assertTrue("${d.name} 的步骤「${s.t}」引用未知原理：$t", t in principleIds)
            }
        }
    }

    @Test
    fun every_cuisine_has_dishes() {
        SeedData.CUISINES.forEach { c ->
            val n = SeedData.DISHES.count { it.cuisine == c.id }
            assertTrue("菜系「${c.name}」还没有菜", n >= 2)
        }
    }

    @Test
    fun principle_ids_unique_and_categories_known() {
        val ids = SeedData.PRINCIPLES.map { it.id }
        assertEquals("原理 id 不能重复", ids.size, ids.toSet().size)
        val cats = com.jintao.icook.data.Principles.CATS.toSet()
        SeedData.PRINCIPLES.forEach {
            assertTrue("原理「${it.title}」分类未知：${it.cat}", it.cat in cats)
            assertTrue("原理「${it.title}」正文太短", it.body.length > 20)
        }
    }

    @Test
    fun pantry_and_gear_categories_match_declared() {
        val pantryCats = Pantry.CATS.toSet()
        Pantry.ITEMS.forEach { assertTrue("食材「${it.name}」分类未知", it.cat in pantryCats) }
        val gearCats = Gears.CATS.toSet()
        Gears.ITEMS.forEach { assertTrue("设备「${it.name}」分类未知", it.cat in gearCats) }
    }

    @Test
    fun evaluate_marks_ready_when_everything_present() {
        val d = SeedData.DISHES.first()
        val m = Logic.evaluate(d, d.ing.map { it.id }.toSet(), d.season.map { it.id }.toSet(), d.gear.toSet())
        assertTrue("材料都齐时应判定为能做", m.ready)
        assertEquals(0, m.missIng.size)
    }

    @Test
    fun evaluate_marks_missing_ingredient() {
        val d = SeedData.DISHES.first()
        val pantry = d.ing.map { it.id }.toSet() - d.ing.first().id
        val m = Logic.evaluate(d, pantry, d.season.map { it.id }.toSet(), d.gear.toSet())
        assertEquals(1, m.missIng.size)
        assertTrue("只差一样时应判定为 near", m.near)
    }

    @Test
    fun format_time_works() {
        assertEquals("45 秒", Logic.formatTime(45))
        assertEquals("1:30", Logic.formatTime(90))
        assertEquals("10:00", Logic.formatTime(600))
        assertEquals("0 秒", Logic.formatTime(0))
    }

    @Test
    fun version_compare_works() {
        assertEquals(1, com.jintao.icook.ui.compareVersion("v0.3.0", "0.2.0"))
        assertEquals(0, com.jintao.icook.ui.compareVersion("v0.2.0", "0.2.0"))
        assertEquals(-1, com.jintao.icook.ui.compareVersion("0.1.9", "0.2.0"))
    }

    @Test
    fun health_filters_follow_their_rules() {
        val all = SeedData.DISHES
        assertTrue("低脂筛选不应为空", all.any { Logic.passesHealth(it, "lowfat") })
        fun lowFat(pct: Int, kcal: Int) = pct <= 30 || kcal * pct / 900.0 <= Logic.LOW_FAT_G
        assertTrue("低脂筛选只收本身脂肪 <= 30% 或每份脂肪 <= 6 克的菜", all.filter { Logic.passesHealth(it, "lowfat") }.all {
            lowFat(it.f, it.kcal)
        })
        assertTrue("本身低脂应满足 脂肪供能比 <= 30% 或每份脂肪 <= 6 克", all.filter { Logic.isLowFatBase(it) }.all {
            it.f <= 30 || it.kcal * it.f / 900.0 <= Logic.LOW_FAT_G
        })
        assertTrue("高脂菜（供能比 > 45% 且每份脂肪 > 20 克）不算低脂", all.filter { it.f > 45 && it.kcal * it.f / 900.0 > 20 }.none {
            Logic.isLowFatBase(it)
        })
        assertTrue("低钠筛选只收钠 1 级（每 100 克 <= 120 mg）的菜", all.filter { Logic.passesHealth(it, "lowsodium") }.all { it.sodium <= 1 })
        assertTrue("低钠不应混入 3 级", all.none { it.sodium == 3 && Logic.passesHealth(it, "lowsodium") })
        fun lowCal(kcal: Int, pct: Int) = kcal in 1..250 && kcal * pct / 900.0 <= 12
        assertTrue("低卡应全部 <= 250 千卡且脂肪 <= 12 克（标准或少油版）", all.filter { Logic.passesHealth(it, "lowcal") }.all {
            lowCal(it.kcal, it.f) || Logic.lite(it).let { l -> lowCal(l.kcal, l.f) }
        })
        fun highP(pct: Int, kcal: Int) = pct >= 25 && kcal * pct / 900.0 <= 20
        assertTrue("高蛋白应全部蛋白供能比 >= 25% 且脂肪 <= 20 克（标准或少油版）", all.filter { Logic.passesHealth(it, "highprotein") }.all {
            Logic.isHighProtein(it)
        })
        assertTrue("高纤维应全部纤维等级 >= 2", all.filter { Logic.passesHealth(it, "highfiber") }.all { it.fiber >= 2 })
        assertTrue("减脂推荐应全部是减脂期 A", all.filter { Logic.passesHealth(it, "cut") }.all { it.scenes["cut"]?.grade == "A" })
        assertTrue("增肌补能应全部是增肌期 A", all.filter { Logic.passesHealth(it, "gain") }.all { it.scenes["gain"]?.grade == "A" })
    }

    @Test
    fun low_calorie_dish_with_a_little_fat_still_counts_as_low_fat() {
        // 凉拌黄瓜这类菜：热量很低，脂肪供能比看着高，但一份只有 4 克脂肪
        val d = SeedData.DISHES.first().copy(id = "test_cucumber", kcal = 92, p = 11, c = 46, f = 43)
        assertTrue("一份脂肪只有 4 克时应算低脂", Logic.isLowFatBase(d))
        assertTrue("应能通过低脂筛选", Logic.passesHealth(d, "lowfat"))
    }

    @Test
    fun health_filters_combine_as_intersection() {
        val both = SeedData.DISHES.filter { Logic.passesFilter(it, "all", "all", setOf("lowfat", "highprotein")) }
        fun lowFat(pct: Int, kcal: Int) = pct <= 30 || kcal * pct / 900.0 <= Logic.LOW_FAT_G
        val expected = SeedData.DISHES.filter { Logic.isLowFatBase(it) && Logic.isHighProtein(it) }
        assertEquals(expected.map { it.id }, both.map { it.id })
    }

    @Test
    fun health_tags_match_thresholds() {
        SeedData.DISHES.forEach { d ->
            val tags = Logic.healthTags(d)
            assertEquals("低脂", tags.contains("低脂"), Logic.isLowFatBase(d))
            assertEquals("低钠", tags.contains("低钠"), d.sodium <= 1)
            assertEquals("少油可做", tags.contains("少油可做"), Logic.canLessOil(d))
            assertEquals("少盐可做", tags.contains("少盐可做"), d.sodium == 2)
            assertEquals("低卡", tags.contains("低卡"), Logic.isLowCal(d))
            assertEquals("高蛋白", tags.contains("高蛋白"), Logic.isHighProtein(d))
            assertEquals("高纤维", tags.contains("高纤维"), d.fiber >= 2)
        }
    }

    @Test
    fun lite_version_is_lighter_and_consistent() {
        SeedData.DISHES.forEach { d ->
            val l = Logic.lite(d)
            assertEquals("${d.name} 少油少盐版三大营养素之和应为 100", 100, l.p + l.c + l.f)
            assertTrue("${d.name} 少油少盐版不应比标准版更油", l.f <= d.f)
            assertTrue("${d.name} 少油少盐版热量不应更高", l.kcal <= d.kcal)
            assertTrue("${d.name} 少油少盐版钠不应更高", l.sodium <= d.sodium)
            assertTrue("${d.name} 少油少盐版数值应为正", l.kcal > 0 && l.p > 0 && l.f > 0 && l.c >= 0)
            assertEquals("${d.name} changed 标记应与实际变化一致", l.changed, l.kcal != d.kcal || l.sodium != d.sodium)
        }
    }

    @Test
    fun every_builtin_dish_has_a_local_cover() {
        SeedData.BASE_DISHES.forEach { d ->
            assertTrue("${d.name}（${d.id}）没有随包封面图", d.res != null)
        }
        assertEquals("内置菜数量", 54, SeedData.BASE_DISHES.size)
    }

    @Test
    fun image_sources_cover_all_mirrors() {
        val urls = com.jintao.icook.data.Remote.imgUrls("img/x.jpg")
        assertTrue("图片至少要有 4 个候选源", urls.size >= 4)
        assertTrue("第一个源应是 gcore 节点", urls.first().startsWith("https://gcore.jsdelivr.net/"))
        assertTrue("应包含 testingcf 节点", urls.any { it.contains("testingcf.jsdelivr.net") })
        assertTrue("应包含 gh-proxy 兜底", urls.any { it.contains("gh-proxy.com") })
        assertTrue("所有候选都指向同一张图", urls.all { it.endsWith("/content/img/x.jpg") })
    }

    @Test
    fun oil_amounts_are_parsed() {
        assertEquals(24.0, Logic.oilGrams("2 大勺")!!, 0.01)
        assertEquals(18.0, Logic.oilGrams("1.5 大勺")!!, 0.01)
        assertEquals(4.0, Logic.oilGrams("1 小勺")!!, 0.01)
        assertEquals(50.0, Logic.oilGrams("500 克")!!, 0.01)
        assertEquals(null, Logic.oilGrams("适量"))
    }

    @Test
    fun step_warnings_are_specific_and_optional() {
        val fry = com.jintao.icook.data.StepWarnings.warnFor("炸", "油 180℃ 下锅炸到外壳变硬捞出。")
        assertTrue("炸制步骤应给出避坑提示", fry != null && fry.contains("翻动"))
        val blanch = com.jintao.icook.data.StepWarnings.warnFor("焯西兰花", "水开后下锅焯 60 秒捞出。")
        assertTrue("焯蔬菜应有避坑提示", blanch != null && blanch.contains("太久"))
        val plain = com.jintao.icook.data.StepWarnings.warnFor("装壳", "饭装进菠萝壳，摆上虾仁，撒葱花。")
        assertTrue("没有把握的步骤应返回 null，不硬加", plain == null)
    }

    @Test
    fun step_amounts_are_injected_from_ingredient_list() {
        val dish = SeedData.dishOf("mapo_tofu")!!
        val shown = com.jintao.icook.data.StepAmounts.enrichDish(dish)
        assertTrue("豆腐应补上用量", shown.any { it.contains("豆腐（") })
        assertTrue("豆瓣酱应补上 1.5 大勺", shown.any { it.contains("豆瓣酱（1.5 大勺）") })
        assertTrue("同一道菜第一次出现后不重复补用量", shown.count { it.contains("豆瓣酱（") } == 1)
    }

    @Test
    fun intake_discounts_oil_left_in_the_pan() {
        val dish = SeedData.DISHES
            .filter { com.jintao.icook.data.Intakes.cookOf(it) == "炒" }
            .maxByOrNull { Logic.fatGrams(it.kcal, it.f) }!!
        val intake = com.jintao.icook.data.Intakes.of(dish)
        assertEquals("炒菜按炒算", "炒", intake.cook)
        assertTrue("吃到热量应低于配料表", intake.kcal < dish.kcal)
        assertTrue("盘底剩油应被扣掉", intake.oilLeftG > 0.5)
        assertTrue("脂肪克数应下降", intake.fatG < Logic.fatGrams(dish.kcal, dish.f))
        assertTrue("扣油后脂肪供能比应下降", intake.f < dish.f)
    }

    @Test
    fun intake_keeps_cold_dishes_and_cuts_soup_salt() {
        val soup = SeedData.DISHES.first { it.name.contains("汤") }
        val si = com.jintao.icook.data.Intakes.of(soup)
        assertEquals("汤类", "汤", si.cook)
        assertTrue("汤不喝完，盐要扣", si.naKeep < 0.9)
        SeedData.DISHES.filter { it.name.contains("拌") }.take(3).forEach { d ->
            val i = com.jintao.icook.data.Intakes.of(d)
            assertEquals("${d.name} 应为凉拌", "凉拌", i.cook)
            assertTrue("凉拌汁会全吃进去，不该扣太多油", i.oilKeep > 0.9)
        }
    }

    @Test
    fun optional_extras_change_nutrition() {
        val dish = SeedData.DISHES.first { it.kcal < 300 && com.jintao.icook.data.Extras.suggest(it).isNotEmpty() }
        val base = com.jintao.icook.data.Intakes.of(dish)
        val egg = com.jintao.icook.data.Extras.byId("e_egg")!!
        val plus = com.jintao.icook.data.Intakes.of(dish, listOf(egg))
        assertTrue("加蛋后热量应上升", plus.kcal > base.kcal)
        assertTrue("加蛋后蛋白应上升", plus.proteinG > base.proteinG)
        assertTrue("加蛋后脂肪也该加上", plus.fatG > base.fatG)
        assertTrue("加蛋后钠也该加上", plus.naMg >= base.naMg)
        val none = com.jintao.icook.data.Extras.suggest(dish)
        assertTrue("每道菜都应给可选加料", none.isNotEmpty())
        assertTrue("最多推荐 3 样", none.size <= 3)
        assertTrue("不能推荐主食", none.none { it.id in setOf("e_rice", "e_sweetpotato", "e_noodle") })

        // 逐道菜的真实搭配：不是按菜型套模板
        fun pick(id: String) = com.jintao.icook.data.Extras.suggest(SeedData.dishOf(id)!!).map { it.id }
        assertTrue("腌笃鲜应该能加百叶结", pick("yandu_xian").contains("e_baiye"))
        assertTrue("回锅肉应该能加青蒜苗", pick("huiguo_rou").contains("e_qingsuan"))
        assertTrue("麻婆豆腐应该能撒青蒜苗", pick("mapo_tofu").contains("e_qingsuan"))
        assertTrue("东坡肉应该能加百叶结", pick("dongpo_rou").contains("e_baiye"))
        assertTrue("清蒸鲈鱼不该硬塞加料", pick("qingzheng_luyu").isEmpty())
        assertTrue("逐道配对要覆盖全部 202 道", com.jintao.icook.data.Pairings.BY_DISH.size >= 200)
        val covered = SeedData.DISHES.count { com.jintao.icook.data.Extras.suggest(it).isNotEmpty() }
        assertTrue("内置菜里加料建议不能全体沉默", covered >= SeedData.DISHES.size / 3)
    }

    @Test
    fun gear_alternatives_satisfy_the_need() {
        assertTrue("蒸锅可用汤锅+蒸架代替", Logic.hasGear("zheng", setOf("tangguo", "zhengjia")))
        assertTrue("替代提示要写清组合", Gears.altHint("zheng").contains("蒸架"))
        assertEquals("没有替代方案就没有提示", "", Gears.altHint("dao"))
    }

    @Test
    fun steak_in_pantry_surfaces_steak_dish() {
        // 勾了「西冷牛排」，黑椒牛排该出现在列表里，并且排在含牛排的菜最前面
        val pantry = setOf("jidan", "fanqie", "xiaocong", "dasuan", "dami", "jitui", "xianggu", "tudou", "niupai")
        val b = com.jintao.icook.data.Logic.buckets(
            SeedData.DISHES, pantry, SeedData.DEFAULT_SEASONINGS, SeedData.DEFAULT_GEARS, "niupai"
        )
        val steak = SeedData.dishOf("heijiao_niupai")!!
        val all = b.ready + b.near + b.far
        assertTrue("黑椒牛排应该出现在三档里", all.any { it.dish.id == steak.id })
        val group = when {
            b.ready.any { it.dish.id == steak.id } -> b.ready
            b.near.any { it.dish.id == steak.id } -> b.near
            else -> b.far
        }
        assertEquals("含牛排的菜要排在最前", "heijiao_niupai", group.first().dish.id)
        val m = all.first { it.dish.id == steak.id }
        assertTrue("缺口要有提示：${m.missIng.map { it.name }}", m.missIng.size <= 2)
    }

    @Test
    fun buckets_cover_common_pantry() {
        val pantry = setOf("jidan", "fanqie", "xiaocong", "dasuan", "dami", "jitui", "xianggu", "tudou")
        val b = com.jintao.icook.data.Logic.buckets(
            SeedData.DISHES, pantry, SeedData.DEFAULT_SEASONINGS, SeedData.DEFAULT_GEARS
        )
        assertTrue("默认食材下应该有几道能做", b.ready.isNotEmpty())
        assertTrue("差一两样也不会是空的", b.near.isNotEmpty())
    }

    @Test
    fun timer_counts_by_wall_clock_so_background_does_not_pause_it() {
        val now = 1_000_000L
        // 还剩 61 秒 → 显示 1:01 这一档（向上取整，不会一开就少一秒）
        assertEquals(61, Logic.remainSec(now + 60_500, now))
        assertEquals(60, Logic.remainSec(now + 59_500, now))
        // 放到后台 30 分钟再回来：直接到点，而不是从暂停处继续走
        assertEquals(0, Logic.remainSec(now + 2_000, now + 30 * 60_000))
        assertEquals("到点显示 0 秒", "0 秒", Logic.formatTime(Logic.remainSec(now - 5, now)))
    }

    @Test
    fun no_gear_bucket_lists_gear_only_gaps() {
        // 家里只有锅和菜刀，没有蒸锅/烤箱这类：食材齐但缺设备的菜应该单独成一组
        val pantry = SeedData.PANTRY.map { it.id }.toSet()
        val gears = setOf("wok", "pan", "dao", "zhanban")
        val b = com.jintao.icook.data.Logic.buckets(
            SeedData.DISHES, pantry, SeedData.DEFAULT_SEASONINGS, gears
        )
        assertTrue("全食材 + 少设备时应该有「缺设备」的菜", b.noGear.isNotEmpty())
        assertTrue("这一组每条都必须缺设备", b.noGear.all { it.missGearIds.isNotEmpty() })
        assertTrue("这一组食材缺口最多两样", b.noGear.all { it.missIng.size <= 2 })
        assertTrue("能做的菜不该缺设备", b.ready.all { it.missGearIds.isEmpty() })
        assertTrue("缺设备的菜不该混进能做的", b.ready.none { it.dish.id in b.noGear.map { m -> m.dish.id } })
        assertEquals("组内先排食材更齐的", 0, b.noGear.first().missIng.size)
    }

    @Test
    fun smoke_weeks_are_grouped_by_monday() {
        val raw = setOf("2026-12-22#2", "2026-12-21#1", "2026-12-15#3", "2026-12-01#1")
        val cal = java.util.Calendar.getInstance().apply {
            clear()
            set(2026, java.util.Calendar.DECEMBER, 23) // 周三
        }
        val w = Logic.weekTotals(raw, cal, 4)
        assertEquals(listOf(1, 0, 3, 3), w)
        assertEquals(7, Logic.totalOf(raw))
        assertEquals(4, Logic.loggedDays(raw))
    }

    @Test
    fun bump_day_never_goes_negative() {
        var raw = setOf<String>()
        raw = Logic.bumpDay(raw, "2026-12-23", 1)
        raw = Logic.bumpDay(raw, "2026-12-23", -1)
        raw = Logic.bumpDay(raw, "2026-12-23", -1)
        assertEquals(0, Logic.dayCount(raw, "2026-12-23"))
        assertEquals(0, Logic.totalOf(raw))
    }
}
