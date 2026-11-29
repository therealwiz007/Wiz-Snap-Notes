package com.wizlabs.snapnotes

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TimelineTest {
    private fun ms(y: Int, m: Int, d: Int, h: Int, min: Int = 0) =
        Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis

    @Test fun sameDayIsToday() = assertEquals(0, Timeline.daysAgo(Timeline.dayStart(ms(2026, 11, 29, 8)), ms(2026, 11, 29, 23, 59)))
    @Test fun justAfterMidnightIsYesterday() =
        assertEquals(1, Timeline.daysAgo(Timeline.dayStart(ms(2026, 11, 28, 23, 59)), ms(2026, 11, 29, 0, 1)))
    @Test fun weekBoundary() {
        val now = ms(2026, 11, 29, 12)
        assertEquals(6, Timeline.daysAgo(Timeline.dayStart(ms(2026, 11, 23, 9)), now))
        assertEquals(7, Timeline.daysAgo(Timeline.dayStart(ms(2026, 11, 22, 9)), now))
    }
    @Test fun labelsTodayAndYesterday() {
        val now = ms(2026, 11, 29, 12)
        assertEquals("T", Timeline.label(Timeline.dayStart(now), "T", "Y", now))
        assertEquals("Y", Timeline.label(Timeline.dayStart(ms(2026, 11, 28, 1)), "T", "Y", now))
    }
    @Test fun dstDayStillOneDay() {
        val old = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            // 2026-03-08 is a 23-hour day in New York
            assertEquals(1, Timeline.daysAgo(Timeline.dayStart(ms(2026, 3, 8, 12)), ms(2026, 3, 9, 12)))
            assertEquals(1, Timeline.daysAgo(Timeline.dayStart(ms(2026, 11, 1, 12)), ms(2026, 11, 2, 12)))
        } finally { TimeZone.setDefault(old) }
    }
    @Test fun midnightCrossingGroupsByDay() {
        val a = ms(2026, 11, 28, 23, 59); val b = ms(2026, 11, 29, 0, 1)
        assertEquals(false, Timeline.dayStart(a) == Timeline.dayStart(b))
    }
    @Test fun groupsInDifferentTimeZones() {
        val old = TimeZone.getDefault()
        try {
            val instant = 1_700_000_000_000L
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati")); val a = Timeline.dayStart(instant)
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Pago_Pago")); val b = Timeline.dayStart(instant)
            assertEquals(true, a != b)
        } finally { TimeZone.setDefault(old) }
    }
}
