---
applyTo: "app/src/main/java/**/*.kt"
---

# Compose UI conventions

- Follow the existing Compose + Material 3 patterns and the app's `MyApplicationTheme`; do not introduce Material 2 or another design system.
- Keep composables focused on rendering and callbacks. Hold screen state in the feature ViewModel or stable Compose state as appropriate; collect ViewModel flows with `collectAsStateWithLifecycle()`.
- Model loading, content, empty, and failure states explicitly. Use stable keys for lazy content and preserve form/navigation state across picker routes and configuration changes when the feature requires it.
- Use theme color and typography roles rather than hardcoded colors. Use `SawtShapes` and Midnight Nile tokens per `sawtbridge-midnight-nile-ui` once available; avoid default Material purple leaks.
- Make controls accessible: meaningful labels, adequate touch targets (normally at least 48dp), readable contrast, and testable semantics. Use logical start/end padding and keep the layout correct in Arabic RTL.
- Do not introduce Coil or other image libraries by default. Reuse Android drawables, `painterResource`, and existing map/image infrastructure.
- Keep navigation in the existing string-route NavHosts; pass explicit callbacks from the host rather than coupling composables to a global controller.
- Show failures via localized UI (snackbar/banner with retry when appropriate); never claim a write succeeded before its repository result succeeds.
