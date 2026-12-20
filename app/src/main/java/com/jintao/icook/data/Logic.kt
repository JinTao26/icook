package com.jintao.icook.data

/** 一道菜对「我有什么」的匹配结果 */
data class Match(
    val dish: Dish,
    /** 还缺的食材 */
    val missIng: List<Amount>,
    /** 还缺的调料（不挡做，只影响味道） */
    val missSeason: List<Amount>,
    /** 还缺的设备或道具 */
    val missGear: List<String>
) {
    /** 食材和设备都齐，现在就能做 */
    val ready: Boolean get() = missIng.isEmpty() && missGear.isEmpty()

    /** 只差一样食材，顺路买一下就能做 */
    val near: Boolean get() = missGear.isEmpty() && missIng.size == 1

    val summary: String
        get() = when {
            missGear.isNotEmpty() -> "缺设备：${missGear.joinToString("、")}"
            missIng.isEmpty() && missSeason.isNotEmpty() -> "差调料：${missSeason.joinToString("、") { it.name }}"
            missIng.isEmpty() -> "材料齐全，现在就能做"
            else -> "还差：${missIng.joinToString("、") { it.name }}"
        }
}

object Logic {

    /** 菜系 / 时间筛选。cuisine 传 "all" 表示全部 */
    fun passesFilter(dish: Dish, cuisine: String, timeFilter: String): Boolean {
        if (cuisine != "all" && dish.cuisine != cuisine) return false
        return dish.time <= timeLimit(timeFilter)
    }

    fun timeLimit(filter: String): Int = when (filter) {
        "15" -> 15
        "30" -> 30
        "60" -> 60
        else -> 9999
    }

    fun evaluate(dish: Dish, pantry: Set<String>, seasons: Set<String>, gears: Set<String>): Match =
        Match(
            dish = dish,
            missIng = dish.ing.filter { it.id !in pantry },
            missSeason = dish.season.filter { it.id !in seasons },
            missGear = dish.gear.filter { it !in gears }.map { Gears.name(it) }
        )

    /** 按「能做 → 差 1 样 → 其余」排好序 */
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

    /** 倒计时显示：>=60 秒显示 m:ss，否则显示「n 秒」 */
    fun formatTime(sec: Int): String {
        val s = sec.coerceAtLeast(0)
        return if (s >= 60) "${s / 60}:${(s % 60).toString().padStart(2, '0')}" else "$s 秒"
    }

    fun cuisineName(dish: Dish): String = SeedData.cuisineOf(dish.cuisine).name
}
