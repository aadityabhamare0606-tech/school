# Proguard rules for Shikhar Scholarship App
# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags from
# the Android Gradle Plugin and never overwrite them.

# Keep our data classes
-keep class com.shikhar.scholarship.data.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep names for reflection
-keepnames class com.shikhar.scholarship.** { *; }
