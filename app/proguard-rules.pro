# Proguard rules for SIM Switcher

# Keep all classes in our package
-keep class com.edf.simswitcher.** { *; }

# Keep Kotlin metadata
-keepclassmembers class **$WhenMappings {
    <fields>;
}

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializable implementations
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep AndroidX
-keep class androidx.** { *; }
-dontwarn androidx.**

# Keep widget classes
-keep class * extends android.appwidget.AppWidgetProvider
-keep class * extends android.accessibilityservice.AccessibilityService
-keep class * extends android.app.IntentService
-keep class * extends android.content.BroadcastReceiver

# Don't warn about missing classes
-dontwarn java.lang.invoke.**
-dontwarn sun.misc.Unsafe
