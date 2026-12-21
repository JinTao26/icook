package com.jintao.icook.data

import kotlin.math.roundToInt

/**
 * 「实际吃到」的营养估算。
 *
 * 配料表算的是「往锅里放了多少」，但中餐真正吃进嘴的没那么多：
 * 炸物的油大半留在锅里，炒菜盘底会剩一层油，红烧和炖菜的油盐跟着汤汁剩下不喝，
 * 汤类的浮油也常被撇掉。这里按做法给一个保留率，把留在锅底、盘底和汤汁里的部分扣掉，
 * 只算咽下去的那一份。
 */
data class Intake(
    /** 做法：炒 / 炸 / 煎 / 炖 / 汤 / 蒸煮 / 凉拌 */
    val cook: String,
    val kcal: Int,
    val p: Int,
    val c: Int,
    val f: Int,
    val proteinG: Double,
    val carbG: Double,
    val fatG: Double,
    /** 实际吃进的钠（毫克） */
    val naMg: Int,
    /** 配方里的油（克） */
    val oilG: Double,
    /** 留在锅里、盘底和汤汁里没吃到的油（克） */
    val oilLeftG: Double,
    /** 跟着汤汁剩下的钠（毫克） */
    val naLeftMg: Int,
    /** 油吃进嘴的比例，0~1 */
    val oilKeep: Double,
    /** 钠吃进嘴的比例，0~1 */
    val naKeep: Double,
    /** 与配方相比少吃掉的热量 */
    val kcalSaved: Int,
    // 每 100 克（按实际吃到折算）
    val kcal100: Double,
    val p100: Double,
    val c100: Double,
    val f100: Double,
    val na100: Double
)

object Intakes {

    const val STIRFRY = "炒"
    const val FRY = "炸"
    const val PANFRY = "煎"
    const val BRAISE = "炖"
    const val SOUP = "汤"
    const val STEAM = "蒸煮"
    const val COLD = "凉拌"

    /** 各做法下油和盐真正被吃掉的比例（其余留在锅底、盘底、汤汁里） */
    private val OIL_KEEP = mapOf(
        FRY to 0.85,     // 整锅炸油本就按吸油量折算过，只再扣表面挂油
        PANFRY to 0.55,  // 煎完锅里还剩一层油
        STIRFRY to 0.70, // 家常炒菜盘底会剩油
        BRAISE to 0.60,  // 红烧、炖的油多在汤汁里，一般不喝汤
        SOUP to 0.45,    // 汤面浮油常被撇掉、碗底不喝
        STEAM to 0.85,   // 只有最后淋的那点油
        COLD to 0.95     // 凉拌汁全拌进菜里
    )

    private val NA_KEEP = mapOf(
        FRY to 0.80,
        PANFRY to 0.85,
        STIRFRY to 0.90,
        BRAISE to 0.75,
        SOUP to 0.70,
        STEAM to 0.85,
        COLD to 0.95
    )

    /** 配方没写具体油量时，按这个做法的常见用油估 */
    private val OIL_TYPICAL = mapOf(
        FRY to 25.0,
        PANFRY to 12.0,
        STIRFRY to 15.0,
        BRAISE to 12.0,
        SOUP to 8.0,
        STEAM to 6.0,
        COLD to 8.0
    )

    private val OIL_IDS = listOf("you", "xiangyou", "lajiaoyou", "zhimayou")

    /** 按菜名和步骤判断主要做法 */
    fun cookOf(dish: Dish): String {
        val name = dish.name
        val t = dish.steps.joinToString(" ") { it.t + " " + it.d }
        val oil = recipeOilG(dish)
        return when {
            name.contains("汤") || name.contains("羹") || name.contains("粥") ||
                t.contains("吊汤") || t.contains("熬汤") || t.contains("煮汤") -> SOUP
            name.contains("拌") || name.contains("沙拉") ||
                (t.contains("凉拌") && !t.contains("翻炒")) -> COLD
            t.contains("复炸") || t.contains("油炸") || t.contains("下锅炸") ||
                (t.contains("炸") && oil >= 60) -> FRY
            t.contains("煎") -> PANFRY
            t.contains("炖") || t.contains("焖") || t.contains("煨") ||
                name.contains("红烧") || t.contains("红烧") || t.contains("收汁") -> BRAISE
            t.contains("蒸") || t.contains("白灼") -> STEAM
            else -> STIRFRY
        }
    }

    /** 配方里写的油（克）。整锅炸油按吸油量折算过 */
    private fun recipeOilG(dish: Dish): Double {
        val gs = dish.season.filter { it.id in OIL_IDS }.mapNotNull { Logic.oilGrams(it.amt) }
        return if (gs.isEmpty()) 0.0 else gs.sum()
    }

    fun of(dish: Dish, extras: List<Extra> = emptyList()): Intake {
        val cook = cookOf(dish)
        val oilKeep = OIL_KEEP[cook] ?: 0.7
        val naKeep = NA_KEEP[cook] ?: 0.9

        val fatG = dish.kcal * dish.f / 900.0
        val pG = dish.kcal * dish.p / 400.0
        val cG = dish.kcal * dish.c / 400.0

        val oil = recipeOilG(dish).let { if (it > 0) it else OIL_TYPICAL[cook] ?: 15.0 }
        // 扣掉的油要保守：不超过总脂肪的一半，也不超过整份热量的 22%（一道菜本就没几克油时不扣）
        val cap = minOf(fatG * 0.5, dish.kcal * 0.22 / 9)
        val oilLeft = if (fatG < 4.0) 0.0 else (oil * (1 - oilKeep)).coerceAtMost(cap)
        val fat = (fatG - oilLeft).coerceAtLeast(fatG * 0.2)
        val kcal = (dish.kcal - oilLeft * 9).roundToInt().coerceAtLeast(1)

        val per = SeedData.per100Of(dish.id)
        val baseWeight = per?.first ?: 0
        val naRaw = per?.second ?: 0
        val na = (naRaw * naKeep).roundToInt()
        val naLeft = naRaw - na

        // 自己加的那几样是全吃掉的，不折油
        val addGram = extras.sumOf { it.gram }
        val addKcal = extras.sumOf { it.kcal }
        val addNa = extras.sumOf { it.naMg }
        val weight = if (baseWeight > 0) baseWeight + addGram else 0
        val totalKcal = kcal + addKcal
        val pGt = pG + extras.sumOf { it.proteinG }
        val cGt = cG + extras.sumOf { it.carbG }
        val fatT = fat + extras.sumOf { it.fatG }
        val naT = na + addNa

        val np = (pGt * 400 / totalKcal).roundToInt().coerceIn(0, 100)
        val nf = (fatT * 900 / totalKcal).roundToInt().coerceIn(0, 100)
        val nc = (100 - np - nf).coerceAtLeast(0)

        return Intake(
            cook = cook,
            kcal = totalKcal,
            p = np,
            c = nc,
            f = nf,
            proteinG = pGt,
            carbG = cGt,
            fatG = fatT,
            naMg = naT,
            oilG = oil,
            oilLeftG = oilLeft,
            naLeftMg = naLeft,
            oilKeep = oilKeep,
            naKeep = naKeep,
            kcalSaved = dish.kcal - kcal,
            kcal100 = if (weight > 0) totalKcal * 100.0 / weight else 0.0,
            p100 = if (weight > 0) pGt * 100 / weight else 0.0,
            c100 = if (weight > 0) cGt * 100 / weight else 0.0,
            f100 = if (weight > 0) fatT * 100 / weight else 0.0,
            na100 = if (weight > 0) naT * 100.0 / weight else 0.0
        )
    }
}
