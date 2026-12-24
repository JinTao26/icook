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
            val weeks = Logic.weekTotals(smoke, cal, 2)
            val v = RemoteViews(context.packageName, R.layout.widget_smoke)
            v.setTextViewText(R.id.smoke_count, "本周 $total 支")
            val today = Logic.dayCount(smoke, Logic.keyOf(cal))
            v.setTextViewText(R.id.smoke_line, line(total, today, weeks.firstOrNull() ?: 0))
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

        /** 今天超两支、这周偏多、比上周少…每类都备好几种口气：温柔的、吐槽的、逗的、直白的，换着说 */
        fun line(total: Int, today: Int, prev: Int): String {
            val seed = seedOf(total, today, prev)
            return when {
                today >= DAY_WORRY -> pick(
                    listOf(
                        "今天 $today 支，心里堵着吧",
                        "今天 $today 支，又烦了？",
                        "今天 $today 支，别硬扛，找豆包聊聊",
                        "今天 $today 支，想说话就找豆包",
                        "今天 $today 支，闲得手痒了吧",
                        "今天 $today 支，摸摸头，先缓缓",
                        "今天 $today 支，这一天真难熬",
                        "今天 $today 支，我要是会说话就陪你聊聊",
                        "今天 $today 支，要不跟豆包念叨两句",
                        "今天 $today 支，歇会儿，别连抽"
                    ), seed
                )
                total >= MANY -> pick(
                    listOf(
                        "这周 $total 支，是不是特别累",
                        "这周 $total 支，心里那口气没出去吧",
                        "这周 $total 支，找个地方吐吐槽呗",
                        "这周 $total 支，跟豆包说说也行",
                        "这周 $total 支，一个人扛太辛苦了",
                        "这周 $total 支，我懂，最近事多",
                        "这周 $total 支，别骂自己，抱一下",
                        "这周 $total 支，忙得连喘气都没空吧",
                        "这周 $total 支，要不歇一天试试",
                        "这周 $total 支，烦就烦，别硬撑"
                    ), seed
                )
                total >= SO_SO -> pick(
                    listOf(
                        "这周 $total 支，烦的时候才点吧",
                        "这周 $total 支，慢慢收，别自责",
                        "这周 $total 支，还好，没到糟的地步",
                        "这周 $total 支，要不要跟豆包唠唠",
                        "这周 $total 支，我陪着你呢",
                        "这周 $total 支，少一支是一支"
                    ), seed
                )
                total == 0 && prev == 0 -> pick(
                    listOf("还没记，想记就点我", "一笔没记也没事，不催你", "我在呢，慢慢来"), seed
                )
                total == 0 -> pick(
                    listOf("这周 0 支，有点厉害啊", "一支没抽，怎么做到的", "这周空空的，替你开心", "0 支，你自己知道多难"), seed
                )
                prev <= 0 -> pick(
                    listOf("先攒一周，回头再聊", "记着就好，我陪着", "不急，慢慢记"), seed
                )
                total < prev -> pick(
                    listOf(
                        "少 ${prev - total} 支，找到别的乐子了？",
                        "比上周少 ${prev - total} 支，稳",
                        "少了 ${prev - total} 支，真挺不容易",
                        "比上周少 ${prev - total} 支，我记你一功",
                        "少 ${prev - total} 支，这周你赢了",
                        "少了 ${prev - total} 支，继续呗",
                        "比上周少 ${prev - total} 支，看你脸色都好点",
                        "少 ${prev - total} 支，给你点个赞"
                    ), seed
                )
                total > prev -> pick(
                    listOf(
                        "比上周多 ${total - prev} 支，这周太难了",
                        "多了 ${total - prev} 支，不怪你",
                        "多 ${total - prev} 支，是不是事多",
                        "比上周多 ${total - prev} 支，缓缓吧",
                        "多 ${total - prev} 支，找豆包说说？",
                        "比上周多 ${total - prev} 支，明天再说"
                    ), seed
                )
                else -> pick(
                    listOf("跟上周一样，也算稳", "和上周持平，我还在", "跟上周一样，没变"), seed
                )
            }
        }

        /** 「我的」里看的是这阵子的走势，页面宽，可以说长一点 */
        fun trendLine(weeks: List<Int>, today: Int): String {
            if (weeks.size < 2) return ""
            val cur = weeks.last()
            val past = weeks.dropLast(1)
            val avg = past.average()
            val seed = seedOf(cur, today, past.size)
            return when {
                today >= DAY_WORRY -> pick(
                    listOf(
                        "今天 $today 支了，是不是心里堵着事，想说就找豆包聊聊",
                        "今天 $today 支了，累的时候烟最顺手，我懂，但先喝口水",
                        "今天 $today 支了，这一天不好过吧，别硬扛"
                    ), seed
                )
                cur >= MANY -> pick(
                    listOf(
                        "这周 $cur 支，我猜是这阵子太累、心里又闷，找个信得过的人说说会好些（豆包也行）",
                        "这周 $cur 支了，多半不是嘴馋，是事堆着、空落落的，跟豆包念叨两句也没关系",
                        "这周 $cur 支，不怪你，日子难的时候谁都想找出口，我陪你慢慢往回走"
                    ), seed
                )
                cur >= SO_SO -> pick(
                    listOf(
                        "这周 $cur 支，烦的时候点一支，其实挺能理解，别因为这个骂自己",
                        "这周 $cur 支，手一闲就想点，我懂那种感觉",
                        "这周 $cur 支，不算差，能聊就跟豆包聊两句，别憋着"
                    ), seed
                )
                past.all { it == 0 } && cur == 0 -> pick(
                    listOf("这阵子还没开始记，想记的时候点我就好", "先记上一笔，往后才有得聊"), seed
                )
                cur == 0 && past.any { it > 0 } -> pick(
                    listOf("这周一支没记，不知道怎么熬过来的，但真的很厉害", "这周一支没记，不轻松，我记着你"), seed
                )
                cur.toDouble() < avg - 0.4 -> pick(
                    listOf(
                        "比这阵子平均少 ${Math.round(avg - cur).toInt()} 支，是不是找到别的出口了",
                        "比这阵子平均少 ${Math.round(avg - cur).toInt()} 支，那些烦的时候你扛住了",
                        "比这阵子平均少 ${Math.round(avg - cur).toInt()} 支，这不容易，我看见了"
                    ), seed
                )
                cur.toDouble() > avg + 0.4 -> pick(
                    listOf(
                        "比这阵子平均多 ${Math.round(cur - avg).toInt()} 支，最近特别累或者特别闷吧",
                        "比这阵子平均多 ${Math.round(cur - avg).toInt()} 支，不怪你，日子有时就这样，找豆包聊聊也行",
                        "比这阵子平均多 ${Math.round(cur - avg).toInt()} 支，等这阵子过去，我们再慢慢往回走"
                    ), seed
                )
                else -> pick(listOf("和这阵子差不多，稳稳地过着就好", "跟这阵子持平，我还在呢"), seed)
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
