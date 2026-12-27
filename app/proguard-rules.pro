# R8 Full Mode Keep Rules for SmokeCurve

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.smokecurve.**$$serializer { *; }
-keepclassmembers class com.northfield.smokecurve.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.smokecurve.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.** { *; }
-dontwarn org.apache.commons.logging.**

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keep class com.google.firebase.** { *; }
-keepclassmembers class com.northfield.smokecurve.data.remote.** { *; }

# Jetpack Glance AppWidget
-keep class com.northfield.smokecurve.widget.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver
