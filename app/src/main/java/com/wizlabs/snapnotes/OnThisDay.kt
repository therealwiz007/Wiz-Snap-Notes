package com.wizlabs.snapnotes

import java.util.Calendar
import java.util.TimeZone

/** "On this day": a memory from the same date in an earlier year, else 1 month or 1 week ago. Pure date maths. */
object OnThisDay {
    enum class Unit { YEAR, MONTH, WEEK }
    data class Item(val visitId: Long, val createdMs: Long, val header: String)
    data class Hit(val item: Item, val unit: Unit, val n: Int)

    private fun cal(ms: Long, tz: TimeZone) = Calendar.getInstance(tz).apply { timeInMillis = ms }

    fun find(items: List<Item>, nowMs: Long, tz: TimeZone = TimeZone.getDefault()): Hit? {
        if (items.isEmpty()) return null
        val now = cal(nowMs, tz)
        val y = now.get(Calendar.YEAR); val m = now.get(Calendar.MONTH); val d = now.get(Calendar.DAY_OF_MONTH)
        val dated = items.map { it to cal(it.createdMs, tz) }
        // Same month + day in an earlier year (a Feb 29 only meets earlier Feb 29s). Nearest year first.
        dated.filter { (_, c) -> c.get(Calendar.YEAR) < y && c.get(Calendar.MONTH) == m && c.get(Calendar.DAY_OF_MONTH) == d }
            .maxByOrNull { (it, c) -> c.get(Calendar.YEAR) * 1_000_000_000_000L + it.createdMs % 1_000_000_000_000L }
            ?.let { (it, c) -> return Hit(it, Unit.YEAR, y - c.get(Calendar.YEAR)) }
        // One calendar month ago (day clamped to the end of a shorter month).
        val prev = cal(nowMs, tz).apply { set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, -1) }
        val pm = prev.get(Calendar.MONTH); val py = prev.get(Calendar.YEAR)
        val day = minOf(d, prev.getActualMaximum(Calendar.DAY_OF_MONTH))
        dated.filter { (_, c) -> c.get(Calendar.YEAR) == py && c.get(Calendar.MONTH) == pm && c.get(Calendar.DAY_OF_MONTH) == day }
            .maxByOrNull { it.first.createdMs }?.let { return Hit(it.first, Unit.MONTH, 1) }
        // Exactly one week ago.
        val wk = cal(nowMs, tz).apply { add(Calendar.DAY_OF_MONTH, -7) }
        dated.filter { (_, c) -> c.get(Calendar.YEAR) == wk.get(Calendar.YEAR) && c.get(Calendar.DAY_OF_YEAR) == wk.get(Calendar.DAY_OF_YEAR) }
            .maxByOrNull { it.first.createdMs }?.let { return Hit(it.first, Unit.WEEK, 1) }
        return null
    }
}

/** Events other screens post for Memo on Home (saved, mailed, deleted ...). Home takes the latest one when it appears. */
object MemoMailbox {
    @Volatile private var pending: com.wizlabs.snapnotes.engine.MemoEvent? = null
    @Volatile private var at = 0L
    fun post(e: com.wizlabs.snapnotes.engine.MemoEvent) { pending = e; at = System.currentTimeMillis() }
    /** The event posted in the last 2 minutes, once. */
    fun take(): com.wizlabs.snapnotes.engine.MemoEvent? {
        val e = pending; pending = null
        return if (e != null && System.currentTimeMillis() - at < 120_000L) e else null
    }
}
