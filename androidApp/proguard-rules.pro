# Add project specific ProGuard rules here.

-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep class com.team.emergencydirection.domain.model.** { *; }
-keep class com.team.emergencydirection.model.** { *; }

# MapLibre & Play Services Location
-keep class org.maplibre.android.** { *; }
-dontwarn org.maplibre.android.**
-keep class com.google.android.gms.location.** { *; }

# Ktor & Coroutines
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**
