# Don't obfuscate code
-dontobfuscate

# Our code
-keep class in.oneplay.binding.input.evdev.* {*;}

# Moonlight common
-keep class in.oneplay.nvstream.jni.* {*;}
-keep class * { @androidx.annotation.FontRes *; }


# Okio
-keep class sun.misc.Unsafe {*;}
-dontwarn java.nio.file.*
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn okio.**

# BouncyCastle
-keep class org.bouncycastle.** {*;}
-dontwarn javax.naming.**

# jMDNS
-dontwarn javax.jmdns.impl.DNSCache
-dontwarn org.slf4j.**

-keepattributes SourceFile,LineNumberTable        # Keep file names and line numbers.
-keep public class * extends java.lang.Exception  # Optional: Keep custom exceptions.

-keepclassmembers class * extends in.oneplay.ui.keyboard.layouts.KeyboardLayout {
    public protected <init>(...);
}

-keep class in.oneplay.sdk.** { *; }
-dontwarn java.lang.invoke.StringConcatFactory

# Gson
-keep class in.oneplay.sdk.SessionRequest
-keep class in.oneplay.sdk.ResponseActiveSession
-keep class in.oneplay.sdk.Data
-keep class in.oneplay.sdk.Queue

#-keep class com.newrelic.** { *; }#
#-keep class io.invertase.** { *; }
#-keep class com.newrelic.agent.android.api.v2.** { *; }

-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.internal.platform.**

