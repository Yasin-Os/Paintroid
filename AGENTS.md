# My Painter — Agent Instructions (`AGENTS.md`)

**Project:** My Painter (`com.yasin.mypainter`)
**Developer:** Yasin Adnan
**Base:** Fork of Paintroid (AGPL-3.0)
**Plan:** See [docs/final-plan.md](docs/final-plan.md) for architecture, phases, and task acceptance criteria.

## Hard Rules

1. **AGPL-3.0 Compliance & Headers**
   - Keep all existing copyright and license headers on modified files.
   - Add an AGPL-3.0 header (`Copyright (C) 2026 Yasin Adnan`) to new source files.
   - Keep `LICENSE` (GNU AGPL v3) and the attribution notice in the Licences screen intact:
     > My Painter © 2026 Yasin Adnan. Based on software © The Catrobat Team.
     > Modified in 2026. Licensed under GNU AGPL v3, without warranty.
     > Source code: https://github.com/Yasin-Os/Paintroid
   - Never display previous-developer branding (Pocket Paint, Catrobat, Pocket Code, old logos, old links, feedback/rate/welcome screens) anywhere in the product UI outside the Licences screen.

2. **Offline Core Editor & `INTERNET` Permission Scope**
   - The core design and paint editor must remain 100% offline with zero network libraries, analytics, or background requests.
   - `android.permission.INTERNET` is kept **exclusively** for the planned in-app Inspiration WebView (opening Pinterest-like design/inspiration sites inside My Painter's own WebView rather than an external browser). Do not add `android.permission.ACCESS_NETWORK_STATE` or third-party networking SDKs.
   - `scripts/check_apk_size.sh` enforces the release APK size limits and permission guardrails.

3. **Dependencies & Size Budget**
   - Do **not** add any new dependency unless explicitly named in the active task in `docs/final-plan.md`, and record its APK size impact in the commit message and `SIZE.md`.
   - No Compose, Lottie, Glide, native `.so` libraries, or third-party PDF libraries (use Android `PdfDocument` and Android Views).
   - Release APK target: **~5 MB**; warning threshold: **6 MB**; hard CI failure threshold: **9 MB**.
   - Keep `minifyEnabled true`, `shrinkResources true`, and locales restricted to `en` and `bn`.

4. **Localization & UI**
   - All user-visible strings must live in `values/string.xml` (English) and `values-bn/string.xml` (Bengali).
   - Keep internal Java package `org.catrobat.paintroid` for existing paint-engine code to avoid serialization breakage; place new modules/features under `com.yasin.mypainter.*`.
   - Maximum UI navigation depth: 3 levels (`toolbar -> property -> panel`).

5. **Verification Before Commit**
   - Build with JDK 17:
     ```bash
     ./gradlew :app:assembleDebug :app:assembleRelease testDebugUnitTest
     ./scripts/check_apk_size.sh
     ```
   - Record updated APK sizes in `SIZE.md` whenever build configuration, dependencies, or assets change.
