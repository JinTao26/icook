package com.jintao.icook.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Store
import java.util.Calendar

/** 桌面磁贴的点击落点：加一支、撤一支，都直接读写本地存储并立刻重绘磁贴 */
class SmokeTapReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val delta = when (intent.action) {
            SmokeWidgetProvider.ACTION_ADD -> 1
            SmokeWidgetProvider.ACTION_UNDO -> -1
            else -> return
        }
        val store = Store(context)
        val today = Logic.keyOf(Calendar.getInstance())
        store.saveSmoke(Logic.bumpDay(store.smoke(), today, delta))
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, SmokeWidgetProvider::class.java))
        ids.forEach { mgr.updateAppWidget(it, SmokeWidgetProvider.render(context)) }
        // 通知栏点的那一下也要把通知本身重画，否则数字停在旧值
        if (store.smokeNotif()) SmokeNotifier.show(context)
        if (intent.getStringExtra("from") == "notif") {
            val cal = Calendar.getInstance()
            val t = Logic.weekTotal(store.smoke(), cal)
            val d = Logic.dayCount(store.smoke(), Logic.keyOf(cal))
            val msg = if (delta > 0) "记下了 · 今天 $d 支 / 本周 $t 支" else "撤了一支 · 本周 $t 支"
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
