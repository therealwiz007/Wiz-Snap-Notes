package com.wizlabs.snapnotes

import android.content.Context
import android.content.Intent
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Debug builds only (never reachable in release: guarded by BuildConfig.DEBUG at the call site and the assets
 * live in src/debug). `adb shell am start -n com.wizlabs.snapnotes/.MainActivity --es seed demo` fills the app with
 * demo notes from assets/seed/seed.txt, back-dated, for screenshots and tests. Line format:
 * file|header|notes|daysAgo|hour|lat|lng|place|emails   (same header on consecutive lines = one visit)
 */
object DebugSeed {
    fun maybeSeed(context: Context, intent: Intent?) {
        val mode = intent?.getStringExtra("seed") ?: return
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val store = NoteStore.get(app)
            if (mode == "reset") { store.search("", DateRange.ALL).forEach { PhotoPipeline.delete(app, it) }; return@launch }
            if (store.count() > 0 && mode != "force") return@launch
            val lines = runCatching { app.assets.open("seed/seed.txt").bufferedReader().readLines().map { it.trimStart('\uFEFF') } }.getOrNull() ?: return@launch
            var visitId = 0L; var lastHeader = ""; var seq = 1
            for (line in lines.filter { it.isNotBlank() && !it.startsWith("#") }) {
                val p = line.split("|")
                if (p.size < 9 || p[3].toIntOrNull() == null) continue
                val raw = File(app.cacheDir, "seed_raw_${System.nanoTime()}.jpg")
                app.assets.open("seed/${p[0]}").use { i -> raw.outputStream().use { i.copyTo(it) } }
                val cal = java.util.Calendar.getInstance().apply {
                    add(java.util.Calendar.DAY_OF_YEAR, -p[3].toInt())
                    p[3].toIntOrNull()
                    set(java.util.Calendar.HOUR_OF_DAY, p[4].toInt()); set(java.util.Calendar.MINUTE, (seq * 7) % 60)
                }
                val sameVisit = p[1] == lastHeader
                if (!sameVisit) { visitId = 0L; seq = 1 }
                val spot = if (p[5].isNotBlank()) Spot(p[5].toDouble(), p[6].toDouble(), p[7].ifBlank { null }) else null
                val note = PhotoPipeline.save(
                    app, raw, p[1], p[2].replace("\\n", "\n"), p[8].split(",").filter { it.isNotBlank() },
                    cal.timeInMillis, visitId = visitId, seq = seq, spot = spot, toGallery = false
                )
                visitId = note.visitId; lastHeader = p[1]; seq++
            }
        }
    }
}
