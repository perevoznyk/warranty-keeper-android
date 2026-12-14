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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.serhiy.warrantykeeper.data.WarrantyIcon
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** On wide screens (tablets, foldables, desktop windows) content stays this wide, centered. */
val MaxContentWidth = 640.dp

fun LocalDate.formatMedium(): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

val WarrantyIcon.vector: ImageVector
    get() = when (this) {
        WarrantyIcon.DEFAULT -> Icons.Outlined.Inventory2
        WarrantyIcon.PHONE -> Icons.Outlined.Smartphone
        WarrantyIcon.APPLIANCE -> Icons.Outlined.Kitchen
        WarrantyIcon.ELECTRONICS -> Icons.Outlined.Devices
        WarrantyIcon.TABLET -> Icons.Outlined.TabletAndroid
        WarrantyIcon.LAPTOP -> Icons.Outlined.Laptop
        WarrantyIcon.TV -> Icons.Outlined.Tv
        WarrantyIcon.HEADPHONES -> Icons.Outlined.Headphones
        WarrantyIcon.WATCH -> Icons.Outlined.Watch
        WarrantyIcon.CAMERA -> Icons.Outlined.CameraAlt
        WarrantyIcon.GAMING -> Icons.Outlined.SportsEsports
        WarrantyIcon.LAUNDRY -> Icons.Outlined.LocalLaundryService
        WarrantyIcon.CLEANING -> Icons.Outlined.CleaningServices
        WarrantyIcon.TOOLS -> Icons.Outlined.Build
        WarrantyIcon.FURNITURE -> Icons.Outlined.Chair
        WarrantyIcon.BIKE -> Icons.Outlined.DirectionsBike
    }

/** Today's date that stays correct when the app is left open overnight or resumed on a later day. */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = LocalDate.now() }
    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalDateTime.now()
            val midnight = now.toLocalDate().plusDays(1).atStartOfDay()
            delay(Duration.between(now, midnight).toMillis() + 500)
            today = LocalDate.now()
        }
    }
    return today
}
