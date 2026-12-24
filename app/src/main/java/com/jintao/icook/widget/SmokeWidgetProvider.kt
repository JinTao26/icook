package com.jintao.icook.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.jintao.icook.R
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Store
import java.util.Calendar

/** 桌件说话时的现场：几天、几支、差多少，先说事实 */
data class Scene(
    val total: Int,
    val today: Int,
    val prev: Int,
    val yest: Int,
    val streak: Int,
    val gap: Int,
    val entries: Int,
    val hour: Int,
    val seed: Int
)

/**
 * 桌面磁贴：只显示本周支数，点一下加一支，小字撤一支。
 * 点击落到 SmokeTapReceiver，provider 只管绘制和刷新。
 */
class SmokeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { mgr.updateAppWidget(it, render(context)) }
        // 桌件定时刷新时顺手把通知栏数字也校一遍，跨天跨周不会停旧数
        if (Store(context).smokeNotif()) SmokeNotifier.show(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_PINNED) {
            android.widget.Toast.makeText(context, "已经放到桌面了", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val ACTION_ADD = "com.jintao.icook.SMOKE_ADD"
        const val ACTION_UNDO = "com.jintao.icook.SMOKE_UNDO"
        const val ACTION_PINNED = "com.jintao.icook.SMOKE_PINNED"

        /** 一天 3 支就到顶了，再往上柱子不再长 */
        private const val DAY_CAP = 3

        /** 一周到 7 支就该缓一缓，到 14 支是真该担心了 */
        private const val SO_SO = 7

        /** 一天超过两支就该当回事了 */
        private const val DAY_WORRY = 3
        private const val MANY = 14

        /** App 里改过数字，就把桌面上已有的磁贴一起刷了 */
        fun refresh(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, SmokeWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val v = render(context)
            ids.forEach { mgr.updateAppWidget(it, v) }
        }

        /** 磁贴长什么样：看板娘 + 本周数字 + 撤销 + 一周七格 + 一句话 */
        fun render(context: Context): RemoteViews {
            val cal = Calendar.getInstance()
            val smoke = Store(context).smoke()
            val days = Logic.weekCounts(smoke, Logic.weekKeys(cal))
            val total = Logic.weekTotal(smoke, cal)
            val v = RemoteViews(context.packageName, R.layout.widget_smoke)
            v.setTextViewText(R.id.smoke_count, "本周 $total 支")
            val scene = sceneOf(smoke, cal)
            val said = lineOf(scene) { Store(context).praiseAllowed(Logic.keyOf(cal)) }
            v.setTextViewText(R.id.smoke_line, said)
            v.setViewVisibility(R.id.smoke_line, if (said.isBlank()) android.view.View.GONE else android.view.View.VISIBLE)
            v.setImageViewBitmap(R.id.smoke_chart, chart(days))
            v.setOnClickPendingIntent(R.id.smoke_root, tap(context, ACTION_ADD, 1))
            v.setOnClickPendingIntent(R.id.smoke_undo, tap(context, ACTION_UNDO, 2))
            v.setViewVisibility(R.id.smoke_undo, if (total > 0) android.view.View.VISIBLE else android.view.View.GONE)
            return v
        }

        /** 手画的一周小图：七根柱，一天 3 支就满格，今天那根颜色更重 */
        fun chart(days: List<Int>): android.graphics.Bitmap {
            val w = 520
            val h = 260
            val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val cv = android.graphics.Canvas(bmp)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            val todayIdx = ((java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7)
            val slot = w / 7f
            val baseY = h - 6f
            val topY = 10f
            val barW = slot * 0.54f
            val radius = barW / 2f

            // 基线
            p.style = android.graphics.Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = 0xFFF3E3E7.toInt()
            cv.drawLine(4f, baseY, w - 4f, baseY, p)

            days.forEachIndexed { i, n ->
                val cx = slot * i + slot / 2f
                val isToday = i == todayIdx
                val filled = n.coerceAtMost(DAY_CAP)
                if (filled > 0) {
                    val bh = (baseY - topY) * filled / DAY_CAP
                    val rect = android.graphics.RectF(cx - barW / 2, baseY - bh, cx + barW / 2, baseY)
                    p.style = android.graphics.Paint.Style.FILL
                    p.shader = android.graphics.LinearGradient(
                        0f, baseY - bh, 0f, baseY,
                        if (isToday) 0xFFDB5A74.toInt() else 0xFFEDA3B0.toInt(),
                        if (isToday) 0xFF9E1B3A.toInt() else 0xFFC7425E.toInt(),
                        android.graphics.Shader.TileMode.CLAMP
                    )
                    cv.drawRoundRect(rect, radius, radius, p)
                    p.shader = null
                } else {
                    p.style = android.graphics.Paint.Style.FILL
                    p.color = if (isToday) 0xFFEBD3D9.toInt() else 0xFFF4E7EA.toInt()
                    cv.drawCircle(cx, baseY - barW * 0.42f, barW * 0.30f, p)
                }
            }
            return bmp
        }

        /** 同一件事准备一堆短句，按日期和数字轮着来，句子都控制在一行以内 */
        private fun pick(list: List<String>, seed: Int): String =
            if (list.isEmpty()) "" else list[Math.floorMod(seed, list.size)]

        private fun seedOf(total: Int, today: Int, prev: Int = 0): Int {
            val c = Calendar.getInstance()
            return c.get(Calendar.DAY_OF_YEAR) * 31 + total * 7 + today * 3 + prev
        }

        /**
         * 桌件那句话要用的现场：先把事实摆出来（几天、几支、差多少），再说半句。
         * 语气统一成「闷、直、不哄人」：不用您、不用感叹号、不说加油、不评判人。
         */
        fun sceneOf(smoke: Set<String>, cal: Calendar): Scene {
            val t = Logic.keyOf(cal)
            val today = Logic.dayCount(smoke, t)
            val yc = cal.clone() as Calendar
            yc.add(Calendar.DAY_OF_MONTH, -1)
            val yest = Logic.dayCount(smoke, Logic.keyOf(yc))
            val prevWeek = Logic.weekTotals(smoke, cal, 2).firstOrNull() ?: 0
            val total = Logic.weekTotal(smoke, cal)

            // 连续几天在降（含今天）
            var streak = if (today > 0) 1 else 0
            var cur = today
            val probe = cal.clone() as Calendar
            if (today > 0) {
                for (day in 1..6) {
                    probe.add(Calendar.DAY_OF_MONTH, -1)
                    val n = Logic.dayCount(smoke, Logic.keyOf(probe))
                    if (n < cur) {
                        streak += 1
                        cur = n
                    } else {
                        break
                    }
                }
            }

            // 今天之前空了多少天（最多看 60 天）
            var gap = 0
            val g = cal.clone() as Calendar
            for (i in 1..60) {
                g.add(Calendar.DAY_OF_MONTH, -1)
                if (Logic.dayCount(smoke, Logic.keyOf(g)) > 0) break
                gap += 1
            }

            val entries = smoke.count { (it.substringAfter('#', "0").toIntOrNull() ?: 0) > 0 }
            return Scene(
                total = total,
                today = today,
                prev = prevWeek,
                yest = yest,
                streak = streak,
                gap = gap,
                entries = entries,
                hour = cal.get(Calendar.HOUR_OF_DAY),
                seed = seedOf(total, today, prevWeek)
            )
        }

        /** 桌件里的那句话。夸有配额，平静的时候只报数，偶尔干脆不说 */
        fun lineOf(s: Scene, praise: () -> Boolean): String {
            val d = s.prev - s.total
            val said = when {
                s.entries <= 1 && s.today == 1 -> pick(
                    listOf(
                        "记上了。抽一次点一下。",
                        "第一支进来了。这是起点。",
                        "好，从现在有个底了。"
                    ), s.seed
                )
                s.gap >= 3 && s.today >= 1 -> pick(
                    listOf(
                        "停了 ${s.gap} 天，今天 ${s.today} 支。",
                        "断了又接上，常见。接着记。",
                        "停过 ${s.gap} 天，这事不因为今天消失。"
                    ), s.seed
                )
                s.hour < 5 && s.today >= 1 -> pick(
                    listOf(
                        "凌晨 ${s.hour} 点，这烟不是为了抽。",
                        "这个点了，早点睡。",
                        "半夜的烟，帮不上忙。"
                    ), s.seed
                )
                s.today >= DAY_WORRY -> pick(
                    listOf(
                        "今天 ${s.today} 支。先别点下一支。",
                        "今天 ${s.today} 支，这会儿不是想抽。",
                        "今天到这儿吧。",
                        "今天 ${s.today} 支，手不知道往哪放吧。",
                        "今天 ${s.today} 支，我不拦，你自己看。",
                        "今天这个数，眼熟吗。",
                        "今天 ${s.today} 支，洗个手再回来。",
                        "今天 ${s.today} 支，留到真想抽的那支。"
                    ), s.seed
                )
                s.yest > s.today -> pick(
                    listOf(
                        "昨天 ${s.yest}，今天 ${s.today}。",
                        "昨天 ${s.yest} 支，今天 ${s.today} 支。就这样。",
                        "今天消停些了。"
                    ), s.seed
                )
                s.streak >= 3 -> if (praise())
                    pick(listOf("连着 ${s.streak} 天在降。这条线好看。", "连着 ${s.streak} 天往下了，别松。"), s.seed)
                else "连着 ${s.streak} 天在降。"
                s.prev > 0 && d > 0 -> if (praise())
                    pick(
                        listOf(
                            "上周 ${s.prev}，这周 ${s.total}。少 $d 支。",
                            "少了 $d 支，我记下来了。",
                            "烟灰缸满得慢了点。",
                            "$d 支。不算成就，但确实少了。"
                        ), s.seed
                    )
                else pick(listOf("上周 ${s.prev}，这周 ${s.total}。", "$d 支，数字自己说话。"), s.seed)
                s.prev > 0 && d == 0 -> pick(
                    listOf("和上周一样，${s.total} 支。", "持平。不坏，也没好。"), s.seed
                )
                s.prev > 0 && d < 0 -> pick(
                    listOf(
                        "这周 ${s.total}，上周 ${s.prev}。多 ${-d} 支。",
                        "涨了。我不问为什么。",
                        "多了 ${-d} 支。要有原因，另说。"
                    ), s.seed
                )
                s.total == 0 -> pick(
                    listOf("这周 0 支。", "这周空着。", "0 支。怎么过来的你自己知道。"), s.seed
                )
                else -> pick(listOf("这周 ${s.total} 支，记着。", "${s.total} 支，还在记。"), s.seed)
            }
            // 偶尔什么都不说，只留个数
            if (said.isNotEmpty() && s.seed % 5 == 0 &&
                !said.startsWith("今天") && !said.startsWith("停了") && !said.startsWith("记上")
            ) return ""
            return said
        }

        /** 「我的」里那句稍长一点，还是数字优先 */
        fun trendLine(weeks: List<Int>, today: Int): String {
            if (weeks.size < 2) return ""
            val cur = weeks.last()
            val prev = weeks[weeks.size - 2]
            val d = prev - cur
            return when {
                cur == 0 -> "这周 0 支。"
                today >= DAY_WORRY -> "今天 $today 支，这个数先停一下。"
                d > 0 -> "上周 $prev，这周 $cur。少了 $d 支。"
                d == 0 -> "和上周一样，$cur 支。稳着也算本事，想往下走得动一动。"
                else -> "这周 $cur，上周 $prev。多了 ${-d} 支。要有原因另说，没原因有点可惜。"
            }
        }

        private fun tap(context: Context, action: String, code: Int, from: String = "widget"): PendingIntent {
            val i = Intent(context, SmokeTapReceiver::class.java).setAction(action).putExtra("from", from)
            return PendingIntent.getBroadcast(
                context, code, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /** 把磁贴钉到桌面；钉成功会回调 ACTION_PINNED */
        fun pin(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            if (android.os.Build.VERSION.SDK_INT < 26 || !mgr.isRequestPinAppWidgetSupported) {
                android.widget.Toast.makeText(
                    context,
                    "这个桌面不让 App 自己加小部件：长按桌面 → 小部件 → iCook 记一支",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return
            }
            val cb = PendingIntent.getBroadcast(
                context, 3,
                Intent(context, SmokeWidgetProvider::class.java).setAction(ACTION_PINNED),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val ok = mgr.requestPinAppWidget(
                ComponentName(context, SmokeWidgetProvider::class.java), null, cb
            )
            if (!ok) {
                android.widget.Toast.makeText(
                    context,
                    "这个桌面不让 App 自己加小部件：长按桌面 → 小部件 → iCook 记一支",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
