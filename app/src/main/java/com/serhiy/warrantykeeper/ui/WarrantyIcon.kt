package com.serhiy.warrantykeeper.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TabletAndroid
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Icons selectable for an item. The [key] is what is stored in the database and in CSV,
 * so never rename a key once released.
 */
enum class WarrantyIcon(val key: String, val label: String, val vector: ImageVector) {
    DEFAULT("DEFAULT", "Default", Icons.Outlined.Inventory2),
    PHONE("PHONE", "Smartphone", Icons.Outlined.Smartphone),
    APPLIANCE("APPLIANCE", "Appliance", Icons.Outlined.Kitchen),
    ELECTRONICS("ELECTRONICS", "Electronics", Icons.Outlined.Devices),
    TABLET("TABLET", "Tablet", Icons.Outlined.TabletAndroid),
    LAPTOP("LAPTOP", "Laptop", Icons.Outlined.Laptop),
    TV("TV", "TV", Icons.Outlined.Tv),
    HEADPHONES("HEADPHONES", "Audio", Icons.Outlined.Headphones),
    WATCH("WATCH", "Watch", Icons.Outlined.Watch),
    CAMERA("CAMERA", "Camera", Icons.Outlined.CameraAlt),
    GAMING("GAMING", "Gaming", Icons.Outlined.SportsEsports),
    LAUNDRY("LAUNDRY", "Laundry", Icons.Outlined.LocalLaundryService),
    CLEANING("CLEANING", "Cleaning", Icons.Outlined.CleaningServices),
    TOOLS("TOOLS", "Tools", Icons.Outlined.Build),
    FURNITURE("FURNITURE", "Furniture", Icons.Outlined.Chair),
    BIKE("BIKE", "Bike", Icons.Outlined.DirectionsBike);

    companion object {
        fun fromKey(key: String?): WarrantyIcon =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: DEFAULT
    }
}
