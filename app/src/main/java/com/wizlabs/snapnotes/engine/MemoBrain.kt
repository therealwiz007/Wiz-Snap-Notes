package com.wizlabs.snapnotes.engine

/** Pure logic for the mascot Memo: app state/event -> emotion + one-shot action + speech line key. No Android types. */
enum class Emotion { HAPPY, EXCITED, PROUD, CURIOUS, THINKING, FOCUSED, SURPRISED, WORRIED, SAD, SLEEPY, NOSTALGIC }

enum class Action(val ms: Int) {
    NONE(0), JUMP(320), SPARKLE(600), NOD(450), THUMBS_UP(700), DROOP(420), WINK(420), PENCIL_TWIRL(550),
    PIN_SPIN(550), PEEK(700), DANCE(650), TILT(700), YAWN(800), TWINKLE(600), LOOK_AROUND(900), STRETCH(700)
}

/** Which speech line to show; the UI maps each to a string resource (so every language has it). */
enum class Line { NONE, READY, FIRST_MEMORY, NOTHING_YET, SAVED, VISIT_PHOTOS, ON_THIS_DAY, NO_FIX, BACKED_UP, WAITING_WIFI, WAITING_NET, BACKUP_PAUSED, GIVE_HEADER, DELETED }

sealed interface MemoEvent {
    data object NoteSaved : MemoEvent
    data class VisitSaved(val photos: Int) : MemoEvent
    data object MailOpened : MemoEvent
    data object NoFix : MemoEvent
    data object BackupDone : MemoEvent
    data class BackupWaiting(val wifiOnly: Boolean) : MemoEvent
    data object BackupFailed : MemoEvent
    data object Deleted : MemoEvent
    data object OnThisDayShown : MemoEvent
    data object SearchTyping : MemoEvent
    data object SearchNoResults : MemoEvent
    data object HeaderMissing : MemoEvent
}

/** What Memo does for a moment: [emotion] + [action] (<= 600 ms), shown for [holdMs], then settles to [then] (or the idle emotion). */
data class Reaction(
    val emotion: Emotion, val action: Action, val line: Line = Line.NONE,
    val holdMs: Int = 2400, val then: Emotion? = null, val count: Int = 0
)

data class Idle(val emotion: Emotion, val line: Line)

object MemoBrain {
    /** Actions a tap cycles through (pool of 5). */
    val tapPool = listOf(Action.WINK, Action.PENCIL_TWIRL, Action.PIN_SPIN, Action.PEEK, Action.DANCE)

    fun isLateNight(hour: Int) = hour >= 22 || hour < 5

    /** Home at rest: curious when empty, happy otherwise, sleepy late at night. */
    fun idle(total: Int, searching: Boolean, hour: Int): Idle = when {
        searching -> Idle(Emotion.FOCUSED, Line.NONE)
        isLateNight(hour) -> Idle(Emotion.SLEEPY, if (total == 0) Line.FIRST_MEMORY else Line.READY)
        total == 0 -> Idle(Emotion.CURIOUS, Line.FIRST_MEMORY)
        else -> Idle(Emotion.HAPPY, Line.READY)
    }

    fun react(e: MemoEvent): Reaction = when (e) {
        MemoEvent.NoteSaved -> Reaction(Emotion.EXCITED, Action.JUMP, Line.SAVED)
        is MemoEvent.VisitSaved ->
            if (e.photos >= 3) Reaction(Emotion.PROUD, Action.SPARKLE, Line.VISIT_PHOTOS, count = e.photos)
            else Reaction(Emotion.EXCITED, Action.JUMP, Line.SAVED)
        MemoEvent.MailOpened -> Reaction(Emotion.PROUD, Action.NOD, holdMs = 1600)
        MemoEvent.NoFix -> Reaction(Emotion.THINKING, Action.NONE, Line.NO_FIX, holdMs = 3200)
        MemoEvent.BackupDone -> Reaction(Emotion.PROUD, Action.THUMBS_UP, Line.BACKED_UP)
        is MemoEvent.BackupWaiting -> Reaction(Emotion.SLEEPY, Action.YAWN, if (e.wifiOnly) Line.WAITING_WIFI else Line.WAITING_NET, holdMs = 3600)
        MemoEvent.BackupFailed -> Reaction(Emotion.WORRIED, Action.NONE, Line.BACKUP_PAUSED, holdMs = 3600)
        MemoEvent.Deleted -> Reaction(Emotion.SAD, Action.DROOP, Line.DELETED, holdMs = 1400, then = Emotion.HAPPY)
        MemoEvent.OnThisDayShown -> Reaction(Emotion.NOSTALGIC, Action.TWINKLE, Line.ON_THIS_DAY, holdMs = 4000)
        MemoEvent.SearchTyping -> Reaction(Emotion.FOCUSED, Action.NONE, holdMs = 1500)
        // Two steps: worry first, then think about another word.
        MemoEvent.SearchNoResults -> Reaction(Emotion.WORRIED, Action.NONE, Line.NOTHING_YET, holdMs = 900, then = Emotion.THINKING)
        MemoEvent.HeaderMissing -> Reaction(Emotion.THINKING, Action.TILT, Line.GIVE_HEADER, holdMs = 3000)
    }

    /** n-th tap on Memo: a different delight every time, cycling the pool. */
    fun tap(n: Int): Reaction {
        val action = tapPool[Math.floorMod(n, tapPool.size)]
        val emotion = when (action) {
            Action.WINK -> Emotion.HAPPY
            Action.PENCIL_TWIRL -> Emotion.PROUD
            Action.PIN_SPIN -> Emotion.CURIOUS
            Action.PEEK -> Emotion.SURPRISED
            else -> Emotion.EXCITED
        }
        return Reaction(emotion, action, holdMs = 1200)
    }

    /** Blink every 3-5 s. [r] is a random number in 0..1. */
    fun nextBlinkMs(r: Float): Int = 3000 + (r.coerceIn(0f, 1f) * 2000).toInt()

    /** A small "idle beat" every 8-15 s. */
    fun nextBeatMs(r: Float): Int = 8000 + (r.coerceIn(0f, 1f) * 7000).toInt()

    /** Which little thing Memo does during an idle beat. */
    fun idleBeat(e: Emotion, r: Float): Action = when (e) {
        Emotion.CURIOUS -> Action.TILT
        Emotion.SLEEPY -> Action.YAWN
        Emotion.NOSTALGIC -> Action.TWINKLE
        else -> listOf(Action.LOOK_AROUND, Action.PENCIL_TWIRL, Action.PIN_SPIN, Action.STRETCH)[(r.coerceIn(0f, 0.999f) * 4).toInt()]
    }
}
