# Л.Р. №7 — правила R8 для release-збірки

# Generic-типи й анотації потрібні Retrofit і Gson
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*, Exceptions

# Retrofit: інтерфейс API і suspend-функції
-keep interface com.lpnu.smartlamp.data.remote.api.** { *; }
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Gson: DTO-класи серіалізуються через рефлексію
-keep class com.lpnu.smartlamp.data.remote.dto.** { *; }
-keep class com.lpnu.smartlamp.data.settings.AlarmSettingsDto { *; }
-keep class com.lpnu.smartlamp.data.settings.ScenarioDto { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# TensorFlow Lite (JNI)
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
