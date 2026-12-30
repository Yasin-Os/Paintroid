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

## Unit Test Results

| Milestone | Command | Suites | Tests | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| **T00** | `./gradlew testDebugUnitTest` | 17 | 257 | 0 | 0 | 0 |
| **T02** | `./gradlew testDebugUnitTest` | 17 | 254 | 0 | 0 | 0 |
| **T03** | `./gradlew testDebugUnitTest` | 17 | 254 | 0 | 0 | 0 |
