---
name: sawtbridge-trip-workflows
description: Code-accurate reference for SawtBridge cargo shipment and standalone express winch journeys, including routes, status transitions, guards, receipts, and ratings. Use when implementing, debugging, or reviewing either trip workflow; keep the two domain models and lifecycle rules separate.
---

# SawtBridge trip workflows

Use this skill when changing trip creation, bidding, dispatch, tracking, completion, receipts, or ratings. Treat the route and status names below as the workflow contract; confirm the relevant navigation host, model, repository, ViewModel, and screen before changing code. Do not infer success from a button tap: state changes must come from successful repository operations. Preserve localized strings, snackbar errors, existing form state, and navigation stack behavior.

**Domain boundary:** cargo uses `Shipment` / `ShipmentStatus`; express winch uses `WinchRequest` / `WinchStatus`. Winch is not a cargo subtype. Never send a winch request through `CreateShipmentScreen`, cargo bids, or cargo status transitions.

## Workflow A — Cargo truck shipment

Six active steps, followed by terminal completion or cancellation/failure.

### 1. Request — Customer

- **Route:** `customer/home` -> tap **Post cargo load** -> `shipments/create`.
- **State:** The three-step wizard retains its step with `rememberSaveable`; collect cargo and vehicle type (`VehicleTypePicker(includeWinch = false)`), pickup/dropoff through `location-picker/pickup` and `location-picker/dropoff`, then budget, urgency, and notes. Validate required values before submission. A valid create publishes a `Shipment` in `PENDING_BIDS`.
- **Failure/edge:** Show the `@StringRes` error in the snackbar. Keep entered values and wizard step; do not navigate as if created or synthesize a shipment.

### 2. Discover and bid — Driver

- **Route:** `driver/available` -> a `PENDING_BIDS` cargo load -> `shipments/{shipmentId}`.
- **State:** A valid bid has `amount > 0`, may include a note, and is stored as `PENDING`. Enforce at most one active bid for a given driver and shipment.
- **Guard/edge:** Production bid authorization requires a verified driver with an active subscription. Browsing available loads remains allowed when bidding is not allowed. Surface bid errors; don't report a bid as placed unless persistence succeeds.

### 3. Review and accept — Customer

- **Route:** `customer/shipments` -> `shipments/{shipmentId}`. The `ACTIVE` filter includes shipments in `PENDING_BIDS` so customers can review open offers.
- **State:** Compare `BidCard`s, lowest-price badge, and `DriverBadgeChip`; keep the layout safe in English and Arabic. Customer may reject a bid only after confirmation, or accept one bid. Acceptance is atomic: chosen bid `ACCEPTED`; every competing `PENDING` bid `REJECTED` or `CLOSED`; shipment `ACCEPTED`; set `assignedDriverId` and `finalPrice`. Then navigate to `shipments/{shipmentId}/tracking`.
- **Guard/edge:** Prevent multiple accepted bids and partial updates. On failure remain on the review flow and show a recoverable error.

### 4. Execute trip — Driver

- **Route:** `driver/my-shipments` -> `shipments/{shipmentId}/directions` (or `tracking`). Normalize legacy `ASSIGNED` as `ACCEPTED` and `PICKUP_SCHEDULED` as `EN_ROUTE_TO_PICKUP` when presenting or advancing the current trip.
- **Transitions and actions:**
  1. `ACCEPTED` -> **Start navigation** -> `EN_ROUTE_TO_PICKUP`; route leg `TO_PICKUP`, send trip-started notification.
  2. `EN_ROUTE_TO_PICKUP` -> arrive at pickup -> `ARRIVED_AT_PICKUP`; send arrival alert.
  3. `ARRIVED_AT_PICKUP` -> **Start loading** -> `LOADING`.
  4. `LOADING` -> **Start transit** -> `IN_TRANSIT`; route leg changes to `TO_DROPOFF`.
  5. `IN_TRANSIT` -> arrive at dropoff -> **End trip** -> `COMPLETED`; navigate to `shipments/{shipmentId}/receipt`, removing the directions route with `popUpTo`.
- **Guard/edge:** Only the assigned driver can advance. Rethrow `CancellationException`. Arrival-gated actions must show a clear error and retry path on failure. Never strand a `PICKUP_SCHEDULED` trip without an available action.

### 5. Live tracking — Customer

- **Route:** `shipments/{shipmentId}/tracking`.
- **State/UI:** Show pickup, dropoff, and driver pins; the Midnight Nile dark map filter and theme-aware route polyline; a driver card using real driver data when available, with a call action that opens the dialer; and a six-step vertical timeline. Show the simulated/demo badge only when `BuildConfig.USE_DEMO_DATA == true`.
- **Deep-link edge:** A notification cold start must dismiss splash cleanly, never deadlock `driverInitialDataReady`, and leave safe Back navigation. Handle absent driver/location data without fabricating real tracking details.

### 6. Complete, receipt, and rating

- **Driver receipt:** `shipments/{shipmentId}/receipt` uses the minimal `TripReceiptScreen`, shows the real final EGP price with Western digits `0-9`, and **Done** returns to `driver/my-shipments` using `popUpTo(..., inclusive = true)` so Back cannot reopen the receipt.
- **Customer receipt/rating:** On `COMPLETED`, show the receipt with EGP price in Western digits and **Done**. From `shipments/{shipmentId}`, offer optional `RateDriverSheet`: 1–5 amber stars, stable enum tag IDs, one submission per trip, and a visible retry on submission failure.
- **Terminal edge:** `CANCELLED` and `FAILED` appear under the `CANCELLED` filter with an explanatory banner and no dead-end actions.

## Workflow B — Standalone express winch

Three active statuses: `ACCEPTED` -> `IN_TRANSIT` -> `COMPLETED`. `CANCELLED` is terminal. Do not use cargo lifecycle states or cargo creation UI.

### 1. Request — Customer

- **Entry/route:** `customer/home` -> tap only the dedicated 48dp Winch TopAppBar icon (`ic_winch_topbar`) -> `winch/request`. Do not add a Winch card to the home body.
- **Input/state:** Pickup is required; dropoff is optional via `winch/location/pickup` and `winch/location/dropoff`. There is no winch-type sub-picker: the request has the single `VehicleType.WINCH`, labeled `Winch` / `ونش`.
- **Success/failure:** Create a `WinchRequest` in `PENDING_BIDS`, then navigate to `winch/{requestId}/tracking`. On error, show a snackbar and stay on the populated form. Never use a fallback identity such as `cust-demo` to turn a missing session into a fake successful request.

### 2. Repository-filtered dispatch and explicit approval

- **Driver discovery:** `driver/available` observes `WinchRepository.observePendingRequestsForDriver(driverId, vehicleType)`. Only a driver whose `vehicleType == VehicleType.WINCH` receives requests; `VehicleTypePicker(includeWinch = true)` must make Winch selectable during driver registration. Keep this filtering at the repository boundary, not just in card rendering.
- **Decline:** Driver may decline; persist the `(requestId, driverId)` pair so that request remains hidden for that driver after refresh/re-entry.
- **Place bid:** Driver opens a dialog/sheet to enter a custom EGP amount greater than zero. Create a `WinchBid` in `PENDING`. Never hardcode `450 EGP` and never auto-accept a winch bid.
- **Customer approval:** While the request is `PENDING_BIDS`, `winch/{requestId}/tracking` lists incoming bids with Western-digit EGP amounts and explicit **Approve** / **Reject** actions. Approval atomically sets the chosen bid `ACCEPTED`, closes/rejects competing bids, sets request `ACCEPTED`, `assignedDriverId`, and `finalPrice`. No bid is accepted merely because it was submitted.
- **Cancellation:** Customer can cancel in `PENDING_BIDS` or `ACCEPTED`, after confirmation. Block cancellation once `IN_TRANSIT` or `COMPLETED`; expose a clear error/state if a stale screen attempts it.

### 3. Execute and live track

- **`ACCEPTED`:** Driver sees the job in the scrollable winch section of `driver/my-shipments`, opens `winch/{requestId}/tracking` (or winch directions), then taps **Start Trip** -> `IN_TRANSIT`.
- **`IN_TRANSIT`:** Customer sees the live map, driver marker, and three-status indicator `ACCEPTED -> IN_TRANSIT -> COMPLETED`. Driver taps **Complete Trip** -> `COMPLETED`.
- **`CANCELLED`:** Both Customer and Driver screens show a clear cancelled-state banner and an exit **Back** / **Done** action. Do not show active-trip actions.

### Receipt — Both roles

- **Route/data:** `winch/{requestId}/receipt` shows the minimal `TripReceiptScreen` backed by the `WinchRequest` and `TripReceiptViewModel` reading `requestId`. It must not require `shipmentId` or crash when that argument is absent.
- **Price/navigation:** Display the real `WinchRequest.finalPrice` in EGP with Western digits `0-9`; do not pass a fixed demo price or substitute a cargo budget. **Done** uses `popUpTo(..., inclusive = true)` so Back cannot return to the receipt.

## Quick invariant checklist

Use this as a pass/fail check when changing either workflow:

1. [ ] Cargo has all six active steps: request, bid, customer review/accept, driver execution, customer tracking, and receipt/rating.
2. [ ] Winch stays on its three active statuses (`ACCEPTED`, `IN_TRANSIT`, `COMPLETED`) plus terminal `CANCELLED`, separate from cargo statuses.
3. [ ] Winch request is reachable only from the dedicated Winch TopAppBar icon; no home-body Winch card.
4. [ ] Winch has one type, `VehicleType.WINCH`; no request-time winch-type sub-picker.
5. [ ] Winch dispatch filters at repository level by `driverId` and `vehicleType`; non-Winch drivers do not receive requests.
6. [ ] Declines persist by `(requestId, driverId)` and keep that request hidden for that driver.
7. [ ] Winch bids use a validated custom EGP amount and require explicit customer approval; no fixed-price or auto-accept path.
8. [ ] Winch cancellation is allowed only in `PENDING_BIDS` / `ACCEPTED`, with confirmation, and blocked in `IN_TRANSIT` / `COMPLETED`.
9. [ ] Both-role winch receipt reads `requestId`, uses real `finalPrice`, and cannot crash on missing `shipmentId`.
10. [ ] Money uses Western digits `0-9`; UI remains safe and equivalent in EN/AR.

**Implementation note:** Treat this document as the required behavior, not proof that each path is already implemented. Check the current repository and tests before claiming behavior exists; in particular, do not preserve placeholder/demo fallbacks that violate these invariants.
