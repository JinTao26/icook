package com.jintao.icook.data

/**
 * 一道菜和「你家现有」的对照结果。
 * 缺的东西分三类：主料、调料、厨具。厨具没有是真做不了，调料没有只是味道差一点。
 */
data class Match(
    val dish: Dish,
    val missingIng: List<Amount>,
    val missingSeason: List<Amount>,
    val lackGear: List<String>
) {
    /** 别名，方便测试与调用方读 */
    val missIng: List<Amount> get() = missingIng

    val ready: Boolean get() = missingIng.isEmpty() && missingSeason.isEmpty() && lackGear.isEmpty()

    /** 只差一样东西，值得单独推荐 */
    val near: Boolean get() = !ready && lackGear.isEmpty() && (missingIng.size + missingSeason.size) == 1

    val summary: String
        get() = when {
            ready -> "现在就能做"
            lackGear.isNotEmpty() && missingIng.isEmpty() -> "缺${lackGear.first()}"
            near -> "差一样：${(missingIng + missingSeason).first().name}"
            else -> "缺 ${missingIng.size + missingSeason.size} 样"
        }
}

object Logic {

    /** 秒 → 1:05 这种 */
    fun formatTime(sec: Int): String {
        val s = if (sec < 0) 0 else sec
        return if (s < 60) "$s 秒" else "%d:%02d".format(s / 60, s % 60)
    }

    /** 单独比一道菜 */
    fun evaluate(dish: Dish, pantry: Set<String>, season: Set<String>, gears: Set<String>): Match =
        matches(listOf(dish), pantry, season, gears).first()

    /** 菜系与时间的粗筛 */
    fun passesFilter(dish: Dish, cuisine: String?, timeFilter: Int): Boolean {
        if (cuisine != null && dish.cuisine != cuisine) return false
        if (timeFilter > 0 && dish.time > timeFilter) return false
        return true
    }

    /** 用家里的食材/调料/厨具逐道比对 */
    fun matches(
        dishes: List<Dish>,
        pantry: Set<String>,
        season: Set<String>,
        gears: Set<String>
    ): List<Match> = dishes.map { d ->
        Match(
            dish = d,
            missingIng = d.ing.filter { it.id !in pantry },
            missingSeason = d.season.filter { it.id !in season },
            lackGear = d.gear.filter { it !in gears }.map { Gears.name(it) }
        )
    }
}
