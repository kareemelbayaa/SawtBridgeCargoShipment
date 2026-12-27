package com.tajalhowah.myapplication.ui.components

import androidx.annotation.DrawableRes
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.VehicleType

@DrawableRes
fun VehicleType.iconRes(): Int = when (this) {
    VehicleType.WINCH -> R.drawable.ic_vehicle_flatbed
    VehicleType.PICKUP -> R.drawable.ic_vehicle_pickup
    VehicleType.VAN -> R.drawable.ic_vehicle_van
    VehicleType.BOX_TRUCK -> R.drawable.ic_vehicle_box_truck
    VehicleType.FLATBED -> R.drawable.ic_vehicle_flatbed
    VehicleType.HEAVY_TRUCK -> R.drawable.ic_vehicle_heavy_truck
    VehicleType.TRAILER -> R.drawable.ic_vehicle_trailer
    VehicleType.LOWBED -> R.drawable.ic_vehicle_lowbed
    VehicleType.TANKER -> R.drawable.ic_vehicle_tanker
    VehicleType.CONTAINER_TRUCK -> R.drawable.ic_vehicle_container
    VehicleType.CRANE_TRUCK -> R.drawable.ic_vehicle_crane_truck
    VehicleType.OTHER -> R.drawable.ic_vehicle_other
}
