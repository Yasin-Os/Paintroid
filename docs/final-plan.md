# My Painter: Final Product and Build Plan

**Package:** `com.yasin.mypainter` · **Developer:** Yasin Adnan · **Base:** Paintroid (Pocket Paint), AGPL-3.0
**Checked against:** upstream commit `3bd3890` (version 2.14.0) · **Date:** 30 December 2026

> **Merge scope.** This merges the summaries of the ChatGPT, Gemini and earlier Claude plans, not their full texts. If a full plan holds a feature that is missing below, add it to the phase table. Items marked **[added]** are new in this version.

---

## 0. Read first: decisions that change the earlier plans

1. **Paintroid is pixel-only.** Its layers are bitmaps and its text tool burns text into pixels. Canva-style editing needs a new scene module. Paintroid stays as the paint engine.
2. **ML Kit is out of the main app.** Its model comes through Google Play services, the segmentation API is beta, and linking a proprietary library into an AGPL app you don't hold the copyright to is a licence risk.
3. **AI cutout is a separate companion APK.** A model runtime would break the size limit, and a data pack cannot safely supply executable code.
4. **No `INTERNET` permission in the main app.** Optional packs are downloaded in a browser and imported as files.
5. **One attribution line must stay.** See section 8. The old name disappears from the product UI, but not from the legal notice.
6. **HarfBuzz is not bundled.** Android's text engine already shapes Bengali with it.

---

## 1. Features by phase

### Phase 1 (P0): small, polished, shippable

| Area | Features |
|---|---|
| Home | Recent projects, new design, canvas presets, custom size, template row, open image |
| Canvas presets | Square post 1080×1080, portrait 1080×1350, story 1080×1920, Facebook cover 1640×624, YouTube thumbnail 1280×720, A4 at 150 dpi |
| Editing | Select, move, scale, rotate, duplicate, delete, lock, hide, reorder, undo/redo, zoom/pan, snap guides, align |
| Text | Bengali and English, size, colour, alignment, line and letter spacing, outline, shadow, background box |
| Fonts | 2 bundled Bengali fonts, system fonts, TTF/OTF import |
| Images | Add, crop, flip, replace, opacity, corner radius |
| Elements | Shapes, lines, vector stickers, Islamic ornaments |
| Background | Solid, gradient, image |
| Templates | 20 to 24: Ramadan, Eid, Jumu'ah, Dua, Hadith quote, Islamic event, greeting, sale poster, thumbnail, plain quote |
| Cutout | Manual erase/restore and tap-to-remove colour (in base); AI cutout (companion APK) |
| Paint mode | All existing Paintroid tools (below) |
| Export | PNG (transparent option), JPG (quality), PDF, share sheet |
| Projects | Autosave, `.myp` save/open, rename, duplicate, delete |
| Packs | Import `.mypack` (fonts, stickers, templates) |
| App | Bengali and English, light and dark, licences screen, offline, no ads |

**Paintroid tools kept:** brush, cursor, line, shapes, fill, pipette, eraser, spray, smudge, watercolor, clipping, transform, text, clipboard, image import, hand, layers, zoom window, ORA open/save.

### Phase 2 (P1): creator power

- Photo adjustments (brightness, contrast, saturation, warmth, sharpness) and filters
- Blend modes, masks, clip image to shape or text
- Groups, multi-select, distribute spacing
- Multi-page designs (carousel), multi-page PDF
- Gradient text, curved text, text effect presets
- Frames, photo grid/collage **[added]**
- Brand kit: saved colours, fonts, logo
- Magic resize between presets
- QR code generator **[added]**
- Hijri and Bangla date stamps **[added]**
- Save own design as template
- More packs: Islamic, business, festival, fonts
- Tablet layout, full project backup and restore **[added]**

### Phase 3 (P2): advanced

- Perspective warp, mesh distort
- Object eraser / inpainting (companion APK)
- SVG import, vector pen tool
- Simple animation, GIF export **[added]**
- Batch export, print bleed and crop marks
- Bijoy-to-Unicode text converter **[added]**
- Community template pack repository on GitHub **[added]**
- Accessibility audit (TalkBack, large text)

### Conflicts resolved

| Topic | Sources | Decision |
|---|---|---|
| Data model | Scene model (Claude), hybrid raster+object (Gemini), JSON templates (ChatGPT) | One scene model; a paint element holds raster layers |
| File name | `.mypainter` (Gemini), `.myp` (Claude) | `.myp`, shorter; same ZIP idea |
| Toolbar | 6 tools + drawer (ChatGPT), contextual dock (Gemini) | Both: 6 tools with no selection, dock when selected |
| Depth | 3 levels (Gemini) | Kept as a hard rule |
| Colour | Indigo (ChatGPT), emerald + gold (Gemini) | Emerald + gold |
| Cutout | Offline (ChatGPT), ML Kit/ONNX pack (Gemini), licence caution (Claude) | Manual in base, ONNX companion APK |
| Modules | Module architecture (ChatGPT) | 3 new or kept modules now; split later only if needed |

---

## 2. Screens and toolbar

**Rule:** at most 3 levels: toolbar → property → panel. Panels are bottom sheets; the canvas stays visible.

### Home
```
┌──────────────────────────────┐
│ My Painter              ⚙    │
│ [ Search templates        🔍]│
│ [      ＋ New design        ]│
│ Sizes: (Post)(Story)(Cover)→ │
│ Templates            See all │
│ [▢][▢][▢] →                  │
│ Recent                       │
│ [▢] [▢]                      │
│ [▢] [▢]                      │
└──────────────────────────────┘
```

### Editor, nothing selected
```
┌──────────────────────────────┐
│ ←  Title   ↶ ↷  ▤Layers  ⤓  │
│                              │
│          [ CANVAS ]          │
│                              │
│ ＋Add  T Text  🖼Image        │
│ ◇Elements  ✎Draw  ⊞Tools     │
└──────────────────────────────┘
```
The six tools sit in one row on the phone. Icons always carry labels.

### Editor, something selected (contextual dock)

| Selection | Dock |
|---|---|
| Text | Edit · Font · Size · Colour · Align · Spacing · Effects · More |
| Image | Crop · Cutout · Replace · Corners · Opacity · Edit pixels · More |
| Shape/sticker | Colour · Border · Opacity · Flip · More |
| Background | Colour · Gradient · Image · Clear |
| Paint element | Draw · Opacity · More |

**More** (all types): duplicate, delete, lock, hide, forward, backward, align.

### Panels and other screens

| Screen | Contents |
|---|---|
| **Add hub** | Template, text, photo, shape, sticker, background, paint layer |
| **Tool drawer** | Search box; every tool grouped as Create, Photo, Draw, Canvas; recent first |
| **Templates** | Category chips, search, 2-column grid, preview, "Use" |
| **Font picker** | Each name drawn in its font, sample `আমার বাংলা Aa`, favourites, Import |
| **Layers** | Thumbnail list, drag to reorder, eye, lock |
| **Export** | Format, size 1×/2×, quality, transparency, estimated size, Save / Share |
| **Cutout** | Before/after toggle, Auto, Erase, Restore, brush size, Done |
| **Paint mode** | Existing Paintroid editor, restyled; Done returns pixels to the element |
| **Packs** | Installed packs with size, Import, Remove |
| **Settings** | Language, theme, default export, About, Licences |

**Landscape/tablet:** toolbar becomes a left rail; panels dock on the right.

---

## 3. Design system

**Identity: Emerald and Gold.** It suits the Islamic template focus, reads as distinct from the purple of Canva-style apps (indigo would sit close to that), and a calm green does not fight user artwork. Gold is an accent only.

| Token | Light | Dark |
|---|---|---|
| `primary` | `#0F6B5C` | `#6FD6C0` |
| `onPrimary` | `#FFFFFF` | `#00382E` |
| `primaryContainer` | `#D5EDE7` | `#0F4C42` |
| `accent` (gold) | `#D9A62E` | `#E8BE5A` |
| `surface` | `#FFFFFF` | `#181C1B` |
| `canvasBackdrop` | `#EEF1F0` | `#0E1110` |
| `textPrimary` | `#1B1F1E` | `#E6EBE9` |
| `textSecondary` | `#5E6764` | `#A9B3B0` |
| `error` | `#D92D20` | `#FFB4AB` |

- **Contrast:** white on primary is 6.4:1. Gold on white is only 2.2:1, so never use gold for text or thin icons on light surfaces.
- **Type:** system font for UI; 20sp title, 16sp section, 14sp body, 12sp label. Give Bengali line height about 1.4.
- **Spacing:** 4, 8, 12, 16, 24 dp. **Radius:** 8 chips, 12 cards, 20 sheets. **Touch target:** 48dp minimum.
- **Icons:** 24dp vector drawables, one outline style. No PNG icons.
- **Motion:** 150 to 250 ms. No animation libraries.
- **App icon:** vector adaptive icon, a gold brush stroke forming an arch on emerald.

---

## 4. Architecture and file formats

### Modules

| Module | Role |
|---|---|
| `:app` | Launcher, application ID, icon, signing |
| `:design` (new) | Scene model, renderer, design editor, Home, templates, export |
| `:Paintroid` | Paint engine and paint mode |
| `:colorpicker` | Shared colour picker |
| `cutout-companion` (separate app/repo) | ONNX Runtime or LiteRT plus segmentation model |

Use **Android Views, not Compose**, to match the fork and avoid size and migration cost. Keep the source package `org.catrobat.paintroid` internally: users don't see it, and renaming it risks serialization and merge breakage. New code goes in `com.yasin.mypainter.*`.

### Scene model
```
Project → pages[] → elements[] (bottom to top)
Element = text | image | shape | sticker | paint
```
One renderer draws both the screen and the export, so they match.

### `.myp` project (ZIP)
```
design.json
assets/    images, paint layer PNGs
fonts/     only if the user includes them
thumb.webp
```

```json
{
  "schema": 1,
  "id": "uuid",
  "title": "ঈদ শুভেচ্ছা",
  "pages": [{
    "width": 1080,
    "height": 1350,
    "background": {"type": "gradient", "colors": ["#0F6B5C", "#083B33"], "angle": 90},
    "elements": [{
      "id": "t1",
      "type": "text",
      "x": 540, "y": 420, "w": 900, "h": 220,
      "rotation": 0, "opacity": 1,
      "locked": false, "hidden": false,
      "text": "ঈদ মোবারক",
      "font": "hind-siliguri-bold",
      "size": 120,
      "color": "#D9A62E",
      "align": "center"
    }]
  }]
}
```
`x` and `y` are the element's centre in page pixels. Use `org.json`, which is built into Android.

- **Templates:** the same `design.json` plus `"meta": {"category", "tags", "lang"}`. Text and image slots carry `"replaceable": true`.
- **Packs:** `.mypack` ZIP with `pack.json` (`id`, `version`, `name`, `license`, `author`, `items`). Data only, never code.
- **Safety:** reject ZIP entries with `..` or absolute paths; cap entry count and unpacked size; ignore unknown types.

### Bengali rules
- Draw with `StaticLayout`; never position characters one by one.
- Cursor, delete and curved text step by **grapheme cluster** (`BreakIterator`), tested with `ক্ষ`, `স্ত্রী`, `র্ক`, `কিং`.
- Letter spacing and per-character effects can split conjuncts: apply by cluster or disable for Bengali.
- Imported Bijoy/ANSI fonts will not show Unicode Bengali correctly; show a warning.

### Cutout companion
Explicit intent to the companion's package → pass a read-only content URI → receive a mask PNG. Both sides check the other's signing certificate. If it is absent, show the download page link and keep manual cutout. Candidate model: U²-Net small (`u2netp`); confirm the licence of the exact weights file before shipping.

---

## 5. APK size guardrails

These are **targets**. The current build has not been compiled or measured here; T00 does that.

| Part | Budget |
|---|---|
| Code (dex) | 2.5 MB |
| Resources and icons | 1.2 MB |
| Bundled fonts (2) | 0.6 MB |
| Templates and stickers | 0.5 MB |
| Licences and other | 0.2 MB |
| **Total target** | **about 5 MB** |
| **Warn / fail** | **over 6 MB / over 9 MB** |

- R8 full mode with `minifyEnabled` and `shrinkResources`.
- No native `.so` files, Compose, Lottie, Glide or PDF library (use `PdfDocument`).
- Locales limited to `en` and `bn`.
- Vectors for UI; WebP for any raster.
- No new dependency without its size cost in the commit message.

---

## 6. Phase 1 tasks for Antigravity

### Paste this at the start of every task
```
Project: My Painter (com.yasin.mypainter), a fork of Paintroid, AGPL-3.0.
Do ONLY task T__. Read AGENTS.md first.
Rules: keep license headers. No new dependency unless the task names it.
No INTERNET permission. All UI strings in values/ and values-bn/.
Release APK must pass the size check. Build and test before finishing.
Finish with: files changed, test result, APK size, anything left undone.
Then commit and stop.
```

**Order matters.** Each task ends in a working APK. Until T09, the new design editor opens only from a debug entry. If quota runs low, finish T00 to T03 first. `PT` below means `Paintroid/src/main`.

### T00 Baseline and guardrails
- **Scope:** fork, build debug and release, record size; add `AGENTS.md`, a size check script and a CI workflow. Remove the Catrobat Gradle emulator plugin and Jenkins files.
- **Files:** root `build.gradle`, `Paintroid/build.gradle`, `Paintroid/gradle/emulator.gradle`, `Jenkinsfile*`, `docker/`, `buildScripts/`, `.github/workflows/`
- **Accept:** clean clone builds with JDK 17; baseline size written to `SIZE.md`; CI fails above 9 MB; existing unit tests results recorded.

### T01 New identity
- **Scope:** application ID, name, version 1.0.0, launcher icon, splash.
- **Files:** `app/build.gradle`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/mipmap-*`, `PT/res/mipmap-*`, `PT/res/values/style.xml`
- **Accept:** installs beside Pocket Paint; launcher and recents show "My Painter" and the new icon; file sharing works with the new authority.

### T02 Remove old-developer UI
- **Scope:** section 8, items 1 to 9. New About and Licences screen.
- **Files:** `PT/java/.../dialog/` (About, Feedback, LikeUs, RateUs, CatrobatImageInfo), `WelcomeActivity.kt`, `intro/`, `ui/MainActivityNavigator.kt`, `presenter/MainActivityPresenter.kt`, `ui/fragments/CatroidMediaGalleryFragment.kt`, `web/`, `common/Constants.kt`, related layouts, menus, `values*/string.xml`
- **Accept:** no old name, logo or link on any screen except Licences; saving PNG, JPG and ORA works; no crash after removed menu items.

### T03 Diet
- **Scope:** remove Falcon, Universal Image Loader, Compressor, `support-core-utils`, runtime `androidx.test` dependencies (replace their uses first); drop unused network libraries while keeping `android.permission.INTERNET` solely for the planned in-app **Inspiration WebView** (core editor stays offline); drop extra locales and their drawables, Dubai and STC fonts; minSdk 24; R8 full mode.
- **Files:** all `build.gradle`, `gradle.properties`, `proguard-rules.pro`, `PT/AndroidManifest.xml`, `PT/res/values-*`, `PT/res/drawable-{ar,fa,sd,ur}-*`, `PT/res/font/`, `tools/FontType.kt`, `tools/implementation/TextTool.kt`
- **Accept:** unused runtime dependencies removed; release build passes paint smoke test (draw, undo, text, save, reopen); size recorded and below T00.
- **Planned follow-up feature note (2026-12-30):** My Painter will pair an easy interface and full basic-to-advanced design/paint features with a built-in template gallery **plus** an in-app **Inspiration** section (opening Pinterest-like design/inspiration sites inside the app's own WebView, not an external browser). `android.permission.INTERNET` is retained strictly for that in-app WebView while all core editing tools work offline.

### T04 Modern Android
- **Scope:** target and compile SDK 36, update AndroidX and Material, edge-to-edge, photo picker, scoped storage cleanup.
- **Files:** root `build.gradle`, module `build.gradle`, `MainActivity.kt`, `FileIO.kt`, layouts, manifest
- **Accept:** nothing hidden under system bars; back gesture works; open and save work on Android 7 and on 16; no broad storage permission on new versions.

### T05 Theme and Bengali
- **Scope:** colour, type and dimension tokens; light and dark; language switch; Bengali strings.
- **Files:** `PT/res/values*`, `colorpicker/src/main/res/values/`, `LanguageHelper.kt`, `design/src/main/res/` (create module)
- **Accept:** no hard-coded old colours; both themes readable; every visible string translated.

### T06 Scene model and `.myp`
- **Scope:** pure Kotlin data classes, JSON read/write, ZIP save/load, validation.
- **Files:** `design/src/main/java/com/yasin/mypainter/model/`, `io/`, `design/src/test/`
- **Accept:** round-trip tests pass for all element types; path-traversal and oversized ZIP tests rejected; unknown fields ignored.

### T07 Canvas and gestures
- **Scope:** `DesignActivity`, renderer, zoom/pan, select, move, scale, rotate, handles, rectangles as the test element.
- **Files:** `design/.../editor/`, `design/.../render/`
- **Accept:** rotated elements hit-test correctly; smooth with 50 elements on your phone; state survives rotation.

### T08 History and autosave
- **Scope:** undo/redo commands, autosave, project store.
- **Files:** `design/.../history/`, `design/.../store/`
- **Accept:** 50 undo steps; killing the app loses at most the last 2 seconds; a corrupt file shows an error, not a crash.

### T09 Home and new design
- **Scope:** Home, presets, custom size, recents, rename/duplicate/delete; Home becomes launcher; route incoming image intents.
- **Files:** `design/.../home/`, `app/src/main/AndroidManifest.xml`, `PT/AndroidManifest.xml`
- **Accept:** create → edit → exit → reopen works; "Open with My Painter" still works for images.

### T10 Text
- **Scope:** text element, editing sheet, all Phase 1 text styles.
- **Files:** `design/.../text/`, `render/`, dock layouts
- **Accept:** test words in section 4 render and delete correctly; wrapping matches between screen and export.

### T11 Fonts
- **Scope:** 2 OFL Bengali fonts (for example Hind Siliguri and one display face), TTF/OTF import, picker.
- **Files:** `design/.../fonts/`, `design/src/main/res/font/` or `assets/`
- **Accept:** invalid font is rejected safely; imported font persists after restart; font licences listed; bundled fonts within 0.6 MB. If subsetting, keep the Bengali shaping tables.

### T12 Images and paint bridge
- **Scope:** image element, crop, flip, replace, corners, opacity; "Edit pixels" and "Draw" open paint mode and return the result.
- **Files:** `design/.../image/`, `MainActivity.kt`, `common/Constants.kt`
- **Accept:** a 12 MP photo does not run out of memory; Cancel leaves the element unchanged; all Paintroid tools reachable.

### T13 Elements, background, layers, toolbar
- **Scope:** shapes, lines, gradient/image background, layers sheet, align and snap, the 6-tool bar, Add hub, tool drawer with search.
- **Files:** `design/.../elements/`, `layers/`, `toolbar/`
- **Accept:** drawer finds tools by Bengali or English name; no flow deeper than 3 levels.

### T14 Stickers and ornaments
- **Scope:** about 40 original or clearly licensed vector items in categories.
- **Files:** `design/src/main/assets/stickers/`, `design/.../stickers/`
- **Accept:** recolour works; added size under 250 KB; source and licence recorded for each.

### T15 Templates
- **Scope:** template loader, browser, search, 20 to 24 templates built from vectors.
- **Files:** `design/src/main/assets/templates/`, `design/.../templates/`
- **Accept:** every template opens and every replaceable slot edits; added size under 250 KB. You review all religious text by hand against a trusted source; the agent must not write Quran or Hadith text from memory.

### T16 Export
- **Scope:** PNG, JPG, PDF, share.
- **Files:** `design/.../export/`
- **Accept:** output has exact pixel size; transparency kept in PNG; export matches the editor; 2× export fails gracefully on low memory.

### T17 Manual cutout
- **Scope:** erase/restore mask and tap-to-remove colour with tolerance.
- **Files:** `design/.../cutout/`
- **Accept:** non-destructive (original kept), undoable, saved in `.myp`.

### T18 Pack import
- **Scope:** `.mypack` import, list, remove.
- **Files:** `design/.../packs/`
- **Accept:** a sample pack adds a font, stickers and a template; malicious ZIP tests rejected.

### T19 AI cutout companion
- **Scope:** separate small app plus the bridge in the main app.
- **Files:** new repo `mypainter-cutout`; `design/.../cutout/CompanionClient.kt`
- **Accept:** works offline; main APK grows under 50 KB; app behaves well without the companion; companion licences listed.

### T20 Release
- **Scope:** signing, full regression, licence check, public source, release notes.
- **Files:** `app/build.gradle`, `LICENSE`, `NOTICE`, `README.md`, `fastlane/` (replace or delete)
- **Accept:** signed APK under 9 MB; source tag matches the APK; clean install and update tested; keystore backed up outside the repo.

---

## 7. Release notes to check

- **Google Play:** since 31 August 2026, new apps and updates must target API 36. T04 covers this.
- **Sideloading:** Android developer verification started on 30 September 2026 in Brazil, Indonesia, Singapore and Thailand, with global rollout planned for 2027. If you share the APK from GitHub, plan to register.

---

## 8. Rebrand checklist

1. [ ] App name, application ID, FileProvider authority
2. [ ] Launcher icons (all densities), splash, theme colours
3. [ ] About dialog → "My Painter, by Yasin Adnan"; remove Catrobat description and links
4. [ ] Welcome/intro screens and their artwork
5. [ ] Rate us, Like us, Feedback dialogs; `contact@catrobat.org`; Play Store links
6. [ ] Media gallery and `catrobat.org/figures-download` web view
7. [ ] `catrobat-image` format in save and open dialogs (keep PNG, JPG, ORA)
8. [ ] Strings naming Pocket Paint in `en` and `bn`
9. [ ] Temp file name `catroidTemp`, `org.catrobat.extra.*` intent extras
10. [ ] `fastlane/` metadata, screenshots, `README.md`
11. [ ] Final check: every screen by hand, plus
    `grep -riE "pocket ?paint|catrobat|catroid" */src/main/res app/src`

Internal names such as `pocketpaint_*` resource IDs and the Java package are not visible in the UI and can stay.

### What must stay (AGPL)

- All existing copyright headers, plus a `LICENSE` file with the AGPL-3.0 text (the upstream checkout has none at its root, so add it).
- A notice that you modified the program, with the date.
- Public source for every APK you distribute, under AGPL-3.0, including your changes.
- In the Licences screen, the full licence text and this notice:

> My Painter © 2026 Yasin Adnan. Based on software © The Catrobat Team.
> Modified in 2026. Licensed under GNU AGPL v3, without warranty.
> Source code: [your repository link]

Removing the original copyright attribution would breach the licence, so "licence text only" is not quite enough. This is not legal advice.

---

## Sources
- [Paintroid repository](https://github.com/Catrobat/Paintroid)
- [ML Kit subject segmentation](https://developers.google.com/ml-kit/vision/subject-segmentation/android)
- [Google Play target API requirements](https://developer.android.com/google/play/requirements/target-sdk)
- [Android developer verification](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html)
