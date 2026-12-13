# ProGuard / R8 rules for Garbha Veda release builds

# Preserve Firestore data models and enums serialized via reflection
-keep class com.example.data.model.** { *; }
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

# Preserve line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
