package com.jintao.icook.data

// 数据里大量重复的「用料 / 场景 / 步骤」写法，收成几个短函数，菜谱读起来才像菜谱。

internal fun ing(vararg p: Pair<String, String>): List<Amount> =
    p.map { Amount(it.first, Pantry.name(it.first), it.second) }

internal fun sea(vararg p: Pair<String, String>): List<Amount> =
    p.map { Amount(it.first, Seasonings.name(it.first), it.second) }

internal fun sc(d: String, dt: String, c: String, ct: String, g: String, gt: String): Map<String, Scene> =
    mapOf(
        Scenes.DAILY to Scene(d, labelOfGrade(d), dt),
        Scenes.CUT to Scene(c, labelOfGrade(c), ct),
        Scenes.GAIN to Scene(g, labelOfGrade(g), gt)
    )

internal fun st(t: String, d: String, tip: String? = null, timer: Int? = null, term: String? = null): Step =
    Step(t, d, tip, timer, term)

internal fun story(title: String, sub: String, body: String): Story = Story(title, sub, body)