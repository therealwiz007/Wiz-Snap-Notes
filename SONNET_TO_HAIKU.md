# SONNET to HAIKU - Wiz Snap Notes 2.1.0 (7)
- Branch feat/snapnotes-2.1.0 @ 2bcb644 (base main 2a5189b + KPI row commit; a docs commit may sit on top: git log -3); package com.wizlabs.snapnotes; versionName 2.1.0 / versionCode 7; minSdk 29, target/compile 36. Diff: 74 files, +1434/-96 (git diff --stat main...HEAD).
- Changes: contact email, WizEdgeToEdge, Stamp style (3 templates/position/label), memory share card, Rate/Feedback/More Wiz apps rows, review prompt (N=5), No-location chip, Memo idle settle, privacy v2.1, 39 strings x 12 locales, changelogs/7.txt x14, en-US + hi-IN description feature line.
- New assets: res/drawable-nodpi/family_*.webp (7), store-assets/qa/2.1.0/*.png. Deleted: none.
- Build: tests 98/98 PASS; assembleDebug + assembleRelease PASS (unsigned 4,016,840 B); signing unchanged (CI secrets KEYSTORE_*). Emulator API 35: About, Stamp style (Minimal+Bottom+label), share card PASS; idle 0 frames in 20 s (Memo settles); scroll jank 0.42% (1/238).
- Permissions diff: none. Data collected/shared: unchanged. Privacy: root + app assets updated; public Pages copy NOT updated (Haiku: copy privacy-policy.html to the Pages repo).
- Listing: changelogs/7.txt in 14 locales (<=246 chars). Do NOT push listing drafts; en-US/hi-IN full description gained one line (store-assets/LISTING_COUNTS.md), send only if Opus asks.
- Known: real GPS fix NOT TESTED; FakeReviewManager NOT TESTED; Play state of 2.0.0 unconfirmed (check first); Play contact email must change to valvetecho77@gmail.com; debt: tablet shots, TalkBack, Drive end-to-end; WizReview copy is the older 3-arg version.
- Release: Closed testing - Alpha (confirm), name "7 (2.1.0)", notes fastlane/metadata/android/<locale>/changelogs/7.txt. Verify CI AAB signer CN=Wiz Labs + versionCode 7.
