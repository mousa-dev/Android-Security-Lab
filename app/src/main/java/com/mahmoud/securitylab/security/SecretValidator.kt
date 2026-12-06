package com.mahmoud.securitylab.security

import java.security.MessageDigest

/**
 * ✅ STAGE 2 HARDENED (Session 2):
 * - Removed `BuildConfig.PAID_API_KEY` completely (moved to Backend Proxy pattern).
 * - Removed `HARDCODED_CRYPTO_KEY` & `Base64` encoded secret from Kotlin.
 * - Removed `Log.d("VAULT_DEBUG", ...)` secret leak.
 * - Delegates verification to Native C++ constant-time check in [NativeSecretVault].
 *
 * Note: For real subscription / entitlement decisions (e.g. `isPremiumUser`),
 * always verify server-side via Google Play Developer API + Play Integrity!
 */
object SecretValidator {

    private var vaultUnlocked: Boolean = false

    fun isVaultUnlocked(): Boolean = vaultUnlocked

    fun verifySecret(userInput: String): ValidationResult {
        val valid = NativeSecretVault.verifyVaultCode(userInput)
        return if (valid) {
            vaultUnlocked = true
            ValidationResult(
                isValid = true,
                message = "Access granted via Native C++ constant-time check."
            )
        } else {
            ValidationResult(
                isValid = false,
                message = "Invalid code. Try again."
            )
        }
    }

    /**
     * Demonstrates safe scoped access to an offline `assets/` DB passphrase:
     * opens bytes from C++ Split-XOR, computes a SHA-256 preview (never prints the key!),
     * and zeroes the ByteArray immediately in `finally`.
     */
    fun auditOfflineDbPassphraseLifecycle(): String {
        return NativeSecretVault.useOfflineAssetsDbPassphrase { passphraseBytes ->
            val len = passphraseBytes.size
            val shaPrefix = MessageDigest.getInstance("SHA-256")
                .digest(passphraseBytes)
                .take(4)
                .joinToString("") { "%02X".format(it) }
            "Fetched $len-byte key from C++ (SHA256:$shaPrefix...) → Wiped via fill(0) ✅"
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val message: String
)
