# SawtBridge Copilot instructions

Use these repository instructions before making changes. Keep changes scoped, preserve user work, inspect the existing feature path, and verify behavior with the narrowest relevant test/build. The Android app is the single `:app` module, package `com.tajalhowah.myapplication`, built with Kotlin, Jetpack Compose Material 3, Hilt, coroutines/Flow, and Navigation Compose.

## Repository overrides to generic guidance

These choices override generic/global recommendations when they conflict:

- **Local preferences:** Follow the existing Preferences DataStore pattern (`DataStoreOnboardingStore`) for persisted settings. Do not introduce Room or migrate data to Room without explicit approval; this repository does not use Room as its local persistence architecture.
- **Maps and images:** Use the existing osmdroid/OSM map implementation. Do not add Google Maps or Coil by default; use current Android resource and Compose image patterns unless a dependency change is explicitly requested.
- **Navigation:** Preserve the existing Navigation Compose **string routes** (`customer/home`, `shipments/{shipmentId}`, `winch/{requestId}/tracking`, etc.). Do not convert to type-safe routes or introduce a second navigation framework as generic guidance might suggest.
- **Tests:** Local unit tests use **JUnit 4** and `kotlinx-coroutines-test`; instrumented Compose tests use the existing JUnit4 AndroidX runner. Do not introduce JUnit 5, MockK, or Turbine by default. Prefer small fake repositories and direct StateFlow assertions; add test dependencies only with approval and a demonstrated need.
- **Workflow:** Keep `Shipment`/`ShipmentStatus` and `WinchRequest`/`WinchStatus` separate. Follow [the trip workflow reference](skills/sawtbridge-trip-workflows/SKILL.md) for routes, transitions, guards, receipts, and rating.

## Working rules

- Inspect the target screen, ViewModel, domain model/use case, repository, navigation host, and nearby tests before changing a workflow. Preserve public behavior and existing naming unless the task asks to change it.
- Keep business rules in domain models/use cases/repositories, state orchestration in ViewModels, and rendering/navigation in Compose UI. Use Hilt bindings already present; do not create duplicate repository abstractions.
- Use lifecycle-aware Flow collection in Compose, explicit loading/empty/error states, and localized string resources for user-facing text. Surface failures; never fake a successful operation or silently swallow an error.
- Reuse Material 3 theme roles and the approved Midnight Nile tokens. Keep Arabic layouts RTL-safe and money formatted with Western digits `0-9` where required.
- Do not edit unrelated files, generated assets, `ROADMAP.md`, or existing skills without a direct request. Never overwrite user-approved content.
- For Android validation, the CI baseline is `:app:testDebugUnitTest :app:assembleDebug --no-daemon` (Windows: `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon`). Run the smallest relevant test first and report failures plainly.

## Repository skill references

Read the matching skill before work in that area:

- [Trip workflows](skills/sawtbridge-trip-workflows/SKILL.md)
- [Clean architecture](skills/sawtbridge-clean-architecture/SKILL.md)
- [UI/UX design](skills/sawtbridge-ui-ux-design/SKILL.md)
- [Android best practices](skills/sawtbridge-android-best-practices/SKILL.md)
- [Midnight Nile UI](skills/sawtbridge-midnight-nile-ui/SKILL.md)
- [Dual cargo/winch flow](skills/sawtbridge-dual-flow/SKILL.md)
- [RTL localization](skills/sawtbridge-rtl-localization/SKILL.md)
- [Coroutine and error handling](skills/sawtbridge-coroutines-errors/SKILL.md)
- [Unit testing](skills/sawtbridge-unit-testing/SKILL.md)

Apply the focused instructions under `.github/instructions/` when editing their matching files. Use the build, string-parity, and wave-audit prompts under `.github/prompts/` for those requested checks.
