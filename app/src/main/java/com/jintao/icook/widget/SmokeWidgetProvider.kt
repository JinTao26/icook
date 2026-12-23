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

        /** 同一件事准备几句说法，按天数轮着来，不至于每天一模一样 */
        private fun pick(list: List<String>, seed: Int): String =
            if (list.isEmpty()) "" else list[Math.floorMod(seed, list.size)]

        private fun seedOf(total: Int, today: Int, prev: Int = 0): Int {
            val c = Calendar.getInstance()
            return c.get(Calendar.DAY_OF_YEAR) * 31 + total * 7 + today * 3 + prev
        }

        /** 今天超两支、这周偏多、比上周少…各给几句换着说 */
        fun line(total: Int, today: Int, prev: Int): String {
            val seed = seedOf(total, today, prev)
            return when {
                today >= DAY_WORRY -> pick(
                    listOf(
                        "今天 $today 支了，我有点担心",
                        "今天已经 $today 支了，喝口水，缓一下",
                        "今天 $today 支了，剩下的留给明天吧",
                        "今天 $today 支，我有点不放心"
                    ), seed
                )
                total >= MANY -> pick(
                    listOf(
                        "这周 $total 支，有点多了，我担心你身体",
                        "这周 $total 支，身体是自己的，悠着点",
                        "这周 $total 支了，能停就停一下吧",
                        "这周 $total 支，我看着有点揪心"
                    ), seed
                )
                total >= SO_SO -> pick(
                    listOf(
                        "这周 $total 支了，缓一缓吧",
                        "这周 $total 支，不算少了",
                        "这周 $total 支，别一口气连着抽"
                    ), seed
                )
                total == 0 && prev == 0 -> pick(
                    listOf("这周还没开始记", "还没开始，先记上就有数了"), seed
                )
                total == 0 -> pick(
                    listOf("这周还没记", "这周一条没记"), seed
                )
                prev <= 0 -> pick(
                    listOf("先记着，下周就能比了", "记着就好，下周有对比"), seed
                )
                total < prev -> pick(
                    listOf(
                        "比上周少 ${prev - total} 支，挺好的",
                        "比上周少 ${prev - total} 支，这就对味了",
                        "比上周少 ${prev - total} 支，稳着来",
                        "比上周少 ${prev - total} 支，我看见了"
                    ), seed
                )
                total > prev -> pick(
                    listOf(
                        "比上周多 ${total - prev} 支，别硬撑",
                        "比上周多 ${total - prev} 支，收着点",
                        "比上周多 ${total - prev} 支，是不是最近事多"
                    ), seed
                )
                else -> pick(listOf("和上周一样", "跟上周持平"), seed)
            }
        }

        /** 「我的」里看的是这阵子的走势：比前几周的平均少，就直说少 */
        fun trendLine(weeks: List<Int>, today: Int): String {
            if (weeks.size < 2) return ""
            val cur = weeks.last()
            val past = weeks.dropLast(1)
            val avg = past.average()
            val seed = seedOf(cur, today, past.size)
            return when {
                today >= DAY_WORRY -> pick(
                    listOf(
                        "今天 $today 支了，我有点担心",
                        "今天已经 $today 支了，喝口水，缓一下"
                    ), seed
                )
                cur >= MANY -> pick(
                    listOf(
                        "这周 $cur 支，有点多了，我担心你身体",
                        "这周 $cur 支，身体是自己的，悠着点"
                    ), seed
                )
                cur >= SO_SO -> pick(
                    listOf("这周 $cur 支了，缓一缓吧", "这周 $cur 支，不算少了"), seed
                )
                past.all { it == 0 } && cur == 0 -> "这阵子还没开始记"
                cur == 0 && past.any { it > 0 } -> pick(
                    listOf("这周一支没记，挺好的", "这周一支没记，稳住了"), seed
                )
                cur.toDouble() < avg - 0.4 -> pick(
                    listOf(
                        "比这阵子平均少 ${Math.round(avg - cur).toInt()} 支，挺好的",
                        "比这阵子平均少 ${Math.round(avg - cur).toInt()} 支，这就对味了"
                    ), seed
                )
                cur.toDouble() > avg + 0.4 -> pick(
                    listOf(
                        "比这阵子平均多 ${Math.round(cur - avg).toInt()} 支，别硬撑",
                        "比这阵子平均多 ${Math.round(cur - avg).toInt()} 支，收着点"
                    ), seed
                )
                else -> pick(listOf("和这阵子差不多", "跟这阵子持平"), seed)
            }
        }

        /** 手画的一周小图：七根柱，一天 3 支就满格，今天那根颜色更重 */

        /** 只说事实的一句：不劝、不夸、不往抽烟的场景里带 */

        /** 「我的」里看的是这阵子的走势：比前几周的平均少，就直说少 */



        private fun tap(context: Context, action: String, code: Int): PendingIntent {
            val i = Intent(context, SmokeTapReceiver::class.java).setAction(action)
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
