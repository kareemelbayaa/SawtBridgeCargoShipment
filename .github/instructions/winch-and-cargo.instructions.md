---
applyTo: "app/src/main/java/**/*.kt"
---

# Cargo and winch boundaries

Cargo shipment and express winch are separate domain flows. Use `Shipment` / `ShipmentStatus` / cargo bid repositories for cargo; use `WinchRequest` / `WinchStatus` / `WinchBid` / `WinchRepository` for winch. Never route a winch request through `CreateShipmentScreen` or cargo status transitions.

- Cargo routes include `shipments/create`, `shipments/{shipmentId}`, `shipments/{shipmentId}/tracking`, `shipments/{shipmentId}/directions`, and `shipments/{shipmentId}/receipt`.
- Winch routes include `winch/request`, `winch/location/pickup`, `winch/location/dropoff`, `winch/{requestId}/tracking`, and `winch/{requestId}/receipt`.
- Preserve the lifecycle guards, bid atomicity, actor permissions, cancellation rules, error/retry behavior, and receipt data requirements in `sawtbridge-trip-workflows`.
- Winch is the single `VehicleType.WINCH`, reached from the dedicated TopAppBar entry. Dispatch filtering belongs in the repository query by driver identity and vehicle type; a UI-only filter is not authorization.
- A winch bid is a custom positive EGP bid in `PENDING`; customer approval is explicit. Never restore the fixed-price or automatic-accept placeholder.
- Keep loading/empty/error/terminal UI distinct. Do not expose active actions after cancellation/completion or silently replace missing user IDs with demo identities.
- Test transition guards and side effects at the domain/repository boundary; verify both roles' navigation after terminal states.
