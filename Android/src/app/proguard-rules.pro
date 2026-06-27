# --- Kotlin metadata & reflection ---
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, Exceptions
-keepclassmembers class kotlin.Metadata { *; }
-dontwarn kotlin.**

# --- Moshi (reflective JSON adapters used by IntentHandler & others) ---
-keep,allowobfuscation,allowshrinking @com.squareup.moshi.JsonClass class *
-keep class com.squareup.moshi.** { *; }
-keep class **JsonAdapter { *; }
-keepclassmembers @com.squareup.moshi.JsonClass class * {
    <init>(...);
    <fields>;
}
-keep class com.google.ai.edge.gallery.customtasks.agentchat.** { *; }
-keep class com.google.ai.edge.gallery.data.** { *; }

# --- kotlinx.serialization ---
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keep,includedescriptorclasses class com.google.ai.edge.gallery.**$$serializer { *; }
-keepclassmembers class com.google.ai.edge.gallery.** {
    *** Companion;
}
-keepclasseswithmembers class com.google.ai.edge.gallery.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Hilt / Dagger ---
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel
-keep,allowobfuscation @dagger.hilt.android.lifecycle.HiltViewModel class *
-keep class javax.inject.** { *; }

# --- Compose / AndroidX (mostly handled by AGP, but be safe) ---
-dontwarn androidx.**

# --- LiteRT-LM JNI ---
-keep class com.google.ai.edge.litertlm.** { *; }
-keep class org.tensorflow.lite.** { *; }
-keepclasseswithmembernames class * { native <methods>; }

# --- Firebase / Play Services ---
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# --- Protobuf javalite ---
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite {
    <fields>;
}

# --- AppAuth (HuggingFace OAuth) ---
-keep class net.openid.appauth.** { *; }

# --- OkHttp ---
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**

# --- Generic: keep enum values() / valueOf() (Moshi & many libs use them) ---
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# --- Keep R8 from stripping classes referenced via reflection in WorkManager ---
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
