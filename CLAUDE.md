# SawtBridge — Claude Instructions (Lean for Free LLM)

- **Package / ID:** `com.tajalhowah.myapplication` (DO NOT rename)
- **Layout:** flat `data/`, `domain/`, `di/`, `ui/` under `app/src/main/java/com/tajalhowah/myapplication/`
- **Stack:** Kotlin, Jetpack Compose M3, Hilt, Coroutines/Flow, DataStore, EncryptedSharedPreferences (`SessionStoreImpl`), `osmdroid`, Retrofit + Kotlinx Serialization, **JUnit4 + `kotlinx-coroutines-test`** (hand-written fakes).
- **Do NOT add/use:** Room, Coil, Type-safe Nav, JUnit5, MockK, Turbine, Firebase/FCM/`google-services.json`, Crashlytics, Supabase Auth.
- **Business model:** **0% commission + flat monthly driver subscriptions** (no prepaid wallet).
- **Leave untouched:** `DriverLocationForegroundService.kt`, `DriverLocationPublishPolicy.kt`, `res/fonts/`, `illu_home_bridge.jpg`, `res/animator/*`, duplicate `data/repository/` interfaces, 4 empty stubs, 4 extra vehicle icons. Do NOT delete files unless explicitly asked.

## Always-On Rules
- Keep `domain/` pure Kotlin (no Android/UI imports in new code).
- Never swallow `CancellationException`; use `emit(...)` in `.catch` (never discarded `flowOf(...)`); cancel prior `Job` on `retry()`.
- Atomic `_state.update { ... }`; `collectAsStateWithLifecycle()`; `rememberSaveable` for wizard/dialog state.
- Gate demo data via `BuildConfig.USE_DEMO_DATA` inside `di/DataModule.kt` only.
- EN/AR parity in `values/strings.xml` + `values-ar/strings.xml`; Western digits (`0-9`); Arabic `letterSpacing = 0.sp`.
- Keep edits strictly scoped to the task. On Windows PowerShell, always use `git --no-pager diff`.

## Read On-Demand ONLY (do NOT load all skills at once)
- End-to-end Cargo & Winch journeys: `.claude/skills/sawtbridge-trip-workflows/SKILL.md`
- Dual-flow invariants: `.claude/skills/sawtbridge-dual-flow/SKILL.md`
- Midnight Nile palette & shapes: `.claude/skills/sawtbridge-midnight-nile-ui/SKILL.md`
- Clean Architecture: `.claude/skills/sawtbridge-clean-architecture/SKILL.md`
- UI/UX design rules: `.claude/skills/sawtbridge-ui-ux-design/SKILL.md`
- Android/Compose best practices: `.claude/skills/sawtbridge-android-best-practices/SKILL.md`
- Coroutines & errors: `.claude/skills/sawtbridge-coroutines-errors/SKILL.md`
- RTL & localization: `.claude/skills/sawtbridge-rtl-localization/SKILL.md`
- Unit tests (JUnit4): `.claude/skills/sawtbridge-unit-testing/SKILL.md`
- General Android (on-demand only): `jetpack-compose-performance`, `edge-to-edge`, `android-intent-security`, `android-permissions-security`, `testing-setup`, `android-cli`

## `android` CLI (Installed: `1.1.17205650`, on PATH)
- Use `android` CLI when helpful (emulator/device screenshots, UI inspection, Compose previews, APK checks, or official Android docs lookup). Read `.claude/skills/android-cli/SKILL.md` first when invoking it.

## Verify After Code Changes
`./gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest --no-daemon`
