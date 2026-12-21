package com.jintao.icook.data

/**
 * 食材库：按「买回来放在哪一格」分类，方便用户对着冰箱勾。
 */
object Pantry {
    val CATS = listOf("肉禽蛋", "水产", "蔬菜", "菌菇豆制品", "米面主食", "乳制品水果", "干货腌腊", "其他")

    val ITEMS: List<PantryItem> = listOf(
        // 肉禽蛋
        PantryItem("wuhua_rou", "五花肉", "肉禽蛋"),
        PantryItem("liji_rou", "猪里脊", "肉禽蛋"),
        PantryItem("paigu", "排骨", "肉禽蛋"),
        PantryItem("zhuti", "猪蹄", "肉禽蛋"),
        PantryItem("roumo", "猪肉末", "肉禽蛋"),
        PantryItem("niunan", "牛腩", "肉禽蛋"),
        PantryItem("niuliu", "牛里脊（牛柳）", "肉禽蛋"),
        PantryItem("niupai", "西冷牛排", "肉禽蛋"),
        PantryItem("feiniu", "肥牛片", "肉禽蛋"),
        PantryItem("niurou", "牛肉末", "肉禽蛋"),
        PantryItem("yangtui", "羊腿肉", "肉禽蛋"),
        PantryItem("zhengji", "整鸡", "肉禽蛋"),
        PantryItem("jitui", "鸡腿", "肉禽蛋"),
        PantryItem("jichi", "鸡翅中", "肉禽蛋"),
        PantryItem("jixiong", "鸡胸肉", "肉禽蛋"),
        PantryItem("yazi", "鸭子", "肉禽蛋"),
        PantryItem("jidan", "鸡蛋", "肉禽蛋"),
        PantryItem("pidan", "皮蛋", "肉禽蛋"),
        PantryItem("xian_rou", "咸肉", "肉禽蛋"),
        PantryItem("huotui", "火腿", "肉禽蛋"),
        PantryItem("zhunao", "猪脑", "肉禽蛋"),
        PantryItem("jizhen", "鸡杂（鸡胗/鸡心）", "肉禽蛋"),
        // 水产
        PantryItem("luyu", "鲈鱼", "水产"),
        PantryItem("caoyu", "草鱼", "水产"),
        PantryItem("guiyu", "鳜鱼", "水产"),
        PantryItem("yutou", "鱼头", "水产"),
        PantryItem("daiyu", "带鱼", "水产"),
        PantryItem("jixia", "基围虾", "水产"),
        PantryItem("hexia", "河虾", "水产"),
        PantryItem("xianren", "虾仁", "水产"),
        PantryItem("haili", "海蛎（生蚝）", "水产"),
        PantryItem("geli", "蛤蜊", "水产"),
        PantryItem("pangxie", "梭子蟹", "水产"),
        PantryItem("youyu", "鱿鱼", "水产"),
        PantryItem("shanyu", "鳝鱼", "水产"),
        PantryItem("sanwenyu", "三文鱼", "水产"),
        // 蔬菜
        PantryItem("huanggua", "黄瓜", "蔬菜"),
        PantryItem("fanqie", "番茄", "蔬菜"),
        PantryItem("tudou", "土豆", "蔬菜"),
        PantryItem("huluobo", "胡萝卜", "蔬菜"),
        PantryItem("bailuobo", "白萝卜", "蔬菜"),
        PantryItem("yangcong", "洋葱", "蔬菜"),
        PantryItem("qingjiao", "青椒", "蔬菜"),
        PantryItem("jianjiao", "尖椒", "蔬菜"),
        PantryItem("huangguo", "黄瓜", "蔬菜"),
        PantryItem("qiezi", "茄子", "蔬菜"),
        PantryItem("doujiao", "豆角", "蔬菜"),
        PantryItem("maodou", "毛豆", "蔬菜"),
        PantryItem("xihulu", "西葫芦", "蔬菜"),
        PantryItem("huangyu", "黄鱼", "水产"),
        PantryItem("xuecai", "雪菜", "干货腌腊"),
        PantryItem("xiandan", "咸蛋", "肉禽蛋"),
        PantryItem("yangza", "羊杂", "肉禽蛋"),
        PantryItem("xiaomi", "小米", "米面主食"),
        PantryItem("huangjiao", "黄椒", "蔬菜"),
        PantryItem("zhugan", "猪肝", "肉禽蛋"),
        PantryItem("baocai", "包菜（圆白菜）", "蔬菜"),
        PantryItem("baicai", "大白菜", "蔬菜"),
        PantryItem("wawacai", "娃娃菜", "蔬菜"),
        PantryItem("youmaicai", "油麦菜", "蔬菜"),
        PantryItem("bocai", "菠菜", "蔬菜"),
        PantryItem("shengcai", "生菜", "蔬菜"),
        PantryItem("xilanhua", "西兰花", "蔬菜"),
        PantryItem("jielan", "芥蓝", "蔬菜"),
        PantryItem("lianou", "莲藕", "蔬菜"),
        PantryItem("zhushun", "春笋", "蔬菜"),
        PantryItem("donggua", "冬瓜", "蔬菜"),
        PantryItem("nangua", "南瓜", "蔬菜"),
        PantryItem("yumi", "甜玉米", "蔬菜"),
        PantryItem("dacong", "大葱", "蔬菜"),
        PantryItem("xiaocong", "小葱", "蔬菜"),
        PantryItem("shengjiang", "姜", "蔬菜"),
        PantryItem("dasuan", "蒜", "蔬菜"),
        PantryItem("xiangcai", "香菜", "蔬菜"),
        PantryItem("qincai", "芹菜", "蔬菜"),
        PantryItem("jiucai", "韭菜", "蔬菜"),
        PantryItem("huanggua_ya", "黄豆芽", "蔬菜"),
        PantryItem("kugua", "苦瓜", "蔬菜"),
        PantryItem("hongshu", "红薯（地瓜）", "蔬菜"),
        PantryItem("shanyao", "山药", "蔬菜"),
        PantryItem("ningmeng", "柠檬", "蔬菜"),
        PantryItem("xiangmao", "香茅", "蔬菜"),
        PantryItem("nanjiang", "南姜", "蔬菜"),
        PantryItem("qingning", "青柠", "蔬菜"),
        PantryItem("luole", "罗勒", "蔬菜"),
        // 菌菇豆制品
        PantryItem("xianggu", "香菇", "菌菇豆制品"),
        PantryItem("xianggu_gan", "干香菇", "菌菇豆制品"),
        PantryItem("jinzhengu", "金针菇", "菌菇豆制品"),
        PantryItem("pinggu", "平菇", "菌菇豆制品"),
        PantryItem("muer", "木耳", "菌菇豆制品"),
        PantryItem("koumo", "口蘑", "菌菇豆制品"),
        PantryItem("doufu", "嫩豆腐", "菌菇豆制品"),
        PantryItem("lao_doufu", "老豆腐", "菌菇豆制品"),
        PantryItem("dougan", "豆干", "菌菇豆制品"),
        PantryItem("fuzhu", "腐竹", "菌菇豆制品"),
        // 米面主食
        PantryItem("dami", "大米", "米面主食"),
        PantryItem("nuomi", "糯米", "米面主食"),
        PantryItem("mianfen", "面粉", "米面主食"),
        PantryItem("miantiao", "鲜面条", "米面主食"),
        PantryItem("hefen", "河粉", "米面主食"),
        PantryItem("mifen", "米线", "米面主食"),
        PantryItem("niangao", "年糕", "米面主食"),
        PantryItem("mantou", "馒头", "米面主食"),
        PantryItem("jiaozipi", "饺子皮", "米面主食"),
        PantryItem("tusi", "吐司", "米面主食"),
        PantryItem("yimian", "意大利面", "米面主食"),
        PantryItem("guoba", "锅巴", "米面主食"),
        // 乳制品水果
        PantryItem("niunai", "牛奶", "乳制品水果"),
        PantryItem("dannaiyou", "淡奶油", "乳制品水果"),
        PantryItem("huangyou", "黄油", "乳制品水果"),
        PantryItem("nailyou", "奶酪", "乳制品水果"),
        PantryItem("suannai", "酸奶", "乳制品水果"),
        PantryItem("pingguo", "苹果", "乳制品水果"),
        PantryItem("boluo", "菠萝", "乳制品水果"),
        PantryItem("juzi", "橘子", "乳制品水果"),
        // 干货腌腊
        PantryItem("fensi", "粉丝", "干货腌腊"),
        PantryItem("zicai", "紫菜", "干货腌腊"),
        PantryItem("lamei", "腊肉", "干货腌腊"),
        PantryItem("lachang", "腊肠", "干货腌腊"),
        PantryItem("meigancai", "梅干菜", "干货腌腊"),
        PantryItem("sunguan", "笋干", "干货腌腊"),
        PantryItem("gouqi", "枸杞", "干货腌腊"),
        PantryItem("hongzao", "红枣", "干货腌腊"),
        PantryItem("suancai", "酸菜", "干货腌腊"),
        PantryItem("kaofu", "烤麸", "干货腌腊"),
        PantryItem("youmianjin", "油面筋", "干货腌腊"),
        PantryItem("huasheng", "花生米", "干货腌腊"),
        PantryItem("haimi", "海米", "干货腌腊"),
        PantryItem("xiaren_gan", "虾皮", "干货腌腊"),
        PantryItem("longjing", "龙井茶", "干货腌腊"),
        PantryItem("ganlajiao", "干辣椒", "干货腌腊"),
        PantryItem("paocai", "韩式泡菜", "干货腌腊"),
        PantryItem("hongshu_fen", "地瓜粉", "米面主食"),
        PantryItem("tudou_dianfen", "土豆淀粉", "米面主食"),
        PantryItem("kuaile", "可乐", "其他"),
        PantryItem("doumiao", "豆豉", "其他")
    )

    val BY_ID: Map<String, PantryItem> = ITEMS.associateBy { it.id }
    fun name(id: String): String = BY_ID[id]?.name ?: id
}

/**
 * 调料库：core = 灶台上基本都有，勾菜时默认当作已有，不勾也能做（只是味道差一点）。
 */
object Seasonings {
    val ITEMS: List<Seasoning> = listOf(
        Seasoning("you", "食用油", true),
        Seasoning("huangyou", "黄油", false),
        Seasoning("mianfen", "面粉", false),
        Seasoning("doumiao", "豆豉", false),
        Seasoning("yan", "盐", true),
        Seasoning("tang", "白糖", true),
        Seasoning("bingtang", "冰糖", false),
        Seasoning("shengchou", "生抽", true),
        Seasoning("laochou", "老抽", false),
        Seasoning("haoyou", "蚝油", true),
        Seasoning("liaojiu", "料酒", true),
        Seasoning("chencu", "陈醋", true),
        Seasoning("micu", "米醋", false),
        Seasoning("xiangyou", "香油", true),
        Seasoning("baihujiao", "白胡椒粉", true),
        Seasoning("heihujiao", "黑胡椒", false),
        Seasoning("huajiao", "花椒", false),
        Seasoning("ganlajiao", "干辣椒", false),
        Seasoning("lajiaofen", "辣椒面", false),
        Seasoning("bajiao", "八角", false),
        Seasoning("guipi", "桂皮", false),
        Seasoning("xiangye", "香叶", false),
        Seasoning("doubanjiang", "郫县豆瓣酱", false),
        Seasoning("tianmianjiang", "甜面酱", false),
        Seasoning("huangdoujiang", "黄豆酱", false),
        Seasoning("fanqiejiang", "番茄酱", false),
        Seasoning("shuidianfen", "淀粉", true),
        Seasoning("zhima", "白芝麻", false),
        Seasoning("zhimayou", "芝麻油", false),
        Seasoning("suanrong_lajiang", "蒜蓉辣酱", false),
        Seasoning("yulu", "鱼露", false),
        Seasoning("yenai", "椰浆", false),
        Seasoning("weizeng", "味噌", false),
        Seasoning("qingjiu", "清酒", false),
        Seasoning("weilin", "味醂", false),
        Seasoning("huangjiezi", "黄芥末", false),
        Seasoning("gali", "咖喱块", false),
        Seasoning("niuyou_jiang", "黑椒汁", false),
        Seasoning("shishizi", "十三香", false),
        Seasoning("mianjiang", "面条鲜/鸡精", false),
        Seasoning("ganlajiang", "剁椒", false),
        Seasoning("lajiaoyou", "辣椒油", false),
        Seasoning("shachajiang", "沙茶酱", false),
        Seasoning("hongquzao", "红糟", false),
        Seasoning("wuxiangfen", "五香粉", false),
        Seasoning("ziran", "孜然", false),
        Seasoning("xiangcao", "香草（西式）", false),
        Seasoning("huangjiu", "黄酒", false),
        Seasoning("hanlajiang", "韩式辣椒酱", false),
        Seasoning("dajiang", "韩式大酱", false)
    )
    val BY_ID: Map<String, Seasoning> = ITEMS.associateBy { it.id }
    fun name(id: String): String = BY_ID[id]?.name ?: id
}

/**
 * 设备与道具。cat: 锅具 / 小家电 / 刀具砧板 / 工具
 */
object Gears {
    val ITEMS: List<Gear> = listOf(
        Gear("wok", "炒锅", "锅具", true),
        Gear("pan", "平底煎锅", "锅具", true),
        Gear("tangguo", "汤锅", "锅具", true),
        Gear("zheng", "蒸锅", "锅具", false),
        Gear("shaguo", "砂锅", "锅具", false),
        Gear("dianfan", "电饭煲", "小家电", true),
        Gear("kongqi", "空气炸锅", "小家电", false),
        Gear("kaoxiang", "烤箱", "小家电", false),
        Gear("weibo", "微波炉", "小家电", false),
        Gear("reshui", "电热水壶", "小家电", true),
        Gear("dao", "菜刀", "刀具砧板", true),
        Gear("zhanban", "砧板", "刀具砧板", true),
        Gear("changuo", "锅铲", "工具", true),
        Gear("shaozi", "汤勺", "工具", true),
        Gear("loushao", "漏勺", "工具", true),
        Gear("zhengjia", "蒸架", "工具", false),
        Gear("lvwang", "滤网", "工具", false),
        Gear("chuzhi", "厨房纸", "工具", true),
        Gear("baoxianmo", "保鲜膜", "工具", true),
        Gear("wan", "碗", "工具", true),
        Gear("cheng", "厨房秤", "工具", false),
        Gear("wenduji", "厨房温度计", "工具", false),
        Gear("ganmianzhang", "擀面杖", "工具", false),
        Gear("dadangqi", "打蛋器", "工具", false),
        Gear("jiandao", "厨房剪", "工具", true),
        Gear("kaopan", "烤盘/锡纸", "工具", false),
        Gear("yazhou", "压蒜器", "工具", false),
        Gear("mianxian", "棉线", "工具", false),
        Gear("yazhen", "竹签/牙签", "工具", false)
    )
    val BY_ID: Map<String, Gear> = ITEMS.associateBy { it.id }
    fun name(id: String): String = BY_ID[id]?.name ?: id
    val CATS = listOf("锅具", "小家电", "刀具砧板", "工具")

    /** 「蒸锅（或汤锅+蒸架）」这种提示，没有替代方案时返回空串 */
    fun altHint(id: String): String {
        val alts = ALT[id] ?: return ""
        val text = alts.joinToString(" 或 ") { alt -> alt.joinToString("+") { name(it) } }
        return "（或$text）"
    }

    /** 设备替代方案：没有左边这台，只要凑齐任意一组右边的设备也算能做 */
    val ALT: Map<String, List<List<String>>> = mapOf(
        "zheng" to listOf(listOf("tangguo", "zhengjia"), listOf("wok", "zhengjia")),
        "shaguo" to listOf(listOf("tangguo")),
        "dianfan" to listOf(listOf("tangguo")),
        "kongqi" to listOf(listOf("kaoxiang")),
        "kaoxiang" to listOf(listOf("kongqi")),
        "weibo" to listOf(listOf("tangguo"))
    )
}

/** 菜系 */
object Cuisines {
    val ALL: List<Cuisine> = listOf(
        Cuisine(
            "chuan", "川菜", "四川·重庆", "麻辣鲜香，一菜一格",
            "中国最有侵略性的味道。花椒的麻和辣椒的辣叠在一起，讲究「复合味」：鱼香、荔枝、糊辣、家常，同是辣，路子各不同。",
            0xFFC0392B
        ),
        Cuisine(
            "yue", "粤菜", "广东", "清而不淡，鲜而不俗",
            "相信食材本身。蒸、炖、灼为主，调料用得克制，一口汤要喝出鸡的原味。对火候和新鲜度的要求比调味更狠。",
            0xFF2E8B7A
        ),
        Cuisine(
            "lu", "鲁菜", "山东", "咸鲜醇厚，善用高汤",
            "北方菜的底子。爆、扒、烧见长，葱香是灵魂，讲究用清汤奶汤给菜「打底」，现在很多家常菜的做法都是从这儿来的。",
            0xFFB07A2A
        ),
        Cuisine(
            "su", "苏菜", "江苏", "刀工精细，浓油赤酱与清鲜并重",
            "淮扬一带重刀工和火工，苏州无锡一带偏甜。炖、焖、煨做得极细腻，一道狮子头能炖两小时。",
            0xFF6B8E9F
        ),
        Cuisine(
            "zhe", "浙菜", "浙江", "清鲜爽脆，善用河鲜与笋",
            "杭州、宁波、绍兴三路。西湖醋鱼的糖醋、东坡肉的酒香、龙井虾仁的茶香，都带着江南的克制。",
            0xFF4F7C6B
        ),
        Cuisine(
            "min", "闽菜", "福建", "汤菜见长，一汤十变",
            "善用海鲜和红糟，汤是主角。沙茶、虾油、糟香构成独特的鲜味层，酸甜口的荔枝肉是入门第一课。",
            0xFFA0524B
        ),
        Cuisine(
            "xiang", "湘菜", "湖南", "香辣、干香、腊味",
            "辣得有香气。剁椒、腊肉、烟熏是三大件，重油重盐但极下饭，蒸菜是湘菜隐藏的强项。",
            0xFFB5432B
        ),
        Cuisine(
            "hui", "徽菜", "安徽", "重油重色，善烹山珍",
            "山里人的菜。笋、菌、腊味多，红烧和炖是主流，臭鳜鱼那种发酵味是徽菜的招牌脾气。",
            0xFF7A6A55
        ),
        Cuisine(
            "benbang", "本帮菜", "上海", "浓油赤酱，甜上口咸收口",
            "糖和酱油的比例是命门。红烧肉、油爆虾都是先甜后咸，收汁要亮，讲究「自来芡」。",
            0xFF8E4B3A
        ),
        Cuisine(
            "dongbei", "东北菜", "东北", "量大味浓，酸甜咸香",
            "炖菜和炸菜的家。锅包肉的酸甜汁、小鸡炖蘑菇的菌香、地三鲜的油润，都是冬天最实在的一口。",
            0xFF5E7A4B
        ),
        Cuisine(
            "xibei", "西北菜", "新疆·陕西·甘肃", "牛羊肉当家，香料厚重",
            "孜然、辣椒、洋葱、土豆。大盘鸡、手抓羊肉、臊子面，主食和肉一样重要，碳水给得很足。",
            0xFFA8763E
        ),
        Cuisine(
            "yungui", "云贵菜", "云南·贵州", "酸辣鲜野，善用发酵",
            "酸汤、蘸水、香茅。用发酵的酸代替醋，用几十种香料做蘸水，味道层次是中国菜里最奇特的一路。",
            0xFF6F8F3E
        ),
        Cuisine(
            "kejia", "客家菜", "广东·福建·江西", "咸香肥厚，善用腌菜",
            "迁徙路上形成的菜。重盐重油便于保存，梅菜、豆腐、猪肉三样就能撑起一桌，炖得越久越香。",
            0xFF86633F
        ),
        Cuisine(
            "jiachang", "家常菜", "全国", "新手第一站，快、稳、不挑锅",
            "不需要特殊食材和技法，二三十分钟能上桌。番茄炒蛋、可乐鸡翅这一类，是学做饭真正的起点。",
            0xFFD98324
        ),
        Cuisine(
            "ri", "日式", "日本", "清鲜本味，善用出汁",
            "昆布和柴鱼熬的出汁是底味，酱油、味醂、清酒调甜咸。做法克制，但对温度和时间的精度要求高。",
            0xFFB05A5A
        ),
        Cuisine(
            "han", "韩式", "韩国", "辣酱与发酵，重口下饭",
            "辣椒酱、大酱、泡菜三件套。汤锅和拌饭为主，一锅端上桌，配米饭吃到饱。",
            0xFFC0392B
        ),
        Cuisine(
            "dny", "东南亚", "泰国·越南·马来", "酸辣甜香，香草与椰浆",
            "柠檬草、南姜、青柠、鱼露、椰浆。酸来自青柠和罗望子，辣来自小米椒，甜来自椰糖，一碗汤里四种味道打架又和解。",
            0xFF3E8E5A
        ),
        Cuisine(
            "xishi", "西式", "欧洲·北美", "黄油、奶油、香草",
            "煎、烤、烩。黄油和奶油给厚度，黑胡椒和香草给层次，牛排的关键只有两条：温度和时间。",
            0xFF5B6B8C
        )
    )

    val BY_ID: Map<String, Cuisine> = ALL.associateBy { it.id }
    fun of(id: String): Cuisine = BY_ID[id] ?: ALL.last()
}