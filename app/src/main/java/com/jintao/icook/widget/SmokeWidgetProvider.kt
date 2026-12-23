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
 * 桌面上的 1×1 记录磁贴：显示本周支数，点一下就加一支，右下角小字可以撤一支。
 * 不打开 App 也能记，这是它唯一的用途。
 */
class SmokeWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_ADD -> bump(context, 1)
            ACTION_UNDO -> bump(context, -1)
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { mgr.updateAppWidget(it, views(context)) }
    }

    private fun bump(context: Context, delta: Int) {
        val store = Store(context)
        val today = Logic.keyOf(Calendar.getInstance())
        store.saveSmoke(Logic.bumpDay(store.smoke(), today, delta))
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, SmokeWidgetProvider::class.java))
        ids.forEach { mgr.updateAppWidget(it, views(context)) }
    }

    private fun views(context: Context): RemoteViews {
        val store = Store(context)
        val week = Logic.weekCounts(store.smoke(), Logic.weekKeys(Calendar.getInstance()))
        val total = week.sum()
        val v = RemoteViews(context.packageName, R.layout.widget_smoke)
        v.setTextViewText(R.id.smoke_count, if (total > 0) "$total" else "0")
        v.setTextViewText(R.id.smoke_unit, if (total > 0) "本周 支" else "点一下记")
        v.setOnClickPendingIntent(R.id.smoke_root, broadcast(context, ACTION_ADD, 1))
        v.setOnClickPendingIntent(R.id.smoke_undo, broadcast(context, ACTION_UNDO, 2))
        v.setViewVisibility(R.id.smoke_undo, if (total > 0) android.view.View.VISIBLE else android.view.View.GONE)
        return v
    }

    private fun broadcast(context: Context, action: String, code: Int): PendingIntent {
        val i = Intent(context, SmokeWidgetProvider::class.java).setAction(action)
        return PendingIntent.getBroadcast(
            context, code, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_ADD = "com.jintao.icook.SMOKE_ADD"
        const val ACTION_UNDO = "com.jintao.icook.SMOKE_UNDO"
    }
}
