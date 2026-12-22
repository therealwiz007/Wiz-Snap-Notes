# Wiz Snap Notes

See it. Snap it. Remember it. Photo notes by **Wiz Labs**: your visual memory, with what, where and when printed on the photo.

Take a photo, type a **header** (required) and your **notes**. Both are printed on the photo: the header with
date and time across the top, the notes across the bottom. The stamped photo is saved to
`Pictures/Wiz Snap Notes` and to the app's own searchable gallery. Add recipients and tap **Save & Mail**: your
mail app opens with the recipients, subject, body and photo filled in.

- Package: `com.wizlabs.snapnotes` · launcher name **Snap Notes** · version **2.1.0 (7)**
- Kotlin + Jetpack Compose, CameraX, plain SQLite with an FTS4 full-text index. minSdk 29, targetSdk 36.
- INTERNET is used for the optional Google Drive backup and for update checks through Google Play. No account is needed.
  The app is ads-ready but ad-SDK-free: no ads are shown in this version; ads by Google AdMob may come later.

## Features

- In-app camera (about 8 MP stills, flash, front/back) with a one-shot iris animation.
- Required header, recent headers as one-tap chips; notes with "Add point"; the notes band grows up to 45% of the photo.
- Live stamped preview that updates as you type.
- Optional **Stamp location** (place + GPS), asked only when you switch it on; no fix means the photo is saved without it.
- **Visits**: several photos under one header, "Mail all" sends them together.
- Recipients as chips with autocomplete; Save & Mail.
- Gallery with a timeline (Today, Yesterday, weekdays), instant search with highlights, date filters and header chips.
- **On this day** card: a memory from the same date in an earlier year (else 1 month or 1 week ago).
- **Memo**, a code-drawn mascot with 11 emotions that reacts to what you do (see `ui/mascot`, `engine/MemoBrain.kt`).
- **Quick Settings tile "Snap"** and launcher shortcut "New snap" open the camera directly.
- Light and dark themes ("Sunset Film": tangerine + slate on warm paper / night slate), following the system.
- UI in 12 languages: en, hi, es, pt-BR, in, ar (RTL), ru, tr, vi, fr, de, bn. Strings are generated from
  `tools/i18n/*.py` (`python tools/i18n/gen_strings.py`). Non-English text is machine translation, not native-reviewed.
- Optional Google Drive backup (`drive.file` scope only) to a "Wiz Snap Notes" folder, auto backup, Wi-Fi only mode, retry queue.
- Play in-app update prompt (flexible, always dismissible) via the shared `wiz-update` module.

## Changelog

### 2.1.0 (7) - 2026-12-23
- **Stamp style**: Date + place, Date only or Minimal; header block on top or bottom; optional own label (About > Stamp style). Default = the 2.0.0 look. Applies to new photos and the share card.
- **Share a memory card**: a small card with Memo, the visit header and date, "Made with Wiz Snap Notes" and a referrer-tagged Play link. Never contains the photo or notes; place only if switched on.
- Rate / Send feedback / More Wiz apps rows (About); Play in-app rating prompt after real saves (daily-use tier N = 5).
- "No location yet" chip when Stamp location is on but the phone gives no fix.
- Contact email is now valvetecho77@gmail.com; `WizEdgeToEdge` replaces `enableEdgeToEdge()` (Play edge-to-edge findings).
- Memo settles to a still frame 20 s after the last touch (idle CPU).


### 2.0.0 (6) - 2026-11-29
- New "Sunset Film" design, light and dark, Outfit font, own icon set (material-icons-extended removed).
- New text-free launcher icon and animated splash; new Play icon, feature graphic and 8 screenshots.
- Mascot Memo with 11 emotions, idle life (blink, breathe, idle beats), tap reactions and event reactions.
- On this day card, Quick Settings tile, launcher shortcut.
- UI in 12 languages (RTL for Arabic); listing in 14 Play locales.
- Ads-ready, ad-SDK-free (`wiz-ads` 0.3 `--no-sdk`); `wiz-update` popup; edge-to-edge insets on every screen.
- Stamp colours restyled (slate band, tangerine accent); the stamp layout maths is unchanged.

### 1.3.1 (5)
Memory-first global listing, 9 store languages, location optional.

## Google sign-in setup

Drive backup uses Google Identity Services (`play-services-auth`). It needs, in a Google Cloud
project with the **Google Drive API** enabled:

1. An OAuth consent screen with the `.../auth/drive.file` scope (non-sensitive, so no Google
   verification review is needed) and the privacy policy URL below.
2. One **Android** OAuth client for package `com.wizlabs.snapnotes` per signing certificate SHA-1:
   the Play app-signing key, the upload key and the debug key.

No client ID goes into the code. Without these clients, sign-in fails with "Google sign-in is
not set up for this app build".

## Performance rules

Motion follows the Wiz "light like Valorant" rule: decorative loops run at low fps, only in the draw phase, and stop
when the app is hidden, unfocused, under Battery Saver or with animations off. Memo is the one exception: it keeps a
12 fps idle loop while visible (still frame when paused). Grid thumbnails are 520 px RGB_565 files with a 16 MB cache.

## Build

```bash
gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

Debug builds accept `adb shell am start -n com.wizlabs.snapnotes/.MainActivity --es seed demo` to load demo notes
from `app/src/debug/assets/seed` (used for the store screenshots). Release builds run on GitHub Actions
(`.github/workflows/android.yml`): the workflow signs with the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and
`KEY_PASSWORD` secrets and uploads `Wiz Snap Notes (<version>).apk` and `.aab` as separate artifacts.

Store assets: `store-assets/` (icon, feature graphic, screenshots, mascot, QA evidence), sources `store-assets/*.html`,
listing text `fastlane/metadata/android/<locale>/` generated by `python tools/aso/gen_listings.py`.

## Privacy

See [privacy-policy.html](privacy-policy.html). The same file ships in the app (About screen).
