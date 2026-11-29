# ASO notes - Wiz Snap Notes 2.0.0

Research date: 2026-11-29. Source: public Google Play web search pages, no sign-in, read with the built-in browser
(`https://play.google.com/store/search?q=<term>&c=apps&hl=<hl>&gl=<gl>`). What the page text exposes: app title, developer,
star rating, and (only for the first result) review count, install band, price, "Contains ads". Short descriptions, install
bands for ranks 2-8, screenshot styles and feature graphics are **not** in the search page text; only one result card was
viewed as an image (the top "timestamp camera" result). Fields not recorded are marked "n/a (not on search page)".

## Searches run

| Term | Market | Run |
|---|---|---|
| photo notes | en / US, en / IN | yes |
| notes on photo | en / US | yes |
| timestamp camera | en / US | yes |
| add text to photo | en / US | yes |
| photo memory | en / US | yes |
| gps photo stamp | en / US | yes |
| photo notes (local term) | hi / IN, es / ES, pt-BR / BR, id / ID, ar / SA | yes |
| date stamp camera, photo diary, site photo report, inspection camera notes, parking photo reminder | - | **NOT RUN** (time); covered indirectly by "timestamp camera", "photo memory" and "gps photo stamp" results |

## Top results per term (title, developer, rating)

**photo notes (US):** Photo Notes Plus (Lensoft) 4.4 · PicDiary - My Photo Journal (Benedikt Kehl-Waas) 4.9 · Picture Notes - Visual Notepad (Nebulae GCV) 4.3 · Google Keep 4.7 · PhotoNote - Social Style Memo (Chartreux) 4.2 · Google Photos 4.4 · EasyNotes (Gulooloo) 4.7 · Safe Notes (HighTouch) 4.7. Also in the list: OneSnap - Daily Photo Journal, Foto Notes - Timestamp Camera, Photo Note, Notes Camera - GPS Stamp note, NoteShot: Photo Note to Notion.

**notes on photo (US):** PicDiary 4.9 · Google Keep 4.7 · Photo Notes Plus 4.4 · Picture Notes 4.3 · Safe Notes 4.7 · Google Photos 4.4 · OneSnap · EasyNotes 4.7; text-on-photo editors (Phonto 4.7) appear from rank ~25.

**timestamp camera (US):** Timestamp Camera (Bian Di) 4.7, 438K reviews, 50M+ downloads, contains ads, "Add date and time watermark to photos and videos" · Timestamp Camera Pro (4.4, $4.99) · Timestamp Camera Enterprise 4.7 · Conota: GPS Timestamp Camera 4.7 · Timestamp Camera: Photo Date (Artify) 4.8 · Timestamp Camera - Timemark 4.4 · GPS Location Camera & Timestamp 4.0 · Marki 3.5 · Timeprint 4.7 · Camera Timestamp Pro $8.99 · SnapProof 4.5 · TimeStamp Camera Pro $3.99 · Timemark: Photo Proof for Work 4.7. Paid "Pro" and "Enterprise" variants are common.

**add text to photo (US):** Add Text: Text on Photo Editor (Nareck) 4.6 · Text on Photo (Coolexp) 4.8 · Canva 4.8 · Picsart 3.9 · Photoshop Express 4.5 · PicCollage 4.7 · Phonto 4.7 · Lightroom 4.5. These are photo editors, a different intent.

**photo memory (US):** Google Photos 4.4 · Gallery (Google) 4.2 · Amazon Photos 4.7 · Dots Memories 4.6 · Photo Memory: Brain Training (a game) · PicDiary 4.9 · Daypix - Daily Photo Memories 4.1 · Photo Memories: On This Day. Intent here is gallery/album/"on this day".

**gps photo stamp (US):** dominated by "GPS Map Camera" clones (30+ near-identical titles); ratings 2.8-4.6.

**Local terms:** hi: Photo Notes Plus ("फोटो नोट्स प्लस"), Picture Notes, Photo Notes - फोटो नोट्स (4.5), Notes Camera - GPS Stamp note 4.4. es: PicDiary, Easy Notes, "Notas fotográficas Plus", Phonto - Texto en Fotos. pt-BR: "Notas fotográficas Plus", "Notas em Fotos: Ache Anotações" (ZDMR), "Foto reportagem em pdf". id: "Catatan Foto Plus", PicDiary 5.0, "Teks di Foto". ar: "ملاحظات مصورة إضافية", Easy Notes, Picture Notes. India repeat of "photo notes": same set; Foto Notes - Timestamp Camera and Journi appear; no new strong rival.

## Keyword map (20 keywords)

| Keyword | Intent | Title use among top 8 | Placement |
|---|---|---|---|
| photo notes | remember / stamp | high (Photo Notes Plus, Photo Notes, PhotoNote, Picture Notes) | title, short, full |
| notes on photo | remember | low | short, full line 1 |
| photo diary | remember | medium (PicDiary, OneSnap) | full |
| photo memory / memories | remember | medium | full (On this day) |
| on this day | remember | low | full, caption 7 |
| timestamp camera | stamp | high | full (once, naturally: "date and time stamp") |
| date and time stamp | stamp | high | short, full |
| photo with date and time | stamp | medium | short |
| gps photo stamp / location stamp | stamp | high (clones) | full, caption 5 |
| add text to photo | stamp | high (editors) | full once |
| visual notes | remember | low | full |
| search photo notes | search | low | short, caption 3 |
| site visit photos | work report | low | full |
| inspection photo report | work report | low | full |
| photo report | work report | medium | full |
| parking photo reminder | remember | low | full |
| travel photo journal | remember | medium | full |
| mail photo with notes | work report | low | full, caption 6 |
| photo notes with place | stamp | low | caption 5 |
| 12 languages | meta | low | full |

## Gap analysis (true claims in the 2.0.0 build that rivals' titles/search snippets do not make)

- Notes **and** header printed on the photo (rivals print mainly date/GPS watermarks).
- Several photos in one visit under one header.
- Instant search through headers and notes, with highlights.
- Mail the stamped photo with its notes in one tap.
- Location is optional and asked only when the switch is turned on (rivals lead with GPS).
- No account needed.
- "On this day" memory card, Quick Settings tile and launcher shortcut, light and dark themes, UI in 12 languages.
- Not claimed anywhere: "no ads", "free", "best", "offline", "no watermark" (the stamp carries a small "WIZ SNAP NOTES" mark).

## Visual gap analysis

Observed: the top timestamp-camera result uses a lens-style round icon (blue/grey) and screenshots of full-bleed camera
footage with tiny watermark text and no large headline. The same list is dominated by camera lenses, map pins and clocks
(GPS Map Camera clones). Wiz Snap Notes: tangerine-to-slate square, a tilted white instant photo with a tangerine pin and a
sunset, no lens, no clock, no letters. Screenshots use a warm paper frame, one big headline per shot and a real app
capture filling 80% of the height, which rivals' screenshots do not.

## Decisions

- **Title:** `Wiz Snap Notes: Photo Notes` (27/30). "Photo notes" is the highest-volume phrase that describes the product, and
  the starting tail "Photo Memory" collides with a brain-training game and gallery apps. Locale titles use the local term found above.
- **Short (80):** leads with "Photo notes", then date/time/place and search.
- **Full:** first two lines carry photo notes + date and time stamp + search; "timestamp" appears once because it is a
  rival-owned term; no brand names of rivals.
- Machine translations of all non-English text are flagged for native review (hi is written by hand in the same style but
  not native-reviewed either).
