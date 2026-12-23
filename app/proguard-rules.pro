# © 2026 Dujani. Protección/ofuscación de la compilación release.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.dujani.fenxi.** { *; }
-keep class org.apache.tvm.** { *; }
-dontwarn org.apache.tvm.**
