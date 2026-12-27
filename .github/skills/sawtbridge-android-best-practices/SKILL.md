---
name: sawtbridge-android-best-practices
description: Android implementation and lifecycle conventions for SawtBridge. Use for Kotlin, Compose, Hilt, persistence, navigation, platform APIs, and build changes.
---

# SawtBridge Android best practices

- Preserve the current stack: Kotlin, Compose Material 3, lifecycle-aware ViewModels/Flow, Hilt, Navigation Compose string routes, Retrofit/OkHttp where already used, and osmdroid for OpenStreetMap.
- Prefer immutable UI state and `collectAsStateWithLifecycle()`. Do not launch work from composable recomposition; use ViewModel scopes or lifecycle-aware effects with stable keys.
- Use structured concurrency and cancel work with its owning lifecycle. Rethrow `CancellationException`; report other failures through explicit state/events and localized messages.
- Keep platform operations behind existing abstractions where appropriate. Request permissions in context, respect lifecycle, and avoid blocking the main thread.
- Use Preferences DataStore for persisted preferences following existing patterns. Do not add Room, Coil, type-safe Navigation, JUnit 5, MockK, or Turbine just because generic guidance recommends them; this repository explicitly uses different choices.
- Keep build and dependency changes intentional, version-catalog based, and limited to the requested feature. Do not commit credentials, private endpoints, or generated artifacts.
- Use stable keys for lazy lists, test accessibility semantics, and validate both light/dark and English/Arabic states for UI changes.
- Read matching `.github/instructions/` and repository skills before changing the relevant area. Run focused tests and the CI Gradle target where feasible.
