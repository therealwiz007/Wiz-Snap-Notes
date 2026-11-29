package com.wizlabs.snapnotes

import com.wizlabs.snapnotes.engine.Action
import com.wizlabs.snapnotes.engine.Emotion
import com.wizlabs.snapnotes.engine.Line
import com.wizlabs.snapnotes.engine.MemoBrain
import com.wizlabs.snapnotes.engine.MemoEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoBrainTest {
    @Test fun homeWithNotesIsHappy() = assertEquals(Emotion.HAPPY, MemoBrain.idle(5, false, 12).emotion)
    @Test fun homeWithNotesSaysReady() = assertEquals(Line.READY, MemoBrain.idle(5, false, 12).line)
    @Test fun emptyHomeIsCurious() {
        val i = MemoBrain.idle(0, false, 12)
        assertEquals(Emotion.CURIOUS, i.emotion); assertEquals(Line.FIRST_MEMORY, i.line)
    }
    @Test fun searchingIsFocused() = assertEquals(Emotion.FOCUSED, MemoBrain.idle(5, true, 12).emotion)
    @Test fun lateNightIsSleepy() {
        for (h in listOf(22, 23, 0, 3, 4)) assertEquals("hour $h", Emotion.SLEEPY, MemoBrain.idle(5, false, h).emotion)
        for (h in listOf(5, 12, 21)) assertNotEquals("hour $h", Emotion.SLEEPY, MemoBrain.idle(5, false, h).emotion)
    }
    @Test fun noteSavedExcitedJump() {
        val r = MemoBrain.react(MemoEvent.NoteSaved)
        assertEquals(Emotion.EXCITED, r.emotion); assertEquals(Action.JUMP, r.action); assertEquals(Line.SAVED, r.line)
        assertTrue(Action.JUMP.ms <= 600)
    }
    @Test fun mailOpenedProudNod() {
        val r = MemoBrain.react(MemoEvent.MailOpened)
        assertEquals(Emotion.PROUD, r.emotion); assertEquals(Action.NOD, r.action)
    }
    @Test fun visitOfThreeOrMoreSparkles() {
        val r = MemoBrain.react(MemoEvent.VisitSaved(3))
        assertEquals(Emotion.PROUD, r.emotion); assertEquals(Action.SPARKLE, r.action); assertEquals(3, r.count)
        assertEquals(Line.VISIT_PHOTOS, r.line)
    }
    @Test fun smallVisitIsJustSaved() = assertEquals(Line.SAVED, MemoBrain.react(MemoEvent.VisitSaved(2)).line)
    @Test fun onThisDayNostalgic() {
        val r = MemoBrain.react(MemoEvent.OnThisDayShown)
        assertEquals(Emotion.NOSTALGIC, r.emotion); assertEquals(Action.TWINKLE, r.action)
    }
    @Test fun noFixThinking() {
        val r = MemoBrain.react(MemoEvent.NoFix)
        assertEquals(Emotion.THINKING, r.emotion); assertEquals(Line.NO_FIX, r.line)
    }
    @Test fun backupDoneProudThumbsUp() {
        val r = MemoBrain.react(MemoEvent.BackupDone)
        assertEquals(Emotion.PROUD, r.emotion); assertEquals(Action.THUMBS_UP, r.action); assertEquals(Line.BACKED_UP, r.line)
    }
    @Test fun backupWaitingSleepyWithRightLine() {
        assertEquals(Line.WAITING_WIFI, MemoBrain.react(MemoEvent.BackupWaiting(true)).line)
        assertEquals(Line.WAITING_NET, MemoBrain.react(MemoEvent.BackupWaiting(false)).line)
        assertEquals(Emotion.SLEEPY, MemoBrain.react(MemoEvent.BackupWaiting(true)).emotion)
    }
    @Test fun backupFailedWorried() = assertEquals(Emotion.WORRIED, MemoBrain.react(MemoEvent.BackupFailed).emotion)
    @Test fun deleteIsSadThenHappy() {
        val r = MemoBrain.react(MemoEvent.Deleted)
        assertEquals(Emotion.SAD, r.emotion); assertEquals(Action.DROOP, r.action); assertEquals(Emotion.HAPPY, r.then)
    }
    @Test fun noResultsWorriedThenThinking() {
        val r = MemoBrain.react(MemoEvent.SearchNoResults)
        assertEquals(Emotion.WORRIED, r.emotion); assertEquals(Emotion.THINKING, r.then); assertEquals(Line.NOTHING_YET, r.line)
    }
    @Test fun typingFocused() = assertEquals(Emotion.FOCUSED, MemoBrain.react(MemoEvent.SearchTyping).emotion)
    @Test fun missingHeaderThinks() = assertEquals(Line.GIVE_HEADER, MemoBrain.react(MemoEvent.HeaderMissing).line)

    @Test fun tapPoolHasAtLeastFourAndCycles() {
        assertTrue(MemoBrain.tapPool.size >= 4)
        val seen = (0 until MemoBrain.tapPool.size).map { MemoBrain.tap(it).action }.toSet()
        assertEquals(MemoBrain.tapPool.size, seen.size)
        assertEquals(MemoBrain.tap(0).action, MemoBrain.tap(MemoBrain.tapPool.size).action)
        assertEquals(MemoBrain.tap(1).action, MemoBrain.tap(-4).action)
    }
    @Test fun oneShotsAreAtMost800ms() = Action.entries.forEach { assertTrue("$it", it.ms <= 800) }
    @Test fun eventReactionsAtMost700ms() {
        listOf(MemoEvent.NoteSaved, MemoEvent.MailOpened, MemoEvent.BackupDone, MemoEvent.Deleted, MemoEvent.OnThisDayShown)
            .forEach { assertTrue(MemoBrain.react(it).action.ms <= 700) }
    }
    @Test fun blinkAndBeatSchedules() {
        assertEquals(3000, MemoBrain.nextBlinkMs(0f)); assertEquals(5000, MemoBrain.nextBlinkMs(1f))
        assertEquals(8000, MemoBrain.nextBeatMs(0f)); assertEquals(15000, MemoBrain.nextBeatMs(1f))
        assertTrue(MemoBrain.nextBlinkMs(5f) <= 5000)
    }
    @Test fun idleBeatPerEmotion() {
        assertEquals(Action.TILT, MemoBrain.idleBeat(Emotion.CURIOUS, 0.5f))
        assertEquals(Action.YAWN, MemoBrain.idleBeat(Emotion.SLEEPY, 0.5f))
        val set = (0..3).map { MemoBrain.idleBeat(Emotion.HAPPY, it / 4f + 0.01f) }.toSet()
        assertEquals(4, set.size)
    }
    @Test fun atLeastTenEmotions() = assertTrue(Emotion.entries.size >= 10)
    @Test fun everyEventHasAReaction() {
        listOf(MemoEvent.NoteSaved, MemoEvent.VisitSaved(1), MemoEvent.MailOpened, MemoEvent.NoFix, MemoEvent.BackupDone,
            MemoEvent.BackupWaiting(true), MemoEvent.BackupFailed, MemoEvent.Deleted, MemoEvent.OnThisDayShown,
            MemoEvent.SearchTyping, MemoEvent.SearchNoResults, MemoEvent.HeaderMissing).forEach { MemoBrain.react(it) }
    }
}
