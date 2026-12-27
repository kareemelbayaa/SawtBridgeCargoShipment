---
name: sawtbridge-unit-testing
description: SawtBridge local and Compose testing practices using JUnit 4 and kotlinx-coroutines-test. Use when adding tests or validating ViewModel, domain, repository, and UI behavior.
---

# SawtBridge unit testing

The project uses JUnit 4 and `kotlinx-coroutines-test` in `app/build.gradle.kts`; Compose UI instrumentation uses the existing AndroidX JUnit4 rule. Follow these repository choices rather than generic JUnit5/MockK/Turbine defaults.

## Local unit tests

- Use `org.junit.Test` and `org.junit.Assert` assertions. Use `runTest` for suspend operations and Flow collection; use `advanceUntilIdle()` when scheduled work must complete before assertions.
- Prefer purpose-built fake repositories with a `MutableStateFlow` or recorded calls. Keep fakes deterministic and assert the resulting business state, emitted event, or repository interaction.
- Cover success, validation, authorization/state guards, persistence failure, retry, and cancellation where relevant. Include both Cargo and Winch edge cases independently.
- Avoid MockK, Turbine, JUnit Jupiter, live network, real GPS, arbitrary sleeps, and test-only production abstractions. Add a dependency only when the request justifies it.
- Verify exact monetary amounts, Western-digit formatting, and status transitions; test EN/AR string parity at resource level when applicable.

## Compose/instrumented tests

Use `createComposeRule()`/existing AndroidX Compose JUnit4 integration, semantics, and user-facing assertions. Test actions and state changes without reaching into private implementation. Keep tests isolated and restore global dispatchers/preferences if modified.

Run the closest test class first. The CI app command is `:app:testDebugUnitTest :app:assembleDebug --no-daemon`; report whether it ran and include the actual failure rather than implying it passed.
