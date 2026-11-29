package com.wizlabs.snapnotes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.wizlabs.ads.AdPalette
import com.wizlabs.ads.AdsConfig
import com.wizlabs.ads.compose.WizBannerAd
import com.wizlabs.ads.compose.WizNativeAdCard

/**
 * Snap Notes ad slots (handoff 16A). Ads are OFF and SDK-free in this build (wiz-ads 0.3 --no-sdk): every slot
 * renders nothing, takes zero height and emits no layout node. The later AdMob release re-syncs wiz-ads without
 * --no-sdk, adds the SDK, and flips [ENABLED].
 */
object AdsSetup {
    const val ENABLED = false

    const val HOME = "home"
    const val HOME_SEARCH = "home_search"
    const val CAMERA = "camera"
    const val EDITOR = "editor"
    const val DETAIL = "detail"
    const val BACKUP = "backup"
    const val ABOUT = "about"
    const val TILE_FLOW = "tile_flow"
    const val SPLASH = "splash"

    val allScreens: Set<String> = setOf(HOME, HOME_SEARCH, CAMERA, EDITOR, DETAIL, BACKUP, ABOUT, TILE_FLOW, SPLASH)

    /** Nothing may load or show here. */
    val noAdScreens: Set<String> = setOf(CAMERA, EDITOR, DETAIL, BACKUP, HOME_SEARCH, TILE_FLOW, SPLASH)

    enum class Format { NATIVE, BANNER, INTERSTITIAL, REWARDED }
    data class Slot(val id: String, val format: Format, val screen: String)

    val slots: List<Slot> = listOf(
        Slot("home", Format.NATIVE, HOME),
        Slot("about", Format.BANNER, ABOUT),
        Slot("adfree", Format.REWARDED, ABOUT),
    )

    val adScreens: Set<String> = slots.map { it.screen }.toSet()

    @Volatile var debug = false

    fun config() = AdsConfig(enabled = ENABLED, noAdScreens = noAdScreens, adScreens = adScreens, debug = debug)

    /** Debug guard: throws when a slot is placed on a no-ad screen. A no-op in release builds. */
    fun guard(screen: String, debug: Boolean = this.debug) {
        if (debug && screen in noAdScreens) throw IllegalStateException("Ad slot placed on no-ad screen '$screen'")
    }

    private fun palette() = AdPalette(
        surface = WizPanel.toArgb(), line = WizLine.toArgb(), text = WizText.toArgb(), muted = WizMuted.toArgb(),
        accent = WizAccent.toArgb(), onAccent = WizOnAccent.toArgb(),
    )

    @Composable
    fun NativeSlot(screen: String, visible: Boolean = true, modifier: Modifier = Modifier) {
        guard(screen)
        if (!ENABLED || !visible) return
        Column(modifier.fillMaxWidth()) {
            Spacer(Modifier.height(24.dp))
            WizNativeAdCard(screen, palette())
        }
    }

    @Composable
    fun BannerSlot(screen: String, modifier: Modifier = Modifier) {
        guard(screen)
        if (!ENABLED) return
        WizBannerAd(screen, modifier)
    }

    /** "Watch 1 ad, 24 h without ads" row. Hidden until a rewarded ad is loaded and no Pro is owned. */
    @Composable
    fun AdFreeRow(screen: String = ABOUT) {
        guard(screen)
        if (!ENABLED) return
    }
}
