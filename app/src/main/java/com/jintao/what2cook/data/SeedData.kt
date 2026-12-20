package com.jintao.what2cook.data

import com.jintao.what2cook.R

/**
 * 应用自带的全部内容：食材、菜谱、知识词条、测验题。
 * 想加菜或改文案，只需要动这个文件；新增菜品图片放到 res/drawable-nodpi/ 下。
 */
object SeedData {

    val ING: List<Ingredient> = listOf(
        Ingredient("wuhuarou", "五花肉", "肉"),
        Ingredient("niurou", "牛腩", "肉"),
        Ingredient("jichi", "鸡翅中", "禽"),
        Ingredient("jitui", "鸡腿", "禽"),
        Ingredient("jidan", "鸡蛋", "蛋"),
        Ingredient("fanqie", "番茄", "蔬"),
        Ingredient("qingcai", "油麦菜", "蔬"),
        Ingredient("tudou", "土豆", "蔬"),
        Ingredient("huluobo", "胡萝卜", "蔬"),
        Ingredient("xianggu", "干香菇", "菌"),
        Ingredient("xiaocong", "小葱", "调"),
        Ingredient("jiang", "姜", "调"),
        Ingredient("dasuan", "蒜", "调"),
        Ingredient("kele", "可乐", "饮"),
        Ingredient("dami", "大米", "主")
    )

    val CATS: List<String> = listOf("菜系", "技法", "食材", "原理")
    val CUISINES: List<String> = listOf("全部", "本帮菜", "家常菜")
    val TIME_FILTERS: List<String> = listOf("全部", "15 分钟内", "30 分钟内", "1 小时内")
    val EQUIPS: List<String> = listOf("炒锅", "电饭煲", "空气炸锅")

    /** 写菜谱时默认“家里一定有”的调料 */
    const val STOCK_NOTE = "盐、油、糖、生抽、老抽、料酒默认你家里都有。"

    val K_ORDER: List<String> = listOf(
        "benbang", "jiachang",
        "chuoshui", "tangse", "shouzhi", "bianyou", "dahuokuaichao",
        "wuhuarou", "jiangyou", "xianggu",
        "meilade", "jiaotang"
    )

    val KNOWLEDGE: Map<String, Knowledge> = mapOf(
        // ---------------- 菜系 ----------------
        "benbang" to Knowledge(
            "benbang", "菜系", "本帮菜", "上海 · 浓油赤酱",
            "本帮菜就是上海菜。“本帮”指本地帮，和后来的“海派”相对。它从弄堂里的家常菜发家，最大特点是浓油赤酱——油多、酱色重、糖放得狠，靠火候把汁收得又亮又稠。代表菜：红烧肉、油爆虾、八宝辣酱。",
            "看一道菜属于哪个菜系，先看它“重什么”：重酱色和糖 → 本帮；重麻辣 → 川湘；重清淡原味 → 粤闽。"
        ),
        "jiachang" to Knowledge(
            "jiachang", "菜系", "家常菜", "中国家庭的日常味",
            "家常菜不是某一个菜系，而是各地家庭每天在做的菜。共同点：食材随手可得、步骤短、调味以咸鲜为主，偶尔加一点糖提鲜。番茄炒蛋、清炒时蔬、番茄蛋汤都是代表。",
            "它没有“正宗”的做法——每家都有自己的版本，好吃比标准更重要。"
        ),
        // ---------------- 技法 ----------------
        "chuoshui" to Knowledge(
            "chuoshui", "技法", "焯水", "冷水下锅，还是热水下锅？",
            "把食材放进水里短时间加热，去掉血水、腥味和杂质。肉类（五花肉、牛腩、鸡翅）要冷水下锅：水温慢慢升高，血水才能充分逼出来。蔬菜要水开后再下，烫 10~30 秒就捞，颜色才翠绿。",
            "口诀：肉冷水下，菜开水下。"
        ),
        "tangse" to Knowledge(
            "tangse", "技法", "炒糖色", "红烧菜的红，从哪来",
            "把冰糖用小火熬到融化、变色，让糖发生焦糖化反应，给菜裹上一层红亮的颜色。关键是小火、快翻：糖液从浅黄到枣红只有十几秒，一旦发黑就会带苦味。",
            "新手怕炒过头，可以改用“水糖色”——加一勺水一起熬，温度更稳。"
        ),
        "shouzhi" to Knowledge(
            "shouzhi", "技法", "收汁", "让汤汁挂在肉上",
            "开大火让汤汁快速蒸发变浓，翻动食材让汁裹匀。判断标准是汤汁冒大泡、能挂在勺背和食材上。收太早会寡淡，收太晚会糊锅，最后几分钟别离开灶台。",
            "汤汁多的时候别急着加淀粉，先靠火候收；真正收不稠才用水淀粉。"
        ),
        "bianyou" to Knowledge(
            "bianyou", "技法", "煸油", "不加油也能香",
            "把带肥肉的食材用中小火慢慢加热，让脂肪自己渗出来。这样红烧肉吃起来不腻，煸出的油还能用来炒后面的料。判断标准：肉皮卷起、锅底积出一层清亮的油。",
            "五花肉本身就会出油，做红烧肉的第一步可以完全不放油。"
        ),
        "dahuokuaichao" to Knowledge(
            "dahuokuaichao", "技法", "大火快炒", "青菜为什么能翠绿",
            "叶菜下锅后全程大火、快速翻动，几十秒内表面熟了立刻出锅。时间一长细胞壁破裂出水，菜就发黄发软，维生素 C 也损失更多。",
            "菜梗和菜叶分开下锅：梗先炒 20 秒，再下叶，熟度才一致。"
        ),
        // ---------------- 食材 ----------------
        "wuhuarou" to Knowledge(
            "wuhuarou", "食材", "五花肉", "肥瘦相间的秘密",
            "五花肉是猪腹部的肉，肥瘦分层，通常有 3~5 层。做红烧肉选肥瘦 4:6、层次分明的中五花最好，炖完肥的部分化成胶质，瘦的部分不柴。",
            "看层次：一层夹一层、厚度均匀的最好；只有肥和瘦两层的容易腻。"
        ),
        "jiangyou" to Knowledge(
            "jiangyou", "食材", "生抽 vs 老抽", "一个提鲜，一个上色",
            "生抽颜色浅、咸味重，用来提鲜调味；老抽颜色深、带点甜，专门上色。红烧菜常见的比例是生抽 2 勺配老抽半勺——老抽多了会发黑发苦。",
            "顺手记：生＝咸鲜，老＝上色。"
        ),
        "xianggu" to Knowledge(
            "xianggu", "食材", "干香菇", "泡香菇的水别倒",
            "干香菇比鲜香菇香气浓得多，泡发的水里溶出了大量鲜味物质，过滤后直接当高汤用，焖饭、炖菜都更香。35℃ 左右的温水泡 15 分钟最合适。",
            "泡之前冲一下浮尘就行，别用力搓，香气也跟着洗掉了。"
        ),
        // ---------------- 原理 ----------------
        "meilade" to Knowledge(
            "meilade", "原理", "为什么肉煎过更香", "美拉德反应",
            "肉表面的氨基酸和糖在 140℃ 以上会发生美拉德反应，生成大量带焦香气味的分子。所以鸡翅、牛腩下锅前先煎到两面金黄，味道会比直接煮浓郁得多。",
            "想把肉煎上色，先擦干表面——有水就只能“煮”，不能“煎”。"
        ),
        "jiaotang" to Knowledge(
            "jiaotang", "原理", "糖在锅里发生了什么", "焦糖化 + 甜味平衡",
            "糖受热超过 160℃ 会分解、聚合，颜色由浅黄变枣红，产生坚果和焦糖香，这就是炒糖色。而番茄炒蛋里放那一小勺糖，主要是为了中和番茄的酸、让味道更圆，不是为了吃出甜味。",
            "糖不只提供甜味，还是上色和提鲜的“工具”，所以很多不甜的菜也放糖。"
        )
    )

    fun knowledge(id: String): Knowledge = KNOWLEDGE.getValue(id)

    val DISHES: List<Dish> = listOf(
        Dish(
            id = "hongshaorou", name = "红烧肉", res = R.drawable.hongshaorou,
            cuisine = "本帮菜", time = 50, active = 15, diff = "中等", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("wuhuarou", "五花肉", "500 克"),
                Amount("xiaocong", "小葱", "2 根"),
                Amount("jiang", "姜", "3 片")
            ),
            season = "冰糖 30 克 · 生抽 2 勺 · 老抽 半勺 · 料酒 2 勺",
            kcal = 480, p = 25, c = 18, f = 57, sodium = 3, fiber = 1,
            scenes = mapOf(
                "daily" to Scene("B", "适量", "蛋白质够，但饱和脂肪和钠都偏高——一次吃 4~5 块，配一盘青菜刚好。"),
                "cut" to Scene("D", "解馋", "一份接近减脂期半天热量。真想吃就放中午，米饭减半。"),
                "gain" to Scene("A", "推荐", "热量密度高、蛋白质足，偏瘦的人在增重期吃它很划算。")
            ),
            story = Story(
                "为什么叫「红烧」？", "糖和酱油一起下，颜色才这么深",
                "红烧不是一道菜，而是一种做法：用酱油调色、小火收汁，让汤汁红亮。本帮菜把这条路走到了极致——冰糖和酱油一起下锅，糖负责红亮，酱油负责咸鲜，最后靠大火收出一层挂得住的光。所以红烧肉的颜色其实来自“焦糖化的糖”，不只是老抽。"
            ),
            learn = listOf("benbang", "chuoshui", "bianyou", "tangse", "shouzhi", "wuhuarou", "jiangyou", "jiaotang"),
            steps = listOf(
                Step("切块焯水", "五花肉切成 3 厘米见方的块，冷水下锅，加 2 片姜和 1 勺料酒。",
                    "水面浮起灰褐色浮沫、没有血水再渗出来，再煮 2 分钟就捞出，用温水冲净。", 150, "chuoshui"),
                Step("煸出猪油", "锅里不放油，肉块皮朝下，中小火慢慢煸，不时翻动。",
                    "肉皮微卷、每面略黄，锅底积出一层清亮的油，大约 8 分钟。", 480, "bianyou"),
                Step("炒糖色", "把肉拨到锅边，中间放冰糖，小火炒到融化冒泡，立刻把肉翻进去裹匀。",
                    "糖液变成可乐色、冒细密小泡，约 90 秒就到位；一发黑就会苦，宁可浅一点。", 90, "tangse"),
                Step("调味炖煮", "加料酒 2 勺、生抽 2 勺、老抽半勺翻匀，倒进没过肉的热水，大火烧开后转小火、盖盖炖 40 分钟。",
                    "一定加热水：冷水会让刚煸紧的肉收缩变柴。", 2400, "jiangyou"),
                Step("大火收汁", "开盖转大火，不停翻动，让汤汁裹到每一块肉上。",
                    "汤汁冒大泡、能挂在勺背和肉上，就可以关火。", 180, "shouzhi")
            )
        ),
        Dish(
            id = "fanqiechaodan", name = "番茄炒蛋", res = R.drawable.fanqiechaodan,
            cuisine = "家常菜", time = 10, active = 8, diff = "简单", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("jidan", "鸡蛋", "3 个"),
                Amount("fanqie", "番茄", "2 个"),
                Amount("xiaocong", "小葱", "1 根")
            ),
            season = "盐 一小撮 · 糖 半小勺 · 生抽 1 勺 · 油 2 勺",
            kcal = 220, p = 22, c = 30, f = 48, sodium = 2, fiber = 2,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "优质蛋白加番茄红素，油不多，是最稳的一道家常菜。"),
                "cut" to Scene("B", "适量", "本身热量不高，注意油别放多、主食减半。"),
                "gain" to Scene("B", "适量", "蛋白不错但热量偏低，配够米饭才算合格的增肌餐。")
            ),
            story = Story(
                "放糖，是为了不甜", "酸甜平衡的小心机",
                "番茄本身带酸，炒热后酸味更明显。加半小勺糖并不会让菜变甜，而是把尖锐的酸“磨圆”，让咸鲜和番茄味一起冒出来。这是中餐里很常见的“提鲜”，不是做成甜口。"
            ),
            learn = listOf("jiachang", "jiaotang"),
            steps = listOf(
                Step("打蛋", "3 个鸡蛋加一小撮盐、1 勺清水，用力打散到表面起小泡。",
                    "加一点水打出来的蛋更嫩更蓬松。"),
                Step("炒蛋盛出", "锅里 2 勺油烧热，倒进蛋液，边缘鼓起后用筷子划散，一凝固马上盛出。",
                    "蛋块八成熟、表面还带一点湿润就关火，余温会把它烘熟。", 45, null),
                Step("炒出番茄汁", "用锅里剩的油下番茄块，中火边炒边压，加半小勺糖。",
                    "番茄软塌、边缘化进红汤里，就是出汁了。", 180, null),
                Step("合炒出锅", "倒回鸡蛋，加 1 勺生抽，翻两三下撒葱花关火。",
                    "鸡蛋只翻 2~3 下就停，翻多了会老。", null, "jiaotang")
            )
        ),
        Dish(
            id = "kele_jichi", name = "可乐鸡翅", res = R.drawable.kele_jichi,
            cuisine = "家常菜", time = 25, active = 10, diff = "简单", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("jichi", "鸡翅中", "8 个"),
                Amount("kele", "可乐", "1 罐"),
                Amount("jiang", "姜", "3 片")
            ),
            season = "生抽 1 勺 · 盐 一小撮 · 白芝麻 少许",
            kcal = 340, p = 30, c = 38, f = 32, sodium = 2, fiber = 1,
            scenes = mapOf(
                "daily" to Scene("B", "适量", "蛋白质扎实，但一罐可乐带进约 35 克糖，一周一次刚好。"),
                "cut" to Scene("C", "偶尔", "糖分偏高，减脂期建议换无糖可乐，或者直接跳过。"),
                "gain" to Scene("A", "推荐", "蛋白、糖、脂肪都齐，练完吃一顿很合适。")
            ),
            story = Story(
                "可乐鸡翅其实很年轻", "一道写给新手的“红烧”",
                "它大约在 1990 年代出现在台湾的餐厅。用可乐里的糖和焦糖色代替炒糖色，不容易翻车——本质上是把红烧里最难的一步，交给了一罐汽水。"
            ),
            learn = listOf("jiachang", "chuoshui", "shouzhi", "meilade"),
            steps = listOf(
                Step("划刀焯水", "鸡翅两面各划 2 刀，冷水下锅加姜片，煮开后 1 分钟捞出冲净。",
                    "划刀是为了入味，也防止煎的时候皮卷起来。", 60, "chuoshui"),
                Step("煎到金黄", "锅里薄薄一层油，鸡翅平码下锅，中小火煎到两面金黄。",
                    "一面能轻松推动、不粘锅底时再翻面，这样才有焦香。", 300, "meilade"),
                Step("倒可乐炖", "倒可乐没过鸡翅一半，加 1 勺生抽，中火盖盖煮 12 分钟。",
                    "用普通可乐，不要无糖的，无糖可乐加热后会发苦。", 720, null),
                Step("大火收汁", "开盖转大火，把汁收到浓稠发亮，加一小撮盐提味。",
                    "汤汁冒大泡、能挂在鸡翅上就关火，芝麻最后撒。", 120, "shouzhi")
            )
        ),
        Dish(
            id = "qingshi", name = "清炒时蔬", res = R.drawable.qingshi,
            cuisine = "家常菜", time = 8, active = 6, diff = "简单", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("qingcai", "油麦菜", "1 把"),
                Amount("dasuan", "蒜", "3 瓣")
            ),
            season = "盐 半小勺 · 香油 几滴 · 油 1 勺",
            kcal = 110, p = 15, c = 25, f = 60, sodium = 1, fiber = 3,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "低热量、高纤维，几乎不用犹豫。"),
                "cut" to Scene("A", "推荐", "一盘不到 110 千卡，可以随便吃。"),
                "gain" to Scene("B", "适量", "营养好但热量太低，别只吃它当一顿。")
            ),
            story = Story(
                "青菜为什么要大火快炒", "翠绿不是靠运气",
                "叶菜出水后颜色会变黄、口感变软。全程大火、几十秒内出锅，能尽量少让细胞壁破裂，颜色和脆度都保住了，维生素 C 的损失也更少——所以锅一定要先烧热到微微冒烟再下菜。"
            ),
            learn = listOf("jiachang", "dahuokuaichao"),
            steps = listOf(
                Step("洗切分堆", "油麦菜掰开洗净，切成 5 厘米长段；蒜拍碎切末，菜梗和菜叶分开放。",
                    "梗和叶分开下锅，熟度才一致。"),
                Step("爆香蒜末", "锅烧热后倒 1 勺油，下蒜末小火爆到微微发黄出香。",
                    "蒜一变色就够了，焦了会苦。", 12, null),
                Step("下菜梗再下叶", "转大火，先下菜梗翻 20 秒，再下菜叶快炒。",
                    "菜叶刚塌下去、颜色变深绿，立刻进行下一步——炒久了就出水发黄。", 50, "dahuokuaichao"),
                Step("关火调味", "关火后再加盐和几滴香油，翻匀装盘。",
                    "盐关火后放，青菜更不容易出水。")
            )
        ),
        Dish(
            id = "fanqiedantang", name = "番茄鸡蛋汤", res = R.drawable.fanqiedantang,
            cuisine = "家常菜", time = 10, active = 8, diff = "简单", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("fanqie", "番茄", "2 个"),
                Amount("jidan", "鸡蛋", "2 个"),
                Amount("xiaocong", "小葱", "1 根")
            ),
            season = "盐 半小勺 · 香油 几滴",
            kcal = 130, p = 28, c = 32, f = 40, sodium = 1, fiber = 1,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "清淡、低钠、有一点蛋白，适合每顿配一碗。"),
                "cut" to Scene("A", "推荐", "热量很低，饭前喝一碗还能减少正餐饭量。"),
                "gain" to Scene("B", "适量", "热量太低，增重期只能当配角。")
            ),
            story = Story(
                "蛋花为什么会浮起来", "别在汤滚的时候倒蛋液",
                "蛋液下锅后遇热快速凝固成小片，被汤里的气泡托起来就浮上去了。汤大滚的时候倒，蛋花会被冲成碎渣；转小火、画着圈慢慢淋，才能出大片嫩滑的蛋花。"
            ),
            learn = listOf("jiachang"),
            steps = listOf(
                Step("炒番茄煮汤", "番茄切块，锅里少油炒软出汁，加 3 碗热水，大火煮开。",
                    "番茄先炒过再煮，汤色才红亮、味道更浓。", 240, null),
                Step("小火淋蛋液", "鸡蛋打散。转小火，把碗抬高，让蛋液细细地画圈淋进汤里。",
                    "等蛋花浮起来再轻轻推，一搅就全碎了。", 40, null),
                Step("调味出锅", "加盐、几滴香油，撒葱花，关火。",
                    "盐最后放，蛋花更嫩。")
            )
        ),
        Dish(
            id = "menjifan", name = "香菇焖鸡饭", res = R.drawable.menjifan,
            cuisine = "家常菜", time = 40, active = 8, diff = "简单", wash = "洗 1 个内胆",
            equip = listOf("电饭煲"),
            ing = listOf(
                Amount("dami", "大米", "1 杯"),
                Amount("jitui", "鸡腿", "1 只"),
                Amount("xianggu", "干香菇", "4 朵"),
                Amount("jiang", "姜", "2 片")
            ),
            season = "生抽 1 勺 · 蚝油 半勺 · 香油 几滴",
            kcal = 520, p = 26, c = 45, f = 29, sodium = 2, fiber = 2,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "一锅里主食、蛋白、菌菇都齐了，结构完整。"),
                "cut" to Scene("C", "偶尔", "米饭占比高；减脂时把米减到 2/3 再吃。"),
                "gain" to Scene("A", "推荐", "碳水加蛋白平衡，最适合偏瘦的人当正餐。")
            ),
            story = Story(
                "焖饭为什么先放肉", "一锅里的一步到位",
                "电饭煲加热是“慢慢升温”的过程：鸡肉在米汤还没收干时就先被煮到半熟，腌料里的味道随汤水一起渗进米粒。所以它不需要额外炒菜，却能比白米饭多一层咸鲜。"
            ),
            learn = listOf("jiachang", "xianggu"),
            steps = listOf(
                Step("泡发香菇", "干香菇用温水泡 15 分钟，捞出切片，泡香菇的水留着别倒。",
                    "水呈浅褐色就泡好了；35℃ 左右的温水最快。", 900, "xianggu"),
                Step("腌鸡腿肉", "鸡腿去骨切块，加 1 勺生抽、半勺蚝油和姜丝抓匀，腌 10 分钟。",
                    "腌的时候少放盐，后面焖饭的咸味主要靠它。", 600, null),
                Step("下锅", "大米洗净放进内胆，倒入香菇水和清水，水面比平时煮饭略浅一点；铺上鸡块和香菇。",
                    "标准：水刚好没过食材，但别超过米面 1 厘米，不然饭会烂。"),
                Step("按键焖饭", "按下煮饭键，跳保温后再焖 10 分钟才开盖。",
                    "焖这 10 分钟别开盖，米饭才会粒粒分明。", 600, null)
            )
        ),
        Dish(
            id = "niunan", name = "土豆炖牛腩", res = R.drawable.niunan,
            cuisine = "家常菜", time = 90, active = 15, diff = "中等", wash = "洗 1 个锅",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("niurou", "牛腩", "500 克"),
                Amount("tudou", "土豆", "2 个"),
                Amount("huluobo", "胡萝卜", "1 根"),
                Amount("jiang", "姜", "3 片")
            ),
            season = "生抽 1 勺 · 老抽 半勺 · 料酒 1 勺 · 盐 适量",
            kcal = 420, p = 32, c = 30, f = 38, sodium = 2, fiber = 2,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "蛋白和铁都不错，土豆可以当主食，一碗就够一顿。"),
                "cut" to Scene("B", "适量", "把土豆当主食、米饭不吃，就是很好的减脂晚餐。"),
                "gain" to Scene("A", "推荐", "高蛋白配优质碳水，增肌期首选炖菜。")
            ),
            story = Story(
                "牛肉为什么要小火慢炖", "越火大，越嚼不烂",
                "牛肉的结缔组织需要长时间保持“微沸”才会慢慢化成胶质。大火滚煮会让肉里的纤维剧烈收缩、水分流失，外面散、里面柴。所以水开之后立刻转最小火，锅里只冒小泡才对。"
            ),
            learn = listOf("jiachang", "chuoshui", "shouzhi", "meilade", "jiangyou"),
            steps = listOf(
                Step("切块焯水", "牛腩切 3 厘米块，冷水下锅加姜片、料酒，煮开撇去浮沫后再煮 3 分钟，温水洗净。",
                    "焯完用温水冲，冷水一激肉会紧缩变硬。", 180, "chuoshui"),
                Step("煎香上色", "锅里少油，下姜片和牛腩，中火煎炒到表面微焦，加生抽 1 勺、老抽半勺。",
                    "牛腩表面微微焦褐、闻到肉香再加水，炖出来才浓。", 240, "meilade"),
                Step("小火慢炖", "加热水没过牛腩，大火烧开后立刻转最小火，盖盖炖 60 分钟。",
                    "标准：锅里只冒小泡、水面微微颤动，不是翻滚。", 3600, null),
                Step("下土豆胡萝卜", "放进土豆块和胡萝卜块，继续炖 20 分钟。",
                    "土豆切滚刀块，边角多才吸汁。", 1200, null),
                Step("收汁调味", "开盖转大火收一下，加盐尝味。",
                    "土豆已经软糯时别久搅，会化进汤里变糊。", 180, "shouzhi")
            )
        ),
        Dish(
            id = "jidangeng", name = "鸡蛋羹", res = R.drawable.jidangeng,
            cuisine = "家常菜", time = 20, active = 5, diff = "简单", wash = "洗 1 个碗",
            equip = listOf("炒锅"),
            ing = listOf(
                Amount("jidan", "鸡蛋", "2 个"),
                Amount("xiaocong", "小葱", "1 根")
            ),
            season = "生抽 半勺 · 香油 几滴 · 盐 一小撮",
            kcal = 160, p = 40, c = 9, f = 51, sodium = 1, fiber = 1,
            scenes = mapOf(
                "daily" to Scene("A", "推荐", "最容易消化的优质蛋白，胃口不好时也能吃。"),
                "cut" to Scene("A", "推荐", "一份 160 千卡左右，蛋白高，减脂期很友好。"),
                "gain" to Scene("B", "适量", "热量偏低，当加餐不错，正餐还得配主食。")
            ),
            story = Story(
                "蜂窝是怎么来的", "三个信号，看到就知道火大了",
                "蛋液里的水汽被加热后要往外跑，如果火太大或蒸太久，水汽冲破已经凝固的表面，就留下一个个小孔——也就是蜂窝。水开后再上锅、中小火、盖住盖子，三件事做到，表面就能像镜子一样平。"
            ),
            learn = listOf("jiachang"),
            steps = listOf(
                Step("打蛋兑水", "2 个鸡蛋打散，加 1.5 倍温水（约 150ml）和一小撮盐，搅匀。",
                    "水是蛋液的 1.5 倍，蒸出来才嫩滑；用温水，别用开水。", 60, null),
                Step("过筛去泡", "用细筛过滤到碗里，撇掉表面小泡，盖上盘子或耐热保鲜膜。",
                    "表面一个泡泡都不能留，否则那一点就是蜂窝的起点。"),
                Step("水开上锅", "水开后把碗放进去，转中小火蒸 10 分钟。",
                    "标准：轻晃碗，中心不流动、像果冻一样就熟了。", 600, null),
                Step("淋汁出锅", "取出淋半勺生抽、几滴香油，撒葱花。",
                    "生抽沿碗边淋，表面才好看。")
            )
        )
    )

    fun dish(id: String): Dish = DISHES.first { it.id == id }

    val QUIZ: List<Quiz> = listOf(
        Quiz("红烧肉属于哪个菜系？", listOf("本帮菜", "川菜", "粤菜"), 0,
            "本帮菜就是上海菜，特点正是浓油赤酱、重糖重酱色。"),
        Quiz("五花肉焯水，应该怎么下锅？", listOf("水开后再下", "冷水下锅"), 1,
            "肉要冷水下锅：水温慢慢升高，血水才能充分逼出来。"),
        Quiz("生抽和老抽，谁主要负责给菜上色？", listOf("生抽", "老抽"), 1,
            "生抽提鲜调味，老抽专管上色；红烧菜一般是生抽 2 勺配老抽半勺。"),
        Quiz("番茄炒蛋里放半小勺糖，是为了什么？", listOf("做成甜口", "中和酸味、让味道更圆"), 1,
            "糖把尖锐的酸磨圆，让咸鲜和番茄味更突出，不是要吃出甜味。")
    )

    /** 场景标签：key 与 Dish.scenes 对应 */
    val SCENES: List<Pair<String, String>> = listOf(
        "daily" to "日常均衡",
        "cut" to "减脂期",
        "gain" to "增肌补能"
    )

    val GRADE_MEANING = "A 推荐 · B 适量 · C 偶尔 · D 解馋"

    const val SCORE_EXPLAIN =
        "每道菜会按场景分别打分（日常均衡、减脂期、增肌补能）。看的是每份能量、蛋白质供能比、钠和膳食纤维。\n\n" +
            "A 推荐：符合这个场景的目标，可以经常吃；B 适量：没大问题，注意份量；C 偶尔：有某一个指标明显超标；D 解馋：好吃但和当前目标相反，知道代价再吃。\n\n" +
            "同一道红烧肉，减脂期是 D，增重期却是 A——分数不是给菜贴标签，是回答“现在这顿适不适合你”。"
}