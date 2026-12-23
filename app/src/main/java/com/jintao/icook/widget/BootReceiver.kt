package com.jintao.icook.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jintao.icook.data.Store

/** 重启后把通知栏那条挂回去（用户自己开过才挂） */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (Store(context).smokeNotif()) SmokeNotifier.show(context)
    }
}
