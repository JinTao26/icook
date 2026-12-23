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

        /** 磁贴长什么样：看板娘 + 本周数字 + 撤销 + 一周七格 + 一句话 */
        fun render(context: Context): RemoteViews {
            val cal = Calendar.getInstance()
            val smoke = Store(context).smoke()
            val days = Logic.weekCounts(smoke, Logic.weekKeys(cal))
            val total = Logic.weekTotal(smoke, cal)
            val weeks = Logic.weekTotals(smoke, cal, 2)
            val v = RemoteViews(context.packageName, R.layout.widget_smoke)
            v.setTextViewText(R.id.smoke_count, "本周 $total 支")
            v.setTextViewText(R.id.smoke_line, line(total, weeks.firstOrNull() ?: 0))
            v.setImageViewBitmap(R.id.smoke_chart, chart(days))
            v.setOnClickPendingIntent(R.id.smoke_root, tap(context, ACTION_ADD, 1))
            v.setOnClickPendingIntent(R.id.smoke_undo, tap(context, ACTION_UNDO, 2))
            return v
        }

        /** 手画的一周小图：七根柱，一天 3 支就满格，今天那根颜色更重 */
        fun chart(days: List<Int>): android.graphics.Bitmap {
            val w = 560
            val h = 300
            val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val cv = android.graphics.Canvas(bmp)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            val todayIdx = ((java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7)
            val slot = w / 7f
            val baseY = h - 6f
            val topY = 40f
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

        /** 一句陪着的话：只说事实，不催不改口气 */
        fun line(total: Int, prev: Int): String = when {
            total == 0 && prev == 0 -> "还没开始记，我在这儿等你"
            total == 0 -> "这周还没抽，正好陪我喝口茶"
            prev > 0 && total < prev -> "比上周少了 ${prev - total} 支，稳着来"
            prev > 0 && total > prev -> "比上周多了 ${total - prev} 支，我在旁边陪着"
            total <= 3 -> "记着呢，我陪你"
            else -> "慢慢来，不着急"
        }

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
