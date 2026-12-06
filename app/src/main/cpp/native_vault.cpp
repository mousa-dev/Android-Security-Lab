#include <jni.h>
#include <cstdint>
#include <cstddef>
#include <cstring>

namespace {

// Prevent compiler from optimizing away memory zeroing
void secure_zero(volatile uint8_t* ptr, size_t len) {
    while (len--) {
        *ptr++ = 0;
    }
}

// Constant-time comparison to avoid timing side-channels
bool constant_time_equals(const uint8_t* a, const uint8_t* b, size_t len) {
    uint8_t diff = 0;
    for (size_t i = 0; i < len; ++i) {
        diff |= static_cast<uint8_t>(a[i] ^ b[i]);
    }
    return diff == 0;
}

// ✅ STAGE 2 (Session 2): Split-XOR masked byte chunks + `volatile` masks!
// CRITICAL C++ SECURITY LESSON: Using `constexpr` masks lets Clang -O2 constant-fold
// the XOR at compile time and leak the plaintext straight into `.rodata`!
// Marking the masks `volatile` forces runtime decoding so `strings libsecurity_vault.so` shows 0 hits.
static const uint8_t VAULT_P1[] = { 0x1B, 0x34, 0x3E, 0x28, 0x35, 0x33, 0x3E, 0x09 };
static const uint8_t VAULT_P2[] = { 0x59, 0x5F, 0x70, 0x5D, 0x5E, 0x0E, 0x0C, 0x0E, 0x0A };
static volatile uint8_t VAULT_M1 = 0x5A;
static volatile uint8_t VAULT_M2 = 0x3C;

// Demo Offline Pre-packaged `assets/` SQLCipher DB Passphrase (split & XOR-masked)
// Note: For maximum security when online-first is possible, fetch key from Backend after
// Play Integrity verification and `PRAGMA rekey` to a random per-device Android Keystore key!
static const uint8_t ASSET_DB_P1[] = { 0x32, 0x00, 0x00, 0x16, 0x07, 0x37, 0x11, 0x50, 0x3C, 0x15 };
static const uint8_t ASSET_DB_P2[] = { 0x4F, 0x45, 0x40, 0x47, 0x4C, 0x1B, 0x19, 0x1B, 0x1F, 0x08 };
static volatile uint8_t ASSET_DB_M1 = 0x73;
static volatile uint8_t ASSET_DB_M2 = 0x29;

} // namespace

extern "C" JNIEXPORT jboolean JNICALL
Java_com_mahmoud_securitylab_security_NativeSecretVault_verifyVaultCodeNative(
    JNIEnv* env,
    jobject /* thiz */,
    jbyteArray inputBytes
) {
    if (inputBytes == nullptr) return JNI_FALSE;

    constexpr size_t p1Len = sizeof(VAULT_P1);
    constexpr size_t p2Len = sizeof(VAULT_P2);
    constexpr size_t expectedLen = p1Len + p2Len;

    const jsize inputLen = env->GetArrayLength(inputBytes);
    if (static_cast<size_t>(inputLen) != expectedLen) {
        return JNI_FALSE;
    }

    jbyte* rawInput = env->GetByteArrayElements(inputBytes, nullptr);
    if (rawInput == nullptr) return JNI_FALSE;

    uint8_t expected[expectedLen];
    for (size_t i = 0; i < p1Len; ++i) expected[i] = VAULT_P1[i] ^ VAULT_M1;
    for (size_t i = 0; i < p2Len; ++i) expected[p1Len + i] = VAULT_P2[i] ^ VAULT_M2;

    const bool matched = constant_time_equals(
        reinterpret_cast<const uint8_t*>(rawInput),
        expected,
        expectedLen
    );

    // Wipe stack buffer immediately before returning
    secure_zero(expected, expectedLen);
    env->ReleaseByteArrayElements(inputBytes, rawInput, JNI_ABORT);

    return matched ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_mahmoud_securitylab_security_NativeSecretVault_getOfflineAssetsDbPassphraseNative(
    JNIEnv* env,
    jobject /* thiz */
) {
    constexpr size_t p1Len = sizeof(ASSET_DB_P1);
    constexpr size_t p2Len = sizeof(ASSET_DB_P2);
    constexpr size_t totalLen = p1Len + p2Len;

    uint8_t buffer[totalLen];
    for (size_t i = 0; i < p1Len; ++i) buffer[i] = ASSET_DB_P1[i] ^ ASSET_DB_M1;
    for (size_t i = 0; i < p2Len; ++i) buffer[p1Len + i] = ASSET_DB_P2[i] ^ ASSET_DB_M2;

    // Return a mutable jbyteArray (NEVER an immutable Java String!) so Kotlin can fill(0) after use
    jbyteArray result = env->NewByteArray(static_cast<jsize>(totalLen));
    if (result != nullptr) {
        env->SetByteArrayRegion(result, 0, static_cast<jsize>(totalLen), reinterpret_cast<const jbyte*>(buffer));
    }

    secure_zero(buffer, totalLen);
    return result;
}
