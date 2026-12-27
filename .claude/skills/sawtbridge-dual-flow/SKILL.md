---
name: sawtbridge-dual-flow
description: Keeps SawtBridge cargo shipment and standalone express winch creation, dispatch, tracking, and completion flows distinct. Use when changing shared trip UI or either role's trip lifecycle.
---

# SawtBridge dual-flow rules

SawtBridge has two independent workflows. Share presentation components only when they are genuinely domain-neutral; keep request models, repositories, statuses, bids, authorization, cancellation, and receipts type-correct and separate. The canonical detailed journey is in `sawtbridge-trip-workflows`.

| Concern | Cargo shipment | Express winch |
| --- | --- | --- |
| Model/status | `Shipment` / `ShipmentStatus` | `WinchRequest` / `WinchStatus` |
| Request | `shipments/create`; three-step cargo/vehicle/route/budget form | `winch/request`; pickup required, optional dropoff, no type sub-picker |
| Driver discovery | `driver/available`, cargo in `PENDING_BIDS` | `driver/available`, repository filters by `driverId` and `vehicleType == WINCH` |
| Bid approval | Customer reviews cargo bids and accepts one atomically | Custom positive EGP bid remains `PENDING`; customer explicitly approves |
| Active lifecycle | `ACCEPTED` -> `EN_ROUTE_TO_PICKUP` -> `ARRIVED_AT_PICKUP` -> `LOADING` -> `IN_TRANSIT` -> `COMPLETED` | `ACCEPTED` -> `IN_TRANSIT` -> `COMPLETED` |
| Receipt | shipment id and actual shipment price | request id and actual `WinchRequest.finalPrice`; never require `shipmentId` |

Never reuse `CreateShipmentScreen` or cargo statuses for winch. Keep winch's `PENDING_BIDS` and `CANCELLED` states explicit; cancellation is allowed before transit but blocked at `IN_TRANSIT`/`COMPLETED`. Decline visibility persists per `(requestId, driverId)`. A missing session or failed write is an error, not a demo identity or fake success.

Guard transitions by actor and current state at the repository/domain boundary, make multi-record bid acceptance atomic, and keep UI states recoverable. Preserve safe Back behavior and pop receipt/directions routes appropriately. Test both workflows separately, including role-specific visibility, stale actions, failures, terminal screens, and localized prices.
