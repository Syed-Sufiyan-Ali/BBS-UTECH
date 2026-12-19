# Project-specific R8 / ProGuard rules for BBSUTSD Campus

# Preserve line numbers for clean crash stack traces without leaking local filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# CRITICAL: Preserve WebView JavaScript bridge methods used by the interactive campus map
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.example.ui.screens.CampusBoundaryBridge { *; }

# Keep domain models & Compose testability identifiers clean
-keep class com.example.data.model.** { *; }

# Firebase AI Logic & App Check safety
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * extends com.google.firebase.appcheck.AppCheckProviderFactory { *; }

# Keep Google Play Services Location callbacks
-keepclassmembers class com.google.android.gms.location.** { *; }
