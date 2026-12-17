package com.tookmymeds.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * The whole logic of the app: a "day" runs from 4:00 to 4:00, and the meds
 * count as taken if they were marked since the last 4:00.
 */
object Meds {
    /** Set by the open screen so it redraws when something changes. */
    @Volatile
    var onChange: (() -> Unit)? = null

    /** The most recent 4:00 at or before `now`. */
    fun dayStart(now: Long = System.currentTimeMillis()): Long {
        val start = Calendar.getInstance()
        start.timeInMillis = now
        start.set(Calendar.HOUR_OF_DAY, Config.RESET_HOUR)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)
        start.set(Calendar.MILLISECOND, 0)
        if (start.timeInMillis > now) start.add(Calendar.DAY_OF_MONTH, -1)
        return start.timeInMillis
    }

    /** The next 4:00 after `now`. */
    fun nextReset(now: Long = System.currentTimeMillis()): Long {
        val next = Calendar.getInstance()
        next.timeInMillis = dayStart(now)
        next.add(Calendar.DAY_OF_MONTH, 1)
        return next.timeInMillis
    }

    fun taken(context: Context): Boolean {
        val at = Store(context).takenAt
        val now = System.currentTimeMillis()
        // A time in the future (the clock was changed) does not count.
        return at in dayStart(now)..now
    }

    fun mark(context: Context) {
        if (!taken(context)) Store(context).takenAt = System.currentTimeMillis()
        changed(context)
    }

    fun undo(context: Context) {
        Store(context).takenAt = 0L
        changed(context)
    }

    fun changed(context: Context) {
        MedsWidget.render(context)
        onChange?.invoke()
    }

    fun clock(time: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(time))
}
