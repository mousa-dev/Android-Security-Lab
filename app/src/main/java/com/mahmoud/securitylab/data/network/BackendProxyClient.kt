package com.mahmoud.securitylab.data.network

import com.mahmoud.securitylab.BuildConfig

/**
 * ✅ STAGE 2 HARDENING (Session 2 — Backend Proxy / BFF Pattern):
 * Paid 3rd-party API keys (OpenAI, Payment, Email, Maps Server APIs) NEVER live in the APK!
 *
 * Flow:
 *   Android App  --(User JWT + Play Integrity Token)-->  Your Backend Proxy
 *   Your Backend --(Secret Paid Key from Vault)------->  3rd-Party Paid API
 *
 * Benefits:
 *  - Zero `sk_live_...` keys inside BuildConfig, DEX, or APK.
 *  - Instant server-side key rotation without forcing app updates.
 *  - Per-user rate limiting & Play Integrity abuse prevention.
 */
object BackendProxyClient {

    val proxyBaseUrl: String = BuildConfig.BACKEND_PROXY_URL

    data class ProxyRequestPreview(
        val endpoint: String,
        val headers: Map<String, String>,
        val clientContainsPaidKey: Boolean = false
    )

    fun buildProxyRequestPreview(userJwt: String, playIntegrityToken: String): ProxyRequestPreview {
        return ProxyRequestPreview(
            endpoint = "${proxyBaseUrl}v1/proxy/service",
            headers = mapOf(
                "Authorization" to "Bearer ${userJwt.ifBlank { "<short-lived-user-jwt>" }}",
                "X-Play-Integrity" to playIntegrityToken.ifBlank { "<google-signed-integrity-token>" }
            ),
            clientContainsPaidKey = false
        )
    }
}
