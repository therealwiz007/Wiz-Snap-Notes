# Haiku release report: Wiz Snap Notes 2.0.0 (6)

Date: 2026-11-29. Package: com.wizlabs.snapnotes.

## 1. Verify (PASS)
- Branch redesign/wiz-snap-notes-v2.0.0, tip fd94b80, working tree clean.
- app/build.gradle.kts: applicationId com.wizlabs.snapnotes, versionCode 6, versionName 2.0.0, minSdk 29, targetSdk 36.
- .github/workflows/android.yml uses KEYSTORE_BASE64 / KEYSTORE_PASSWORD (and KEY_ALIAS / KEY_PASSWORD) secrets and names artifacts "Wiz Snap Notes (<versionName>)". Secrets were not read.

## 2. Unit tests (PASS)
- `gradle --no-daemon :app:testDebugUnitTest`: BUILD SUCCESSFUL.
- Counts from the XML reports: 86 tests, 0 failures, 0 errors, 0 skipped.

## 3. Merge and CI (PASS)
- Merge commit on main: 90bb710 ("Merge branch 'redesign/wiz-snap-notes-v2.0.0' for 2.0.0 (6)"), `--no-ff`, no force.
- The merge commit used the author of the existing branch commits (Wiz Labs). Git identity was passed through environment variables only; no global config was set.
- Push: 60f5590..90bb710 main -> main.
- CI run 46233022323 ("Wiz Snap Notes - Production APK and AAB", run #9): Success, 4m 37s.
  https://github.com/therealwiz007/Wiz-Snap-Notes/actions/runs/46233022323

## 4. Artifacts (PASS)
- Artifact "Wiz Snap Notes (2.0.0) AAB": 4.37 MB as zipped. Extracted file is 4,716,445 bytes.
  Location: D:\Claude Code\Wiz-Snap-Notes\dist\ci\aab\Wiz Snap Notes (2.0.0).aab (dist/ is gitignored).
- Artifact "Wiz Snap Notes (2.0.0) APK": extracted to dist\ci\apk\Wiz Snap Notes (2.0.0).apk (3,879,561 bytes). Not uploaded.
- AAB is under 10 MB, so no split/join was needed.
- Signing check: `jarsigner -verify` reports "jar verified". The signer is self-signed, which is expected for a Play upload key with Play App Signing. Warnings: no timestamp, and a jar-reader inconsistency warning. No secrets were read or printed.
- The Downloads folder for Chrome is D:\Downloads. The second copy "Wiz Snap Notes (2.0.0) AAB (1).zip" is a duplicate download and can be deleted.

## 5. Store listing (PASS, saved as draft)
- Default en-US: app name "Wiz Snap Notes: Photo Notes" (27/30), short description 77/80, full description about 1,226/4000. Previous app name was "Wiz Snap Notes: Photo Memory".
- Translations updated with the new text (name, short, full): ar, bn-BD, en-IN, es-419, es-ES, pt-BR, id, ru-RU, tr-TR, vi, fr-FR, de-DE, hi-IN (13 locales). Each was saved; hi-IN showed "Draft saved". Length limits were checked from the files (all within 30 / 80 / 4000).
- Graphics (en-US default):
  - App icon: replaced with store-assets/icon-512.png (old yellow icon removed, 1/1).
  - Feature graphic: replaced with store-assets/feature-graphic-1024x500.png (old dark image removed, 1/1).
  - Phone screenshots: the 5 old screenshots removed. The 8 new ones uploaded and reordered to 1 Snap it, 2 Your notes, 3 Find any memory, 4 Many photos, 5 Add the place, 6 Send in one tap, 7 On this day, 8 Light/dark and 12 languages. Count 8/8, order checked against CAPTIONS.md.
  - Tablet, desktop, Android XR and foldable slots were not touched.
- Translations show the default graphics as fallback. Hindi shows fallback graphics as well (no own graphics were found).
- Status: the store listing still shows "Draft changes" on the Play page. The Publishing overview lists only the release below, so the listing text and graphics may still be waiting to be sent. Check this before expecting the store to show the new listing.

## 6. App content and Data safety (PARTIAL)
- App content: "You're all caught up". The Actioned tab lists 10 declarations (Data safety, Content ratings, Health apps, Financial features, Government apps, Advertising ID, and others).
- Data safety was last edited Nov 17, 2026. I did not re-answer or change it. Walking the 5-step wizard was not completed in this run, so the answers below were not re-verified against the planned declarations:
  location (approximate and precise), collected, optional, for app functionality, not shared; photos/notes stay on device; optional Google Drive backup; INTERNET for Drive and update checks; no advertising ID; Contains ads = No.
  Action needed: open Data safety and compare these answers before the production step.
- The privacy policy URL (https://therealwiz007.github.io/Wiz-Snap-Notes/privacy-policy.html) was not checked in this run.

## 7. Closed testing release (SUBMITTED for review)
- Track: "Closed testing - Alpha" (the track is called "alpha" in the Play Console). Before this release, its latest release was 4 (1.3.0), and 1.3.1 (5) was not on this track.
- Release name: "6 (2.0.0)". Bundle: 2.0.0 (6), target SDK 36, API levels 29+, 6 required features.
- Release notes: 14 language tags (en-US, en-IN, hi-IN, ar, bn-BD, es-419, es-ES, pt-BR, id, ru-RU, tr-TR, vi, fr-FR, de-DE), copied from fastlane/metadata/android/<locale>/changelogs/6.txt. The console showed "Release notes provided for 14 of 2 languages" with no error.
  The first attempt with single-line tags failed with "Line 2: the start tag is repeated". Newline-separated tags were accepted.
- Countries, testers and tester lists were not changed.
- Review warnings:
  - Advisory (not blocking): "1 MESSAGE FOR VERSION CODE 6: this app bundle contains native code and no debug symbols were uploaded." The advice is to upload a symbol file.
  - Track page, "For your next release": "Edge-to-edge may not display for all users" (Android 15, SDK 35 handling; enableEdgeToEdge advice). It is still shown. The "deprecated APIs for edge-to-edge" warning was not seen on this page.
- Sent: Publishing overview, "Submit 1 change for review" then "Send changes for review". Current status seen: "Changes in review", with "Running quick checks for commonly found issues: up to 14 minutes remaining". Google review is typically up to 7 days. The status was not confirmed beyond that screen.

## 8. Testers and production
- Dashboard: "8 testers currently opted-in". Production requires at least 12 testers opted in for 14 days (closed test). Not met. Production was not applied for and not submitted.

## Outstanding items
- Confirm the Data safety answers (step 6) in the Play Console.
- Confirm whether the store listing draft (translations and graphics) is sent with the release or needs its own submission.
- Check the closed testing status after quick checks finish (Publishing overview / Test and release).
- Check the privacy policy page is live.
- Optional: upload native debug symbols to clear the advisory.
- Delete the duplicate download D:\Downloads\Wiz Snap Notes (2.0.0) AAB (1).zip if not needed.
- Browser: Google Play Console and GitHub were used in the Chrome profile. No passwords, 2-step codes or CAPTCHAs were needed.
