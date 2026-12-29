# My Painter — APK Size & Test Baseline (`SIZE.md`)

**Target:** ~5.00 MB · **Warn threshold:** > 6.00 MB · **Hard fail threshold:** > 9.00 MB
**Build environment:** OpenJDK 17 (`17.0.21`), Gradle `8.13`, AGP `8.13.0`

## APK Size Log

| Milestone | Debug APK (`app-debug.apk`) | Release APK (`app-release-unsigned.apk`) | Notes |
|---|---:|---:|---|
| Raw baseline (pre-T00 shrinking) | 8,163,761 B (7.79 MB) | 3,806,619 B (3.63 MB) | `minifyEnabled true`, all locales, unshrunk resources |
| **T00** (guardrails + `shrinkResources` + `en`/`bn`) | 8,080,772 B (7.71 MB) | 2,507,416 B (2.39 MB) | `minifyEnabled true`, `shrinkResources true`, `localeFilters = ["en", "bn"]`, no `INTERNET` permission |

## Unit Test Results

| Milestone | Command | Suites | Tests | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| **T00** | `./gradlew testDebugUnitTest` | 17 | 257 | 0 | 0 | 0 |
