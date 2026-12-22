package com.wizlabs.snapnotes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Own 2 dp rounded-stroke icons (24x24 grid); replaces material-icons-extended. Tinted by the Icon composable. */
private fun icon(name: String, mirror: Boolean = false, vararg paths: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = mirror).apply {
        paths.forEach {
            addPath(
                pathData = addPathNodes(it), fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()

private const val CLOUD = "M17.5 19H9a7 7 0 1 1 6.7-9h1.8a4.5 4.5 0 1 1 0 9z"
private const val CAMERA = "M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3z"
private const val BOLT = "M13 2 3 14h9l-1 8 10-12h-9z"

object Icons {
    object Filled {
        val Close by lazy { icon("close", false, "M18 6 6 18M6 6l12 12") }
        val Check by lazy { icon("check", false, "M20 6 9 17l-5-5") }
        val Search by lazy { icon("search", false, "M11 3a8 8 0 1 0 0 16 8 8 0 0 0 0-16zM21 21l-4.3-4.3") }
        val Info by lazy { icon("info", false, "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zM12 16v-4M12 8h.01") }
        val MailOutline by lazy { icon("mail", false, "M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zM22 7l-10 7L2 7") }
        val PhotoCamera by lazy { icon("camera", false, CAMERA, "M12 9a4 4 0 1 0 0 8 4 4 0 0 0 0-8z") }
        val AddAPhoto by lazy { icon("addphoto", false, CAMERA, "M12 10v6M9 13h6") }
        val PhotoLibrary by lazy { icon("stack", false, "M7 3h13a2 2 0 0 1 2 2v12M4 7h12a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2z") }
        val Cloud by lazy { icon("cloud", false, CLOUD) }
        val CloudDone by lazy { icon("clouddone", false, CLOUD, "M9 13l2 2 4-4") }
        val CloudOff by lazy { icon("cloudoff", false, CLOUD, "M3 3l18 18") }
        val CloudUpload by lazy { icon("cloudup", false, CLOUD, "M12 17v-6M9.5 13.5 12 11l2.5 2.5") }
        val CloudSync by lazy { icon("cloudsync", false, CLOUD, "M10 13.5a2.5 2.5 0 0 1 4.3-1M14.3 10.5v2h-2M14 14.5a2.5 2.5 0 0 1-4.3 1M9.7 17.5v-2h2") }
        val CloudQueue by lazy { icon("cloudwait", false, CLOUD, "M12 11.5V15l2 1") }
        val AlternateEmail by lazy { icon("at", false, "M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0zM16 8v5a3 3 0 0 0 6 0v-1a10 10 0 1 0-4 8") }
        val FormatListBulleted by lazy { icon("bullets", false, "M9 6h12M9 12h12M9 18h12M4 6h.01M4 12h.01M4 18h.01") }
        val History by lazy { icon("history", false, "M3 12a9 9 0 1 0 3-6.7L3 8M3 3v5h5M12 7v5l4 2") }
        val LocationOn by lazy { icon("pin", false, "M20 10c0 6-8 12-8 12S4 16 4 10a8 8 0 0 1 16 0zM12 7a3 3 0 1 0 0 6 3 3 0 0 0 0-6z") }
        val Lock by lazy { icon("lock", false, "M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2zM7 11V7a5 5 0 0 1 10 0v4") }
        val DeleteOutline by lazy { icon("trash", false, "M3 6h18M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6M10 11v6M14 11v6") }
        val Map by lazy { icon("map", false, "M3 7l6-3 6 3 6-3v13l-6 3-6-3-6 3zM9 4v13M15 7v13") }
        val Share by lazy { icon("share", false, "M18 2a3 3 0 1 0 0 6 3 3 0 0 0 0-6zM6 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6zM18 16a3 3 0 1 0 0 6 3 3 0 0 0 0-6zM8.6 13.5l6.8 4M15.4 6.5l-6.8 4") }
        val Wifi by lazy { icon("wifi", false, "M5 12.5a10 10 0 0 1 14 0M8.5 16a5 5 0 0 1 7 0M12 20h.01M2 9a15 15 0 0 1 20 0") }
        val FlipCameraAndroid by lazy { icon("flip", false, "M4 8V5h3M20 16v3h-3M5.5 5a9 9 0 0 1 14 3M18.5 19a9 9 0 0 1-14-3M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z") }
        val FlashOn by lazy { icon("flash", false, BOLT) }
        val FlashOff by lazy { icon("flashoff", false, BOLT, "M3 3l18 18") }
        val FlashAuto by lazy { icon("flashauto", false, "M11 2 2 14h8l-1 8 8-10h-8z", "M17 14l2.5-6 2.5 6M18 12.5h3") }
        val Card by lazy { icon("card", false, "M4 3h16a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2zM6 15l3-3.5 2.5 2.5 2-2 3 3") }
        val Star by lazy { icon("star", false, "M12 2.5l2.9 6 6.6.9-4.8 4.6 1.2 6.5L12 17.4 6.1 20.5l1.2-6.5L2.5 9.4l6.6-.9z") }
        val Apps by lazy { icon("apps", false, "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z") }
        val ChevronRight by lazy { icon("chev", true, "M9 6l6 6-6 6") }
        val Today by lazy { icon("today", false, "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zM16 2v4M8 2v4M3 10h18") }
    }
    object AutoMirrored {
        object Filled {
            val ArrowBack by lazy { icon("back", true, "M19 12H5M12 19l-7-7 7-7") }
            val Send by lazy { icon("send", true, "M22 2 11 13M22 2l-7 20-4-9-9-4 20-7z") }
            val OpenInNew by lazy { icon("open", true, "M15 3h6v6M10 14 21 3M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6") }
        }
    }
}
