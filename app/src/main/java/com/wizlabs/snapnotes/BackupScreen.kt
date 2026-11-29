package com.wizlabs.snapnotes

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { NoteStore.get(context) }
    val scope = rememberCoroutineScope()
    var pending by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var connecting by remember { mutableStateOf(false) }
    var confirmOff by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(store.version, DriveBackup.status) {
        val (p, t) = withContext(Dispatchers.IO) { store.pendingCount() to store.count() }
        pending = p; total = t
    }

    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        connecting = false
        DriveBackup.finishConnect(context, res.data)
    }
    fun connect() {
        error = null
        connecting = true
        scope.launch {
            try {
                val r = DriveBackup.startConnect(context)
                val pi = r.pendingIntent
                if (r.hasResolution() && pi != null) {
                    consent.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                } else {
                    connecting = false
                    DriveBackup.onAuthorized(context, r)
                }
            } catch (e: com.google.android.gms.common.api.ApiException) {
                connecting = false
                error = if (e.statusCode == com.google.android.gms.common.api.CommonStatusCodes.DEVELOPER_ERROR ||
                    e.statusCode == com.google.android.gms.common.api.CommonStatusCodes.INTERNAL_ERROR)
                    context.getString(R.string.bk_err_notset, e.statusCode) else context.getString(R.string.bk_err_reach_code, e.statusCode)
            } catch (e: Exception) {
                connecting = false
                error = context.getString(R.string.bk_err_reach)
            }
        }
    }

    val email = DriveBackup.email
    val status = DriveBackup.status

    Column(Modifier.fillMaxSize().background(WizNavy)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.bk_title), color = WizText, style = MaterialTheme.typography.titleMedium)
        }

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()
        ) {
            StatusCard(email, status, pending, total)

            if (email == null) {
                SectionTitle(stringResource(R.string.bk_how), Icons.Filled.Lock)
                SettingsCard {
                    InfoRow(Icons.Filled.CloudUpload, stringResource(R.string.bk_info1))
                    CardDivider()
                    InfoRow(Icons.Filled.Lock, stringResource(R.string.bk_info2))
                    CardDivider()
                    InfoRow(Icons.Filled.CloudSync, stringResource(R.string.bk_info3))
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { connect() },
                    enabled = !connecting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WizAccent, contentColor = WizOnAccent),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(Icons.Filled.Cloud, null)
                    Spacer(Modifier.width(10.dp))
                    Text(if (connecting) stringResource(R.string.bk_opening) else stringResource(R.string.bk_signin), fontWeight = FontWeight.Bold)
                }
            } else {
                SectionTitle(stringResource(R.string.bk_section), Icons.Filled.CloudSync)
                SettingsCard {
                    SwitchRow(
                        stringResource(R.string.bk_auto), DriveBackup.auto, { DriveBackup.setAuto(context, it) },
                        hint = stringResource(R.string.bk_auto_hint), icon = Icons.Filled.CloudUpload
                    )
                    CardDivider()
                    SwitchRow(
                        stringResource(R.string.bk_wifi), DriveBackup.wifiOnly, { DriveBackup.setWifiOnly(context, it) },
                        hint = stringResource(R.string.bk_wifi_hint), icon = Icons.Filled.Wifi
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (status is DriveBackup.Status.NeedsSignIn) connect() else DriveBackup.sync(context, force = true)
                        },
                        enabled = status !is DriveBackup.Status.Uploading && (pending > 0 || status is DriveBackup.Status.NeedsSignIn),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WizAccent, contentColor = WizOnAccent,
                            disabledContainerColor = WizPanelHi, disabledContentColor = WizMuted
                        ),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(if (status is DriveBackup.Status.NeedsSignIn) stringResource(R.string.bk_signin_again) else stringResource(R.string.bk_now), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val url = DriveBackup.folderUrl(context) ?: "https://drive.google.com/drive/my-drive"
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, WizAccent.copy(alpha = .6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WizAccent),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.bk_open_drive), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmOff = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.bk_disconnect), color = WizBad)
                }
            }

            (error ?: (status as? DriveBackup.Status.Failed)?.message?.takeIf { email == null })?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = WizBad, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    if (confirmOff) {
        AlertDialog(
            onDismissRequest = { confirmOff = false },
            containerColor = WizPanel,
            title = { Text(stringResource(R.string.dlg_disc_title), color = WizText) },
            text = { Text(stringResource(R.string.dlg_disc_text), color = WizMuted) },
            confirmButton = {
                TextButton(onClick = { confirmOff = false; scope.launch { DriveBackup.disconnect(context) } }) {
                    Text(stringResource(R.string.disconnect), color = WizBad)
                }
            },
            dismissButton = { TextButton(onClick = { confirmOff = false }) { Text(stringResource(R.string.cancel), color = WizAccent) } }
        )
    }
}

@Composable
private fun StatusCard(email: String?, status: DriveBackup.Status, pending: Int, total: Int) {
    val (icon, title, line) = when {
        email == null -> Triple(Icons.Filled.CloudOff, stringResource(R.string.bk_not), stringResource(R.string.bk_only_phone))
        status is DriveBackup.Status.Uploading -> Triple(Icons.Filled.CloudSync, stringResource(R.string.bk_backing), stringResource(R.string.bk_x_of_y, status.done, status.total))
        status is DriveBackup.Status.NeedsSignIn -> Triple(Icons.Filled.CloudOff, stringResource(R.string.bk_signin_needed), stringResource(R.string.bk_google_wants))
        status is DriveBackup.Status.Failed -> Triple(Icons.Filled.CloudOff, stringResource(R.string.bk_paused), status.message)
        pending > 0 && status is DriveBackup.Status.Waiting ->
            Triple(Icons.Filled.CloudSync, stringResource(R.string.bk_waiting, pending), if (DriveBackup.wifiOnly) stringResource(R.string.bk_wait_wifi) else stringResource(R.string.bk_wait_net))
        pending > 0 -> Triple(Icons.Filled.CloudSync, stringResource(R.string.bk_waiting, pending), stringResource(R.string.bk_tap_now))
        else -> Triple(Icons.Filled.CloudDone, stringResource(R.string.bk_all), stringResource(R.string.bk_in_drive, total))
    }
    val tint = when {
        email == null -> WizMuted
        status is DriveBackup.Status.Failed || status is DriveBackup.Status.NeedsSignIn -> WizBad
        pending == 0 -> WizGood
        else -> WizAccent
    }
    val progress = (status as? DriveBackup.Status.Uploading)?.let { it.done / it.total.coerceAtLeast(1).toFloat() }
    val shown by animateFloatAsState(progress ?: 0f, tween(400, easing = WizMotion.Emphasized), label = "progress")

    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .enterRise(0)
            .clip(RoundedCornerShape(24.dp))
            .background(WizPanel)
            .background(Brush.radialGradient(listOf(tint.copy(alpha = .16f), Color.Transparent), radius = 520f))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(tint.copy(alpha = .16f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = WizText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(line, color = WizMuted, style = MaterialTheme.typography.bodyMedium)
            }
            val mood = when {
                email == null -> com.wizlabs.snapnotes.engine.Emotion.CURIOUS
                status is DriveBackup.Status.Failed || status is DriveBackup.Status.NeedsSignIn -> com.wizlabs.snapnotes.engine.Emotion.WORRIED
                pending == 0 -> com.wizlabs.snapnotes.engine.Emotion.PROUD
                else -> com.wizlabs.snapnotes.engine.Emotion.SLEEPY
            }
            Memo(mood, 72.dp)
        }
        if (email != null) {
            Spacer(Modifier.height(14.dp))
            Text(email, color = WizAccent, style = MaterialTheme.typography.labelLarge)
        }
        if (progress != null) {
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { shown },
                color = WizAccent, trackColor = WizPanelHi,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon)
        Spacer(Modifier.width(14.dp))
        Text(text, color = WizText, style = MaterialTheme.typography.bodyMedium)
    }
}

