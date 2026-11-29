package com.wizlabs.snapnotes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class OnThisDayTest {
    private val tz = TimeZone.getTimeZone("UTC")
    private fun ms(y: Int, m: Int, d: Int, h: Int = 12) = Calendar.getInstance(tz).apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis
    private fun item(id: Long, y: Int, m: Int, d: Int) = OnThisDay.Item(id, ms(y, m, d), "h$id")

    @Test fun yearAgo() {
        val h = OnThisDay.find(listOf(item(1, 2025, 11, 29), item(2, 2025, 11, 28)), ms(2026, 11, 29), tz)!!
        assertEquals(1L, h.item.visitId); assertEquals(OnThisDay.Unit.YEAR, h.unit); assertEquals(1, h.n)
    }
    @Test fun nearestYearWins() {
        val h = OnThisDay.find(listOf(item(1, 2022, 5, 5), item(2, 2024, 5, 5)), ms(2026, 5, 5), tz)!!
        assertEquals(2L, h.item.visitId); assertEquals(2, h.n)
    }
    @Test fun monthFallback() {
        val h = OnThisDay.find(listOf(item(1, 2026, 10, 29)), ms(2026, 11, 29), tz)!!
        assertEquals(OnThisDay.Unit.MONTH, h.unit)
    }
    @Test fun monthFallbackClampsShortMonth() {
        // 31 May -> previous month has 30 days: matches 30 April
        val h = OnThisDay.find(listOf(item(1, 2026, 4, 30)), ms(2026, 5, 31), tz)!!
        assertEquals(OnThisDay.Unit.MONTH, h.unit)
    }
    @Test fun weekFallback() {
        val h = OnThisDay.find(listOf(item(1, 2026, 11, 22)), ms(2026, 11, 29), tz)!!
        assertEquals(OnThisDay.Unit.WEEK, h.unit)
    }
    @Test fun yearBeatsMonthAndWeek() {
        val h = OnThisDay.find(listOf(item(1, 2026, 10, 29), item(2, 2026, 11, 22), item(3, 2025, 11, 29)), ms(2026, 11, 29), tz)!!
        assertEquals(OnThisDay.Unit.YEAR, h.unit)
    }
    @Test fun nothingWhenNoMatchOrEmpty() {
        assertNull(OnThisDay.find(emptyList(), ms(2026, 11, 29), tz))
        assertNull(OnThisDay.find(listOf(item(1, 2026, 11, 20)), ms(2026, 11, 29), tz))
    }
    @Test fun todayItselfIsNotAMemory() = assertNull(OnThisDay.find(listOf(item(1, 2026, 11, 29)), ms(2026, 11, 29), tz))
    @Test fun leapDayMeetsEarlierLeapDay() {
        val h = OnThisDay.find(listOf(item(1, 2024, 2, 29), item(2, 2025, 2, 28)), ms(2028, 2, 29), tz)!!
        assertEquals(1L, h.item.visitId); assertEquals(OnThisDay.Unit.YEAR, h.unit); assertEquals(4, h.n)
    }
    @Test fun leapDayWithoutEarlierLeapFallsBack() {
        val h = OnThisDay.find(listOf(item(1, 2025, 2, 28), item(2, 2028, 1, 29)), ms(2028, 2, 29), tz)
        assertNotNull(h); assertEquals(OnThisDay.Unit.MONTH, h!!.unit)
    }
}
