# Mihwar (مِحْوَر) — ProGuard / R8 Keep Rules
# Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.

# Keep Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.youssefreda.mihwar.**$$serializer { *; }
-keepclassmembers class com.youssefreda.mihwar.** {
    *** Companion;
}
-keepclasseswithmembers class com.youssefreda.mihwar.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room Entities & Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep BroadcastReceivers
-keep public class com.youssefreda.mihwar.notifications.** extends android.content.BroadcastReceiver
