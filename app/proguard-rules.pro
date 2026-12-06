# Add project specific ProGuard / R8 rules here.
# R8 shrinking and obfuscation are enabled for release builds;
# skip heavy multi-pass bytecode optimization so release bundling finishes well within gateway timeouts.
-dontoptimize

# Preserve stack trace line numbers while hiding original source filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations, generics signatures, and inner class metadata needed by Compose & Room
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep Room Database entry points & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# Keep custom AppWidgetProvider callbacks referenced by Launcher
-keepclassmembers class * extends android.appwidget.AppWidgetProvider {
    public *;
}

# Keep methods invoked via RemoteViews reflection if any
-keepclassmembers class * {
    @androidx.annotation.Keep <methods>;
}

# Silence benign warnings for compile-only annotations and optional JVM TLS providers in OkHttp
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
