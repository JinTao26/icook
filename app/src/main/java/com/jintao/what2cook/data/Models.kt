package com.jintao.what2cook.data

import androidx.annotation.DrawableRes

/** 食材（冰箱里可以勾选的东西） */
data class Ingredient(
    val id: String,
    val name: String,
    val em: String
)

/** 菜谱里的一项用料 */
data class Amount(
    val id: String,
    val name: String,
    val amt: String
)

/** 健康推荐度在某个场景下的评级：grade 取 A / B / C / D */
data class Scene(
    val grade: String,
    val label: String,
    val text: String
)

/** 做法步骤。timer 单位秒；term 指向 Knowledge.id */
data class Step(
    val t: String,
    val d: String,
    val tip: String? = null,
    val timer: Int? = null,
    val term: String? = null
)

/** 「这道菜的来历」小故事 */
data class Story(
    val title: String,
    val sub: String,
    val body: String
)

data class Dish(
    val id: String,
    val name: String,
    @DrawableRes val res: Int,
    val cuisine: String,
    val time: Int,
    val active: Int,
    val diff: String,
    val wash: String,
    val equip: List<String>,
    val ing: List<Amount>,
    val season: String,
    val kcal: Int,
    /** 三大营养素供能比，三者之和为 100 */
    val p: Int,
    val c: Int,
    val f: Int,
    /** 钠 / 膳食纤维 等级：1 低、2 中、3 高 */
    val sodium: Int,
    val fiber: Int,
    /** key: daily / cut / gain */
    val scenes: Map<String, Scene>,
    val story: Story,
    /** 做完这道菜能学会的词条 id（指向 Knowledge.id） */
    val learn: List<String>,
    val steps: List<Step>
)

/** 知识词条：菜系 / 技法 / 食材 / 原理 */
data class Knowledge(
    val id: String,
    val cat: String,
    val title: String,
    val sub: String,
    val body: String,
    val foot: String
)

data class Quiz(
    val q: String,
    val opts: List<String>,
    val right: Int,
    val why: String
)