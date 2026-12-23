package com.jintao.icook.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.jintao.icook.MainActivity
import com.jintao.icook.R
import com.jintao.icook.data.Logic
import com.jintao.icook.data.Store
import java.util.Calendar

/** 通知栏里的一条：显示本周支数，两个按钮直接加减，不响不震 */
object SmokeNotifier {

    private const val CHANNEL = "smoke_count"
    private const val ID = 1101

    fun canPost(ctx: Context): Boolean {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return if (Build.VERSION.SDK_INT >= 24) nm.areNotificationsEnabled() else true
    }

    fun show(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "本周记录", NotificationManager.IMPORTANCE_LOW)
            ch.setShowBadge(false)
            ch.enableVibration(false)
            ch.setSound(null, null)
            nm.createNotificationChannel(ch)
        }
        val weeks = Logic.weekTotals(Store(ctx).smoke(), Calendar.getInstance(), 2)
        val total = weeks.lastOrNull() ?: 0
        val prev = weeks.firstOrNull() ?: 0
        val v = android.widget.RemoteViews(ctx.packageName, R.layout.notif_smoke)
        v.setTextViewText(R.id.notif_title, "本周 $total 支")
        v.setTextViewText(R.id.notif_line, SmokeWidgetProvider.line(total, prev))
        v.setOnClickPendingIntent(R.id.notif_plus, tap(ctx, SmokeWidgetProvider.ACTION_ADD, 11))
        v.setOnClickPendingIntent(R.id.notif_root, tap(ctx, SmokeWidgetProvider.ACTION_ADD, 11))
        v.setOnClickPendingIntent(R.id.notif_minus, tap(ctx, SmokeWidgetProvider.ACTION_UNDO, 12))
        v.setOnClickPendingIntent(R.id.notif_girl, open(ctx))
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_smoke_dot)
            .setContentTitle("本周 $total 支")
            .setContentText(SmokeWidgetProvider.line(total, prev))
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(v)
            .setCustomBigContentView(v)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open(ctx))
            .build()
        n.flags = n.flags or Notification.FLAG_NO_CLEAR
        nm.notify(ID, n)
    }

    fun hide(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(ID)
    }

    private fun open(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 13, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun tap(ctx: Context, action: String, code: Int): PendingIntent = PendingIntent.getBroadcast(
        ctx, code, Intent(ctx, SmokeTapReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
