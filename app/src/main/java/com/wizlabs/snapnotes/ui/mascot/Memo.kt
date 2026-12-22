package com.wizlabs.snapnotes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.withFrameNanos
import com.wizlabs.snapnotes.engine.Action
import com.wizlabs.snapnotes.engine.Emotion
import com.wizlabs.snapnotes.engine.MemoBrain
import com.wizlabs.snapnotes.engine.Reaction
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Memo's idle loop runs this long after the last touch, then holds a still frame. */
private const val MEMO_SETTLE_NS = 20_000_000_000L

/** Frame-by-frame state of one Memo. Plain fields, mutated only from the single animation loop. */
private class MemoState {
    val pose = MemoPose()
    val ov = MemoOverlay()
    val rnd = Random(System.nanoTime())
    var t = 0f
    var base = Emotion.HAPPY
    var over: Emotion? = null; var overUntil = 0L
    var then: Emotion? = null; var thenUntil = 0L
    var action = Action.NONE; var actionStart = 0L
    var nextBlink = 0L; var blinkAt = -1L; var nextBeat = 0L
    var taps = 0
    var lastNow = 0L
    var pop = false

    fun emotion(now: Long): Emotion = when {
        over != null && now < overUntil -> over!!
        then != null && now < thenUntil -> then!!
        else -> base
    }

    fun play(a: Action, now: Long) { action = a; actionStart = now }

    fun react(r: Reaction, now: Long) {
        over = r.emotion; overUntil = now + r.holdMs * 1_000_000L
        if (r.then != null) { then = r.then; thenUntil = overUntil + 3_000_000_000L } else then = null
        pop = r.emotion == Emotion.SURPRISED
        play(r.action, now)
    }

    fun update(now: Long, glance: Float) {
        if (lastNow == 0L) { lastNow = now; nextBlink = now + 1_500_000_000L; nextBeat = now + 6_000_000_000L }
        val dt = ((now - lastNow) / 1e9f).coerceIn(0f, .12f); lastNow = now; t += dt
        val e = emotion(now)
        pose.setTarget(e)
        pose.step(dt, pop); if (pop && now - actionStart > 150_000_000L) pop = false
        // blink every 3-5 s
        if (now >= nextBlink) { blinkAt = now; nextBlink = now + MemoBrain.nextBlinkMs(rnd.nextFloat()) * 1_000_000L }
        // small idle beat every 8-15 s while nothing else is going on
        if (now >= nextBeat) {
            if (action == Action.NONE) play(MemoBrain.idleBeat(e, rnd.nextFloat()), now)
            nextBeat = now + MemoBrain.nextBeatMs(rnd.nextFloat()) * 1_000_000L
        }
        ov.reset()
        if (action != Action.NONE) {
            val p = (now - actionStart) / (action.ms * 1_000_000f)
            if (p >= 1f) action = Action.NONE else ov.apply(action, p, glance)
        }
    }

    /** 0..1, a quick close-open of the eyes lasting 160 ms. */
    fun blink(now: Long): Float {
        if (blinkAt < 0) return 0f
        val p = (now - blinkAt) / 160_000_000f
        return if (p in 0f..1f) 1f - kotlin.math.abs(2f * p - 1f) else 0f
    }
}

/**
 * Memo, the mascot: an instant-photo card with a pushpin hat. Always alive while visible (12 fps idle loop:
 * blinks, breathes, glances, an idle beat every 8-15 s); a still frame of the current emotion when the screen is
 * hidden/unfocused, under Battery Saver or with animations off. Decorative: no TalkBack node.
 *
 * [reaction] + [reactionKey] play a one-shot reaction (an event from [MemoBrain.react]); a tap plays the next
 * delight from the tap pool with a light haptic.
 */
@Composable
fun Memo(
    emotion: Emotion,
    size: Dp,
    modifier: Modifier = Modifier,
    reaction: Reaction? = null,
    reactionKey: Int = 0,
    glance: Float = 1f,
    onTap: (() -> Unit)? = null
) {
    val allowed = rememberMotionAllowed()
    val st = remember { MemoState() }
    val tick = LocalHapticFeedback.current
    val clock = remember { mutableFloatStateOf(0f) }
    st.base = emotion
    val dark = MemoryTheme.palette.dark
    LaunchedEffect(reactionKey) { if (reaction != null && reactionKey != 0) st.react(reaction, System.nanoTime()) }
    // Settles to a still frame 20 s after the last touch / reaction / emotion change (idle CPU), wakes on any of them.
    val wake = remember { mutableIntStateOf(0) }
    val touches = MotionIdle.touches
    LaunchedEffect(allowed, touches, reactionKey, emotion, wake.intValue) {
        if (!allowed) {
            // Still frame of the current emotion.
            st.ov.reset(); st.action = Action.NONE
            st.pose.setTarget(st.emotion(System.nanoTime())); st.pose.snap(); clock.floatValue += 1e-3f
            return@LaunchedEffect
        }
        st.lastNow = 0L
        val start = System.nanoTime()
        while (System.nanoTime() - start < MEMO_SETTLE_NS || st.action != Action.NONE) {
            withFrameNanos { now -> st.update(now, glance); clock.floatValue = st.t + 1e-4f * (now % 7) }
            delay(70) // about 12 fps including the vsync wait (contract: 12-15 fps)
        }
        // Settled: one last still frame (eyes open, no overlay) until something wakes Memo.
        st.ov.reset(); st.blinkAt = -1L; clock.floatValue += 1e-3f
    }
    val tap = remember { MutableInteractionSource() }
    Box(
        Modifier
            .then(modifier)
            .size(size)
            .clipToBounds()
            .clickable(interactionSource = tap, indication = null) {
                tick.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                wake.intValue++
                if (allowed) st.react(MemoBrain.tap(st.taps++), System.nanoTime())
                onTap?.invoke()
            }
            .clearAndSetSemantics { }
            .drawWithCache {
                val art = MemoArt(this.size.minDimension / 100f)
                onDrawBehind {
                    clock.floatValue // draw-phase read only: invalidates this draw, never recomposes
                    val now = System.nanoTime()
                    drawMemo(
                        art, st.pose, st.ov, st.t, if (allowed) st.blink(now) else 0f, glance,
                        if (dark) DarkPalette.line else LightPalette.line,
                        if (dark) DarkPalette.muted else LightPalette.muted
                    )
                }
            }
    )
}
