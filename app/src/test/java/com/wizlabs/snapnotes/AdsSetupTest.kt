package com.wizlabs.snapnotes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AdsSetupTest {
    @Test fun adsAreOff() {
        assertFalse(AdsSetup.ENABLED)
        assertFalse(AdsSetup.config().enabled)
    }
    @Test fun threeSlotsAsPlanned() = assertEquals(listOf("home", "about", "adfree"), AdsSetup.slots.map { it.id })
    @Test fun noSlotSitsOnANoAdScreen() {
        for (s in AdsSetup.slots) assertFalse("${s.id} on ${s.screen}", s.screen in AdsSetup.noAdScreens)
    }
    @Test fun everyNoAdScreenExists() {
        assertTrue(AdsSetup.allScreens.containsAll(AdsSetup.noAdScreens))
        assertTrue(AdsSetup.allScreens.containsAll(AdsSetup.adScreens))
    }
    @Test fun debugGuardThrowsOnNoAdScreen() {
        for (screen in AdsSetup.noAdScreens) assertThrows(IllegalStateException::class.java) { AdsSetup.guard(screen, debug = true) }
        AdsSetup.guard(AdsSetup.HOME, debug = true)
        AdsSetup.guard(AdsSetup.EDITOR, debug = false)
    }
}
