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

        /** 磁贴长什么样：一周七天的柱子，周一到周日，今天更重 */
        fun render(context: Context): RemoteViews {
            val days = Logic.weekCounts(Store(context).smoke(), Logic.weekKeys(Calendar.getInstance()))
            val v = RemoteViews(context.packageName, R.layout.widget_smoke)
            v.setTextViewText(R.id.smoke_count, "${days.sum()}")
            v.setImageViewBitmap(R.id.smoke_chart, chart(days))
            v.setOnClickPendingIntent(R.id.smoke_root, tap(context, ACTION_ADD, 1))
            return v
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

        /** 手画的一张七日小图：柱高是当天支数，柱顶标数字，今天颜色更重 */
        fun chart(days: List<Int>): android.graphics.Bitmap {
            val w = 560
            val h = 400
            val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val cv = android.graphics.Canvas(bmp)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            val labels = listOf("一", "二", "三", "四", "五", "六", "日")
            val todayIdx = ((java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7)
            val maxV = (days.maxOrNull() ?: 0).coerceAtLeast(1)
            val slot = w / 7f
            val baseY = h - 58f
            val topY = 46f
            val barW = slot * 0.50f
            val radius = barW / 2f

            // 基线
            p.style = android.graphics.Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = 0xFFF3E3E7.toInt()
            cv.drawLine(6f, baseY, w - 6f, baseY, p)

            days.forEachIndexed { i, n ->
                val cx = slot * i + slot / 2f
                val isToday = i == todayIdx
                if (n > 0) {
                    val bh = ((baseY - topY) * n / maxV).coerceAtLeast(barW * 0.9f)
                    val rect = android.graphics.RectF(cx - barW / 2, baseY - bh, cx + barW / 2, baseY)
                    p.style = android.graphics.Paint.Style.FILL
                    p.shader = android.graphics.LinearGradient(
                        0f, baseY - bh, 0f, baseY,
                        if (isToday) 0xFFD6506B.toInt() else 0xFFE8909F.toInt(),
                        if (isToday) 0xFF9E1B3A.toInt() else 0xFFC7425E.toInt(),
                        android.graphics.Shader.TileMode.CLAMP
                    )
                    cv.drawRoundRect(rect, radius, radius, p)
                    p.shader = null
                    // 柱顶数字
                    p.style = android.graphics.Paint.Style.FILL
                    p.color = if (isToday) 0xFF9E1B3A.toInt() else 0xFFB0737F.toInt()
                    p.textSize = 46f
                    p.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    p.textAlign = android.graphics.Paint.Align.CENTER
                    cv.drawText("$n", cx, baseY - bh - 12f, p)
                } else {
                    // 没抽：底座一个小圆点
                    p.style = android.graphics.Paint.Style.FILL
                    p.color = if (isToday) 0xFFE5C2CA.toInt() else 0xFFF1E3E6.toInt()
                    cv.drawCircle(cx, baseY - radius * 0.6f, barW * 0.30f, p)
                }
                // 星期几
                p.style = android.graphics.Paint.Style.FILL
                p.textSize = 38f
                p.typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.DEFAULT,
                    if (isToday) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
                )
                p.color = if (isToday) 0xFFC7425E.toInt() else 0xFFC3AFB6.toInt()
                p.textAlign = android.graphics.Paint.Align.CENTER
                cv.drawText(labels[i], cx, h - 18f, p)
            }
            return bmp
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
