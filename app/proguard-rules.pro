-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,Exceptions

-keep class com.imnotndesh.truehub.data.models.** { *; }
-keep class com.imnotndesh.truehub.data.api.** { *; }

-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

-keep class com.imnotndesh.truehub.data.helpers.EncryptedPrefs { *; }

-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-dontwarn org.commonmark.**
