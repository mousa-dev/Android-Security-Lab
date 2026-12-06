package com.mahmoud.securitylab.security

import android.util.Base64
import android.util.Log
import com.mahmoud.securitylab.BuildConfig

/**
 * ⚠️ STAGE 0 VULNERABLE IMPLEMENTATION (Sessions 1 & 2)
 *
 * Intentional issues for team training & JADX/MobSF inspection:
 * 1. Meaningful class/method names exposed when isMinifyEnabled = false.
 * 2. Hardcoded Base64 "obfuscated" secret — trivial to inspect & decode in JADX.
 * 3. Plain-text UI feedback strings ("This is the correct secret!") act as search landmarks.
 * 4. Hardcoded crypto key & BuildConfig.PAID_API_KEY exposed in DEX bytecode.
 * 5. Local boolean check [isPremiumUser] with no server-side verification.
 */
object SecretValidator {

    // Base64 of "AndroidSecLab2026" — Base64 is encoding, NOT encryption!
    private const val ENCODED_VAULT_SECRET = "QW5kcm9pZFNlY0xhYjIwMjY="

    // ⚠️ Session 2: Hardcoded secret directly in Kotlin source
    const val HARDCODED_CRYPTO_KEY = "AES_DEMO_KEY_DO_NOT_HARDCODE_123"

    // ⚠️ Session 1 & 5: Client-only feature flag easily altered if app is tampered with
    private var premiumUnlockedLocally: Boolean = false

    fun getExposedBuildConfigKey(): String = BuildConfig.PAID_API_KEY

    fun isPremiumUser(): Boolean = premiumUnlockedLocally

    fun verifySecret(userInput: String): ValidationResult {
        val expectedBytes = Base64.decode(ENCODED_VAULT_SECRET, Base64.DEFAULT)
        val expectedSecret = String(expectedBytes, Charsets.UTF_8)

        // ⚠️ Session 4: Logging sensitive comparison inputs in Release!
        Log.d("VAULT_DEBUG", "Checking input='$userInput' against expected='$expectedSecret'")

        return if (expectedSecret == userInput.trim()) {
            premiumUnlockedLocally = true
            ValidationResult(
                isValid = true,
                message = "This is the correct secret! Vault & Pro features unlocked."
            )
        } else {
            ValidationResult(
                isValid = false,
                message = "Wrong secret code. Try again!"
            )
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val message: String
)
