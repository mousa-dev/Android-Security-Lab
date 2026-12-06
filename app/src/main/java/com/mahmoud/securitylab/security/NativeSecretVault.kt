package com.mahmoud.securitylab.security

/**
 * ✅ STAGE 2 HARDENING (Session 2 — Offline Static Key Defense Layer):
 * JNI bridge to `libsecurity_vault.so` (C++ Split-XOR).
 *
 * Key rules demonstrated:
 *  1. Paid 3rd-party API keys NEVER go here — they belong on your Backend Proxy!
 *  2. For unavoidable 100%-offline keys (like a pre-packaged encrypted `assets/` DB password),
 *     assemble bytes inside Native C++ as a mutable ByteArray (NOT an immutable String)
 *     and ALWAYS zero the ByteArray immediately via `try / finally { fill(0) }`.
 *  3. In production, pair this with native RASP (Talsec freeRASP) and/or Dynamic Key Delivery
 *     + `PRAGMA rekey` to a per-device Android Keystore key whenever initial internet is available.
 */
object NativeSecretVault {

    init {
        System.loadLibrary("security_vault")
    }

    private external fun verifyVaultCodeNative(inputBytes: ByteArray): Boolean
    private external fun getOfflineAssetsDbPassphraseNative(): ByteArray

    fun verifyVaultCode(userInput: String): Boolean {
        val bytes = userInput.trim().toByteArray(Charsets.UTF_8)
        return try {
            verifyVaultCodeNative(bytes)
        } finally {
            bytes.fill(0)
        }
    }

    /**
     * Scoped access helper: guarantees the passphrase ByteArray is wiped from RAM
     * right after passing it to SQLCipher's SupportOpenHelperFactory.
     */
    inline fun <T> useOfflineAssetsDbPassphrase(block: (passphrase: ByteArray) -> T): T {
        val keyBytes = borrowOfflineAssetsDbPassphrase()
        return try {
            block(keyBytes)
        } finally {
            keyBytes.fill(0)
        }
    }

    @PublishedApi
    internal fun borrowOfflineAssetsDbPassphrase(): ByteArray = getOfflineAssetsDbPassphraseNative()
}
