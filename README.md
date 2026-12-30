# My Painter (`com.yasin.mypainter`)

**My Painter** is an offline graphic design and raster paint studio for Android, supporting English and Bengali (`বাংলা`).

## Build & Verify

Requires **JDK 17** and the Android SDK:

```bash
./gradlew :app:assembleDebug :app:assembleRelease testDebugUnitTest
./scripts/check_apk_size.sh
```

## Architecture & Roadmap

See [docs/final-plan.md](docs/final-plan.md) and [AGENTS.md](AGENTS.md) for architecture, design tokens, and size/offline guardrails.

## Licence & Attribution

My Painter © 2026 Yasin Adnan. Based on software © The Catrobat Team.
Modified in 2026. Licensed under GNU AGPL v3, without warranty.
Source code: https://github.com/Yasin-Os/Paintroid

See [LICENSE](LICENSE) for the full GNU Affero General Public License v3.0 text.
