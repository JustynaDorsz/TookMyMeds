package com.tookmymeds.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews

/**
 * The home-screen circle. Red until it is tapped, then green; red again at 4:00.
 * Tapping it does not open the app.
 */
class MedsWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        render(context)
        Updater.checkSoon(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_MARK -> Meds.mark(context)
            // The 4:00 alarm, a restart, an app update or a clock change: draw again and plan the next reset.
            ACTION_RESET,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> Meds.changed(context)
            else -> super.onReceive(context, intent)
        }
    }

    companion object {
        const val ACTION_MARK = "com.tookmymeds.app.MARK"
        const val ACTION_RESET = "com.tookmymeds.app.RESET"

        /** Redraws every TookMyMeds widget and makes sure the next 4:00 reset is planned. */
        fun render(context: Context) {
            val app = context.applicationContext
            scheduleReset(app)

            val manager = AppWidgetManager.getInstance(app)
            val ids = manager.getAppWidgetIds(ComponentName(app, MedsWidget::class.java))
            if (ids.isEmpty()) return

            val taken = Meds.taken(app)
            val views = RemoteViews(app.packageName, R.layout.widget_meds)
            views.setImageViewBitmap(R.id.widget_circle, Art.bitmap(taken, 256))
            views.setTextViewText(R.id.widget_label, if (taken) Meds.clock(Store(app).takenAt) else "")
            val mark = Intent(app, MedsWidget::class.java).setAction(ACTION_MARK)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getBroadcast(app, 0, mark, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            manager.updateAppWidget(ids, views)
        }

        /** Asks Android to wake the widget at the next 4:00. Safe to call often. */
        private fun scheduleReset(context: Context) {
            val alarms = context.getSystemService(AlarmManager::class.java) ?: return
            val reset = Intent(context, MedsWidget::class.java).setAction(ACTION_RESET)
            val pending = PendingIntent.getBroadcast(
                context, 1, reset, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val at = Meds.nextReset() + 1000L
            try {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
                    alarms.setExactAndAllowWhileIdle(AlarmManager.RTC, at, pending)
                } else {
                    alarms.setAndAllowWhileIdle(AlarmManager.RTC, at, pending)
                }
            } catch (e: SecurityException) {
                alarms.set(AlarmManager.RTC, at, pending)
            }
        }
    }
}
