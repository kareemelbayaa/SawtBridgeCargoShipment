---
name: verify-build
description: Run the repository's focused Android build and unit test verification.
---

Verify the current SawtBridge Android changes without modifying unrelated files.

1. Inspect the diff and identify the smallest relevant unit test task. Run that test first when applicable.
2. Run the CI verification command: `:app:testDebugUnitTest :app:assembleDebug --no-daemon` (Windows: `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon`; Unix: `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon`).
3. If a command fails, report the exact failing task and useful error; do not claim success or change code outside the requested scope just to silence an unrelated issue.
4. Check `git status --short` and summarize only relevant changes and verification results. Do not commit or modify `ROADMAP.md`, `.claude/`, assets, or user changes.
