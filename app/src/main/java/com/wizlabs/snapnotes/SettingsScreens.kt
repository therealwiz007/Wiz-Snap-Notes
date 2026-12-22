package com.wizlabs.snapnotes

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.webkit.WebView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.wizlabs.snapnotes.engine.StampPosition
import com.wizlabs.snapnotes.engine.StampStyle
import com.wizlabs.snapnotes.engine.StampTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** "Send feedback" and "Rate": a mail draft to the Play listing contact (version, Android, device model only), and the Play page. */
object Feedback {
    const val TO = "valvetecho77@gmail.com"

    fun subject(appName: String, version: String) = "$appName $version feedback"

    fun body(version: String, androidVersion: String, device: String) =
        "\n\n---\nApp version: $version\nAndroid: $androidVersion\nDevice: $device\n"

    fun send(ctx: Context) {
        val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
        val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(TO))
            putExtra(Intent.EXTRA_SUBJECT, subject(ctx.getString(R.string.app_full_name), version))
            putExtra(Intent.EXTRA_TEXT, body(version, android.os.Build.VERSION.RELEASE ?: "", "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { ctx.startActivity(i) } catch (e: Exception) {
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText("email", TO))
            Toast.makeText(ctx, ctx.getString(R.string.feedback_copied, TO), Toast.LENGTH_LONG).show()
        }
    }

    fun rate(ctx: Context) = WizFamily.open(ctx, ctx.packageName)
}

/** A live Wiz Labs app (house link, not an ad). Snap Notes itself is never listed. */
data class WizApp(val pkg: String, val name: String, @StringRes val line: Int, @DrawableRes val icon: Int)

object WizFamily {
    /** Keep in step with WIZAPPS_PUBLISHED.md (live Production apps only). */
    val apps = listOf(
        WizApp("com.wizlabs.photofit", "Wiz Photo Fit", R.string.fam_photofit, R.drawable.family_photofit),
        WizApp("com.wizlabs.gpscamera", "Wiz GPS Camera", R.string.fam_gpscam, R.drawable.family_gpscam),
        WizApp("com.wizlabs.pdfmaster", "Wiz PDF Master", R.string.fam_pdf, R.drawable.family_pdf),
        WizApp("com.wizlabs.billbox", "Wiz Bill Box", R.string.fam_bill, R.drawable.family_bill),
        WizApp("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel),
        WizApp("com.wizlabs.wizdipcharts", "Wiz Dip Charts", R.string.fam_dip, R.drawable.family_dip),
        WizApp("com.aashi.mockgps", "Wiz Mock GPS", R.string.fam_mock, R.drawable.family_mock),
    )

    fun marketUri(pkg: String) = "market://details?id=$pkg"
    fun webUri(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    /** Opens the app's Play page: the Play app first, the browser if there is none. */
    fun open(ctx: Context, pkg: String) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(marketUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }
}

@Composable
private fun TopRow(title: String, sub: String?, onBack: () -> Unit, lead: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
        Spacer(Modifier.width(12.dp))
        lead?.invoke()
        Column {
            Text(title, color = WizText, style = MaterialTheme.typography.titleLarge)
            if (sub != null) Text(sub, color = WizMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun NavRow(icon: ImageVector, label: String, sub: String?, onClick: () -> Unit) {
    val tick = rememberTick()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { tick(); onClick() }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = WizText, style = MaterialTheme.typography.bodyLarge)
            if (sub != null) Text(sub, color = WizMuted, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = WizMuted, modifier = Modifier.size(20.dp))
    }
}

/** The About / settings hub: stamp style, rate, feedback, more Wiz apps, privacy policy. */
@Composable
fun AboutScreen(onBack: () -> Unit, onStamp: () -> Unit, onFamily: () -> Unit, onPrivacy: () -> Unit) {
    val context = LocalContext.current
    val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }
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
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            SectionTitle(stringResource(R.string.set_look))
            SettingsCard {
                NavRow(Icons.Filled.Today, stringResource(R.string.stamp_style), stringResource(R.string.stamp_style_sub), onStamp)
            }
            SectionTitle(stringResource(R.string.set_about))
            SettingsCard {
                NavRow(Icons.Filled.Star, stringResource(R.string.rate_app), null) { Feedback.rate(context) }
                CardDivider()
                NavRow(Icons.Filled.MailOutline, stringResource(R.string.send_feedback), stringResource(R.string.send_feedback_sub)) { Feedback.send(context) }
                CardDivider()
                NavRow(Icons.Filled.Apps, stringResource(R.string.more_wiz_apps), stringResource(R.string.more_wiz_sub), onFamily)
                CardDivider()
                NavRow(Icons.Filled.Lock, stringResource(R.string.privacy_policy), stringResource(R.string.privacy_sub), onPrivacy)
            }
            Spacer(Modifier.height(16.dp))
        }
        // Ad slots (off in this build): a banner at the end of About.
        AdsSetup.BannerSlot(AdsSetup.ABOUT, Modifier.navigationBarsPadding())
        Spacer(Modifier.navigationBarsPadding())
    }
}

/** The bundled privacy policy (same file as the website copy). No network is used to show it. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val bg = WizNavy.toArgb()
    Column(Modifier.fillMaxSize().background(WizNavy).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        TopRow(stringResource(R.string.privacy_policy), null, onBack)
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
        Spacer(Modifier.navigationBarsPadding())
    }
}

/** "More Wiz apps": icon, name, one line, opens Play. No ads on this screen. */
@Composable
fun MoreWizAppsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().background(WizNavy).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        TopRow(stringResource(R.string.more_wiz_apps), stringResource(R.string.more_wiz_sub), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (a in WizFamily.apps) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(WizPanel)
                        .clickable { WizFamily.open(ctx, a.pkg) }.heightIn(min = 72.dp).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(a.icon), null, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, WizLine, RoundedCornerShape(12.dp)))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.name, color = WizText, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(a.line), color = WizMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(stringResource(R.string.open_play), color = WizAccent, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** Stamp style: template, edge and an optional label, with a live preview on a sample picture. Default = the 2.0.0 look. */
@Composable
fun StampStyleScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var style by remember { mutableStateOf(Prefs.stampStyle(context)) }
    fun set(s: StampStyle) { style = s; Prefs.setStampStyle(context, s) }
    val header = stringResource(R.string.stamp_demo_header)
    val notes = stringResource(R.string.stamp_demo_notes)
    val preview by produceState<Bitmap?>(null, style, header, notes) {
        value = withContext(Dispatchers.Default) {
            val b = Bitmap.createBitmap(960, 720, Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader = LinearGradient(0f, 0f, 0f, 720f, 0xFF7CC4E8.toInt(), 0xFFF6C9A0.toInt(), Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, 960f, 720f, p)
            p.shader = null; p.color = 0xFF3C6E57.toInt(); c.drawRect(0f, 520f, 960f, 720f, p)
            Stamp.draw(c, 960, 720, header, notes, System.currentTimeMillis(), 1, Spot(29.3803, 79.4636, "Naini Tal"), style)
            b
        }
    }
    Column(Modifier.fillMaxSize().background(WizNavy).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        TopRow(stringResource(R.string.stamp_style), stringResource(R.string.stamp_style_sub), onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            preview?.let {
                Image(
                    it.asImageBitmap(), stringResource(R.string.stamp_preview_cd),
                    Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(18.dp))
                )
            } ?: Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f))
            Spacer(Modifier.height(14.dp))
            SettingsCard {
                OptionGroup(
                    stringResource(R.string.stamp_template),
                    listOf(
                        stringResource(R.string.stamp_t_full) to StampTemplate.FULL,
                        stringResource(R.string.stamp_t_date) to StampTemplate.DATE,
                        stringResource(R.string.stamp_t_min) to StampTemplate.MINIMAL
                    ),
                    style.template, Icons.Filled.Today
                ) { set(style.copy(template = it)) }
                CardDivider()
                OptionGroup(
                    stringResource(R.string.stamp_position),
                    listOf(stringResource(R.string.stamp_top) to StampPosition.TOP, stringResource(R.string.stamp_bottom) to StampPosition.BOTTOM),
                    style.position, Icons.Filled.PhotoCamera
                ) { set(style.copy(position = it)) }
                CardDivider()
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(stringResource(R.string.stamp_label), color = WizText, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = style.label,
                        onValueChange = { set(style.copy(label = it.take(StampStyle.MAX_LABEL))) },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.stamp_label_hint), color = WizMuted) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        colors = wizFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text(
                stringResource(R.string.stamp_note), color = WizMuted, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 16.dp)
            )
        }
    }
}
