package com.jintao.icook.data

import java.util.Locale
import kotlin.math.roundToInt

/** 一道菜对「我有什么」的匹配结果 */
data class Match(
    val dish: Dish,
    /** 还缺的食材 */
    val missIng: List<Amount>,
    /** 还缺的调料（不挡做，只影响味道） */
    val missSeason: List<Amount>,
    /** 还缺的设备或道具 */
    val missGear: List<String>,
    /** 还缺的设备 id，用来在「缺设备」列表里显示短名 */
    val missGearIds: List<String> = emptyList()
) {
    /** 食材和设备都齐，现在就能做 */
    val ready: Boolean get() = missIng.isEmpty() && missGear.isEmpty()

    /** 只差一两样食材，顺路买一下就能做 */
    val near: Boolean get() = missGear.isEmpty() && missIng.size in 1..2

    val summary: String
        get() = when {
            missGear.isNotEmpty() -> "缺设备：${missGear.joinToString("、")}"
            missIng.isEmpty() && missSeason.isNotEmpty() -> "差调料：${missSeason.joinToString("、") { it.name }}"
            missIng.isEmpty() -> "材料齐全，现在就能做"
            else -> "还差：${missIng.joinToString("、") { it.name }}"
        }
}

/** 少油少盐（轻做）版的估算结果：按配方里的用油量把油减半、盐和酱料减量后重算 */
data class Lite(
    val kcal: Int,
    val p: Int,
    val c: Int,
    val f: Int,
    val sodium: Int,
    /** 估算少放了多少克油 */
    val oilCutG: Int,
    /** 和标准版相比是否有变化 */
    val changed: Boolean
)

object Logic {

    /** 健康向筛选的标签（可多选，取交集）。阈值和详情页展示的等级用同一套营养数据算 */
    val HEALTH_FILTERS: List<Pair<String, String>> = listOf(
        "lowfat" to "低脂",
        "lowsodium" to "低钠",
        "highprotein" to "高蛋白",
        "highfiber" to "高纤维"
    )

    private val NUM = Regex("^\\d+(\\.\\d+)?")
    private val OIL_CUT_MAX = 15.0
    private val OIL_CUT_DEFAULT = 6.0
    /** 配方里所有油类调料 */
    // ---------- 按天记录（吸烟、喝酒、下厨都用这一套） ----------
    /** 存储格式 "2026-12-23#2"：一天一条，冒号后面是次数 */
    fun dayCount(raw: Set<String>, day: String): Int =
        raw.firstOrNull { it.substringBefore('#') == day }?.substringAfter('#', "0")?.toIntOrNull() ?: 0

    fun bumpDay(raw: Set<String>, day: String, delta: Int = 1): Set<String> {
        val n = (dayCount(raw, day) + delta).coerceAtLeast(0)
        val rest = raw.filterNot { it.substringBefore('#') == day }.toSet()
        return if (n <= 0) rest else rest + "$day#$n"
    }

    /** 本周一到今天（含）的日期键，周一在前 */
    fun weekKeys(cal: java.util.Calendar): List<String> {
        val mon = cal.clone() as java.util.Calendar
        val dow = cal.get(java.util.Calendar.DAY_OF_WEEK)
        mon.add(java.util.Calendar.DAY_OF_MONTH, -((dow + 5) % 7))
        val out = ArrayList<String>(7)
        while (true) {
            out += keyOf(mon)
            if (mon.get(java.util.Calendar.YEAR) == cal.get(java.util.Calendar.YEAR) &&
                mon.get(java.util.Calendar.DAY_OF_YEAR) == cal.get(java.util.Calendar.DAY_OF_YEAR)
            ) break
            mon.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        return out
    }

    fun keyOf(cal: java.util.Calendar): String = String.format(
        "%04d-%02d-%02d",
        cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH)
    )

    fun weekCounts(raw: Set<String>, days: List<String>): List<Int> = days.map { dayCount(raw, it) }

    /** 本周合计：全 App 都用这一个口径（磁贴、通知、健康页、我的） */
    fun weekTotal(raw: Set<String>, cal: java.util.Calendar): Int =
        weekCounts(raw, weekKeys(cal)).sum()

    /** 近 [weeksBack] 周（含本周）每周的合计，最早的在前；用于长周期的走势 */
    fun weekTotals(raw: Set<String>, cal: java.util.Calendar, weeksBack: Int = 8): List<Int> {
        val n = weeksBack.coerceAtLeast(1)
        val mon = cal.clone() as java.util.Calendar
        mon.add(java.util.Calendar.DAY_OF_MONTH, -((cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7))
        return (n - 1 downTo 0).map { back ->
            val m = mon.clone() as java.util.Calendar
            m.add(java.util.Calendar.DAY_OF_MONTH, -7 * back)
            (0 until 7).sumOf { d ->
                val day = m.clone() as java.util.Calendar
                day.add(java.util.Calendar.DAY_OF_MONTH, d)
                dayCount(raw, keyOf(day))
            }
        }
    }

    /** 累计次数 */
    fun totalOf(raw: Set<String>): Int = raw.sumOf { it.substringAfter('#', "0").toIntOrNull() ?: 0 }

    /** 有记录的天数 */
    fun loggedDays(raw: Set<String>): Int = raw.count { (it.substringAfter('#', "0").toIntOrNull() ?: 0) > 0 }

    /**
     * 「原理」读到第几条时，给一句像人说的话（不当成徽章、不喊「解锁」）。
     * 只描述状态，读者自己心里有数就行。
     */
    fun learnStage(done: Int, total: Int): String = when {
        total <= 0 -> ""
        done <= 0 -> "还没开始，挑一条顺眼的看"
        done * 3 < total -> "刚上手，先挑和常做的菜有关的看"
        done * 2 < total -> "基础的火候心里有点数了"
        done * 4 < total * 3 -> "炒、炖、蒸的判断能自己做出来了"
        done < total -> "大部分步骤的「为什么」你都懂了"
        else -> "全看完了，剩下的靠手上练"
    }

    private val OIL_IDS = listOf("you", "xiangyou", "lajiaoyou", "zhimayou")
    /** 每份脂肪不超过这么多克也算低脂（低热量菜按供能比算会失真，比如凉拌黄瓜） */
    const val LOW_FAT_G = 6.0

    /** 一份里三大营养素的克数，由热量和供能比反推 */
    fun proteinGrams(kcal: Int, pPct: Int): Double = kcal * pPct / 400.0
    fun carbGrams(kcal: Int, cPct: Int): Double = kcal * cPct / 400.0
    fun fatGrams(kcal: Int, fPct: Int): Double = kcal * fPct / 900.0

    /** 钠等级：按每 100 克计，国标「低钠」是 ≤120 mg/100g */
    fun sodiumLevel(mgPer100g: Double): Int = when {
        mgPer100g <= 120 -> 1
        mgPer100g <= 400 -> 2
        else -> 3
    }

    private fun numOf(s: String): Double? {
        val t = s.trim()
        return when {
            t.startsWith("半") -> 0.5
            t.startsWith("一") -> 1.0
            t.startsWith("两") -> 2.0
            else -> NUM.find(t)?.value?.toDoubleOrNull()
        }
    }

    /**
     * 配方里的食用油换算成克。1 大勺 ≈ 12 克，1 小勺 ≈ 4 克；
     * 「500 克」这类整锅炸油只算约一成的吸油量；「适量 / 少许」这种没写量的返回 null
     */
    fun oilGrams(amt: String?): Double? {
        if (amt.isNullOrBlank()) return null
        return when {
            amt.contains("大勺") -> numOf(amt)?.let { it * 12 }
            amt.contains("小勺") -> numOf(amt)?.let { it * 4 }
            amt.contains("克") -> numOf(amt)?.let { it * 0.1 }
            else -> null
        }
    }

    /** 少油版估算能少放多少克油：配方里的油减半（无用量时按 6 克），最多 15 克且不超过总脂肪的一半 */
    private fun oilCutGrams(dish: Dish): Double {
        if (dish.f <= 30) return 0.0
        val fatG = dish.kcal * dish.f / 900.0
        val gs = dish.season.filter { it.id in OIL_IDS }.mapNotNull { oilGrams(it.amt) }
        val g = if (gs.isEmpty()) null else gs.sum()
        val cut = if (g != null) minOf(OIL_CUT_MAX, g / 2.0) else OIL_CUT_DEFAULT
        return minOf(cut, fatG * 0.5)
    }

    /**
     * 少油少盐版估算：
     * - 油：脂肪供能比高于 30% 时，把配方里的食用油减半（最多减 15 克，且不超过原有脂肪的一半），
     *   每少 1 克油减 9 千卡，再按剩下的热量重算蛋白 / 碳水 / 脂肪供能比。
     * - 盐：钠 2 级及以上时，盐、酱油、酱料减量后钠降一级。
     */
    fun lite(dish: Dish): Lite {
        val fatG = dish.kcal * dish.f / 900.0
        val pG = dish.kcal * dish.p / 400.0
        val cut = oilCutGrams(dish)
        val nk = (dish.kcal - cut * 9).roundToInt().coerceAtLeast(1)
        var np = if (cut > 0.5) (pG * 400 / nk).roundToInt().coerceIn(1, 98) else dish.p
        var nf = if (cut > 0.5) ((fatG - cut) * 900 / nk).roundToInt().coerceIn(1, 99) else dish.f
        var nc = 100 - np - nf
        if (nc < 0) {
            nf += nc
            nc = 0
        }
        val nNa = if (dish.sodium >= 2) dish.sodium - 1 else dish.sodium
        return Lite(nk, np, nc, nf, nNa, cut.roundToInt(), cut > 0.5 || nNa != dish.sodium)
    }

    private fun lowFatBy(pct: Int, kcal: Int): Boolean = pct <= 30 || fatGrams(kcal, pct) <= LOW_FAT_G

    /** 标准做法本身就低脂：脂肪供能比不高于 30%，或一份脂肪不超过 6 克 */
    fun isLowFatBase(dish: Dish): Boolean = lowFatBy(dish.f, dish.kcal)
    /** 少放油就能吃：标准做法偏油，油减半后能降到低脂线以内 */
    fun canLessOil(dish: Dish): Boolean = !isLowFatBase(dish) && lite(dish).let { lowFatBy(it.f, it.kcal) }
    /** 本身低钠：钠 1 级 */
    fun isLowSodiumBase(dish: Dish): Boolean = dish.sodium <= 1
    /** 少放盐就能吃：钠 2 级，盐和酱油减量后降为 1 级 */
    fun canLessSalt(dish: Dish): Boolean = dish.sodium == 2
    /** 一份不超过 250 千卡，且脂肪不超过 12 克（不然「低卡」会落在油很大的菜上） */
    fun isLowCal(dish: Dish): Boolean = lowCalBy(dish.kcal, dish.f) || lite(dish).let { lowCalBy(it.kcal, it.f) }
    private fun lowCalBy(kcal: Int, fPct: Int): Boolean = kcal in 1..250 && fatGrams(kcal, fPct) <= 12

    /** 蛋白质供能比不低于 25%，且脂肪不超过 20 克（含少油版） */
    fun isHighProtein(dish: Dish): Boolean =
        highProteinBy(dish.p, dish.f, dish.kcal) || lite(dish).let { highProteinBy(it.p, it.f, it.kcal) }
    private fun highProteinBy(p: Int, fPct: Int, kcal: Int): Boolean = p >= 25 && fatGrams(kcal, fPct) <= 20
    /** 膳食纤维等级在 2 级及以上 */
    fun isHighFiber(dish: Dish): Boolean = dish.fiber >= 2

    fun passesHealth(dish: Dish, tag: String): Boolean = when (tag) {
        // 筛选只收标准做法本身就达标的菜；「少油可做」「少盐可做」只在详情页里另行标注
        "lowfat" -> isLowFatBase(dish)
        "lowsodium" -> isLowSodiumBase(dish)
        "lowcal" -> isLowCal(dish)
        "highprotein" -> isHighProtein(dish)
        "highfiber" -> isHighFiber(dish)
        "cut" -> dish.scenes[Scenes.CUT]?.grade == "A"
        "gain" -> dish.scenes[Scenes.GAIN]?.grade == "A"
        else -> true
    }

    fun passesHealth(dish: Dish, tags: Set<String>): Boolean = tags.all { passesHealth(dish, it) }

    /** 标准版的菜品卡片标签（最多取两个） */
    fun healthTags(dish: Dish): List<String> = buildList {
        if (isLowFatBase(dish)) add("低脂")
        if (isLowSodiumBase(dish)) add("低钠")
        if (canLessOil(dish)) add("少油可做")
        if (canLessSalt(dish)) add("少盐可做")
        if (isLowCal(dish)) add("低卡")
        if (isHighProtein(dish)) add("高蛋白")
        if (dish.fiber >= 2) add("高纤维")
    }

    /** 按给定数值出标签（详情页「实际吃到」口径用） */
    fun tagsOf(p: Int, fPct: Int, kcal: Int, naLevel: Int, fiber: Int): List<String> = buildList {
        if (lowFatBy(fPct, kcal)) add("低脂")
        if (naLevel <= 1) add("低钠")
        if (lowCalBy(kcal, fPct)) add("低卡")
        if (highProteinBy(p, fPct, kcal)) add("高蛋白")
        if (fiber >= 2) add("高纤维")
    }

    /** 少油少盐版的卡片标签（按估算后的数值判断） */
    fun liteTags(dish: Dish): List<String> {
        val l = lite(dish)
        return buildList {
            if (lowFatBy(l.f, l.kcal)) add("低脂")
            if (l.sodium <= 1) add("低钠")
            if (lowCalBy(l.kcal, l.f)) add("低卡")
            if (highProteinBy(l.p, l.f, l.kcal)) add("高蛋白")
            if (dish.fiber >= 2) add("高纤维")
        }
    }

    private fun fmtG(v: Double): String {
        if (kotlin.math.abs(v - v.roundToInt()) < 0.05) return v.roundToInt().toString()
        return String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
    }

    /** 勺数取整到 1/4 勺，方便照着放 */
    private fun quarter(v: Double): Double = (v * 4).roundToInt() / 4.0

    /** 详情页「少油少盐版」里列出的具体改法 */
    fun liteTips(dish: Dish): List<String> {
        val l = lite(dish)
        val cut = oilCutGrams(dish)
        val out = mutableListOf<String>()
        if (cut > 0.5) {
            val amt = dish.season.firstOrNull { it.id == "you" }?.amt
            val g = oilGrams(amt)
            val saved = "少约 ${l.oilCutG} 克油、${l.oilCutG * 9} 千卡"
            out += when {
                amt != null && amt.contains("大勺") && g != null ->
                    "少油：食用油 ${fmtG(g / 12.0)} 大勺 → ${fmtG(quarter((g - l.oilCutG) / 12.0))} 大勺（$saved）"
                amt != null && amt.contains("小勺") && g != null ->
                    "少油：食用油 ${fmtG(g / 4.0)} 小勺 → ${fmtG(quarter((g - l.oilCutG) / 4.0))} 小勺（$saved）"
                amt != null && amt.contains("克") ->
                    "少油：改用空气炸锅或少油半煎（$saved）"
                amt == null && dish.season.any { it.id in OIL_IDS } ->
                    "少油：香油、辣椒油等油类调料减半，出锅不淋明油（$saved）"
                else -> "少油：用油减半、出锅不淋明油（$saved）"
            }
        }
        if (l.sodium != dish.sodium) {
            out += "少盐：盐、酱油、酱料各减三成，钠 ${dish.sodium} 级 → ${l.sodium} 级；用醋、葱姜蒜、花椒提味"
        }
        if (out.isEmpty()) out += "这道菜本身就清淡，按正常做法就行"
        return out
    }

    /** 菜系 / 时间 / 健康标签筛选。cuisine 传 "all" 表示全部 */
    fun passesFilter(dish: Dish, cuisine: String, timeFilter: String, health: Set<String> = emptySet()): Boolean {
        if (cuisine != "all" && dish.cuisine != cuisine) return false
        if (dish.time > timeLimit(timeFilter)) return false
        return passesHealth(dish, health)
    }

    fun timeLimit(filter: String): Int = when (filter) {
        "15" -> 15
        "30" -> 30
        "60" -> 60
        else -> 9999
    }

    /** 有这台设备，或者手里凑得出替代组合 */
    fun hasGear(id: String, gears: Set<String>): Boolean =
        id in gears || Gears.ALT[id]?.any { alt -> alt.all { it in gears } } == true

    fun evaluate(dish: Dish, pantry: Set<String>, seasons: Set<String>, gears: Set<String>): Match {
        val missGearIds = dish.gear.filter { !hasGear(it, gears) }
        return Match(
            dish = dish,
            missIng = dish.ing.filter { it.id !in pantry },
            missSeason = dish.season.filter { it.id !in seasons },
            missGear = missGearIds.map { Gears.name(it) + Gears.altHint(it) },
            missGearIds = missGearIds
        )
    }

    /** 按「能做 → 差一两样 → 其余」排好序 */
    fun evaluateAll(
        dishes: List<Dish>,
        pantry: Set<String>,
        seasons: Set<String>,
        gears: Set<String>
    ): List<Match> {
        val all = dishes.map { evaluate(it, pantry, seasons, gears) }
        val (ready, rest) = all.partition { it.ready }
        val (near, others) = rest.partition { it.near }
        val sortedOthers = others.sortedWith(
            compareBy<Match> { it.missGear.size }
                .thenBy { it.missIng.size }
        )
        return ready + near + sortedOthers
    }

    /** 「我有什么」下方三档：现在能做 / 差一两样 / 再买几样也值得做 / 有食材缺设备 */
    data class Buckets(
        val ready: List<Match>,
        val near: List<Match>,
        val far: List<Match>,
        val noGear: List<Match> = emptyList()
    )

    /**
     * 按三档分好组，并让「含 lastIng 的菜」排在最前——
     * 勾了西冷牛排，「黑椒牛排 · 差 罗勒、黄油」就该立刻冒头，而不是沉在两百道菜里。
     * noGear 是「食材基本齐（缺 0~2 样）、只差一台设备」的菜，默认不显示，由界面开关决定。
     */
    fun buckets(
        dishes: List<Dish>,
        pantry: Set<String>,
        seasons: Set<String>,
        gears: Set<String>,
        lastIng: String = ""
    ): Buckets {
        val all = evaluateAll(dishes, pantry, seasons, gears)
        // 先「含刚勾的食材」，再按缺口少的；同档内缺口一样时保持原顺序
        fun key(m: Match): Int =
            if (lastIng.isNotBlank() && m.dish.ing.any { it.id == lastIng }) m.missIng.size
            else 100 + m.missIng.size
        return Buckets(
            ready = all.filter { it.ready }.sortedBy { key(it) },
            near = all.filter { it.near }.sortedBy { key(it) },
            far = all.filter {
                !it.ready && !it.near && it.missGear.isEmpty() && it.missIng.size in 3..5
            }.sortedBy { key(it) },
            noGear = all.filter {
                it.missGear.isNotEmpty() && it.missIng.size <= 2
            }.sortedWith(
                compareBy<Match> { if (lastIng.isNotBlank() && it.dish.ing.any { i -> i.id == lastIng }) 0 else 1 }
                    .thenBy { it.missIng.size }
                    .thenBy { it.missGear.size }
            )
        )
    }

    /**
     * 做完一道菜后按营养均衡推荐搭配：
     * - 这道蛋白不够 → 补一道高蛋白低脂的；
     * - 这道偏油/偏咸/热量高 → 配一道清淡低脂高纤维的；
     * - 还不够两道 → 再补一道低脂高纤维的素菜。
     */
    fun companions(dish: Dish, all: List<Dish>): List<Dish> {
        val pG = proteinGrams(dish.kcal, dish.p)
        val fG = fatGrams(dish.kcal, dish.f)
        val pool = all.filter { it.id != dish.id && it.scenes[Scenes.DAILY]?.grade == "A" }
        val out = LinkedHashSet<Dish>()
        if (pG < 22) {
            pool.filter { isHighProtein(it) && isLowFatBase(it) }.minByOrNull { it.time }?.let { out += it }
        }
        if (fG > 15 || dish.sodium >= 2 || dish.kcal > 500) {
            pool.filter { isLowFatBase(it) && it.sodium <= 1 && (it.fiber >= 2 || it.time <= 15) }
                .sortedBy { it.kcal }.firstOrNull()?.let { out += it }
        }
        if (out.size < 2) {
            pool.filter { isLowFatBase(it) && it.sodium <= 1 && it.fiber >= 2 }
                .sortedBy { it.time }.forEach { if (out.size < 2) out += it }
        }
        return out.take(2)
    }

    /** 为什么推荐这道来搭 */
    fun companionReason(dish: Dish, c: Dish): String = when {
        proteinGrams(dish.kcal, dish.p) < 22 && isHighProtein(c) -> "补蛋白"
        (fatGrams(dish.kcal, dish.f) > 15 || dish.sodium >= 2 || dish.kcal > 500) && isLowFatBase(c) && c.sodium <= 1 -> "清淡解腻"
        else -> "补蔬菜纤维"
    }

    /**
     * 计时剩余秒数：按「结束时刻 - 当前时刻」算，而不是每秒自减，
     * 这样切后台、锁屏、进程被回收都不会停表或丢时间。
     */
    fun remainSec(endAt: Long, now: Long = System.currentTimeMillis()): Int =
        kotlin.math.ceil((endAt - now) / 1000.0).toInt().coerceAtLeast(0)

    /** 倒计时显示：>=60 秒显示 m:ss，否则显示「n 秒」 */
    fun formatTime(sec: Int): String {
        val s = sec.coerceAtLeast(0)
        return if (s >= 60) "${s / 60}:${(s % 60).toString().padStart(2, '0')}" else "$s 秒"
    }

    fun cuisineName(dish: Dish): String = SeedData.cuisineOf(dish.cuisine).name
}
