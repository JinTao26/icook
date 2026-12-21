package com.jintao.icook.data

/**
 * 可选加料：能从这道菜的「锅里 / 盘里」直接加进去的配料。
 *
 * 只收成熟搭配——番茄炒蛋加虾仁、豆腐加肉末、炖肉加土豆、汤里卧个蛋，
 * 不做「主食配菜」那种硬塞（比如往一盘炒菜里加米饭），也不推需要另起一锅的料。
 */
data class Extra(
    val id: String,
    val name: String,
    /** 一份的量 */
    val amt: String,
    /** 一份的克重，用来折算每 100 克 */
    val gram: Int,
    val kcal: Int,
    val proteinG: Double,
    val carbG: Double,
    val fatG: Double,
    val naMg: Int,
    val fiberG: Double,
    /** 菜里已经有这几样食材就不再推荐 */
    val skipIf: List<String>
)

object Extras {

    val ALL: List<Extra> = listOf(
        Extra("e_egg", "鸡蛋", "1 个", 50, 72, 6.3, 0.4, 4.8, 71, 0.0, listOf("jidan")),
        Extra("e_shrimp", "虾仁", "50 克", 50, 44, 9.3, 0.5, 0.4, 75, 0.0, listOf("xianren", "jixia", "hexia")),
        Extra("e_tofu", "嫩豆腐", "100 克", 100, 57, 5.7, 2.4, 3.0, 4, 0.4, listOf("doufu", "lao_doufu", "dougan")),
        Extra("e_porkmince", "肉末", "50 克", 50, 100, 9.0, 0.0, 6.5, 30, 0.0, listOf("roumo", "niurou")),
        Extra("e_mushroom", "香菇", "3 朵 50 克", 50, 13, 1.1, 2.6, 0.2, 2, 1.8, listOf("xianggu", "xianggu_gan")),
        Extra("e_fungus", "木耳", "一小把 50 克", 50, 13, 0.8, 3.0, 0.1, 5, 2.6, listOf("muer")),
        Extra("e_vermicelli", "粉丝", "一小把 30 克", 30, 108, 0.2, 25.0, 0.1, 3, 0.2, emptyList()),
        Extra("e_peanut", "花生米", "20 克", 20, 113, 5.0, 3.2, 9.6, 1, 1.5, emptyList()),
        Extra("e_cilantro", "香菜", "一小把 10 克", 10, 3, 0.2, 0.4, 0.1, 5, 0.3, listOf("xiangcai")),
        Extra("e_cucumber", "黄瓜", "半根 100 克", 100, 16, 0.8, 2.9, 0.2, 5, 0.5, listOf("huanggua", "huangguo")),
        Extra("e_greens", "小青菜", "100 克", 100, 15, 1.5, 2.7, 0.3, 74, 1.1, emptyList()),
        Extra("e_tomato", "番茄", "1 个 150 克", 150, 27, 1.4, 5.4, 0.3, 8, 0.8, listOf("fanqie")),
        Extra("e_chives", "韭菜", "50 克", 50, 13, 1.2, 2.2, 0.2, 4, 0.7, listOf("jiucai")),
        Extra("e_potato", "土豆", "1 个 150 克", 150, 116, 3.0, 25.8, 0.2, 5, 1.1, listOf("tudou")),
        Extra("e_onion", "洋葱", "半个 100 克", 100, 40, 1.1, 9.0, 0.1, 4, 1.7, listOf("yangcong")),
        Extra("e_pepper", "青椒", "1 个 80 克", 80, 18, 0.8, 4.3, 0.2, 2, 1.1, listOf("qingjiao", "jianjiao")),
        Extra("e_fuzhu", "腐竹", "泡发 50 克", 50, 77, 7.4, 2.3, 4.0, 13, 0.4, listOf("fuzhu")),
        Extra("e_sprout", "黄豆芽", "100 克", 100, 47, 4.5, 4.5, 1.6, 7, 1.5, listOf("huanggua_ya")),
        Extra("e_scallion", "小葱", "2 根 20 克", 20, 6, 0.4, 0.9, 0.1, 3, 0.3, listOf("xiaocong", "dacong")),
        Extra("e_huluobo", "胡萝卜", "半根 100 克", 100, 39, 1.0, 8.8, 0.2, 71, 2.8, listOf("huluobo")),
        Extra("e_jinzhengu", "金针菇", "一把 100 克", 100, 32, 2.4, 6.0, 0.4, 4, 2.7, listOf("jinzhengu")),
        Extra("e_maodou", "毛豆", "50 克", 50, 66, 6.5, 5.0, 2.5, 2, 2.0, listOf("maodou")),
        Extra("e_huanghuacai", "黄花菜", "泡发 50 克", 50, 50, 1.5, 8.0, 0.2, 10, 2.0, emptyList()),
        Extra("e_qingsuan", "青蒜苗", "2 根 50 克", 50, 22, 1.2, 4.5, 0.2, 4, 0.9, emptyList()),
        Extra("e_baiye", "百叶结", "100 克", 100, 200, 20.0, 4.0, 12.0, 20, 0.5, emptyList()),
        Extra("e_wosun", "莴笋", "1 根 150 克", 150, 23, 1.5, 4.2, 0.2, 55, 1.0, emptyList()),
        Extra("e_sun", "笋片", "100 克", 100, 40, 2.6, 6.0, 0.4, 5, 2.8, listOf("zhushun", "sunguan")),
        Extra("e_xiami", "虾米", "一小撮 10 克", 10, 20, 4.0, 0.3, 0.2, 500, 0.0, listOf("xiaren_gan")),
        Extra("e_donggua", "冬瓜", "200 克", 200, 24, 0.8, 5.0, 0.2, 3, 1.4, listOf("donggua")),
        Extra("e_yumi", "甜玉米", "半根 100 克", 100, 86, 3.3, 19.0, 1.2, 1, 2.9, listOf("yumi")),
        Extra("e_bailuobo", "白萝卜", "200 克", 200, 42, 1.8, 10.0, 0.2, 60, 2.0, listOf("bailuobo")),
        Extra("e_hongzao", "红枣", "3 颗 20 克", 20, 55, 0.6, 13.0, 0.1, 2, 1.2, listOf("hongzao")),
        Extra("e_bocai", "菠菜", "100 克", 100, 24, 2.6, 3.6, 0.3, 85, 1.7, listOf("bocai")),
        Extra("e_xilanhua", "西兰花", "100 克", 100, 36, 4.1, 4.3, 0.6, 33, 1.6, listOf("xilanhua")),
        Extra("e_yutou", "芋头", "100 克", 100, 81, 2.2, 18.0, 0.2, 33, 1.0, emptyList())
    )

    val BY_ID: Map<String, Extra> = ALL.associateBy { it.id }

    fun byId(id: String): Extra? = BY_ID[id]

    /** 菜型：决定推荐哪几样 */
    private const val SOUP = "soup"
    private const val COLD = "cold"
    private const val NOODLE = "noodle"
    private const val TOFU = "tofu"
    private const val EGG = "egg"
    private const val SEAFOOD = "seafood"
    private const val MEAT = "meat"
    private const val MEAT_BLOCK = "meat_block"
    private const val VEG = "veg"

    private val MEAT_IDS = setOf(
        "wuhua_rou", "liji_rou", "paigu", "zhuti", "roumo", "niunan", "niuliu", "niupai",
        "feiniu", "niurou", "yangtui", "zhengji", "jitui", "jichi", "jixiong", "yazi",
        "xian_rou", "huotui", "zhugan", "jizhen", "pidan", "xiandan", "yangza"
    )

    private val SEA_IDS = setOf(
        "luyu", "caoyu", "guiyu", "yutou", "daiyu", "jixia", "hexia", "xianren",
        "haili", "geli", "pangxie", "youyu", "shanyu", "sanwenyu", "huangyu"
    )

    private val STAPLE_IDS = setOf(
        "dami", "nuomi", "mianfen", "miantiao", "hefen", "mifen", "niangao", "mantou",
        "jiaozipi", "tusi", "yimian", "xiaomi", "fensi", "fentiao", "yumian"
    )

    private val TOFU_IDS = setOf("doufu", "lao_doufu", "dougan")

    /** 大块肉（红烧、炖、烤）：配土豆、腐竹、洋葱这种能一起焖的 */
    private val BLOCK_MEAT_IDS = setOf(
        "wuhua_rou", "paigu", "niunan", "zhuti", "zhengji", "yazi", "yangtui", "niupai"
    )

    private fun kindOf(dish: Dish): String {
        val name = dish.name
        val ids = dish.ing.map { it.id }.toSet()
        return when {
            name.contains("汤") || name.contains("羹") || name.contains("粥") -> SOUP
            ids.any { it in STAPLE_IDS } -> NOODLE
            name.contains("拌") || name.contains("沙拉") -> COLD
            ids.any { it in TOFU_IDS } -> TOFU
            // 蛋要做主料才算蛋菜：酸菜鱼只用蛋清上浆、蒸肉饼里卧个蛋，都还是鱼和肉
            name.contains("蛋") -> EGG
            ids.any { it in SEA_IDS } -> SEAFOOD
            ids.any { it in BLOCK_MEAT_IDS } -> MEAT_BLOCK
            ids.any { it in MEAT_IDS } -> MEAT
            else -> VEG
        }
    }

    /** 各菜型的成熟加料，按优先级排 */
    private val BY_KIND: Map<String, List<String>> = mapOf(
        // 汤：卧蛋、下豆腐、加粉丝、丢把青菜
        SOUP to listOf("e_egg", "e_tofu", "e_vermicelli", "e_greens"),
        // 凉拌：花生米、香菜、黄瓜丝
        COLD to listOf("e_peanut", "e_cilantro", "e_cucumber", "e_fungus"),
        // 面、粉、炒饭：加蛋、加青菜、加虾仁、加豆芽
        NOODLE to listOf("e_egg", "e_greens", "e_shrimp", "e_sprout"),
        // 豆腐：肉末、虾仁、香菇、青菜
        TOFU to listOf("e_porkmince", "e_shrimp", "e_mushroom", "e_greens"),
        // 蛋类：虾仁滑蛋、番茄炒蛋、韭菜炒蛋
        EGG to listOf("e_shrimp", "e_tomato", "e_chives", "e_scallion"),
        // 鱼虾：豆腐、粉丝、青菜、香菇
        SEAFOOD to listOf("e_tofu", "e_greens", "e_mushroom", "e_vermicelli"),
        // 肉片、肉丝：青椒、洋葱、木耳、腐竹
        MEAT to listOf("e_pepper", "e_onion", "e_fungus", "e_fuzhu", "e_potato"),
        // 大块肉：土豆、腐竹、洋葱能一起焖
        MEAT_BLOCK to listOf("e_potato", "e_fuzhu", "e_onion", "e_fungus"),
        // 素炒：木耳、香菇、虾仁、鸡蛋
        VEG to listOf("e_fungus", "e_mushroom", "e_shrimp", "e_egg")
    )

    /**
     * 这道菜适合加什么：按菜型给 3 样，菜里已有的不重复推荐，
     * 也不会出现米饭、红薯这种配着吃的主食。
     */
    fun suggest(dish: Dish, max: Int = 3): List<Extra> {
        val own = dish.ing.map { it.id }.toSet()
        // 优先用逐道菜写好的做法（网上有出处的经典搭配），没有配对的才退回菜型
        val ids = Pairings.BY_DISH[dish.id] ?: BY_KIND[kindOf(dish)] ?: BY_KIND.getValue(VEG)
        return ids.mapNotNull { byId(it) }
            .filter { e -> e.skipIf.none { it in own } }
            .take(max)
    }
}
