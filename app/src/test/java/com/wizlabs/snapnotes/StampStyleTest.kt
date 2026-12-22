package com.wizlabs.snapnotes

import com.wizlabs.snapnotes.engine.StampPosition
import com.wizlabs.snapnotes.engine.StampStyle
import com.wizlabs.snapnotes.engine.StampTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StampStyleTest {
    @Test fun defaultIsTheOldLook() {
        val d = StampStyle.DEFAULT
        assertEquals(StampTemplate.FULL, d.template); assertEquals(StampPosition.TOP, d.position); assertEquals("", d.label)
        assertTrue(d.showsLocation); assertFalse(d.notesAtTop)
    }
    @Test fun roundTrips() {
        val s = StampStyle(StampTemplate.MINIMAL, StampPosition.BOTTOM, "Trip 2027")
        assertEquals(s, StampStyle.decode(s.encode()))
    }
    @Test fun badOrEmptyDecodesToDefault() {
        assertEquals(StampStyle.DEFAULT, StampStyle.decode(null))
        assertEquals(StampStyle.DEFAULT, StampStyle.decode(""))
        assertEquals(StampStyle.DEFAULT, StampStyle.decode("NOPE|WHAT|"))
    }
    @Test fun labelIsCleanedAndCapped() {
        assertEquals("a b", StampStyle.clean("  a\n|b  "))
        assertEquals(StampStyle.MAX_LABEL, StampStyle.clean("x".repeat(80)).length)
    }
    @Test fun onlyFullShowsPlace() {
        assertTrue(StampStyle(StampTemplate.FULL).showsLocation)
        assertFalse(StampStyle(StampTemplate.DATE).showsLocation)
        assertFalse(StampStyle(StampTemplate.MINIMAL).showsLocation)
    }
    @Test fun bottomPositionMovesNotesToTop() {
        assertTrue(StampStyle(position = StampPosition.BOTTOM).notesAtTop)
    }
}
