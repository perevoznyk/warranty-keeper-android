# Warranty keeper
Kotlin + Jetpack Compose (Material 3) + Room. Package: `com.serhiy.warrantykeeper`.

Toolchain: Android Gradle Plugin 9.3 (built-in Kotlin), Gradle 9.5, Kotlin 2.4, KSP 2.3,
compileSdk/targetSdk 37 (Android 17), minSdk 26, JDK 17+.

Open the folder in a recent Android Studio, let it sync (install the Android 17 / API 37 SDK
platform if asked) and run. Unit tests: `./gradlew test` or run `WarrantyCsvTest` from the IDE.

CSV columns: `name,shop,purchase_date,warranty_months,reminder_days,icon`
(dates `yyyy-MM-dd`; `reminder_days` and `icon` are optional on import).
