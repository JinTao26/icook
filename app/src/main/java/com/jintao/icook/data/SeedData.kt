package com.jintao.icook.data

/**
 * 全 App 唯一的内容入口。
 * 内置 54 道在 Dishes1/2/3（拆包即用、断网可做），线上菜谱同步后合并进来，同名 id 线上优先。
 */
object SeedData {

    const val VERSION_NAME = "0.3.33"
    const val REPO = "JinTao26/icook"

    /** 随包发布的基础菜谱 */
    val BASE_DISHES: List<Dish> = Dishes1.LIST + Dishes2.LIST + Dishes3.LIST

    private val baseById: Map<String, Dish> = BASE_DISHES.associateBy { it.id }

    /** 当前可用的全部菜谱：内置 + 线上，线上同名覆盖 */
    var DISHES: List<Dish> = BASE_DISHES

    /** 每道菜的成品总重（克）与总钠（毫克），键是菜 id */
    var PER100: Map<String, Pair<Int, Int>> = emptyMap()
    fun per100Of(id: String): Pair<Int, Int>? = PER100[id]

    var DISH_BY_ID: Map<String, Dish> = baseById
        private set

    /** 线上独有（本地没有）的菜谱数量 */
    var REMOTE_ONLY: Int = 0
        private set

    var CONTENT_VERSION: String = ""
        private set

    /** 菜谱 id → 线上图片路径（content/photos.json） */
    var PHOTO_MAP: Map<String, String> = emptyMap()
        private set

    fun applyPhotos(map: Map<String, String>) {
        PHOTO_MAP = map
    }

    /** 这道菜该用哪张图：随包自带的图最稳（离线也能看）；没有才查线上图库 */
    fun photoOf(dish: Dish): String? = dish.photo ?: if (dish.res != null) null else PHOTO_MAP[dish.id]

    /** 合并一份线上菜谱；传空列表等于回到「只有内置」 */
    fun applyRemote(dishes: List<Dish>, version: String = "") {
        val merged = LinkedHashMap<String, Dish>(BASE_DISHES.size + dishes.size)
        BASE_DISHES.forEach { merged[it.id] = it }
        dishes.forEach { merged[it.id] = it }
        DISHES = merged.values.toList()
        DISH_BY_ID = merged
        REMOTE_ONLY = dishes.count { it.id !in baseById }
        CONTENT_VERSION = version
    }

    val CUISINES: List<Cuisine> = Cuisines.ALL
    val PRINCIPLES: List<Principle> = Principles.ALL
    val PANTRY: List<PantryItem> = Pantry.ITEMS
    val SEASONINGS: List<Seasoning> = Seasonings.ITEMS
    val GEARS: List<Gear> = Gears.ITEMS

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
