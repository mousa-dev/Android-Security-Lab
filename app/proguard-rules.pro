# ==============================================================================
# ✅ STAGE 1 HARDENING (Session 1) — Clean R8 Full Mode Rules
# ==============================================================================

# 1. Flatten obfuscated package hierarchy into a single package ('o')
#    Hides internal architecture (e.g., com.mahmoud.securitylab.security.*) in JADX!
-repackageclasses 'o'
-allowaccessmodification

# 2. Hide original Kotlin/Java filenames in stack traces & JADX ("compiled from: SecretValidator.kt")
#    Crashlytics still restores real filenames & lines using app/build/outputs/mapping/release/mapping.txt!
-renamesourcefileattribute SourceFile

# 3. Strip ALL android.util.Log verbose/debug/info calls from Release DEX bytecode!
#    Verify in Stage 1: VAULT_DEBUG and AUTH_DEBUG disappear completely in Release Logcat & JADX!
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# 4. Keep rules stay SURGICAL (NEVER use `-keep class com.mahmoud.securitylab.** { *; }`!)
#    Note: Room, Compose, and OkHttp ship their own consumer-rules.pro automatically.

# 5. Surgical -dontwarn for optional non-Android JVM TLS providers referenced by OkHttp 4.10
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# 6. ✅ STAGE 2 (Session 2): Surgical JNI keep rule ONLY for the NativeSecretVault bridge
#    Required so ART can bind Kotlin `external fun` to C++ `Java_com_mahmoud_...` in libsecurity_vault.so
-keep class com.mahmoud.securitylab.security.NativeSecretVault {
    native <methods>;
}
