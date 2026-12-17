# Build setup (verified December 2026)

```kotlin
// build.gradle.kts (root). AGP 9 compiles Kotlin itself: no org.jetbrains.kotlin.android plugin.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}

// app/build.gradle.kts
android {
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26; targetSdk = 37 }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.graphics:graphics-shapes:1.1.0")
    // A ViewModel-held state, as in architecture.md:
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
}
```

Gradle 9.9.4. JDK 17 or newer.

## Font
`theme/` uses Plus Jakarta Sans, a variable font in `res/font/plus_jakarta_sans.ttf` (SIL Open Font License 1.1, github.com/tokotype/PlusJakartaSans; ship the licence text with the app). `Theme.kt` imports `<package>.R`: if the app namespace differs from the base package, correct that import.

For an existing project that cannot move to compileSdk 37, do not upgrade the toolchain silently: tell the user that material3 1.5.0 requires it and let them choose.

## Theme and window
`MaterialGlassTheme(dark, dynamic)` is a `MaterialExpressiveTheme`; `dynamic` takes Material You colours on Android 12+. Give the activity theme a `windowBackground` equal to the scheme's background (and in `values-night`), and an adaptive launcher icon, or the splash screen shows another colour and a bare square.

## Release build
Turn on R8 (`isMinifyEnabled = true`) and judge motion only there.
