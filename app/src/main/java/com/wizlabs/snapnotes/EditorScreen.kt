@file:OptIn(ExperimentalLayoutApi::class)

package com.wizlabs.snapnotes

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Job
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun EditorScreen(
    raw: File,
    visit: VisitDraft?,
    onCancel: () -> Unit,
    onSaved: (note: Note, action: SaveAction, stampLocation: Boolean, seq: Int) -> Unit
) {
    val context = LocalContext.current
    val store = remember { NoteStore.get(context) }
    val scope = rememberCoroutineScope()
    val timeMs = remember { System.currentTimeMillis() }
    val seq = visit?.next ?: 1
    val addHeaderText = stringResource(R.string.header_placeholder_stamp)

    var header by remember { mutableStateOf(visit?.header ?: "") }
    var body by remember { mutableStateOf(TextFieldValue("")) }
    val emails = remember { mutableStateListOf<String>().apply { visit?.emails?.let { addAll(it) } } }
    var emailText by remember { mutableStateOf("") }
    var headerError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    var recentHeaders by remember { mutableStateOf(emptyList<String>()) }
    var suggestions by remember { mutableStateOf(emptyList<String>()) }

    // ---- Stamp location: chosen per visit, every snap under this header follows it ----------
    var stampLoc by remember { mutableStateOf(visit?.location ?: false) }
    var spot by remember { mutableStateOf<Spot?>(null) }
    var locating by remember { mutableStateOf(false) }
    var locNote by remember { mutableStateOf<String?>(null) }
    var locJob by remember { mutableStateOf<Job?>(null) }
    fun startLocate() {
        if (locJob != null || spot != null) return
        if (!Locator.enabled(context)) { locNote = context.getString(R.string.loc_off); return }
        locating = true; locNote = null
        locJob = scope.launch {
            try {
                val s = Locator.locate(context)
                spot = s
                if (s == null) locNote = context.getString(R.string.loc_nofix)
            } finally {
                locating = false
                locJob = null // switching it off and on again retries
            }
        }
    }
    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        if (res.values.any { it }) startLocate()
        else { stampLoc = false; locNote = context.getString(R.string.loc_denied) }
    }
    fun setStampLoc(on: Boolean) {
        stampLoc = on
        locNote = null
        if (!on) return
        if (Locator.granted(context)) startLocate()
        else askLocation.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    LaunchedEffect(Unit) { if (stampLoc && Locator.granted(context)) startLocate() }
    val stampSpot = if (stampLoc) spot else null

    LaunchedEffect(Unit) { recentHeaders = withContext(Dispatchers.IO) { store.recentHeaders() } }
    LaunchedEffect(emailText, emails.size) {
        val prefix = emailText.trim()
        suggestions = withContext(Dispatchers.IO) { store.recipients(prefix) }.filter { it !in emails }.take(4)
    }

    // ---- Live stamped preview: a small copy of the photo, re-stamped as you type -------------
    var base by remember { mutableStateOf<Bitmap?>(null) }
    val buffers = remember { arrayOfNulls<Bitmap>(2) }
    var shown by remember { mutableStateOf<ImageBitmap?>(null) }
    var flip by remember { mutableStateOf(0) }
    LaunchedEffect(raw) {
        base = withContext(Dispatchers.IO) { runCatching { PhotoPipeline.loadUpright(raw, PhotoPipeline.PREVIEW_SIDE) }.getOrNull() }
    }
    LaunchedEffect(base, header, body.text, stampSpot) {
        val b = base ?: return@LaunchedEffect
        delay(90) // debounce while typing
        val next = flip xor 1
        val out = withContext(Dispatchers.Default) {
            val buf = buffers[next]?.takeIf { it.width == b.width && it.height == b.height }
                ?: Bitmap.createBitmap(b.width, b.height, Bitmap.Config.ARGB_8888).also { buffers[next] = it }
            val c = Canvas(buf)
            c.drawBitmap(b, 0f, 0f, null)
            Stamp.draw(c, b.width, b.height, header.ifBlank { addHeaderText }, body.text, timeMs, seq, stampSpot, Prefs.stampStyle(context))
            buf
        }
        flip = next
        shown = out.asImageBitmap()
    }
    DisposableEffect(Unit) {
        onDispose {
            base?.recycle()
            buffers.forEach { it?.recycle() }
        }
    }

    // One "print" sweep when the preview first appears.
    val sweep = remember { Animatable(0f) }
    val systemMotion = rememberSystemMotion()
    LaunchedEffect(shown != null) {
        if (shown != null && sweep.value == 0f) {
            if (systemMotion) sweep.animateTo(1f, tween(720, easing = WizMotion.Emphasized)) else sweep.snapTo(1f)
        }
    }

    fun commitEmails(text: String): Boolean {
        val parts = SearchText.splitEmails(text)
        val bad = parts.filterNot { SearchText.isEmail(it) }
        parts.filter { SearchText.isEmail(it) }.map { it.lowercase() }.forEach { if (it !in emails) emails += it }
        emailError = if (bad.isNotEmpty()) context.getString(R.string.not_email, bad.first()) else null
        emailText = bad.joinToString(" ")
        return bad.isEmpty()
    }

    fun save(action: SaveAction) {
        if (saving) return
        if (header.isBlank()) { headerError = true; return }
        if (emailText.isNotBlank() && !commitEmails(emailText)) return
        saving = true
        scope.launch {
            try {
                // A fix still on its way gets a few more seconds; after that the photo goes without it.
                if (stampLoc && locating) withTimeoutOrNull(4_000L) { locJob?.join() }
                val useSpot = if (stampLoc) spot else null
                val note = PhotoPipeline.save(
                    context, raw, header, body.text, emails.toList(), timeMs,
                    visitId = visit?.visitId ?: 0, seq = seq, spot = useSpot
                )
                saved = true
                MemoMailbox.post(
                    if (stampLoc && useSpot == null) com.wizlabs.snapnotes.engine.MemoEvent.NoFix
                    else if (seq >= 3) com.wizlabs.snapnotes.engine.MemoEvent.VisitSaved(seq)
                    else com.wizlabs.snapnotes.engine.MemoEvent.NoteSaved
                )
                delay(650)
                onSaved(note, action, stampLoc, seq)
            } catch (e: Exception) {
                saving = false
                emailError = context.getString(R.string.save_failed, e.localizedMessage ?: context.getString(R.string.storage_error))
            }
        }
    }

    BackHandler(enabled = !saving) { confirmDiscard = true }

    Box(Modifier.fillMaxSize().background(WizNavy)) {
        Column(Modifier.fillMaxSize().imePadding()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(Icons.Filled.Close, stringResource(R.string.ed_discard), { confirmDiscard = true })
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(if (visit != null) stringResource(R.string.snap_n_header, seq, visit.header) else stringResource(R.string.ed_title), color = WizText, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(Stamp.timeLabel(timeMs), color = WizMuted, style = MaterialTheme.typography.bodySmall)
                }
            }

            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            ) {
                // Preview card
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .aspectRatio(base?.let { it.width.toFloat() / it.height } ?: 0.75f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(WizPanel)
                ) {
                    shown?.let {
                        Image(
                            it, contentDescription = stringResource(R.string.ed_preview_cd),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().graphicsLayer {
                                alpha = (sweep.value * 1.6f).coerceAtMost(1f)
                                val s = 1.03f - 0.03f * sweep.value
                                scaleX = s; scaleY = s
                            }
                        )
                    } ?: CircularProgressIndicator(color = WizAccent, modifier = Modifier.align(Alignment.Center))
                    // Yellow scan line that "prints" the stamp, top to bottom, once.
                    if (sweep.value in 0.01f..0.99f) {
                        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                            val p = sweep.value
                            val band = 34.dp.toPx()
                            val y = p * (size.height + band) - band
                            drawRect(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, WizAccent.copy(alpha = .6f * (1f - p * 0.6f)), Color.Transparent),
                                    startY = y, endY = y + band
                                ),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, y),
                                size = androidx.compose.ui.geometry.Size(size.width, band)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                FieldLabel(stringResource(R.string.f_header), required = true, hint = if (visit != null) stringResource(R.string.hint_same_visit) else null)
                OutlinedTextField(
                    value = header,
                    readOnly = visit != null,
                    trailingIcon = if (visit != null) {{ Icon(Icons.Filled.Lock, stringResource(R.string.header_locked), tint = WizMuted) }} else null,
                    onValueChange = { header = it.take(90).replace("\n", " "); headerError = false },
                    placeholder = { Text(stringResource(R.string.header_ph), color = WizMuted) },
                    singleLine = true,
                    isError = headerError,
                    supportingText = if (headerError) {{ Text(stringResource(R.string.header_required)) }} else null,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    colors = wizFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (headerError) {
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Memo(com.wizlabs.snapnotes.engine.Emotion.THINKING, 40.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.line_header), color = WizMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                }
                LocationSwitch(stampLoc, locating, stampSpot, locNote, ::setStampLoc, noLocation = stampLoc && !locating && spot == null && locNote != null)
                if (recentHeaders.isNotEmpty() && visit == null) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.History, null, tint = WizMuted, modifier = Modifier.size(18.dp))
                        recentHeaders.forEach { h -> PillChip(h, h == header) { header = h; headerError = false } }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FieldLabel(stringResource(R.string.f_notes), hint = stringResource(R.string.hint_printed), modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        val t = body.text
                        val add = if (t.isEmpty() || t.endsWith("\n")) "• " else "\n• "
                        val nt = t + add
                        body = TextFieldValue(nt, TextRange(nt.length))
                    }) {
                        Icon(Icons.Filled.FormatListBulleted, null, tint = WizAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.add_point), color = WizAccent)
                    }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = { Text(if (visit != null) stringResource(R.string.notes_ph_visit) else stringResource(R.string.notes_ph), color = WizMuted) },
                    minLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = wizFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(18.dp))
                FieldLabel(stringResource(R.string.f_mail_to), hint = stringResource(R.string.hint_optional))
                if (emails.isNotEmpty()) {
                    FlowRow(
                        Modifier.padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) { emails.forEach { e -> EmailChip(e) { emails.remove(e) } } }
                }
                OutlinedTextField(
                    value = emailText,
                    onValueChange = { v ->
                        emailError = null
                        if (v.any { it == ',' || it == ' ' || it == ';' || it == '\n' }) commitEmails(v) else emailText = v
                    },
                    placeholder = { Text(stringResource(R.string.email_ph), color = WizMuted) },
                    leadingIcon = { Icon(Icons.Filled.AlternateEmail, null, tint = WizMuted) },
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = emailError?.let { {Text(it)} },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (emailText.isNotBlank()) commitEmails(emailText) }),
                    colors = wizFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (suggestions.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { s -> PillChip("+ $s", false) { emails += s; emailText = ""; emailError = null } }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Sticky actions
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(WizBar)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { save(SaveAction.SAVE) },
                    enabled = !saving,
                    border = BorderStroke(1.dp, WizAccent.copy(alpha = .6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WizAccent),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f).height(54.dp)
                ) { Text(stringResource(R.string.btn_save), style = MaterialTheme.typography.titleSmall) }
                // Saves this snap and opens the camera again under the same header.
                OutlinedButton(
                    onClick = { save(SaveAction.MORE) },
                    enabled = !saving,
                    border = BorderStroke(1.dp, WizAccent.copy(alpha = .6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WizAccent),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f).height(54.dp)
                ) {
                    Icon(Icons.Filled.AddAPhoto, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_snap_more), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
                Button(
                    onClick = { save(SaveAction.MAIL) },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = WizAccent, contentColor = WizOnAccent),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1.3f).height(54.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (visit != null) stringResource(R.string.btn_mail_all) else stringResource(R.string.btn_save_mail), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
            }
        }

        // Saving / saved overlay
        AnimatedVisibility(saving, enter = fadeIn(tween(160)), exit = fadeOut(tween(160))) {
            Box(Modifier.fillMaxSize().background(WizNavy.copy(alpha = .85f)), contentAlignment = Alignment.Center) {
                if (!saved) {
                    CircularProgressIndicator(color = WizAccent)
                } else {
                    SavedBurst()
                }
            }
        }
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            containerColor = WizPanel,
            title = { Text(stringResource(R.string.discard_title), color = WizText) },
            text = { Text(if (visit != null) stringResource(R.string.discard_text_visit) else stringResource(R.string.discard_text), color = WizMuted) },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; raw.delete(); onCancel() }) { Text(stringResource(R.string.ed_discard), color = WizBad) }
            },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text(stringResource(R.string.keep_editing), color = WizAccent) } }
        )
    }
}

/** "Stamp location" switch under the header, with what will be printed (or why nothing will). */
@Composable
private fun LocationSwitch(on: Boolean, locating: Boolean, spot: Spot?, note: String?, onChange: (Boolean) -> Unit, noLocation: Boolean = false) {
    Column(
        Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp))
            .background(if (on) WizAccent.copy(alpha = .10f) else WizPanel).padding(horizontal = 12.dp)
    ) {
        SwitchRow(
            label = stringResource(R.string.loc_switch),
            checked = on,
            onChange = onChange,
            hint = when {
                !on -> note ?: stringResource(R.string.loc_hint)
                locating -> stringResource(R.string.loc_finding)
                spot != null -> Stamp.locationLabel(spot)
                else -> note ?: stringResource(R.string.loc_waiting)
            },
            icon = Icons.Filled.LocationOn
        )
        // Honest status: the switch is on but the phone gave no fix, so the stamp will carry no place.
        if (noLocation) {
            Surface(
                shape = RoundedCornerShape(50), color = WizMuted.copy(alpha = .14f),
                border = BorderStroke(1.dp, WizMuted.copy(alpha = .4f)),
                modifier = Modifier.padding(start = 48.dp, bottom = 10.dp)
            ) {
                Text(stringResource(R.string.loc_chip_none), color = WizText, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
            }
        }
    }
}

@Composable
private fun SavedBurst() {
    val s = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) { s.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 700f)) /* one-shot, ≈400 ms */ }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(92.dp).graphicsLayer { scaleX = s.value; scaleY = s.value }.clip(CircleShape).background(WizAccent),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Check, stringResource(R.string.saved_cd), tint = WizOnAccent, modifier = Modifier.size(52.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.saved_burst), color = WizText, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier, required: Boolean = false, hint: String? = null) {
    Row(modifier.padding(start = 2.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(java.util.Locale.getDefault()), color = WizAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        if (required) Text("  *", color = WizAccent, style = MaterialTheme.typography.labelMedium)
        if (hint != null) Text("  ·  $hint", color = WizMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EmailChip(email: String, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = WizAccent.copy(alpha = .14f),
        border = BorderStroke(1.dp, WizAccent.copy(alpha = .4f))
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(email, color = WizText, style = MaterialTheme.typography.labelLarge)
            Surface(onClick = onRemove, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Close, stringResource(R.string.remove_cd, email), tint = WizMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun wizFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = WizAccent,
    unfocusedBorderColor = WizLine,
    cursorColor = WizAccent,
    focusedTextColor = WizText,
    unfocusedTextColor = WizText,
    focusedContainerColor = WizPanel,
    unfocusedContainerColor = WizPanel,
    errorContainerColor = WizPanel
)


