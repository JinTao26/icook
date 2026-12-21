package com.jintao.icook.data

import kotlin.math.max
import kotlin.math.min

/**
 * 把用料表里的用量补进步骤文字：提到食材/调料却没说加多少时，在后面补「（2 大勺）」。
 * 已有用量、模糊用量（一点/少许/几滴）和不放的情况尊重原文，不重复、不硬塞；
 * 同一种料整道菜只在第一次出现时补一次。
 */
object StepAmounts {
    private val ALIASES: Map<String, List<String>> = mapOf(
        "you" to listOf("食用油", "油"),
        "yan" to listOf("盐"),
        "tang" to listOf("白糖", "糖"),
        "shengchou" to listOf("生抽"),
        "laochou" to listOf("老抽"),
        "chencu" to listOf("陈醋", "醋"),
        "micu" to listOf("米醋"),
        "liaojiu" to listOf("料酒"),
        "baihujiao" to listOf("白胡椒粉", "白胡椒"),
        "shuidianfen" to listOf("淀粉", "水淀粉", "生粉"),
        "doubanjiang" to listOf("郫县豆瓣酱", "豆瓣酱", "豆瓣"),
        "ganlajiao" to listOf("干辣椒", "干椒"),
        "huajiao" to listOf("花椒面", "花椒粉", "花椒"),
        "lajiaofen" to listOf("辣椒面", "辣椒粉", "辣椒面"),
        "xiaocong" to listOf("小葱", "葱花", "葱"),
        "dacong" to listOf("大葱", "葱段"),
        "shengjiang" to listOf("生姜", "姜末", "姜片", "姜丝", "姜蓉", "姜"),
        "dasuan" to listOf("大蒜", "蒜末", "蒜片", "蒜蓉", "蒜瓣", "蒜"),
        "jidan" to listOf("鸡蛋"),
        "fanqie" to listOf("番茄", "西红柿"),
        "xianren" to listOf("虾仁"),
        "jixia" to listOf("基围虾"),
        "roumo" to listOf("猪肉末", "肉末"),
        "niurou" to listOf("牛肉末", "牛肉"),
        "niuliu" to listOf("牛里脊", "牛柳"),
        "liji_rou" to listOf("猪里脊", "里脊"),
        "wuhua_rou" to listOf("五花肉"),
        "jixiong" to listOf("鸡胸肉", "鸡胸"),
        "jitui" to listOf("鸡腿"),
        "xianggu" to listOf("香菇", "冬菇"),
        "xilanhua" to listOf("西兰花"),
        "huanggua" to listOf("黄瓜"),
        "tudou" to listOf("土豆"),
        "fanqiejiang" to listOf("番茄酱"),
        "haoyou" to listOf("蚝油"),
        "xiangyou" to listOf("香油", "芝麻油"),
        "zhima" to listOf("白芝麻", "芝麻"),
        "doumiao" to listOf("豆豉"),
        "huangyou" to listOf("黄油"),
        "mianfen" to listOf("面粉"),
        "paigu" to listOf("排骨"),
        "caoyu" to listOf("草鱼"),
        "luyu" to listOf("鲈鱼"),
        "daiyu" to listOf("带鱼"),
        "baicai" to listOf("大白菜", "白菜"),
        "wawacai" to listOf("娃娃菜"),
        "baocai" to listOf("包菜", "圆白菜"),
        "hongshu" to listOf("红薯", "地瓜"),
        "haili" to listOf("海蛎", "生蚝"),
        "jizhen" to listOf("鸡杂"),
        "zhunao" to listOf("猪脑", "脑花"),
        "doufu" to listOf("嫩豆腐", "豆腐"),
        "lao_doufu" to listOf("老豆腐", "北豆腐"),
        "doujiao" to listOf("豆角", "四季豆"),
        "yumi" to listOf("甜玉米", "玉米"),
        "lianou" to listOf("莲藕", "藕"),
        "huangdouya" to listOf("黄豆芽", "豆芽"),
        "jidan_" to listOf("鸡蛋"),
        "tudou_dianfen" to listOf("土豆淀粉", "淀粉")
    )

    private const val SUFFIX = "末片丝丁段蓉花碎粉面汁块条液"
    private const val QTY = "(?:大勺|小勺|勺|克|g|ml|毫升|瓣|根|个|片|段|滴|块|颗|粒|只|条|棵|把|撮|碗|杯|斤|两|cm|厘米|成)"
    private val AFTER_Q = Regex("""^\s*(?:(?:\d+(?:\.\d+)?|[半一二两三四五六七八九十]+)\s*""" + QTY + """|适量|少许|小撮|（|\()""")
    private val BEFORE_Q = Regex("""(?:(?:\d+(?:\.\d+)?|[半一二两三四五六七八九十]+)\s*""" + QTY + """|适量|少许|小撮)\s*$""")
    private val VAGUE_AFTER = Regex("""^\s*(?:一点|一些|少许|适量|几滴|若干)""")
    private val VAGUE_BEFORE = Regex("""(?:一点|一些|少许|适量|几滴|若干)\s*$""")
    private val NO_BEFORE = Regex("""(?:不放|不用|不加|不另|少放|免)\s*$""")

    private data class Entry(val id: String, val amt: String, val aliases: List<String>)
    private data class Hit(val pos: Int, val end: Int, val entry: Entry, val alias: String)
    private data class Ins(val pos: Int, val text: String)

    fun enrichDish(dish: Dish): List<String> {
        val entries = buildEntries(dish)
        val used = HashSet<String>()
        return dish.steps.map { enrichStep(it.d, entries, used) }
    }

    private fun buildEntries(dish: Dish): List<Entry> {
        val out = ArrayList<Entry>()
        val seen = HashSet<String>()
        val all = ArrayList<Amount>()
        all.addAll(dish.ing)
        all.addAll(dish.season)
        for (a in all) {
            if (!seen.add(a.id)) continue
            val raw = a.name
            val base = raw.substringBefore("（").substringBefore("(")
            val al = ArrayList<String>()
            al.add(base)
            ALIASES[a.id]?.let { al.addAll(it) }
            Regex("""[（(]([^）)]+)[）)]""").findAll(raw).forEach { m ->
                m.groupValues[1].split('/', '、').forEach { x -> al.add(x.trim()) }
            }
            if (base.contains("/")) {
                al.clear()
                base.split('/').forEach { x -> if (x.trim().isNotEmpty()) al.add(x.trim()) }
            }
            if (base.length >= 3 && "黄绿白嫩老小红大鲜".contains(base[0])) al.add(base.substring(1))
            if (a.id == "jianjiao") al.add("青椒")
            out.add(Entry(a.id, a.amt, al.filter { it.isNotBlank() }.distinct().sortedByDescending { it.length }))
        }
        return out
    }

    private fun enrichStep(text: String, entries: List<Entry>, used: HashSet<String>): String {
        val cands = ArrayList<Hit>()
        for (e in entries) {
            if (e.id in used) continue
            for (a in e.aliases) {
                var idx = text.indexOf(a)
                while (idx >= 0) {
                    if (!badCtx(text, idx, a, idx + a.length)) {
                        cands.add(Hit(idx, idx + a.length, e, a))
                    }
                    idx = text.indexOf(a, idx + 1)
                }
            }
        }
        if (cands.isEmpty()) return text
        cands.sortWith(compareBy<Hit>({ it.pos }, { -it.alias.length }))
        val occ = ArrayList<Hit>()
        for (c in cands) {
            if (occ.any { !(c.end <= it.pos || c.pos >= it.end) }) continue
            if (insideParen(text, c.pos)) continue
            occ.add(c)
        }
        occ.sortBy { it.pos }
        val ins = ArrayList<Ins>()
        val localUsed = HashSet<String>()
        for (o in occ) {
            if (o.entry.id in used || o.entry.id in localUsed) continue
            if (o.entry.amt.isBlank()) continue
            var end = o.end
            if (end < text.length && SUFFIX.contains(text[end]) && !(o.alias == "辣椒" && text[end] == '油')) end += 1
            val after = text.substring(end, min(text.length, end + 10))
            val before = text.substring(max(0, o.pos - 8), o.pos)
            if (AFTER_Q.containsMatchIn(after) || BEFORE_Q.containsMatchIn(before)) continue
            if (NO_BEFORE.containsMatchIn(before)) continue
            if (VAGUE_AFTER.containsMatchIn(after) || VAGUE_BEFORE.containsMatchIn(before)) continue
            ins.add(Ins(end, "（${o.entry.amt}）"))
            localUsed.add(o.entry.id)
            used.add(o.entry.id)
        }
        if (ins.isEmpty()) return text
        var res = text
        for (i in ins.sortedByDescending { it.pos }) {
            res = res.substring(0, i.pos) + i.text + res.substring(i.pos)
        }
        return res
    }

    private fun insideParen(text: String, pos: Int): Boolean {
        var depth = 0
        for (i in 0 until pos) {
            val c = text[i]
            if (c == '（' || c == '(') depth++
            if (c == '）' || c == ')') depth = max(0, depth - 1)
        }
        return depth > 0
    }

    private fun badCtx(text: String, pos: Int, a: String, end: Int): Boolean {
        val prev = if (pos > 0) text[pos - 1] else '\u0000'
        val nxt = if (end < text.length) text[end] else '\u0000'
        if (a == "油" && (prev != '\u0000' && "酱蚝香椒黄芝麻猪牛".contains(prev) || "麦炸条面筋泼".contains(nxt))) return true
        if (a == "盐" && ("水焗蛋".contains(nxt) || prev == '淡')) return true
        if (a == "糖" && ("色醋蒜".contains(nxt) || "焦冰红".contains(prev))) return true
        if (a == "醋" && "米陈白".contains(prev)) return true
        if (a == "葱" && "洋韭蒜大".contains(prev)) return true
        return false
    }
}
