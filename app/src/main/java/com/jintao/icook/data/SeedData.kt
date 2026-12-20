package com.jintao.icook.data

/**
 * 全 App 唯一的内容入口。加菜只需在 Dishes1/2/3 里加一条。
 */
object SeedData {
    val CUISINES: List<Cuisine> = Cuisines.ALL
    val DISHES: List<Dish> = Dishes1.LIST + Dishes2.LIST + Dishes3.LIST
    val PRINCIPLES: List<Principle> = Principles.ALL
    val PANTRY: List<PantryItem> = Pantry.ITEMS
    val SEASONINGS: List<Seasoning> = Seasonings.ITEMS
    val GEARS: List<Gear> = Gears.ITEMS

    const val VERSION_NAME = "0.2.1"
    const val REPO = "JinTao26/icook"

    val DISH_BY_ID: Map<String, Dish> = DISHES.associateBy { it.id }
    val PRINCIPLE_BY_ID: Map<String, Principle> = PRINCIPLES.associateBy { it.id }

    fun dishOf(id: String): Dish? = DISH_BY_ID[id]
    fun cuisineOf(id: String): Cuisine = Cuisines.of(id)
    fun principleOf(id: String): Principle? = PRINCIPLE_BY_ID[id]

    fun dishesOf(cuisineId: String): List<Dish> = DISHES.filter { it.cuisine == cuisineId }
    fun principlesOf(cat: String): List<Principle> = PRINCIPLES.filter { it.cat == cat }

    /** 默认「家里有」的东西：常备调料 + 常用厨具 */
    val DEFAULT_SEASONINGS: Set<String> = SEASONINGS.filter { it.core }.map { it.id }.toSet()
    val DEFAULT_GEARS: Set<String> = GEARS.filter { it.core }.map { it.id }.toSet()
}
