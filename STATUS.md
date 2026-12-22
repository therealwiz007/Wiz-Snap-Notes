# STATUS - Wiz Snap Notes 2.1.0 (7)

Branch `feat/snapnotes-2.1.0` (from `main` @ 2a5189b + KPI row commit). Updated 2026-12-23 by Sonnet.

## 2.1.0 (7): what changed (necessary-only, per SnapNotes_2.1.0_HANDOFF.md)
1. Contact email -> valvetecho77@gmail.com (privacy-policy root + assets, site pages, tools); `grep blazewizofficial` = 0 (excluding build/, .git, graphify-out, dist).
2. `enableEdgeToEdge()` -> `WizEdgeToEdge` (copied from Wiz PDF Master, applied in onCreate and on every theme change); release dex grep for setStatusBarColor / setNavigationBarColor / EdgeToEdgeApi / SHORT_EDGES = 0.
3. Growth rows: About is now a hub (Stamp style, Rate Snap Notes, Send feedback, More Wiz apps, Privacy policy); memory share card (Detail top bar); `WizReview` wired (tier N = 5, 3 active days; success moment = a plain Save; never after Save+Mail/Snap more).
4. Stamp style: 3 templates + position + label (`engine/StampStyle.kt`, 6 tests); default = 2.0.0 look unchanged.
5. "No location yet" chip in the Editor when the switch is on and no fix (copy of the old nofix note stays).
6. Perf: Memo idle loop stops 20 s after the last touch/reaction/emotion change (still frame), wakes on any of them; pauses when unfocused as before.
7. 39 new strings x 12 locales (hand-written machine translation) via `tools/i18n/add_2_1_0.py` (idempotent; do NOT re-run gen_strings.py, it would not know these keys); changelogs/7.txt x 14; LISTING_COUNTS refreshed; en-US + hi-IN full description gained the line "Share a memory card".
8. Privacy policy (root + assets): memory-card + referrer link paragraph, stamp/rate/feedback paragraph, date 23 Dec 2026 v2.1. Data safety unchanged (no new data collected or shared; no new permission; verified: manifest diff = none).

## Decisions taken (no questions asked)
- Stamp "Date only" and "Minimal" never print a place line even with Stamp location on (EXIF/DB still hold the fix the user allowed). Minimal = one chip "header · date · label".
- Header block on the bottom moves the notes band to the top (never both on one edge).
- Share card has no photo and no notes by design (privacy); place only with the "Show place on card" switch.
- Family list = 7 live Production apps (Photo Fit icon cut from its store icon 96 px webp); DNS Changer left out (VPN app, not a fit).
- Rating prompt tier N = 5 (daily-use); success = Save only. `WizReview` copy is the older 3-argument one (no debug flag): not re-synced (rule: sync.sh only), logged for Opus.
- Handoff count "86 tests" vs the repo: baseline 86 + 6 StampStyleTest + 6 ShareCardTest = 98 unit tests, all green.
- Stamp preview/screen shows demo text localised ("Weekend at the lake").


## (previous) 2.0.0 (6)

Branch `redesign/wiz-snap-notes-v2.0.0` (from `main` @ `60f5590`). Updated 2026-11-29.

## Drift from the handoff (verified against the repo)

- Repo state matched section 1/4: clean tree, HEAD 60f5590, no `STATUS.md`, `.github/workflows/android.yml` present (artifact names `Wiz Snap Notes (<version>)` already correct).
- The planner's Mac paths (`/Users/aashish/...`, `~/.local/opt/gradle-8.11.1`) do not exist on this Windows PC. The project was moved mid-task (exFAT, AppleDouble `._*` files: 3,511 stray files deleted, `._*` added to `.git/info/exclude`).
- This PC had no toolchain. Installed as portable files (no admin) in `%USERPROFILE%\tools`: MinGit, Temurin JDK 17, Gradle 8.11.1, Android SDK (platform 36, build-tools 36, emulator, API 35 google_apis x86_64 image), Python 3.12 (embeddable). Gradle ran **online** (the offline cache of the Mac does not exist here); only the dependency versions already in `build.gradle.kts` were resolved, plus `com.google.android.play:app-update:2.1.0` and `review:2.0.2` (both were cached on the Mac and are used by Wiz Reel Count).
- The user prompt calls the theme "Memory Lane"; the handoff section 10 palette is "Sunset Film" (tangerine + slate). The palette and grep rules are identical, so Sunset Film is implemented. 
- Handoff section 6/12 asks for a pager in Detail. The existing vertical list of snaps (each with pinch-zoom) was kept: it is the F11 behaviour and works with any number of photos.
- The pasted prompt says the old 1.3.1 baseline APK size was the reference: baseline `assembleRelease` unsigned = 3,565,039 B.

## Decisions taken (no questions asked)

- Tokens live in `ui/theme/MemoryTokens.kt` but keep the package `com.wizlabs.snapnotes` (flat), so every screen keeps its imports. Old token names (`WizNavy`, `WizPanel` ...) are now theme-aware getters on a global palette state set in `WizTheme`; new `WizOnAccent`, `WizLink`, `WizPin`, `Cam*` (camera chrome stays neutral black in both themes).
- Font: Outfit variable (OFL, 110 KB, from github.com/google/fonts) for headings; system sans for body. One font file only.
- Own icons in `ui/theme/Icons.kt` (SVG path data, 2 dp round strokes); `material-icons-extended` removed.
- Icon concept A (pinned photo) chosen over B (note tab) and C (stacked cards): reads best at 48 px, the pin is the one accent, differs most from the lens/clock/map-pin icons in `ASO_NOTES.md`. Gradient runs slate (top-left) to tangerine (bottom-right) so the tangerine pin stays visible on the slate part. Concepts and the 48 px / light / dark sheet: `store-assets/icon-concepts/`.
- Mascot technology: Compose Canvas, code-drawn (handoff decision). 11 emotions (happy, excited, proud, curious, thinking, focused, surprised, worried, sad, sleepy, nostalgic), 5 tap reactions, 16 actions. One mascot per screen: when the On this day card shows, the Home Memo itself turns nostalgic (the card has a calendar glyph instead of a second Memo).
- Memo idle loop runs at 12 fps (contract 12-15) and pauses only when hidden/unfocused/Battery Saver/animations off.
- Memo events cross screens through `MemoMailbox` (saved, mailed, deleted, no-fix are posted by Editor/Detail and played when Home appears).
- Plurals: only `ago_years` uses a plural resource (all 12 locales with the right quantity sets). Other counts use number-neutral formats ("Snaps: 3"), grammatical in every language.
- Quick Settings tile and shortcut use the intent action `com.wizlabs.snapnotes.action.SNAP` (shortcuts XML cannot carry a typed boolean extra).
- Debug-only seed (`--es seed demo`) lives in `DebugSeed.kt`; its images are generated sample scenes in `app/src/debug/assets/seed` (debug source set only, not in release). They are illustrations, not photographs.
- Demo screenshots: real emulator captures (`store-assets/raw`), status bar in demo mode (10:00, full battery). The two seeded "photos" in Editor shots are the emulator's virtual-scene camera (a real capture through the app).
- Signing: `build.gradle.kts` keeps the CI `KEYSTORE_*` env path (Snap Notes keeps its registered upload key, handoff risk 1). The common-key file is not read by this build; local release APKs are unsigned. For emulator tests the unsigned APK was signed with the Android debug key (not committed).
- Landing site: regenerated in the new colours with new icon, og image and 3 screenshots (PNG). Kept **9** languages (es, pt-BR, fr, de, id, ar, ru, hi + en); tr, vi, bn were not added to the site template (NOT DONE, listed below). "No ads", "offline" and "free" claims removed from the site text.
- Listing: 14 Play locales (en-US, en-IN, hi-IN, es-ES, es-419, pt-BR, id, ar, ru-RU, tr-TR, vi, fr-FR, de-DE, bn-BD). Release notes `changelogs/6.txt` in all of them. No old `changelogs/1-5` removed.
- Stamp: `Stamp.kt` layout maths untouched; only the band colour (`0xC70F141B`) and accent (`0xFFFB923C`) changed. The printed words "WIZ SNAP NOTES" and "NOTES" stay English on the photo (stamped text is not UI chrome).

## Results

- Baseline (`main`): `testDebugUnitTest assembleDebug` BUILD SUCCESSFUL, tests green (SearchTextTest only).
- Unit tests now: **86 tests, 0 failures** (AdGateTest 4, AdsSetupTest 5, MemoBrainTest 25, OnThisDayTest 10, SearchTextTest 6, StringResourcesTest 6, TimelineTest 7, ReviewPolicyTest 11, UpdatePolicyTest 12).
- `assembleRelease`: BUILD SUCCESSFUL, unsigned APK **3,871,373 B** (baseline 3,565,039 B, +8.6%, limit +10% = 3,921,542 B). Handoff section 19 says 3.4 MB; section 25 (+10%) was used because the baseline already exceeded 3.4 MB.
- Greps in `app/src` (all 0): `FFC400|E0A800|0B0D10|07080A|D61F69|FF5C9A|FF4D6D`; deprecated edge-to-edge APIs; `com.google.android.(libraries.ads|ump)`; `icons-extended`.
- Release manifest permissions unchanged vs 1.3.1: CAMERA, INTERNET, ACCESS_NETWORK_STATE, VIBRATE, ACCESS_COARSE/FINE_LOCATION (AD_ID and ACCESS_ADSERVICES_* explicitly removed).
- Emulator (API 35 google_apis x86_64, `-gpu host`, one emulator): cold start `am start -W` TotalTime 664, 603, 607 ms (median **607 ms**, limit 1000). Home scroll gfxinfo: 817 frames, 5.14% janky (limit 5%: **borderline, FAIL by 0.14 pt on the emulator**; p90 18 ms). Memory `dumpsys meminfo` TOTAL PSS 35.5 MB (limit 140). Idle Home CPU (Memo animating at 12 fps): RenderThread 3.2% + UI thread 1.6% + executor 0.3% of one core (about 5%); contract limit is 3%, so **the idle-CPU budget is NOT met on the emulator**; the emulator renders through the host and is not representative of a phone, but this is not proven.
- Light, dark, Hindi, Arabic (RTL, after `supportsRtl` fix), 200% font scale, animations off: screens opened without crash (evidence in `store-assets/qa/2026-11-29`).
- Not measured: camera open ≤600 ms, shutter-to-preview ≤1.2 s (NOT TESTED), 200-memory scroll (NOT TESTED; 8 seeded memories only), small phone/tablet profiles (NOT TESTED; one Pixel 6 profile), landscape (NOT TESTED), 3-button navigation (NOT TESTED; gesture navigation only), TalkBack (NOT TESTED; content descriptions reviewed in code), API 29 device (NOT TESTED).

## Contrast (computed with the WCAG formula)

| Pair | Colours | Ratio |
|---|---|---|
| text/bg light | #1C232C on #FAF7F2 | 14.82:1 |
| text/surface light | #1C232C on #FFFFFF | 15.84:1 |
| muted/bg light | #5E6B7A on #FAF7F2 | 5.09:1 |
| onPrimary/primary light | #FFFFFF on #C2410C | 5.18:1 |
| primary/bg light (links, chips text) | #C2410C on #FAF7F2 | 4.85:1 |
| accent/bg light | #0E7490 on #FAF7F2 | 5.01:1 |
| good/bg light | #15803D on #FAF7F2 | 4.69:1 |
| bad/bg light | #DC2626 on #FAF7F2 | 4.52:1 |
| text/bg dark | #EEF2F7 on #0F141B | 16.44:1 |
| muted/bg dark | #9AA7B6 on #0F141B | 7.55:1 |
| onPrimary/primary dark | #2A1203 on #FB923C | 7.82:1 |
| primary/bg dark | #FB923C on #0F141B | 8.17:1 |
| accent/surface dark | #5EC8E0 on #18202A | 8.46:1 |
| muted/surface dark | #9AA7B6 on #18202A | 6.71:1 |
| bad/bg dark | #F87171 on #0F141B | 6.68:1 |
| pin/bg light | #EA580C on #FAF7F2 | 3.33:1 |

All text pairs are ≥ 4.5:1 (`bad` light is 4.52); the pin colour (3.33) is decorative and ≥ 3:1.

## Regression list (section 5)

| Id | Result |
|---|---|
| F1 camera, flash, flip, iris | PASS (virtual scene camera, capture works; flip not tapped) |
| F2 required header + recent chips | PASS (chips shown; blank-header hint path NOT TESTED on device) |
| F3 notes, Add point, 45% band | PASS (notes stamped); Add point NOT TESTED |
| F4 live stamped preview | PASS |
| F5 stamp + save to Pictures/Wiz Snap Notes | PASS (saved note appears in Detail); gallery copy not inspected |
| F6 location stamp | PASS with `adb emu geo fix` (place + coords stamped); no-fix path NOT TESTED; real GPS NOT TESTED (phone only) |
| F7 visits | PASS (3-photo seeded visit, stack card, Detail); "+ Snap" and "Mail all" NOT TESTED |
| F8 recipients + Save & Mail | recipients chips PASS; mail app launch NOT TESTED (no mail app on the emulator) |
| F9 gallery + timeline | PASS (Today, Yesterday, weekday groups) |
| F10 search, highlight, filters, chips | search + highlight PASS; date filters NOT TESTED |
| F11 Detail pinch-zoom, Share, Delete | Detail renders PASS; zoom, Share, Delete NOT TESTED |
| F12 Drive backup | screen states (signed-out) PASS; sign-in/upload NOT TESTED (needs a Google account and the Play SHA-1) |
| F13 locale-aware dates | PASS (Arabic-Indic digits and ص in ar, 24 h/12 h follow the phone) |
| F14 splash, predictive back, haptics, motion flag | splash/back present; predictive back gesture NOT TESTED |
| F15 listing + landing pages | regenerated; see ASO files |
| N1-N8 | N1 PASS, N2 PASS, N3 PASS (12 locales, key test), N4 PASS, N5 PASS, N6 PASS (card with seeded 1-year-old note), N7 shortcut intent PASS (opens camera); the QS tile click itself NOT TESTED (needs the tile added in the shade), N8 insets: grep 0 and screens checked in gesture navigation |

## NOT DONE

- Landing site languages tr, vi, bn (template has 9; kept).
- Onboarding art: the app has no onboarding screen, so none was made.
- Localised store graphics per locale: one set of English captions/images for all locales (allowed by the handoff when time is short).
- Tablet screenshots: none existed, none added.
- `baseline-prof.txt` uses wildcards (`com/wizlabs/snapnotes/**`), so new screens are covered without edits; no new profile was generated.
- `graphify update .`: graphify is not installed on this PC.
- Idle CPU ≤ 3% and Home jank < 5% were not met on the emulator (numbers above).
- Date filters, Share, Delete, Mail all, "+ Snap", predictive back, QS tile click, camera timing: NOT TESTED.
- Draft machine translations (11 UI locales and 13 listing locales) are not native-reviewed.

## KPIs 2026-12-22 (Haiku pull)

| Date | Production (live) | Alpha / closed | Review / publishing | Installs 28 d (card) | Device acq. 28 d | Conversion 90 d | Avg rating | Crash | ANR | Vitals recs | Gaps |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 2026-12-22 | none (inactive; 8 of 12 testers opted in) | version not read | not read | n/a | n/a | n/a | n/a | n/a | n/a | no data | |

