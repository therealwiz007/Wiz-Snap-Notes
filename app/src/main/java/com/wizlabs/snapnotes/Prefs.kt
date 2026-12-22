package com.wizlabs.snapnotes

import android.content.Context

/** Tiny app preferences (On this day dismissal). */
object Prefs {
    private fun p(c: Context) = c.applicationContext.getSharedPreferences("snapnotes_ui", Context.MODE_PRIVATE)
    /** Day start (ms) for which the On this day card was hidden, or 0. */
    fun otdDismissed(c: Context): Long = p(c).getLong("otd_dismissed_day", 0L)
    /** The stamp look chosen on the Stamp style screen. */
    fun stampStyle(c: Context): com.wizlabs.snapnotes.engine.StampStyle =
        com.wizlabs.snapnotes.engine.StampStyle.decode(p(c).getString("stamp_style", null))
    fun setStampStyle(c: Context, s: com.wizlabs.snapnotes.engine.StampStyle) { p(c).edit().putString("stamp_style", s.encode()).apply() }
    fun dismissOtd(c: Context, day: Long) { p(c).edit().putLong("otd_dismissed_day", day).apply() }
}
