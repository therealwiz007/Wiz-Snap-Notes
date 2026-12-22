# PRE_PUBLISH_CHECK Wiz Snap Notes 2.1.0 (7) - filled by Sonnet 2026-12-23
Necessary-only release: only the handoff build list; unmarked Standard rows = N/A (debt). Premium bar, tablet, TalkBack NOT TESTED.

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manua
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Shared code copied from the Wiz Kit (§4.1); new kits added to the table.

## Step 1. Repo and version (§3, §4)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog
- PASS: grep blazewizofficial = 0 (excl. build/.git/graphify-out/dist); Play store contact email NOT DONE: Haiku :: Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewizofficial` (excluding b
- PASS: dumpsys versionName=2.1.0 versionCode=7 lastUpdateTime 2026-12-23 01:54:07 and 01:55:32 (store-assets/qa/2.1.0) :: Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` v
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift,

## Step 2. Build and signing (§4)
- PASS: 98 unit tests 0 fail; assembleRelease unsigned 4,016,840 B; R8 on :: Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `repo
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; A
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matc

## Step 3. Wiz Standard (§2.0): rows picked for this release
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Release type in the handoff (Full / regular / fix only); Full = every unmet row below; reg
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S4 Design** (§5): steps 4–6 pass.
- PASS (partial): WizEdgeToEdge; release dex grep setStatusBarColor/setNavigationBarColor/EdgeToEdgeApi/SHORT_EDGES = 0; Play console items NOT TESTED: Haiku :: **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `WizEdgeToEdge` helper in every
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); IN
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fa
- PASS (code): WizReview tier N=5, 3 days; success = plain Save; FakeReviewManager NOT TESTED (Play-only); Rate + Send feedback rows PASS (qa/2.1.0/02-about.png) :: **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notificat
- PASS: card + referrer link (ShareCardTest, qa/2.1.0/05-share-card.png), More Wiz apps row; App Links N/A :: **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play li

## Step 4. Gates + premium bar (§5.1, §5.2)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, l
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 ri
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: 6-group audit clean.

## Step 5. Visual + screen craft (§5.3, §5.4)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thum
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: One peak moment + a designed ending; first-run / returning / power stages; search never bl
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material convent
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothin
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Large screens ≥600 dp adapt (two-pane or centred max width).

## Step 6. Words + localisation (§5.5, §5.6)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Error / permission / empty templates; verb-first buttons ≤2 words.
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: No hard-coded strings; plurals; every shipped locale translated (machine translation marke

## Step 7. Brand + reference look (§9)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; A
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with rea
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + sta

## Step 8. Store art (§12.4)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted fro
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, local
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-s
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo vi

## Step 9. Growth + listing (§12.1–12.3)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LIST

## Step 10. Privacy + Play forms (§13.1)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Policy in root + assets + public Pages, matching the code; permissions diff; declarations 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IAR

## Step 11. Testing (§14)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tab
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foregr
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check;
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Graphics in default + every translated listing: old shots deleted first, uploads one per c
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Bottom-row label read (zoomed) before every click; state saved before any shipping click; 
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Promotional content / LiveOps card; release warnings + pre-launch report read; status seen
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access →

## Step 13. After release (§5.8, §12.7)
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next updat
- N/A: necessary-only 2.1.0 (Standard debt unchanged) or Haiku Play step :: Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) do

---

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
