package com.tookmymeds.app

import android.content.Context

/** What the app remembers on this phone. Nothing leaves the phone. */
class Store(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("tookmymeds", Context.MODE_PRIVATE)

    /** When the meds were last marked as taken (phone time), or 0. */
    var takenAt: Long
        get() = prefs.getLong("takenAt", 0L)
        set(v) = prefs.edit().putLong("takenAt", v).apply()

    var updateStatus: String?
        get() = prefs.getString("updateStatus", null)
        set(v) = prefs.edit().putString("updateStatus", v).apply()
    var lastUpdateCheck: Long
        get() = prefs.getLong("lastUpdateCheck", 0L)
        set(v) = prefs.edit().putLong("lastUpdateCheck", v).apply()
}
