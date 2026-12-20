package com.jintao.what2cook.data

/** 一道菜对「我有什么」的匹配结果 */
data class Match(
    val dish: Dish,
    /** 还缺的食材 */
    val missing: List<Amount>,
    /** 还缺的设备 */
    val lackEquip: List<String>
) {
    val equipOk: Boolean get() = lackEquip.isEmpty()

    /** 材料齐全，现在就能做 */
    val ready: Boolean get() = equipOk && missing.isEmpty()

    /** 设备齐、只差一样食材 */
    val near: Boolean get() = equipOk && missing.size == 1

    /** 给列表用的一句话 */
    val summary: String
        get() = when {
            !equipOk -> "还缺设备：${lackEquip.joinToString("、")}"
            missing.isEmpty() -> "材料齐全，现在就能做"
            else -> "还差：${missing.joinToString("、") { it.name }}"
        }
}

object Logic {

    /** 首页的菜系 / 时间筛选 */
    fun passesFilter(dish: Dish, cuisine: String, timeFilter: String): Boolean {
        if (cuisine != "全部" && dish.cuisine != cuisine) return false
        return when (timeFilter) {
            "15 分钟内" -> dish.time <= 15
            "30 分钟内" -> dish.time <= 30
            "1 小时内" -> dish.time <= 60
            else -> true
        }
    }

    /** 按「能做 → 差 1 样 → 其余（差得少的在前）」排好序 */
    fun evaluate(dishes: List<Dish>, pantry: Set<String>, equip: Set<String>): List<Match> {
        val all = dishes.map { d ->
            Match(
                dish = d,
                missing = d.ing.filter { it.id !in pantry },
                lackEquip = d.equip.filter { it !in equip }
            )
        }
        val (ready, rest) = all.partition { it.ready }
        val (near, others) = rest.partition { it.near }
        val sortedOthers = others.sortedWith(
            compareBy<Match> { !it.equipOk }
                .thenBy { if (it.equipOk) it.missing.size else Int.MAX_VALUE }
        )
        return ready + near + sortedOthers
    }

    /** 倒计时显示：>=60 秒显示 m:ss，否则显示「n 秒」 */
    fun formatTime(sec: Int): String {
        val s = sec.coerceAtLeast(0)
        return if (s >= 60) "${s / 60}:${(s % 60).toString().padStart(2, '0')}" else "$s 秒"
    }

    /** 词条被哪些菜用到 */
    fun dishesUsing(knowledgeId: String, dishes: List<Dish> = SeedData.DISHES): List<Dish> =
        dishes.filter { knowledgeId in it.learn }
}