package com.wizlabs.snapnotes

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Adding another snap to a visit: the header, recipients and location choice carry over. */
data class VisitDraft(val visitId: Long, val header: String, val emails: List<String>, val location: Boolean, val next: Int)

enum class SaveAction { SAVE, MAIL, MORE }

/** Simple screen stack; Home is the root. */
sealed interface Screen {
    val depth: Int
    data object Home : Screen { override val depth = 0 }
    data class Camera(val visit: VisitDraft? = null) : Screen { override val depth = 1 }
    data class Editor(val raw: File, val visit: VisitDraft?) : Screen { override val depth = 2 }
    /** One visit: every snap taken under the same header in one go. */
    data class Detail(val visitId: Long) : Screen { override val depth = 1 }
    data object About : Screen { override val depth = 1 }
    data object Backup : Screen { override val depth = 1 }
}

const val EXTRA_OPEN_CAMERA = "open_camera"
const val ACTION_SNAP = "com.wizlabs.snapnotes.action.SNAP"

class MainActivity : ComponentActivity() {
    private var update: com.wizlabs.update.WizUpdate? = null
    /** Bumped by the Quick Settings tile, the launcher shortcut or a new intent: open the camera now. */
    private var cameraRequest by mutableIntStateOf(0)

    private fun routeIntent(i: android.content.Intent?) {
        if (i != null && (i.action == ACTION_SNAP || i.getBooleanExtra(EXTRA_OPEN_CAMERA, false))) {
            cameraRequest++
            i.setAction(android.content.Intent.ACTION_MAIN).removeExtra(EXTRA_OPEN_CAMERA)
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        routeIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Transparent bars; icon colours follow the system light/dark theme. Every screen handles its own insets.
        WizEdgeToEdge.apply(this, (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES)
        // Leftover raw captures from a closed editor are never needed again.
        cacheDir.listFiles { f -> f.name.startsWith("snap_raw_") }?.forEach { it.delete() }
        DriveBackup.init(this)
        AdsSetup.debug = BuildConfig.DEBUG
        routeIntent(intent)
        setContent { WizTheme { ProvideWizMotion { App(cameraRequest) } } }
        update = createWizUpdate(this)
        if (BuildConfig.DEBUG) DebugSeed.maybeSeed(this, intent)
    }

    override fun onResume() { super.onResume(); update?.onResume() }
    override fun onPause() { update?.onPause(); super.onPause() }
    override fun onDestroy() { update?.onDestroy(); super.onDestroy() }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) MotionIdle.onTouch()
        return super.dispatchTouchEvent(ev)
    }

    override fun onStart() {
        super.onStart()
        // Picks up anything that could not upload last time.
        DriveBackup.sync(this)
    }
}

@Composable
private fun App(cameraRequest: Int) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    LaunchedEffect(cameraRequest) { if (cameraRequest > 0) screen = Screen.Camera() }
    UiState.busy = screen is Screen.Camera || screen is Screen.Editor
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    fun mailVisit(visitId: Long) = scope.launch {
        val notes = withContext(Dispatchers.IO) { NoteStore.get(context).visit(visitId) }
        if (notes.isNotEmpty()) Mailer.mail(context, notes)
    }
    // Back from a camera opened for another snap returns to that visit, not Home.
    val backTo: Screen = (screen as? Screen.Camera)?.visit?.let { Screen.Detail(it.visitId) } ?: Screen.Home

    WizBackHandler(screen.toString(), enabled = screen != Screen.Home && screen !is Screen.Editor) { screen = backTo }
    val peek = LocalBackPeek.current
    // Once the back transition has played, drop the peek so the next visit starts full size.
    LaunchedEffect(screen) { kotlinx.coroutines.delay(650); if (peek != null && !peek.dragging) peek.reset() }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val dir = if (targetState.depth >= initialState.depth) 1 else -1
            (slideInHorizontally(tween(320, easing = WizMotion.Emphasized)) { dir * it / 5 } + fadeIn(tween(240))) togetherWith
                (slideOutHorizontally(tween(260)) { -dir * it / 8 } + fadeOut(tween(180)))
        },
        label = "screen"
    ) { s ->
      // Camera preview is a SurfaceView, which ignores layer transforms: no peek there.
      Box(if (s is Screen.Camera) Modifier.fillMaxSize() else Modifier.fillMaxSize().backPeek(s.toString())) {
        when (s) {
            Screen.Home -> HomeScreen(
                onSnap = { screen = Screen.Camera() },
                onOpen = { screen = Screen.Detail(it) },
                onAbout = { screen = Screen.About },
                onBackup = { screen = Screen.Backup }
            )
            is Screen.Camera -> CameraScreen(
                onBack = { screen = s.visit?.let { Screen.Detail(it.visitId) } ?: Screen.Home },
                onCaptured = { screen = Screen.Editor(it, s.visit) },
                visitLabel = s.visit?.let { stringResource(R.string.snap_n_header, it.next, it.header) }
            )
            is Screen.Editor -> EditorScreen(
                raw = s.raw,
                visit = s.visit,
                onCancel = { screen = Screen.Camera(s.visit) },
                onSaved = { note, action, loc, seq ->
                    DriveBackup.sync(context)
                    screen = if (action == SaveAction.MORE) {
                        Screen.Camera(VisitDraft(note.visitId, note.header, note.emails, loc, seq + 1))
                    } else Screen.Detail(note.visitId)
                    if (action == SaveAction.MAIL) {
                        MemoMailbox.post(com.wizlabs.snapnotes.engine.MemoEvent.MailOpened)
                        if (s.visit == null) Mailer.mail(context, listOf(note)) else mailVisit(note.visitId)
                    }
                }
            )
            is Screen.Detail -> DetailScreen(
                s.visitId,
                onBack = { screen = Screen.Home },
                onAddSnap = { screen = Screen.Camera(it) }
            )
            Screen.About -> AboutScreen(onBack = { screen = Screen.Home })
            Screen.Backup -> BackupScreen(onBack = { screen = Screen.Home })
        }
      }
    }
}

/** Set from the app composable; read by the update popup so it never interrupts the camera or the editor. */
object UiState {
    @Volatile var busy = false
}

internal fun createWizUpdate(activity: android.app.Activity): com.wizlabs.update.WizUpdate = com.wizlabs.update.WizUpdate(activity, object : com.wizlabs.update.WizUpdate.Host {
    override fun palette(): com.wizlabs.update.UpdatePalette {
        val p = MemoryTheme.palette
        return com.wizlabs.update.UpdatePalette(
            p.surface.toArgb(), p.line.toArgb(), p.text.toArgb(), p.muted.toArgb(), p.primary.toArgb(), p.onPrimary.toArgb(), 22
        )
    }
    override fun mayPromptNow() = !UiState.busy
    override fun appName(): String = activity.getString(R.string.app_full_name)
    override fun restartNote(): String? = null
}, BuildConfig.DEBUG)

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }
    val bg = WizNavy.toArgb()
    Column(Modifier.fillMaxSize().background(WizNavy).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
            Spacer(Modifier.width(12.dp))
            Memo(com.wizlabs.snapnotes.engine.Emotion.HAPPY, 64.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    androidx.compose.ui.text.buildAnnotatedString {
                        withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = WizAccent)) { append("Wiz") }
                        withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)) { append(" Snap Notes") }
                    },
                    color = WizText, style = MaterialTheme.typography.titleLarge
                )
                Text(stringResource(R.string.about_version, version), color = WizMuted, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.about_languages), color = WizMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        // The bundled privacy policy (same file as the website copy). No network is used to show it.
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(bg)
                    settings.javaScriptEnabled = false
                    settings.allowFileAccess = false
                    loadUrl("file:///android_asset/privacy-policy.html")
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
        // Ad slots (off in this build): a banner at the end of About, below the policy.
        AdsSetup.BannerSlot(AdsSetup.ABOUT, Modifier.navigationBarsPadding())
        Spacer(Modifier.navigationBarsPadding())
    }
}