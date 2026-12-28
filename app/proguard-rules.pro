# ProGuard rules for AL TV Launcher
# Optimize for size and speed on low-RAM TV boxes.

# Keep Android ViewBinding
-keep class androidx.viewbinding.** { *; }

# Keep Activities and Services
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Keep native method names
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep R class
-keep class com.altvlauncher.R { *; }
-keep class com.altvlauncher.R$* { *; }

# Keep Media3 ExoPlayer
-keep class androidx.media3.** { *; }

# Keep Room entities
-keep class com.altvlauncher.data.database.entity.** { *; }

# Remove Log calls in release
-assumenosideeffects class android.util.Log {
    int v(java.lang.String, java.lang.String);
    int d(java.lang.String, java.lang.String);
    int i(java.lang.String, java.lang.String);
    int w(java.lang.String, java.lang.String);
    int e(java.lang.String, java.lang.String);
}