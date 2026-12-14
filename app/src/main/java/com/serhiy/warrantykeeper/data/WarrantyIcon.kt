package com.serhiy.warrantykeeper.data

/**
 * Item categories shown as list icons. The [key] is stored in the database and in CSV files,
 * so never rename a key once released. The Compose vector for each entry lives in the UI layer.
 */
enum class WarrantyIcon(val key: String, val label: String) {
    DEFAULT("DEFAULT", "Default"),
    PHONE("PHONE", "Smartphone"),
    APPLIANCE("APPLIANCE", "Appliance"),
    ELECTRONICS("ELECTRONICS", "Electronics"),
    TABLET("TABLET", "Tablet"),
    LAPTOP("LAPTOP", "Laptop"),
    TV("TV", "TV"),
    HEADPHONES("HEADPHONES", "Audio"),
    WATCH("WATCH", "Watch"),
    CAMERA("CAMERA", "Camera"),
    GAMING("GAMING", "Gaming"),
    LAUNDRY("LAUNDRY", "Laundry"),
    CLEANING("CLEANING", "Cleaning"),
    TOOLS("TOOLS", "Tools"),
    FURNITURE("FURNITURE", "Furniture"),
    BIKE("BIKE", "Bike");

    companion object {
        fun fromKey(key: String?): WarrantyIcon =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: DEFAULT
    }
}
