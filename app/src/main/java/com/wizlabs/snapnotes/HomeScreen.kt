package com.wizlabs.snapnotes

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.wizlabs.snapnotes.engine.Emotion
import com.wizlabs.snapnotes.engine.Line
import com.wizlabs.snapnotes.engine.MemoBrain
import com.wizlabs.snapnotes.engine.MemoEvent
import com.wizlabs.snapnotes.engine.Reaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(onSnap: () -> Unit, onOpen: (Long) -> Unit, onAbout: () -> Unit, onBackup: () -> Unit) {
    val context = LocalContext.current
    val store = remember { NoteStore.get(context) }
    var query by rememberSaveable { mutableStateOf("") }
    var range by rememberSaveable { mutableStateOf(DateRange.ALL) }
    var notes by remember { mutableStateOf<List<Note>?>(null) }
    var everything by remember { mutableStateOf(emptyList<Note>()) }
    var visits by remember { mutableStateOf(emptyList<Visit>()) }
    var total by remember { mutableIntStateOf(0) }
    var headers by remember { mutableStateOf(emptyList<String>()) }
    var pending by remember { mutableIntStateOf(0) }
    var dismissedDay by remember { mutableStateOf(Prefs.otdDismissed(context)) }
    val terms = remember(query) { SearchText.terms(query) }
    val today = remember { Timeline.dayStart(System.currentTimeMillis()) }

    LaunchedEffect(query, range, store.version) {
        if (notes != null) delay(120) // debounce typing
        val (list, count, recent) = withContext(Dispatchers.IO) {
            Triple(store.search(query, range), store.count(), store.recentHeaders(8))
        }
        visits = withContext(Dispatchers.IO) { store.groupVisits(list) }
        notes = list; total = count; headers = recent
        pending = withContext(Dispatchers.IO) { store.pendingCount() }
    }
    LaunchedEffect(store.version) { everything = withContext(Dispatchers.IO) { store.search("", DateRange.ALL) } }

    // ---- On this day (N6) ---------------------------------------------------------------------
    val hit = remember(everything, dismissedDay) {
        if (dismissedDay == today) null
        else OnThisDay.find(everything.map { OnThisDay.Item(it.visitId, it.createdMs, it.header) }, System.currentTimeMillis())
    }
    val showOtd = hit != null && query.isBlank() && range == DateRange.ALL

    // ---- Memo: idle mood from the app state, one-shot reactions from events ----------------------
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val searching = query.isNotBlank()
    val idle = MemoBrain.idle(total, searching, hour)
    var reaction by remember { mutableStateOf<Reaction?>(null) }
    var reactionKey by remember { mutableIntStateOf(0) }
    var shownLine by remember { mutableStateOf<Line?>(null) }
    fun fire(e: MemoEvent) { reaction = MemoBrain.react(e); reactionKey++ }
    LaunchedEffect(reactionKey) {
        val r = reaction ?: return@LaunchedEffect
        shownLine = r.line
        delay(r.holdMs.toLong() + 400)
        shownLine = null
    }
    LaunchedEffect(Unit) { delay(350); MemoMailbox.take()?.let { fire(it) } }
    LaunchedEffect(showOtd) { if (showOtd) { delay(500); fire(MemoEvent.OnThisDayShown) } }
    LaunchedEffect(notes, query) { if (searching && notes?.isEmpty() == true) fire(MemoEvent.SearchNoResults) }
    var lastPending by remember { mutableIntStateOf(-1) }
    LaunchedEffect(pending) {
        if (lastPending > 0 && pending == 0 && DriveBackup.email != null) fire(MemoEvent.BackupDone)
        lastPending = pending
    }
    val line = shownLine?.takeIf { it != Line.NONE } ?: idle.line
    val lineText = when (line) {
        Line.READY -> stringResource(R.string.line_ready)
        Line.FIRST_MEMORY -> stringResource(R.string.line_first)
        Line.NOTHING_YET -> stringResource(R.string.line_nothing)
        Line.SAVED -> stringResource(R.string.line_saved)
        Line.VISIT_PHOTOS -> stringResource(R.string.line_visit, reaction?.count ?: 3)
        Line.ON_THIS_DAY -> stringResource(R.string.otd_title)
        Line.NO_FIX -> stringResource(R.string.line_nofix)
        Line.BACKED_UP -> stringResource(R.string.line_backed)
        Line.WAITING_WIFI -> stringResource(R.string.line_wifi)
        Line.WAITING_NET -> stringResource(R.string.line_net)
        Line.BACKUP_PAUSED -> stringResource(R.string.line_paused)
        Line.GIVE_HEADER -> stringResource(R.string.line_header)
        Line.DELETED -> stringResource(R.string.line_deleted)
        Line.NONE -> ""
    }
    // Rotate the glance toward the search bar side (end in LTR).
    val todayText = stringResource(R.string.tl_today)
    val yesterdayText = stringResource(R.string.tl_yesterday)
    val grid = rememberLazyGridState()
    Box(Modifier.fillMaxSize().background(WizNavy)) {
        Box(
            Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp).fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                state = grid,
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 130.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "top") {
                    Column(Modifier.statusBarsPadding()) {
                        TopBar(pending, onAbout, onBackup)
                        Greeting(idle.emotion, lineText, reaction, reactionKey)
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "search") {
                    SearchBlock(query, { query = it }, range, { range = it }, headers)
                }
                if (showOtd && hit != null) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "otd") {
                        val cover = everything.lastOrNull { it.visitId == hit.item.visitId }
                        OnThisDayCard(hit, cover, onOpen = { onOpen(hit.item.visitId) },
                            onDismiss = { Prefs.dismissOtd(context, today); dismissedDay = today })
                    }
                }
                val list = notes
                when {
                    list == null -> Unit
                    list.isEmpty() && total == 0 -> item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                        EmptyState(stringResource(R.string.empty_title), stringResource(R.string.empty_text), first = true, onSnap = onSnap)
                    }
                    list.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }, key = "none") {
                        EmptyState(
                            stringResource(R.string.none_title),
                            if (query.isNotBlank()) stringResource(R.string.none_query, query.trim()) else stringResource(R.string.none_range)
                        )
                    }
                    else -> {
                        if (terms.isNotEmpty() || range != DateRange.ALL) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "count") {
                                Text(
                                    stringResource(R.string.found_count, list.size),
                                    color = WizMuted, style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                )
                            }
                        }
                        var i = 0
                        Timeline.byDay(visits).forEach { (day, dayVisits) ->
                            item(span = { GridItemSpan(maxLineSpan) }, key = "day_$day", contentType = "day") {
                                DayHeader(
                                    Timeline.label(day, todayText, yesterdayText), dayVisits.sumOf { it.size },
                                    Modifier.animateItem(fadeInSpec = tween(180), fadeOutSpec = tween(120))
                                )
                            }
                            dayVisits.forEach { v ->
                                val index = i++
                                item(key = "v_${v.id}", contentType = "visit") {
                                    Box(
                                        Modifier.animateItem(
                                            fadeInSpec = tween(180),
                                            placementSpec = spring(dampingRatio = 1f, stiffness = 400f, visibilityThreshold = IntOffset.VisibilityThreshold),
                                            fadeOutSpec = tween(120)
                                        )
                                    ) { MemoryCard(v, terms, index) { onOpen(v.id) } }
                                }
                                // Ad slot (off): one full-width native card after the 6th memory, only with 8+ memories.
                                if (index == 5 && AdsSetup.ENABLED && total >= 8 && !searching) {
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "ad_home") { AdsSetup.NativeSlot(AdsSetup.HOME) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (total > 0 || notes != null) {
            SnapFab(
                pulse = total == 0, onClick = onSnap,
                modifier = Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .navigationBarsPadding().padding(end = 18.dp, bottom = 18.dp)
            )
        }
    }
}

@Composable
private fun TopBar(pending: Int, onAbout: () -> Unit, onBackup: () -> Unit) {
    val email = DriveBackup.email
    val status = DriveBackup.status
    val (icon, label, tint) = when {
        email == null -> Triple(Icons.Filled.CloudUpload, stringResource(R.string.pill_backup), WizMuted)
        status is DriveBackup.Status.Uploading -> Triple(Icons.Filled.CloudSync, stringResource(R.string.pill_uploading, status.done, status.total), WizAccent)
        status is DriveBackup.Status.Failed || status is DriveBackup.Status.NeedsSignIn -> Triple(Icons.Filled.CloudOff, stringResource(R.string.pill_paused), WizBad)
        pending > 0 -> Triple(Icons.Filled.CloudSync, stringResource(R.string.pill_waiting, pending), WizAccent)
        else -> Triple(Icons.Filled.CloudDone, stringResource(R.string.pill_done), WizGood)
    }
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = WizAccent)) { append("Wiz") }
                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(" Snap Notes") }
            },
            color = WizText, style = MaterialTheme.typography.titleLarge, maxLines = 1, modifier = Modifier.weight(1f).padding(start = 4.dp)
        )
        IconButton(onClick = onBackup, modifier = Modifier.size(48.dp)) { Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp)) }
        IconButton(onClick = onAbout, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Info, stringResource(R.string.about), tint = WizMuted, modifier = Modifier.size(24.dp))
        }
    }
}

/** Memo (72 dp, alive) beside a speech bubble. */
@Composable
private fun Greeting(emotion: Emotion, text: String, reaction: Reaction?, reactionKey: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Memo(emotion, 72.dp, reaction = reaction, reactionKey = reactionKey)
        Spacer(Modifier.width(8.dp))
        if (text.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                color = WizPanel, border = BorderStroke(1.dp, WizLine), modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(text, color = WizText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
            }
        }
    }
}

@Composable
private fun SearchBlock(
    query: String, onQuery: (String) -> Unit,
    range: DateRange, onRange: (DateRange) -> Unit,
    headers: List<String>
) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            placeholder = { Text(stringResource(R.string.search_hint), color = WizMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = WizAccent) },
            trailingIcon = if (query.isNotEmpty()) {
                { IconButton(onClick = { onQuery("") }) { Icon(Icons.Filled.Close, stringResource(R.string.clear), tint = WizMuted) } }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = RoundedCornerShape(50),
            colors = wizFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DateRange.entries.forEach { r ->
                val label = when (r) {
                    DateRange.ALL -> stringResource(R.string.filter_all)
                    DateRange.TODAY -> stringResource(R.string.filter_today)
                    DateRange.WEEK -> stringResource(R.string.filter_7)
                    DateRange.MONTH -> stringResource(R.string.filter_30)
                }
                PillChip(label, r == range) { onRange(r) }
            }
            if (headers.isNotEmpty()) {
                Box(Modifier.padding(horizontal = 2.dp).size(1.dp, 34.dp).background(WizLine))
                headers.forEach { h -> PillChip(h, query.equals(h, ignoreCase = true)) { onQuery(if (query == h) "" else h) } }
            }
        }
    }
}

/** "1 year ago: header": a memory from the same date earlier. Tap opens it; the X hides it for today. */
@Composable
private fun OnThisDayCard(hit: OnThisDay.Hit, cover: Note?, onOpen: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val ago = when (hit.unit) {
        OnThisDay.Unit.YEAR -> context.resources.getQuantityString(R.plurals.ago_years, hit.n, hit.n)
        OnThisDay.Unit.MONTH -> stringResource(R.string.otd_month)
        OnThisDay.Unit.WEEK -> stringResource(R.string.otd_week)
    }
    val img by rememberImage(cover?.thumb ?: "")
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen, shape = RoundedCornerShape(18.dp), color = WizPanelHi, border = BorderStroke(1.dp, WizLine),
        interactionSource = interaction, modifier = Modifier.fillMaxWidth().enterRise(0).pressScale(interaction, 0.97f)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(WizLine)) {
                img?.let { Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Today, null, tint = WizPin, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.otd_title), color = WizPin, style = MaterialTheme.typography.labelMedium)
                }
                Text(
                    stringResource(R.string.otd_line, ago, hit.item.header), color = WizText,
                    style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Close, stringResource(R.string.otd_dismiss), tint = WizMuted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DayHeader(label: String, snaps: Int, modifier: Modifier) {
    Row(modifier.fillMaxWidth().padding(start = 4.dp, top = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(WizPin))
        Spacer(Modifier.width(8.dp))
        Text(label.uppercase(Locale.getDefault()), color = WizText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f).height(1.dp).background(WizLine))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.day_snaps, snaps), color = WizMuted, style = MaterialTheme.typography.labelSmall)
    }
}

/** An instant-photo card: thin paper border, thicker bottom with the header; a pin shows how many photos the visit has. */
@Composable
private fun MemoryCard(v: Visit, terms: List<String>, index: Int, onClick: () -> Unit) {
    val n = v.cover
    val img by rememberImage(n.thumb)
    val interaction = remember { MutableInteractionSource() }
    val lineColor = WizLine
    val timeText = remember(v.latestMs) { Timeline.time(v.latestMs) }
    val cd = stringResource(R.string.cd_card, n.header, timeText, v.size)
    Box(
        Modifier.enterRise(index.coerceAtMost(7)).pressScale(interaction, 0.96f)
            .then(if (v.size > 1) Modifier.drawBehind {
                // second card peeking out behind, a few degrees off
                rotate(3f) {
                    drawRoundRect(lineColor, Offset(6.dp.toPx(), 4.dp.toPx()), size, CornerRadius(14.dp.toPx()))
                }
            } else Modifier)
            .semantics(mergeDescendants = true) { contentDescription = cd }
    ) {
        Surface(
            onClick = onClick, shape = RoundedCornerShape(14.dp), color = WizPanel,
            border = BorderStroke(1.dp, WizLine), interactionSource = interaction
        ) {
            Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 12.dp)) {
                Box(Modifier.fillMaxWidth().aspectRatio(0.82f).clip(RoundedCornerShape(10.dp)).background(WizPanelHi)) {
                    img?.let { Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                    if (v.size > 1) {
                        Box(
                            Modifier.align(Alignment.TopStart).padding(8.dp).size(26.dp).clip(CircleShape).background(WizPin),
                            contentAlignment = Alignment.Center
                        ) { Text("${v.size}", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
                    }
                    if (n.driveId != null && n.driveId != "-" && DriveBackup.email != null) {
                        Box(
                            Modifier.align(Alignment.BottomStart).padding(8.dp).size(26.dp).clip(CircleShape).background(CamGlass),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.CloudDone, stringResource(R.string.cd_drive), tint = Color(0xFF4ADE80), modifier = Modifier.size(15.dp)) }
                    }
                    if (n.emails.isNotEmpty()) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(CamGlass),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.MailOutline, stringResource(R.string.cd_mail), tint = Color.White, modifier = Modifier.size(15.dp)) }
                    }
                }
                Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    Text(
                        highlight(n.header, terms), color = WizText, style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    val shownBody = v.notes.firstOrNull { SearchText.matches(it.body, terms).isNotEmpty() }?.body
                        ?: v.notes.last().body.ifBlank { v.notes.firstOrNull { it.body.isNotBlank() }?.body ?: "" }
                    if (shownBody.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            highlight(SearchText.snippet(shownBody, terms, 70), terms), color = WizMuted,
                            style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOfNotNull(v.notes.firstNotNullOfOrNull { it.place }, timeText).joinToString(" · "),
                        color = WizLink, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Marks the searched words with the accent colour. */
fun highlight(text: String, terms: List<String>): AnnotatedString {
    val ranges = SearchText.matches(text, terms)
    if (ranges.isEmpty()) return AnnotatedString(text)
    val bg = WizAccent; val fg = WizOnAccent
    return buildAnnotatedString {
        append(text)
        ranges.forEach { addStyle(SpanStyle(color = fg, background = bg, fontWeight = FontWeight.Bold), it.first, it.last + 1) }
    }
}

@Composable
private fun EmptyState(title: String, text: String, first: Boolean = false, onSnap: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().enterRise(0).padding(top = 28.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (first) Memo(Emotion.CURIOUS, 140.dp, glance = 0f)
        else Box(Modifier.size(64.dp).clip(CircleShape).background(WizAccent.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, null, tint = WizAccent, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, color = WizText, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text, color = WizMuted, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        if (first && onSnap != null) {
            Spacer(Modifier.height(18.dp))
            SnapPill(onSnap)
        }
    }
}

@Composable
private fun SnapPill(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = RoundedCornerShape(50), color = WizAccent, contentColor = WizOnAccent,
        interactionSource = interaction, modifier = Modifier.pressScale(interaction, 0.94f)
    ) {
        Row(Modifier.padding(horizontal = 28.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.snap), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** The 64 dp "Snap" button: a tangerine circle with a camera glyph. */
@Composable
private fun SnapFab(pulse: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val motion = rememberMotionAllowed()
    val clock = rememberThrottledClock(running = pulse && motion, fps = 24)
    val interaction = remember { MutableInteractionSource() }
    Box(modifier, contentAlignment = Alignment.Center) {
        if (pulse) {
            Box(
                Modifier.size(64.dp).graphicsLayer {
                    val p = (clock.value / 1.8f) % 1f
                    scaleX = 1f + p * 0.5f; scaleY = 1f + p * 0.5f; alpha = (1f - p) * 0.5f
                }.clip(CircleShape).background(WizAccent)
            )
        }
        Surface(
            onClick = onClick, shape = CircleShape, color = WizAccent, contentColor = WizOnAccent, shadowElevation = 8.dp,
            interactionSource = interaction, modifier = Modifier.size(64.dp).pressScale(interaction, 0.92f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PhotoCamera, stringResource(R.string.snap), modifier = Modifier.size(30.dp))
            }
        }
    }
}


