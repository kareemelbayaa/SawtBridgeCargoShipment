---
name: sawtbridge-clean-architecture
description: Repository-specific Clean Architecture guidance for SawtBridge's Android app. Use when adding or restructuring domain models, use cases, repositories, ViewModels, or dependency injection.
---

# SawtBridge clean architecture

The app is a single `:app` Android module. Keep feature code within the existing package `com.tajalhowah.myapplication` and follow the established `domain`, `data`, `di`, and `ui` boundaries.

## Boundary rules

- **Domain:** Keep business entities, status transitions, validation, and repository contracts independent of Compose, Android views, Retrofit DTOs, and resource IDs. Reuse the existing domain models (`Shipment`, `WinchRequest`, bids, `Money`) and use cases rather than duplicating business rules in screens.
- **Data:** Implement repository contracts in the existing data layer. Keep wire DTOs and API mapping at the data boundary; do not expose transport models to UI. Preserve the current demo/live source selection and error semantics.
- **Use cases:** Add a use case when it represents a reusable business operation or meaningful boundary; do not create one-line wrappers solely for ceremony.
- **UI/ViewModel:** ViewModels coordinate use cases/repositories and expose immutable `StateFlow` UI state plus explicit one-shot events where established. Composables render state and emit intent through callbacks.
- **DI:** Bind implementations through the existing Hilt modules. Avoid parallel interfaces, duplicate bindings, service locators, and global mutable state.

## SawtBridge-specific decisions

- Cargo (`Shipment`/`ShipmentStatus`) and winch (`WinchRequest`/`WinchStatus`) have separate repositories and lifecycle rules. Preserve that boundary even when UI routes or map components are shared.
- Use Preferences DataStore for existing local preferences; do not introduce Room or treat the current in-memory demo repository as durable production storage.
- Use existing osmdroid/OSM map infrastructure; do not add a different map SDK without an explicit decision.
- Preserve Navigation Compose string routes and the existing customer/driver NavHosts.
- Surface failures in typed/domain results and localized UI state. Never return fabricated success, silently convert failures to empty data, or substitute demo identities in production flows.

Before adding a layer, inspect adjacent code for the canonical local pattern. Keep changes minimal and test rules at the lowest meaningful layer. See `sawtbridge-trip-workflows` for required end-to-end state transitions.
