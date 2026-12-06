# Add project specific ProGuard / R8 rules here.
# R8 full mode obfuscation and optimization are enabled for release builds.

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

# Silence benign warnings for compile-only annotations in third-party SDKs
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
