# My Painter — APK Size & Test Baseline (`SIZE.md`)

**Target:** ~5.00 MB · **Warn threshold:** > 6.00 MB · **Hard fail threshold:** > 9.00 MB
**Build environment:** OpenJDK 17 (`17.0.21`), Gradle `8.13`, AGP `8.13.0`

## APK Size Log

| Milestone | Debug APK (`app-debug.apk`) | Release APK (`app-release*.apk`) | Notes |
|---|---:|---:|---|
| Raw baseline (pre-T00 shrinking) | 8,163,761 B (7.79 MB) | 3,806,619 B (3.63 MB) | `minifyEnabled true`, all locales, unshrunk resources |
| **T00** (guardrails + `shrinkResources` + `en`/`bn`) | 8,080,772 B (7.71 MB) | 2,507,416 B (2.39 MB) | `minifyEnabled true`, `shrinkResources true`, `localeFilters = ["en", "bn"]`, no `INTERNET` permission |
| **T01** (new identity, v1.0.0, vector splash, theme) | — | 2,536,292 B (2.42 MB) | Removed old `pocketpaint_logo` PNGs, added `ic_mypainter_logo.xml`, single FileProvider |
| **T02** (old-developer UI removed + Licences screen) | 6,888,306 B (6.57 MB) | 1,794,910 B (1.71 MB) | Removed Welcome/Intro, Catrobat gallery WebView, Rate/Like/Feedback/CatrobatImage dialogs; added AGPL Licences screen |
| **T03** (diet: drop unused deps/locales/fonts, `minSdk 24`, R8 full mode) | 5,200,439 B (4.96 MB) | 1,579,484 B (1.51 MB) | Signed `app-release.apk`; removed Falcon, UIL, Compressor (+RxJava2), `support-core-utils`, `multidex`, runtime `androidx.test`, 144 extra locale dirs, Dubai/STC fonts; kept `INTERNET` for planned in-app Inspiration WebView |
| **T04** (`compileSdk`/`targetSdk 36`, AndroidX/Material upgrade, edge-to-edge, Photo Picker, scoped storage) | 6,499,652 B (6.20 MB) | 1,895,363 B (1.81 MB) | `+315,879 B` (`+0.30 MB`) from AppCompat `1.7.0`, Activity-KTX `1.9.3`, Material `1.12.0`, Core-KTX `1.13.1`, Coroutines `1.7.3`, ExifInterface `1.3.7`; zero broad storage permissions on Android 10–16 |
| **T05** (`:design` module, Emerald & Gold Light/Dark tokens, `en`/`bn` language & theme switch) | 7,122,772 B (6.79 MB) | 1,897,095 B (1.81 MB) | Created `:design` library module, DayNight tokens across `:design`/`:Paintroid`/`:colorpicker`, `locales_config.xml`, in-app `en`/`bn` & Light/Dark switch |
| **Crash Fix** (Material 1.12.0 `BottomNavigationViewHolder` icon ID) | 6,488,363 B (6.19 MB) | 1,897,123 B (1.81 MB) | Fixed startup NPE by resolving `navigation_bar_item_icon_view` with safe fallbacks; verified release DEX/XML IDs and v2 APK signature |
| **Home Screen** (Canva-like Emerald/Gold Home, Bengali-first UI, presets, 8 templates, My Designs, in-app Inspiration WebView) | 7,173,813 B (6.84 MB) | 1,966,826 B (1.88 MB) | `+69,703 B` (`+0.07 MB`) release delta; zero new dependencies; single-pass whole-program R8; `HomeActivity` launcher + `MainActivity` editor bridge |

## Unit Test Results

| Milestone | Command | Suites | Tests | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| **T00** | `./gradlew testDebugUnitTest` | 17 | 257 | 0 | 0 | 0 |
| **T02** | `./gradlew testDebugUnitTest` | 17 | 254 | 0 | 0 | 0 |
| **T03** | `./gradlew testDebugUnitTest` | 17 | 254 | 0 | 0 | 0 |
| **T04** | `./gradlew testDebugUnitTest` | 17 | 255 | 0 | 0 | 0 |
| **T05** | `./gradlew testDebugUnitTest` | 18 | 257 | 0 | 0 | 0 |
| **Crash Fix** | `./gradlew testDebugUnitTest` | 19 | 260 | 0 | 0 | 0 |
| **Home Screen** | `./gradlew testDebugUnitTest` | 20 | 264 | 0 | 0 | 0 |
