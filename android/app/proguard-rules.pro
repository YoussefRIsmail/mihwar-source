# Mihwar (مِحْوَر) — ProGuard / R8 Keep Rules
# Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.

# Keep Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, Signature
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

# Keep Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.firebase.**
