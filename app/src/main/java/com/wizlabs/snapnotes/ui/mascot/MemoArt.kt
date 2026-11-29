package com.wizlabs.snapnotes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.CornerRadius
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF1C232C)
private val Cheek = Color(0xFFFB923C)
private val PinC = Color(0xFFEA580C)
private val Sky = Color(0xFF5EC8E0)
private val Peach = Color(0xFFFDBA74)
private val Wood = Color(0xFFE8C8A8)
private val Lead = Color(0xFF24131D)
private val Eraser = Color(0xFF64748B)

/** Geometry that depends on size only: built once per size (drawWithCache), reused every frame. */
class MemoArt(val u: Float) {
    val picture = Brush.verticalGradient(listOf(Sky, Peach), startY = 27f * u, endY = 63f * u)
    val path = Path()                       // scratch path, reset and refilled per use (no allocation)
    val s08 = Stroke(.8f * u)
    val s16 = Stroke(1.6f * u, cap = StrokeCap.Round)
    val s20 = Stroke(2f * u, cap = StrokeCap.Round)
    val s24 = Stroke(2.4f * u, cap = StrokeCap.Round)
}

private fun DrawScope.star4(a: MemoArt, cx: Float, cy: Float, r: Float, c: Color, alpha: Float) {
    if (alpha <= .01f) return
    val u = a.u; val p = a.path
    p.reset()
    p.moveTo(cx * u, (cy - r) * u); p.lineTo((cx + r * .3f) * u, (cy - r * .3f) * u); p.lineTo((cx + r) * u, cy * u)
    p.lineTo((cx + r * .3f) * u, (cy + r * .3f) * u); p.lineTo(cx * u, (cy + r) * u); p.lineTo((cx - r * .3f) * u, (cy + r * .3f) * u)
    p.lineTo((cx - r) * u, cy * u); p.lineTo((cx - r * .3f) * u, (cy - r * .3f) * u); p.close()
    drawPath(p, c.copy(alpha = alpha.coerceIn(0f, 1f)))
}

/** Draws Memo into a 100x100 unit box scaled by [a].u. [t] is animation time in seconds; [blink] 0..1 closes the eyes. */
fun DrawScope.drawMemo(a: MemoArt, pose: MemoPose, ov: MemoOverlay, t: Float, blink: Float, glance: Float, outline: Color, ink2: Color) {
    val u = a.u; val c = pose.cur
    fun v(i: Int) = c[i]
    val breathe = sin(t * 2.4f)
    // shadow
    drawOval(Color.Black.copy(alpha = .10f), Offset(32f * u, 92.5f * u), Size(36f * u, 4f * u))
    // legs
    val legs = 2.6f * u
    drawLine(Ink, Offset(42f * u, 82f * u), Offset(42f * u, 90f * u), legs, StrokeCap.Round)
    drawLine(Ink, Offset(58f * u, 82f * u), Offset(58f * u, 90f * u), legs, StrokeCap.Round)

    val dy = (ov.dy + breathe * 1.1f) * u
    val sy = ov.sy * (1f - v(MemoPose.SLUMP) * .05f) * (1f + breathe * .012f)
    translate(0f, dy) {
        rotate(v(MemoPose.TILT) + ov.rot, pivot = Offset(50f * u, 84f * u)) {
            scale(ov.sx, sy, pivot = Offset(50f * u, 84f * u)) {
                // frame (instant photo) + picture
                drawRoundRect(Color.White, Offset(24f * u, 22f * u), Size(52f * u, 60f * u), CornerRadius(4f * u))
                drawRoundRect(outline, Offset(24f * u, 22f * u), Size(52f * u, 60f * u), CornerRadius(4f * u), a.s08)
                drawRoundRect(a.picture, Offset(30f * u, 27f * u), Size(40f * u, 36f * u), CornerRadius(2f * u))
                drawCircle(Color(0xFFFFF7ED), 3.6f * u, Offset(65f * u, 33f * u))
                // arms (left holds the pencil)
                drawArm(a, -1, v(MemoPose.ARM_L) + ov.armL, v(MemoPose.CHIN), t, ov)
                drawArm(a, 1, v(MemoPose.ARM_R) + ov.armR, 0f, t, ov)
                drawFace(a, pose, ov, blink, glance)
                // cheeks
                val ck = v(MemoPose.CHEEK)
                if (ck > .02f) {
                    drawCircle(Cheek.copy(alpha = .35f * ck), 3f * u, Offset(36.5f * u, 51f * u))
                    drawCircle(Cheek.copy(alpha = .35f * ck), 3f * u, Offset(63.5f * u, 51f * u))
                }
                // pin hat, tilted 10 degrees
                rotate(10f + 3f * sin(t * 1.3f), pivot = Offset(50f * u, 22f * u)) {
                    val spin = if (ov.pinSpin > 0f) cos(2f * PI.toFloat() * ov.pinSpin) else 1f
                    scale(spin, 1f, pivot = Offset(50f * u, 17f * u)) {
                        drawRect(Color(0xFF9A3412), Offset(49.2f * u, 17f * u), Size(1.6f * u, 8f * u))
                        drawCircle(PinC, 6f * u, Offset(50f * u, 16.5f * u))
                        drawCircle(Color(0xFFFFEDD5), 1.8f * u, Offset(48f * u, 14.5f * u))
                    }
                }
            }
        }
    }
    // extras float around the card, not tied to its tilt
    val st = (v(MemoPose.STARS) + ov.stars).coerceAtMost(1f)
    if (st > .01f) {
        val k = (t * 2.2f) % 1f
        star4(a, 20f, 20f - k * 4f, 4f, Peach, st * (1f - k * .5f)); star4(a, 80f, 18f - k * 3f, 3.4f, Sky, st * (1f - k * .4f))
        star4(a, 50f, 6f - k * 3f, 3f, PinC, st * (1f - k * .6f))
    }
    val sp = (v(MemoPose.SPARKLE) + ov.sparkle).coerceAtMost(1f)
    if (sp > .01f) { val k = .7f + .3f * sin(t * 6f); star4(a, 76f, 24f, 5f * k, Peach, sp); star4(a, 24f, 30f, 3f * k, Sky, sp) }
    val ns = (v(MemoPose.NOSTAR) * .9f + ov.twinkle).coerceAtMost(1f)
    if (ns > .01f) star4(a, 79f, 26f, 3.5f * (.65f + .35f * sin(t * 3.5f)) + ov.twinkle * 2f, Peach, ns)
    val sw = v(MemoPose.SWEAT)
    if (sw > .02f) drawOval(Sky.copy(alpha = sw), Offset(64.5f * u, (32f + (t * 5f) % 4f) * u), Size(3.6f * u, 5f * u))
    val te = v(MemoPose.TEAR)
    if (te > .02f) drawOval(Sky.copy(alpha = te * .9f), Offset(38.5f * u, (47f + dy / u + (t * 7f) % 9f) * u), Size(2.6f * u, 3.6f * u))
    val zz = v(MemoPose.ZZ)
    if (zz > .02f) {
        val k = (t * .8f) % 1f
        for (i in 0..1) {
            val x = 70f + i * 6f + k * 2f; val y = 22f - i * 9f - k * 4f; val s = 4f + i * 1.5f
            val p = a.path; p.reset()
            p.moveTo(x * u, y * u); p.lineTo((x + s) * u, y * u); p.lineTo(x * u, (y + s) * u); p.lineTo((x + s) * u, (y + s) * u)
            drawPath(p, ink2.copy(alpha = zz * (1f - k * .5f)), style = a.s16)
        }
    }
    val q = v(MemoPose.MARK_Q)
    if (q > .02f) {
        val col = PinC.copy(alpha = q)
        drawArc(col, -200f, 230f, false, Offset(73f * u, 8f * u), Size(8f * u, 8f * u), style = a.s20)
        drawLine(col, Offset(77f * u, 16f * u), Offset(77f * u, 19.5f * u), 2f * u, StrokeCap.Round)
        drawCircle(col, 1.2f * u, Offset(77f * u, 24f * u))
    }
    val ex = v(MemoPose.MARK_E)
    if (ex > .02f) {
        val col = PinC.copy(alpha = ex)
        drawLine(col, Offset(80f * u, 8f * u), Offset(80f * u, 19f * u), 2.4f * u, StrokeCap.Round)
        drawCircle(col, 1.4f * u, Offset(80f * u, 25f * u))
    }
}

private fun DrawScope.drawArm(a: MemoArt, side: Int, lift: Float, chin: Float, t: Float, ov: MemoOverlay) {
    val u = a.u
    val bx = if (side < 0) 24f else 76f; val by = 58f
    val th = Math.toRadians((20f + lift).toDouble()).toFloat()
    var tx = bx + side * sin(th) * 13f; var ty = by + cos(th) * 13f
    if (side < 0) { tx += (40f - tx) * chin; ty += (63f - ty) * chin }
    drawLine(Ink, Offset(bx * u, by * u), Offset(tx * u, ty * u), 2.2f * u, StrokeCap.Round)
    drawCircle(Ink, 1.9f * u, Offset(tx * u, ty * u))
    if (side < 0) {
        // pencil: wood body, graphite tip, slate eraser; points up and outward, twirls on request
        val ang = -35f + 45f * chin + ov.pencilSpin + (if (lift > 20f && chin < .2f) -25f else 0f)
        rotate(ang, pivot = Offset(tx * u, ty * u)) {
            drawRect(Eraser, Offset((tx - 1.5f) * u, (ty - .5f) * u), Size(3f * u, 2.4f * u))
            drawRect(Wood, Offset((tx - 1.5f) * u, (ty - 14f) * u), Size(3f * u, 14f * u))
            val p = a.path; p.reset()
            p.moveTo((tx - 1.5f) * u, (ty - 14f) * u); p.lineTo(tx * u, (ty - 18.5f) * u); p.lineTo((tx + 1.5f) * u, (ty - 14f) * u); p.close()
            drawPath(p, Lead)
        }
    }
}

private fun DrawScope.drawFace(a: MemoArt, pose: MemoPose, ov: MemoOverlay, blink: Float, glance: Float) {
    val u = a.u; val c = pose.cur
    val arc = c[MemoPose.EYE_ARC]
    val open = ((c[MemoPose.EYE_H] * (1f - blink) * (1f - ov.eyesClose)).coerceAtLeast(.10f))
    val px = (c[MemoPose.PUPIL_X] + ov.pupilX) * 1.6f; val py = c[MemoPose.PUPIL_Y] * 1.4f
    for (side in 0..1) {
        val x = (if (side == 0) 42f else 58f) + px
        val h = open * (if (side == 1) 1f - ov.wink * .85f else 1f)
        if (arc < .98f) {
            drawOval(Ink.copy(alpha = 1f - arc), Offset((x - 3f) * u, (43f + py - 4f * h) * u), Size(6f * u, 8f * h * u))
            if (h > .5f) drawCircle(Color.White.copy(alpha = .9f * (1f - arc)), 1.1f * u, Offset((x + 1f) * u, (43f + py - 2.2f * h) * u))
        }
        if (arc > .02f) drawArc(Ink.copy(alpha = arc), 200f, 140f, false, Offset((x - 3.4f) * u, (43f + py - 1f) * u), Size(6.8f * u, 6.8f * u), style = a.s20)
        // eyebrows: tilt + (inner end up = worried), lift, left brow can rise alone (curious)
        val lift = c[MemoPose.BROW_Y] + (if (side == 0) c[MemoPose.BROW_L] + ov.browL else c[MemoPose.BROW_R])
        val by = 36.5f - lift - (1f - h).coerceAtLeast(0f) * 0f
        val tilt = c[MemoPose.BROW_TILT]
        val inner = by - tilt * 2f; val outer = by + tilt * 1.5f
        val ix = if (side == 0) x + 3.5f else x - 3.5f; val ox = if (side == 0) x - 3.5f else x + 3.5f
        drawLine(Ink, Offset(ix * u, inner * u), Offset(ox * u, outer * u), 1.9f * u, StrokeCap.Round)
    }
    // mouth: stroke curve when closed, filled lens when open
    val mc = c[MemoPose.MOUTH_C]; val mo = (c[MemoPose.MOUTH_OPEN] + ov.mouthOpen).coerceAtMost(1f); val mw = c[MemoPose.MOUTH_W]
    val cy = 54f - mc * 1.5f; val ctrl = 54f + mc * 7f
    val p = a.path; p.reset()
    p.moveTo((50f - mw) * u, cy * u)
    p.quadraticTo(50f * u, ctrl * u, (50f + mw) * u, cy * u)
    if (mo > .08f) {
        p.quadraticTo(50f * u, (ctrl + mo * 10f) * u, (50f - mw) * u, cy * u); p.close()
        drawPath(p, Ink)
    } else drawPath(p, Ink, style = a.s16)
}

