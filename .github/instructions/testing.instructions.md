---
applyTo: "app/src/test/**/*.kt,app/src/androidTest/**/*.kt"
---

# Android test conventions

- Use JUnit 4 (`org.junit.Test` and `org.junit.Assert`) for local unit tests. Use `kotlinx-coroutines-test` (`runTest`, test dispatchers, and `advanceUntilIdle` when needed) for coroutine/Flow behavior.
- Do not add JUnit 5, MockK, or Turbine as defaults. Prefer small hand-written fake repositories, controllable flows, and direct assertions unless an approved dependency change is necessary.
- Test observable behavior and edge cases: valid/invalid input, state transitions, repository failures, retry, cancellation, and route/terminal decisions. Avoid tests that only repeat constants or trivial accessors.
- Keep coroutine tests deterministic. Inject dispatchers where the existing architecture supports it; never use `Thread.sleep` or real network/location services in unit tests.
- Compose UI tests use the existing AndroidX Compose JUnit4 rule and semantic matchers. Assert user-visible state and actions rather than implementation details.
- Run a focused test class first. CI's full app check is `:app:testDebugUnitTest :app:assembleDebug --no-daemon`.
