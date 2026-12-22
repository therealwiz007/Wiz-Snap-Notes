@file:OptIn(ExperimentalLayoutApi::class)

package com.wizlabs.snapnotes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChanged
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.compose.material3.IconButton

/** One visit: the header once, then every snap under it in the order they were taken. */
@Composable
fun DetailScreen(visitId: Long, onBack: () -> Unit, onAddSnap: (VisitDraft) -> Unit) {
    val context = LocalContext.current
    val store = remember { NoteStore.get(context) }
    val scope = rememberCoroutineScope()
    var notes by remember { mutableStateOf<List<Note>?>(null) }
    var confirmDelete by remember { mutableStateOf<List<Note>?>(null) }
    var showCard by remember { mutableStateOf(false) }
    LaunchedEffect(visitId, store.version) {
        notes = withContext(Dispatchers.IO) { store.visit(visitId) }
    }
    val list = notes
    val first = list?.firstOrNull()

    Column(Modifier.fillMaxSize().background(WizNavy)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                first?.let {
                    val count = if (list.size > 1) " · " + stringResource(R.string.day_snaps, list.size) else ""
                    Stamp.timeLabel(it.createdMs) + count
                } ?: "",
                color = WizMuted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1
            )
            if (list != null && list.isNotEmpty() && DriveBackup.email != null) {
                val saved = list.all { it.driveId != null && it.driveId != "-" }
                Icon(
                    if (saved) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
                    if (saved) stringResource(R.string.cd_drive) else stringResource(R.string.cd_drive_wait),
                    tint = if (saved) WizGood else WizMuted,
                    modifier = Modifier.padding(end = 10.dp).size(22.dp)
                )
            }
            if (!list.isNullOrEmpty()) GlassIconButton(Icons.Filled.Card, stringResource(R.string.card_title), { showCard = true })
            if (!list.isNullOrEmpty()) GlassIconButton(Icons.Filled.DeleteOutline, stringResource(R.string.det_delete_cd), { confirmDelete = list })
        }
        if (list == null || first == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (list != null) Text(stringResource(R.string.det_deleted), color = WizMuted) else CircularProgressIndicator(color = WizAccent)
            }
            return@Column
        }
        val multi = list.size > 1
        val spot = list.firstOrNull { it.hasLocation }
        if (showCard) ShareCardSheet(first.header, first.createdMs, spot?.place) { showCard = false }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Column(Modifier.fillMaxWidth().enterRise(0).clip(RoundedCornerShape(20.dp)).background(WizPanel).padding(16.dp)) {
                FieldLabel(stringResource(R.string.f_header))
                Text(first.header, color = WizText, style = MaterialTheme.typography.titleLarge)
                if (spot != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = WizLink, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            Stamp.locationLabel(Spot(spot.lat!!, spot.lng!!, spot.place)),
                            color = WizText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { Mailer.openMap(context, spot.lat, spot.lng) }) {
                            Icon(Icons.Filled.Map, stringResource(R.string.det_maps), tint = WizLink)
                        }
                    }
                }
                if (first.emails.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    FieldLabel(stringResource(R.string.f_mail_to))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        first.emails.forEach {
                            Surface(shape = RoundedCornerShape(50), color = WizAccent.copy(alpha = .14f), border = BorderStroke(1.dp, WizAccent.copy(alpha = .4f))) {
                                Text(it, color = WizText, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }

            list.forEachIndexed { i, n ->
                Spacer(Modifier.height(18.dp))
                if (multi) {
                    Row(Modifier.fillMaxWidth().padding(start = 2.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.det_snap_n, i + 1, list.size).uppercase(java.util.Locale.getDefault()), color = WizAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("  ·  ${Timeline.time(n.createdMs)}", color = WizMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { confirmDelete = listOf(n) }) {
                            Icon(Icons.Filled.DeleteOutline, stringResource(R.string.det_del_snap_cd, i + 1), tint = WizMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                ZoomImage(n)
                if (n.body.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(WizPanel).padding(14.dp)) {
                        FieldLabel(stringResource(R.string.f_notes))
                        Text(n.body, color = WizText, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        Row(
            Modifier.fillMaxWidth().background(WizBar).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { Mailer.share(context, list) },
                border = BorderStroke(1.dp, WizAccent.copy(alpha = .6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WizAccent),
                shape = RoundedCornerShape(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f).height(54.dp)
            ) {
                Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.share), style = MaterialTheme.typography.titleSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    onAddSnap(VisitDraft(visitId, first.header, first.emails, list.any { it.hasLocation }, list.size + 1))
                },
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
                onClick = { Mailer.mail(context, list); MemoMailbox.post(com.wizlabs.snapnotes.engine.MemoEvent.MailOpened) },
                colors = ButtonDefaults.buttonColors(containerColor = WizAccent, contentColor = WizOnAccent),
                shape = RoundedCornerShape(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1.3f).height(54.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (multi) stringResource(R.string.btn_mail_all) else stringResource(R.string.send_mail), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }

    val doomed = confirmDelete
    if (doomed != null && list != null) {
        val all = doomed.size == list.size
        val onDrive = doomed.any { it.driveId != null && it.driveId != "-" }
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            containerColor = WizPanel,
            title = {
                Text(
                    when {
                        doomed.size == 1 && !all -> stringResource(R.string.dlg_del_snap)
                        doomed.size == 1 -> stringResource(R.string.dlg_del_note)
                        else -> stringResource(R.string.dlg_del_all, doomed.size)
                    },
                    color = WizText
                )
            },
            text = {
                Text(
                    stringResource(R.string.dlg_del_text) +
                        if (onDrive) " " + stringResource(R.string.dlg_del_drive) else "",
                    color = WizMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    scope.launch {
                        doomed.forEach {
                            Thumbs.evict(it.thumb)
                            PhotoPipeline.delete(context, it)
                        }
                        MemoMailbox.post(com.wizlabs.snapnotes.engine.MemoEvent.Deleted)
                        if (all) onBack()
                    }
                }) { Text(stringResource(R.string.delete), color = WizBad) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.cancel), color = WizAccent) } }
        )
    }
}

/** Pinch to zoom, drag to pan, double-tap to reset. Decoded at screen size, not full size. */
@Composable
private fun ZoomImage(n: Note) {
    val img by rememberImage(n.file, maxSide = 1600)
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(img?.let { it.width.toFloat() / it.height } ?: 0.75f)
            .clip(RoundedCornerShape(20.dp))
            .background(WizPanel)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { scale = 1f; offset = Offset.Zero })
            }
            .pointerInput(Unit) {
                // Two fingers zoom; one finger pans only while zoomed, so the page still scrolls.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.size > 1 || scale > 1f) {
                            scale = (scale * event.calculateZoom()).coerceIn(1f, 5f)
                            offset = if (scale == 1f) Offset.Zero else offset + event.calculatePan()
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        img?.let {
            Image(
                it, contentDescription = n.header, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    scaleX = scale; scaleY = scale
                    translationX = offset.x; translationY = offset.y
                }
            )
        } ?: CircularProgressIndicator(color = WizAccent, modifier = Modifier.align(Alignment.Center))
    }
}

