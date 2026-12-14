// AGP 9 has built-in Kotlin, so the org.jetbrains.kotlin.android plugin is NOT applied.
// The Kotlin Gradle plugin version is pinned here (keep it equal to "kotlin" in
// gradle/libs.versions.toml) so the compiler matches the Compose compiler plugin.
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.10")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
