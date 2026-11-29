package com.wizlabs.snapnotes

import android.content.Context

/** Tiny app preferences (On this day dismissal). */
object Prefs {
    private fun p(c: Context) = c.applicationContext.getSharedPreferences("snapnotes_ui", Context.MODE_PRIVATE)
    /** Day start (ms) for which the On this day card was hidden, or 0. */
    fun otdDismissed(c: Context): Long = p(c).getLong("otd_dismissed_day", 0L)
    fun dismissOtd(c: Context, day: Long) { p(c).edit().putLong("otd_dismissed_day", day).apply() }
}
