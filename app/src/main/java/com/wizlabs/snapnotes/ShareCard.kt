package com.wizlabs.snapnotes

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.wizlabs.snapnotes.engine.Emotion
import com.wizlabs.snapnotes.engine.StampStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The memory card (S12): drawn in code, Memo happy on night slate, the visit's header + date, "Made with Wiz Snap Notes".
 * It never contains the photo or the notes. The place appears only when the user switches "Show place on card" on.
 * No ads on it, nothing forced.
 */
object ShareCard {
    const val W = 1080
    const val H = 1350

    /** Play link with the install-referrer tag (read by Play Install Referrer; needs no permission). */
    fun playLink(pkg: String = "com.wizlabs.snapnotes", medium: String = "snapnotes"): String =
        "https://play.google.com/store/apps/details?id=$pkg&referrer=utm_source%3Dshare%26utm_medium%3D$medium"

    /** The text that travels with the card. */
    fun shareText(headline: String, link: String = playLink()): String = "$headline\n$link"

    /** Header shortened so it fits the card. */
    fun shortHeader(h: String, max: Int = 60): String {
        val t = h.trim().replace(Regex("\\s+"), " ")
        return if (t.length <= max) t else t.take(max - 1).trimEnd() + "\u2026"
    }

    /** The lines under the headline: the date, the place only when allowed and known, the user's own label. */
    fun subLines(date: String, place: String?, showPlace: Boolean, style: StampStyle): List<String> =
        listOfNotNull(date, place?.takeIf { showPlace && it.isNotBlank() }, style.label.takeIf { it.isNotBlank() })

    /** Draws the card. Call off the main thread. */
    fun render(headline: String, sub: List<String>, brand: String): Bitmap {
        val img = ImageBitmap(W, H)
        val bmp = img.asAndroidBitmap()
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, H.toFloat(), 0xFF1B2430.toInt(), 0xFF0F141B.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W.toFloat(), H.toFloat(), p); p.shader = null
        p.style = Paint.Style.STROKE; p.strokeWidth = 4f; p.color = 0x22FB923C
        for (r in listOf(300f, 420f, 540f)) c.drawCircle(W / 2f, 470f, r, p)
        p.style = Paint.Style.FILL
        // Memo, happy
        val pose = MemoPose(); pose.setTarget(Emotion.HAPPY); pose.snap()
        val art = MemoArt(560f / 100f); val ov = MemoOverlay()
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, ComposeCanvas(c), Size(W.toFloat(), H.toFloat())) {
            translate((W - 560f) / 2f, 470f - 280f) { drawMemo(art, pose, ov, 0f, 0f, 1f, DarkPalette.line, DarkPalette.muted) }
        }
        // headline (up to 3 lines), sub lines
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); p.textAlign = Paint.Align.CENTER
        p.textSize = 72f
        var y = 900f
        for (line in wrap(headline, p, W - 160f)) { c.drawText(line, W / 2f, y, p); y += 88f }
        p.typeface = Typeface.DEFAULT; p.textSize = 42f; p.color = 0xFFFB923C.toInt()
        y += 8f
        for (line in sub.take(3)) { c.drawText(ellipsize(line, p, W - 160f), W / 2f, y, p); y += 54f; p.color = 0xCCFFFFFF.toInt() }
        // brand pill
        p.color = 0x26FFFFFF; c.drawRoundRect(RectF(160f, 1190f, W - 160f, 1280f), 45f, 45f, p)
        p.color = Color.WHITE; p.textSize = 42f; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        c.drawText(ellipsize(brand, p, W - 360f), W / 2f, 1250f, p)
        return bmp
    }

    private fun ellipsize(t: String, p: Paint, max: Float): String {
        if (p.measureText(t) <= max) return t
        var s = t
        while (s.length > 1 && p.measureText("$s\u2026") > max) s = s.dropLast(1)
        return s.trimEnd() + "\u2026"
    }

    private fun wrap(text: String, p: Paint, max: Float): List<String> {
        val out = ArrayList<String>(); var cur = ""
        for (w in text.split(' ')) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(t) <= max || cur.isEmpty()) cur = t else { out += cur; cur = w }
        }
        if (cur.isNotEmpty()) out += cur
        return out.take(3).map { ellipsize(it, p, max) }
    }

    /** Sends the card + the Play link through the share sheet (FileProvider, no permission). */
    fun share(ctx: Context, card: Bitmap, text: String) {
        val dir = File(ctx.cacheDir, "share").apply { mkdirs() }
        val f = File(dir, "wiz_snap_notes_card.png")
        f.outputStream().use { card.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); putExtra(Intent.EXTRA_TEXT, text); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(send, ctx.getString(R.string.card_title)))
    }
}

/** Preview of the memory card with "Share" and "Not now". The place is off until the user turns it on. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardSheet(header: String, timeMs: Long, place: String?, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var showPlace by remember { mutableStateOf(false) }
    val style = remember { Prefs.stampStyle(ctx) }
    val headline = ShareCard.shortHeader(header)
    val sub = ShareCard.subLines(Stamp.timeLabel(timeMs), place, showPlace, style)
    val brand = stringResource(R.string.card_sub)
    val card by produceState<Bitmap?>(null, headline, sub, brand) { value = withContext(Dispatchers.Default) { ShareCard.render(headline, sub, brand) } }
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WizPanel, contentColor = WizText
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.card_title), color = WizText, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.card_note), color = WizMuted, style = MaterialTheme.typography.bodyMedium)
            card?.let {
                val img = remember(it) { it.asImageBitmap() }
                Image(
                    img, headline,
                    Modifier.fillMaxWidth(0.55f).aspectRatio(ShareCard.W.toFloat() / ShareCard.H).clip(RoundedCornerShape(16.dp)).align(Alignment.CenterHorizontally)
                )
            } ?: Spacer(Modifier.height(220.dp))
            if (!place.isNullOrBlank()) SwitchRow(stringResource(R.string.card_show_place), showPlace, { showPlace = it }, hint = place)
            Button(
                onClick = { card?.let { ShareCard.share(ctx, it, ShareCard.shareText(headline)) }; onDismiss() },
                enabled = card != null, shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WizAccent, contentColor = WizOnAccent),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(stringResource(R.string.share), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.not_now), color = WizMuted) }
            Spacer(Modifier.height(12.dp))
        }
    }
}
