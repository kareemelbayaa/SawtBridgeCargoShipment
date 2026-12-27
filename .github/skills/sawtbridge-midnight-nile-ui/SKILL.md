---
name: sawtbridge-midnight-nile-ui
description: Approved Midnight Nile Light/Dark Material 3 palette, SawtShapes, map styling, and drawable-night vehicle icon contract for SawtBridge. Use when changing themes, components, maps, or vehicle assets.
---

# Midnight Nile design system

Use these approved Option A tokens exactly. Values are six-digit RGB hex; when expressed as Compose `Color` literals, preserve the same RGB channels with the required alpha prefix. Map roles deliberately; do not leave Material 3 defaults or purple colors leaking into either theme.

## Light tokens

| Material 3 role | Hex |
| --- | --- |
| background | `#F4F8F8` |
| surface | `#FFFFFF` |
| surfaceContainerLowest | `#FFFFFF` |
| surfaceContainerLow | `#F0F5F5` |
| surfaceContainer | `#E8F0F0` |
| surfaceContainerHigh | `#DFEAE9` |
| surfaceContainerHighest | `#D5E3E2` |
| surfaceVariant | `#DCE7E5` |
| outlineVariant | `#BDD0CE` |
| primary | `#0C5E68` |
| onPrimary | `#FFFFFF` |
| primaryContainer | `#C7E8EC` |
| onPrimaryContainer | `#002024` |
| secondary | `#4A6260` |
| onSecondary | `#FFFFFF` |
| secondaryContainer | `#D6E7E5` |
| onSecondaryContainer | `#0D2523` |
| tertiary | `#B86A0A` |
| onTertiary | `#FFFFFF` |
| tertiaryContainer | `#FCE5C4` |
| onTertiaryContainer | `#3B1E00` |
| onSurface | `#101E20` |
| onSurfaceVariant | `#415350` |
| error | `#B3261E` |
| onError | `#FFFFFF` |
| errorContainer | `#FBE4E2` |
| onErrorContainer | `#410E0B` |

## Dark tokens

| Material 3 role | Hex |
| --- | --- |
| background | `#091114` |
| surface | `#101A1E` |
| surfaceContainerLowest | `#060B0D` |
| surfaceContainerLow | `#101A1E` |
| surfaceContainer | `#152227` |
| surfaceContainerHigh | `#1B2B31` |
| surfaceContainerHighest | `#22353C` |
| surfaceVariant | `#1A292F` |
| outlineVariant | `#2B4049` |
| primary | `#2CC4D2` |
| onPrimary | `#042124` |
| primaryContainer | `#0F3D44` |
| onPrimaryContainer | `#B6F0F5` |
| secondary | `#8FB1B8` |
| onSecondary | `#0C2024` |
| secondaryContainer | `#1D3138` |
| onSecondaryContainer | `#CFE6EB` |
| tertiary | `#F59E0B` |
| onTertiary | `#231400` |
| tertiaryContainer | `#3F2906` |
| onTertiaryContainer | `#FDE2B0` |
| onSurface | `#EAF2F4` |
| onSurfaceVariant | `#96ACB4` |
| error | `#F87171` |
| onError | `#3B0A0A` |
| errorContainer | `#4A1414` |
| onErrorContainer | `#FFDAD6` |

Assign the listed roles in both `lightColorScheme` and `darkColorScheme`, including every `surfaceContainer*`, both container color pairs, `surfaceVariant`, `outlineVariant`, and error containers. For any additional M3 role consumed by a component, choose a contrast-safe value derived consistently from this palette and document why; do not silently rely on a purple default.

## Shapes and map

`SawtShapes`: `small = 8.dp`, `medium = 14.dp`, `large = 16.dp`, `extraLarge = 20.dp`. Use `medium` for standard buttons; replace duplicated arbitrary button corner values with these named shapes. Keep icon/button dimensions explicit and consistent.

For offline osmdroid dark styling, use the approved dark base `#091114` for the map `ColorMatrix` treatment and theme-aware route polylines. Preserve map legibility, attribution, and distinct pickup/dropoff/driver markers; don't tint marker labels into unreadable text.

## Vehicle icon resources

Every listed light resource in `res/drawable/` must have a matching dark-mode resource with the **identical filename** in `res/drawable-night/`. Android resource selection should choose the night variant automatically; don't branch on theme in Kotlin for these assets.

Required 15 pairs:

- `ic_vehicle_box_truck.xml`
- `ic_vehicle_container.xml`
- `ic_vehicle_crane_truck.xml`
- `ic_vehicle_dump_truck.xml`
- `ic_vehicle_flatbed.xml`
- `ic_vehicle_heavy_truck.xml`
- `ic_vehicle_lowbed.xml`
- `ic_vehicle_mini_truck.xml`
- `ic_vehicle_other.xml`
- `ic_vehicle_pickup.xml`
- `ic_vehicle_reefer.xml`
- `ic_vehicle_tanker.xml`
- `ic_vehicle_trailer.xml`
- `ic_vehicle_tricycle.xml`
- `ic_vehicle_van.xml`

The separate winch-specific `ic_vehicle_winch.xml` is also required in both `drawable/` and `drawable-night/`; it does not replace one of the 15. Keep monochrome navigation icons and `ic_winch_topbar` coordinated with their light/dark asset contract. Do not delete, rename, or substitute supplied assets without approval.
