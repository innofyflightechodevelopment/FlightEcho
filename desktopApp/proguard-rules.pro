-ignorewarnings
-dontshrink
-dontobfuscate

# MaterializeKMP and Compose Graphics ProGuard rules
-dontwarn com.tarifchakder.materializekmp.**
-dontwarn androidx.compose.ui.graphics.**
-dontwarn org.jetbrains.skia.**
-dontwarn org.freedesktop.dbus.**
-dontwarn com.sun.jna.**

-keep class com.tarifchakder.materializekmp.** { *; }
-keep class com.innofy.flightecho.** { *; }
-keep class org.koin.** { *; }
-keep class kotlinx.serialization.** { *; }
-keep class dev.nucleusframework.** { *; }
