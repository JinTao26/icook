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
        if (store.smokeNotif()) SmokeNotifier.show(context)
    }
}
