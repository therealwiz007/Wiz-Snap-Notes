package com.wizlabs.snapnotes

import com.wizlabs.snapnotes.engine.StampStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareCardTest {
    @Test fun playLinkCarriesReferrerAndPackage() {
        val l = ShareCard.playLink()
        assertTrue(l.contains("id=com.wizlabs.snapnotes"))
        assertTrue(l.contains("referrer=utm_source%3Dshare%26utm_medium%3Dsnapnotes"))
    }
    @Test fun shareTextIsHeadlineThenLink() {
        assertEquals("Lake day\n${ShareCard.playLink()}", ShareCard.shareText("Lake day"))
    }
    @Test fun longHeaderIsShortened() {
        val s = ShareCard.shortHeader("a ".repeat(100))
        assertTrue(s.length <= 60); assertTrue(s.endsWith("\u2026"))
        assertEquals("Hi there", ShareCard.shortHeader("  Hi   there "))
    }
    @Test fun placeOnlyWhenAllowedAndKnown() {
        val st = StampStyle.DEFAULT
        assertEquals(listOf("1 Jan"), ShareCard.subLines("1 Jan", "Naini Tal", false, st))
        assertEquals(listOf("1 Jan", "Naini Tal"), ShareCard.subLines("1 Jan", "Naini Tal", true, st))
        assertEquals(listOf("1 Jan"), ShareCard.subLines("1 Jan", null, true, st))
        assertFalse(ShareCard.subLines("1 Jan", " ", true, st).contains(" "))
    }
    @Test fun labelAppearsOnCard() {
        assertEquals(listOf("1 Jan", "Trip"), ShareCard.subLines("1 Jan", null, false, StampStyle(label = "Trip")))
    }
    @Test fun feedbackSubjectAndBody() {
        assertEquals("Wiz Snap Notes 2.1.0 feedback", Feedback.subject("Wiz Snap Notes", "2.1.0"))
        assertTrue(Feedback.body("2.1.0", "15", "X Y").contains("App version: 2.1.0"))
        assertEquals("valvetecho77@gmail.com", Feedback.TO)
    }
}
