package com.jintao.icook.data

/**
 * 可选加料：菜谱本身是「刚好够味」的量，想多补点蛋白、多吃口菜或加个主食时，
 * 可以从这里点选。加了以后营养会按实际加进去的份量重算。
 */
data class Extra(
    val id: String,
    val name: String,
    /** 一份的量，比如「1 个」「100 克」 */
    val amt: String,
    /** 一份的克重，用来折算每 100 克 */
    val gram: Int,
    val kcal: Int,
    val proteinG: Double,
    val carbG: Double,
    val fatG: Double,
    val naMg: Int,
    val fiberG: Double,
    /** protein / veg / staple，决定推荐给哪种菜 */
    val kind: String
)

object Extras {

    const val PROTEIN = "protein"
    const val VEG = "veg"
    const val STAPLE = "staple"

    val ALL: List<Extra> = listOf(
        Extra("e_egg", "鸡蛋", "1 个", 50, 72, 6.3, 0.4, 4.8, 71, 0.0, PROTEIN),
        Extra("e_chicken", "鸡胸肉", "100 克", 100, 133, 24.6, 0.6, 2.5, 45, 0.0, PROTEIN),
        Extra("e_shrimp", "虾仁", "100 克", 100, 87, 18.6, 1.0, 0.8, 150, 0.0, PROTEIN),
        Extra("e_beef", "牛柳", "100 克", 100, 133, 21.3, 0.0, 4.9, 58, 0.0, PROTEIN),
        Extra("e_tofu", "北豆腐", "100 克", 100, 116, 12.2, 2.0, 6.5, 7, 0.5, PROTEIN),
        Extra("e_broccoli", "西兰花", "100 克", 100, 36, 4.1, 4.3, 0.6, 33, 1.6, VEG),
        Extra("e_lettuce", "生菜", "100 克", 100, 15, 1.3, 2.0, 0.3, 32, 1.3, VEG),
        Extra("e_rice", "米饭", "1 小碗 150 克", 150, 174, 3.9, 38.9, 0.5, 4, 0.5, STAPLE),
        Extra("e_noodle", "挂面", "100 克", 100, 110, 3.9, 22.0, 0.4, 60, 0.4, STAPLE),
        Extra("e_sweetpotato", "红薯", "1 个 150 克", 150, 129, 2.4, 30.2, 0.3, 83, 2.4, STAPLE)
    )

    val BY_ID: Map<String, Extra> = ALL.associateBy { it.id }

    fun byId(id: String): Extra? = BY_ID[id]

    /** 适合这道菜的可选项：蛋白不够先补蛋白，热量低就配主食，纤维少就加口菜 */
    fun suggest(dish: Dish, max: Int = 4): List<Extra> {
        val pG = dish.kcal * dish.p / 400.0
        val own = dish.ing.map { it.id }.toSet()
        val out = LinkedHashSet<Extra>()
        if (pG < 22) {
            listOf("e_egg", "e_chicken", "e_shrimp", "e_tofu").forEach { id ->
                if (out.size < 3) byId(id)?.let { out += it }
            }
        }
        if (dish.kcal < 320) {
            byId("e_rice")?.let { out += it }
            byId("e_sweetpotato")?.let { out += it }
        }
        if (dish.fiber < 2) {
            byId("e_broccoli")?.let { out += it }
            byId("e_lettuce")?.let { out += it }
        }
        if (out.isEmpty()) {
            byId("e_egg")?.let { out += it }
            byId("e_broccoli")?.let { out += it }
        }
        return out.filter { it.id !in own }.take(max)
    }
}
