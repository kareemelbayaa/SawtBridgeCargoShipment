---
name: sawtbridge-ui-ux-design
description: SawtBridge Compose UI/UX guidance for customer and driver screens, accessibility, interaction states, and responsive layouts. Use when designing or revising app screens and components.
---

# SawtBridge UI/UX design

Design for a bilingual cargo and roadside-assistance app used by both customers and drivers. Preserve the existing Compose + Material 3 architecture and use the Midnight Nile design tokens in `sawtbridge-midnight-nile-ui`.

- Keep screens task-focused and distinguish the primary action from secondary actions. Use confirmation for consequential actions such as accepting a bid or cancelling a trip.
- Every async interaction needs clear pending, success, and failure feedback. Disable duplicate submissions while pending; on failure preserve entered data and provide retry where safe.
- Build complete screen states: loading, content, empty, recoverable error, and terminal/cancelled. Avoid dead-end buttons and ambiguous progress states.
- Keep customer and driver role permissions visible in the UI, but enforce all important permissions and transitions in domain/repository/backend layers too.
- Use Material 3 components and theme roles; keep touch targets at least 48dp, text readable, content descriptions meaningful, and contrast sufficient in both themes.
- Use logical layout directions and test Arabic RTL. Long translated labels and variable-price bids must not clip, overlap, or reverse status meaning.
- Use maps as context, not decoration: preserve pickup/dropoff/driver identity, attribution, route-leg meaning, and a fallback when a location is missing. Do not represent simulated data as live.
- Avoid adding UI libraries, custom navigation frameworks, or unnecessary abstraction. Reuse existing components and string-route callback patterns.

For specific cargo/winch flows, follow `sawtbridge-trip-workflows`; for RTL details, follow `sawtbridge-rtl-localization`.
