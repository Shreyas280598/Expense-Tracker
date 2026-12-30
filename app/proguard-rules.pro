# Project-specific R8 / ProGuard rules for Expense Tracker.
# Appended to Android SDK proguard-android-optimize.txt.
#
# Note: Hilt, Room, DataStore, Jetpack Compose, Navigation Compose, Lifecycle,
# Coroutines, and core-splashscreen all ship their own consumer R8 rules
# automatically. Do NOT add broad `-keep class ...** { *; }` rules for them,
# as doing so disables shrinking and obfuscation.

# Retain line numbers for deobfuscated Google Play Console crash stack traces
# (paired with app/build/outputs/mapping/release/mapping.txt) while hiding local
# source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room TypeConverters (Converters.kt) and DataStore Preferences serialize domain
# enums by name (Enum.name / Enum.valueOf). Keep the standard enum lookup methods
# so persisted enum values remain stable under full R8 mode.
-keepclassmembers,allowoptimization enum com.three.tech.expencetracker.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Remove noisy verbose/debug logs in release builds (if any are added later).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
