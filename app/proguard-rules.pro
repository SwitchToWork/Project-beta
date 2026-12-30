# TDLib's JNI bridge and the generated TdApi classes are reached from native code.
-keep class org.drinkless.tdlib.** { *; }
-dontwarn org.drinkless.tdlib.**
-keep class io.github.tdlibandroid.ktx.** { *; }
-dontwarn io.github.tdlibandroid.ktx.**
