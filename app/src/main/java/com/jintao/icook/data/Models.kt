package com.jintao.icook.data

import androidx.annotation.DrawableRes

/** 菜系 */
data class Cuisine(
    val id: String,
    val name: String,
    val region: String,
    /** 一句话特征，比如「麻辣鲜香」 */
    val motto: String,
    val desc: String,
    /** 封面主色（0xAARRGGBB） */
    val color: Long
)

/** 食材库的一项 */
data class PantryItem(val id: String, val name: String, val cat: String)

/** 调料。core = 大多数家里常备，默认算「有」 */
data class Seasoning(val id: String, val name: String, val core: Boolean)

/** 设备与道具。core = 一般厨房都有 */
data class Gear(val id: String, val name: String, val cat: String, val core: Boolean)

/** 菜谱里的一项用料（食材或调料） */
data class Amount(val id: String, val name: String, val amt: String)

/** 厨房原理词条：为什么会这样 */
data class Principle(
    val id: String,
    val cat: String,
    val title: String,
    val sub: String,
    val body: String,
    val foot: String
)

/** 某个场景下的健康推荐度：grade 取 A/B/C/D */
data class Scene(val grade: String, val label: String, val text: String)

data class Step(
    val t: String,
    val d: String,
    /** 判断标准：怎么知道这一步做到了 */
    val tip: String? = null,
    /** 建议计时，单位秒 */
    val timer: Int? = null,
    /** 挂一个原理词条 id */
    val term: String? = null
)

data class Story(val title: String, val sub: String, val body: String)

data class Dish(
    val id: String,
    val name: String,
    /** 有实拍图就用图，没有就用排版封面 */
    @DrawableRes val res: Int?,
    val cuisine: String,
    val time: Int,
    val active: Int,
    val diff: String,
    val wash: String,
    val ing: List<Amount>,
    val season: List<Amount>,
    val gear: List<String>,
    val kcal: Int,
    /** 三大营养素供能比，和必须为 100 */
    val p: Int,
    val c: Int,
    val f: Int,
    /** 钠 / 膳食纤维等级：1 低、2 中、3 高 */
    val sodium: Int,
    val fiber: Int,
    val scenes: Map<String, Scene>,
    val story: Story,
    /** 这道菜挂的原理（厨房原理 / 菜系）id */
    val principles: List<String>,
    val steps: List<Step>,
    /** 线上菜谱的图片地址，相对于 content/ 目录；内置菜为 null，用 res */
    val photo: String? = null
)

/** 场景 key */
object Scenes {
    const val DAILY = "daily"
    const val CUT = "cut"
    const val GAIN = "gain"
    val order = listOf(DAILY to "日常均衡", CUT to "减脂期", GAIN to "增肌补能")
}

/** 等级对应的直白建议，界面不显示 A/B/C/D 字母 */
fun gradeAdvice(grade: String): String = when (grade) {
    "A" -> "放心吃"
    "B" -> "别过量"
    "C" -> "解馋用"
    else -> "尽量少"
}

fun labelOfGrade(grade: String): String = when (grade) {
    "A" -> "推荐"
    "B" -> "适量"
    "C" -> "偶尔"
    else -> "解馋"
}
