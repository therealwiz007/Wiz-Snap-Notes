# Haiku release report: Wiz Snap Notes 2.1.0 (7)

Date: 2026-12-23. Package: com.wizlabs.snapnotes. Track: Closed testing - Alpha only. Not applied for Production.

## 1. Live state before release (read first)
- Alpha track: "Release: 6 (2.0.0)", available to selected testers, last published 2026-11-29. Publishing overview was empty (no pending changes). Nothing rejected or flagged. No "SDK outdated" notice seen.
- Store listing drafts: not sent (per handoff).

## 2. Verify (PASS)
- Branch feat/snapnotes-2.1.0 merged --no-ff into main as dc4bfdd ("Merge branch 'feat/snapnotes-2.1.0' for 2.1.0 (7)"). main had one extra docs commit 21e0740 (STATUS KPI row).
- app/build.gradle.kts: applicationId com.wizlabs.snapnotes, versionCode 7, versionName 2.1.0, minSdk 29, targetSdk 36, compileSdk 36.
- Local offline: `gradle --offline :app:testDebugUnitTest :app:assembleRelease` BUILD SUCCESSFUL. Unit tests 98 run, 0 failures, 0 errors, 0 skipped. Release APK unsigned 4,016,840 B.
- Blocker resolved by coordinator: the Haiku push was gated twice; coordinator pushed dc4bfdd. Remote main verified = dc4bfdd.
- Contact email: blazewizofficial@gmail.com grep = 0 in app code. Play store contact email changed to valvetecho77@gmail.com (Save and publish, live immediately).

## 3. CI and artifacts (PASS)
- CI run 51177023658 ("Wiz Snap Notes - Production APK and AAB") on dc4bfdd: success, 3m32s.
- Artifacts: dist/ci/aab-2.1.0/Wiz Snap Notes (2.1.0) AAB/Wiz Snap Notes (2.1.0).aab, 4,890,388 B (<10 MB, no split). APK: dist/ci/aab-2.1.0/Wiz Snap Notes (2.1.0) APK/Wiz Snap Notes (2.1.0).apk, 4,025,028 B.
- Signer: jarsigner X.509 CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs; `jar verified`.
- aapt2 (APK from CI): package com.wizlabs.snapnotes, versionCode 7, versionName 2.1.0, minSdk 29, targetSdk 36.

## 4. Privacy (PASS)
- privacy-policy.html: root and app/src/main/assets identical (Version 2.1, effective 23 Dec 2026).
- Pages: therealwiz007.github.io/Wiz-Snap-Notes (legacy, branch main, path /). Live page after the push: contains valvetecho77@gmail.com, no blazewizofficial; normalized content equal to the repo copy.
- Opus review gap accepted by coordinator: no automated EXIF assertion in ShareCardTest. The share path re-encodes the card Bitmap to PNG (ShareCard.kt:142); no original photo file is shared.

## 5. Play Console upload (Chrome profile Wiz Dev, deviceId 0b464a84-c774-41d6-ad53-0b962fb0e7cd; inUse checked before each change)
- App 4973473403081210375. Bundle uploaded: Wiz Snap Notes (2.1.0).aab, processed as 7 (2.1.0): API 29+, target 36.
- Previous release 6 (2.0.0) bundle: "Not Included" in the new release (only 7 ships).
- Release name "7 (2.1.0)". Release notes: 14 of 14 languages (ar, bn-BD, de-DE, en-IN, en-US, es-419, es-ES, fr-FR, hi-IN, id, pt-BR, ru-RU, tr-TR, vi), text from fastlane/metadata/android/<locale>/changelogs/7.txt.
- Review step: 1 advisory warning only ("native code, no debug symbols", same as 2.0.0). No edge-to-edge items shown.
- Saved to Publishing overview, then "Submit 1 change for review" and "Send changes for review" (sent once). Status: "Changes in review" (quick checks; review typically up to 7 days).
- No listing drafts sent. No Production action.

## 6. Open items
- Upload debug symbols (advisory).
- Verify Play status on the next check; Production stays out of scope (Alpha only; testers 8/12 at last count).
- Debt unchanged: real GPS, FakeReviewManager, tablet shots, TalkBack, Drive end-to-end (NOT TESTED).
- WIZAPPS_PUBLISHED.md updated separately.
