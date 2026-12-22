# Sawt Bridge Cargo Shipment — Handoff & Progress Report (`handle-work`)

This document summarizes all completed engineering work, architecture updates, and bug fixes so developers or agents can seamlessly continue where work stopped.

---

## 1. Completed Tasks & Features

### A. Splash Screen & System Handoff
- **`BrandSplashScreen.kt`**: Fully animated Compose splash screen with truck centered in the middle of the screen, app name below it, slogan below the app name, perspective bridge triangle with animated dashed streaks and support cables, and bottom amber progress sweep bar.
- **`MainActivity.kt`**: Installed Android 12+ SplashScreen API (`installSplashScreen()`), disabled system splash lingering (`setKeepOnScreenCondition { false }`), and smoothly transitioned into the Compose animation (`2200ms` auto-dismiss).
- **`themes.xml` & `values-night/themes.xml`**: Configured splash background colors (`#0F5E68` light / `#081414` dark) and transparent animated icons to eliminate any static system flash.

### B. Navigation & Customer UX
- **`CustomerNavHost.kt`**: Fixed bottom navigation bar tab switching between **Home** and **Shipments** using explicit `popUpTo("customer/home")` with state saving (`saveState = true`, `restoreState = true`).
- **`ShipmentsScreen.kt`**: Added top app bar back button support (`onBack`).
- **`CustomerHomeScreen.kt`**: Integrated the official `illu_home_bridge.jpg` hero illustration banner into the welcome card.

### C. Vehicle Icons & Mappings
- **`VehicleIconMapper.kt`**: Mapped all 11 `VehicleType` enum values to their corresponding `ic_vehicle_*` vector drawables (`.iconRes()`).
- Integrated vehicle icons into the create shipment dropdown and driver load cards.

### D. Location Picker & Egypt-Wide Geocoding Search (`LocationPicker.kt`, `Geocoding.kt`)
- **Overlay UI Redesign**: Redesigned `LocationPickerScreen` so the map fills the entire screen background while the search bar and suggestion results float as clean, elevated cards at the top. All touch blocking issues have been resolved; users can freely pan, zoom, and select locations on the map.
- **Comprehensive Egypt Search**: Enhanced `AndroidGeocodingService` with automatic fallback appending `, Egypt` / `، مصر` to search queries to guarantee successful location resolution across all governorates, cities, and landmarks in Egypt.

### E. Live Driver Tracking (`TrackingScreen.kt`)
- **Real-Time Driver Location**: Updated `isWaitingPickup` status logic so that as soon as the driver begins the trip (`LOADING`, `IN_TRANSIT`, or `OUT_FOR_DELIVERY`), live driver tracking coordinates (`shipment.driverCurrentLocation?.point`) immediately appear on the customer's tracking map.

### F. Typography & Design Assets (`Type.kt`)
- **Tabular Numerals**: Configured comprehensive Material 3 typography scaling with tabular figures (`fontFeatureSettings = "tnum"`) for crisp numeric alignments in pricing, weights, and distances.
- **Drawables Pack**: Fully integrated all UI illustrations (`illu_home_bridge`, `illu_empty_shipments`, `illu_empty_bids`), vector route pins (`ic_pin_pickup`, `ic_pin_dropoff`), and vehicle icons.

---

## 2. Technical Stack & Versions
- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM + Clean Architecture principles (Hilt dependency injection, Coroutines / Flow)
- **Maps**: osmdroid
- **Min SDK**: 24 | **Target/Compile SDK**: 34/35+
