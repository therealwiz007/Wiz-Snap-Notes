package com.wizlabs.snapnotes

import com.wizlabs.snapnotes.engine.Action
import com.wizlabs.snapnotes.engine.Emotion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/**
 * Memo's face + body as plain floats, updated in place (no allocation per frame).
 * Every emotion is a target for these fields; [step] eases the current values toward it (about 200 ms).
 */
class MemoPose {
    val cur = FloatArray(N)
    private val tgt = FloatArray(N)

    fun setTarget(e: Emotion) = TARGETS.getValue(e).copyInto(tgt)
    fun snap() = tgt.copyInto(cur)

    /** [pop] makes the change nearly instant (the 120 ms "surprised" pop); otherwise ~220 ms. */
    fun step(dt: Float, pop: Boolean) {
        val k = 1f - exp(-dt / (if (pop) 0.03f else 0.07f))
        for (i in 0 until N) cur[i] += (tgt[i] - cur[i]) * k
    }

    companion object {
        const val EYE_H = 0; const val EYE_ARC = 1; const val PUPIL_X = 2; const val PUPIL_Y = 3
        const val BROW_TILT = 4; const val BROW_Y = 5; const val BROW_L = 6; const val BROW_R = 7
        const val MOUTH_C = 8; const val MOUTH_OPEN = 9; const val MOUTH_W = 10; const val CHEEK = 11
        const val TILT = 12; const val ARM_L = 13; const val ARM_R = 14; const val STARS = 15; const val SPARKLE = 16
        const val SWEAT = 17; const val ZZ = 18; const val MARK_Q = 19; const val MARK_E = 20; const val TEAR = 21
        const val CHIN = 22; const val NOSTAR = 23; const val SLUMP = 24
        const val N = 25

        @Suppress("LongParameterList")
        private fun t(
            eyeH: Float, arc: Float = 0f, px: Float = 0f, py: Float = 0f, bt: Float = 0f, by: Float = 0f, bl: Float = 0f, br: Float = 0f,
            mc: Float = 0f, mo: Float = 0f, mw: Float = 4f, ck: Float = 0f, tilt: Float = 0f, aL: Float = 0f, aR: Float = 0f,
            stars: Float = 0f, sp: Float = 0f, sweat: Float = 0f, zz: Float = 0f, q: Float = 0f, ex: Float = 0f, tear: Float = 0f,
            chin: Float = 0f, nostar: Float = 0f, slump: Float = 0f
        ) = floatArrayOf(eyeH, arc, px, py, bt, by, bl, br, mc, mo, mw, ck, tilt, aL, aR, stars, sp, sweat, zz, q, ex, tear, chin, nostar, slump)

        // eyes / brows / mouth / body pose / extras: every emotion changes at least three of them.
        val TARGETS: Map<Emotion, FloatArray> = mapOf(
            Emotion.HAPPY to t(1f, mc = .7f, mw = 5f, ck = .35f),
            Emotion.EXCITED to t(.2f, arc = 1f, by = 1f, mc = 1f, mo = 1f, mw = 6f, ck = .5f, aL = 75f, aR = 75f, stars = 1f),
            Emotion.PROUD to t(.35f, arc = 1f, by = 1f, mc = .8f, mw = 5f, ck = .5f, tilt = -5f, aL = 10f, aR = 28f, sp = 1f),
            Emotion.CURIOUS to t(1.1f, px = .6f, py = -.2f, by = 1f, bl = 2.5f, mc = .15f, mw = 3.5f, tilt = 8f, q = 1f),
            Emotion.THINKING to t(.9f, px = .5f, py = -.8f, bt = .3f, by = .5f, mw = 3f, tilt = 5f, aL = 55f, chin = 1f),
            Emotion.FOCUSED to t(.45f, px = .2f, py = .2f, bt = -.7f, by = -1f, mc = .1f, mw = 3.5f, tilt = -3f, aL = 25f),
            Emotion.SURPRISED to t(1.35f, bt = .2f, by = 2.5f, bl = 1f, br = 1f, mo = 1f, mw = 2.6f, aL = 40f, aR = 40f, ex = 1f),
            Emotion.WORRIED to t(1f, py = .3f, bt = 1f, by = 1f, mc = -.8f, mw = 4f, tilt = -4f, sweat = 1f),
            Emotion.SAD to t(.6f, py = .6f, bt = 1f, by = -1f, mc = -1f, mw = 4f, tilt = 8f, aL = -10f, tear = 1f, slump = 1f),
            Emotion.SLEEPY to t(.12f, mc = .1f, mo = .25f, mw = 3f, tilt = 6f, zz = 1f, slump = .4f),
            Emotion.NOSTALGIC to t(.15f, arc = 1f, by = .5f, mc = .6f, mw = 4.5f, ck = .55f, tilt = 4f, nostar = 1f)
        )
    }
}

/** One-shot motion layered on top of the pose (additive, recomputed each frame from the action's progress). */
class MemoOverlay {
    var dy = 0f; var rot = 0f; var sx = 1f; var sy = 1f
    var stars = 0f; var sparkle = 0f; var wink = 0f; var eyesClose = 0f; var mouthOpen = 0f
    var pencilSpin = 0f; var pinSpin = 0f; var armL = 0f; var armR = 0f; var pupilX = 0f; var browL = 0f; var twinkle = 0f

    fun reset() {
        dy = 0f; rot = 0f; sx = 1f; sy = 1f; stars = 0f; sparkle = 0f; wink = 0f; eyesClose = 0f; mouthOpen = 0f
        pencilSpin = 0f; pinSpin = 0f; armL = 0f; armR = 0f; pupilX = 0f; browL = 0f; twinkle = 0f
    }

    /** [p] is 0..1 progress through [a]; [glance] is -1..1, which way to look during LOOK_AROUND. */
    fun apply(a: Action, p: Float, glance: Float) {
        val pi = PI.toFloat()
        val s = sin(pi * p)
        when (a) {
            Action.NONE -> Unit
            Action.JUMP -> { dy = -12f * s; sy = 1f - .12f * (1f - (p * 4f).coerceAtMost(1f)); stars = s }
            Action.SPARKLE -> sparkle = s
            Action.NOD -> { dy = 3f * abs(sin(2f * pi * p)); rot = 2f * sin(2f * pi * p) }
            Action.THUMBS_UP -> armR = 85f * s
            Action.DROOP -> { sy = 1f - .1f * s; rot = 6f * s }
            Action.WINK -> wink = kotlin.math.sqrt(s)
            Action.PENCIL_TWIRL -> pencilSpin = 360f * p
            Action.PIN_SPIN -> pinSpin = p
            Action.PEEK -> dy = when {
                p < .4f -> 60f * (p / .4f)
                p < .6f -> 60f
                else -> 60f * (1f - (p - .6f) / .4f) - 4f * sin(pi * (p - .6f) / .4f)
            }
            Action.DANCE -> { rot = 8f * sin(4f * pi * p); dy = -3f * abs(sin(4f * pi * p)) }
            Action.TILT -> { rot = 9f * s; browL = 2f * s }
            Action.YAWN -> { mouthOpen = s; eyesClose = .6f * s }
            Action.TWINKLE -> twinkle = s
            Action.LOOK_AROUND -> pupilX = glance * 1.1f * s + sin(2f * pi * p) * .8f
            Action.STRETCH -> { armL = 60f * s; armR = 60f * s; dy = -2f * s }
        }
    }
}
