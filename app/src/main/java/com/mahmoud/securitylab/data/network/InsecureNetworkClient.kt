package com.mahmoud.securitylab.data.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor

/**
 * ⚠️ STILL VULNERABLE FOR STAGE 3 (Session 3):
 * 1. HttpLoggingInterceptor.Level.BODY enabled unconditionally.
 * 2. No Certificate Pinning (vulnerable to MITM proxies).
 * 3. Allows cleartext HTTP (fixed in Stage 3 with network_security_config.xml).
 *
 * ✅ FIXED IN STAGE 2: Removed `X-Api-Key: BuildConfig.PAID_API_KEY` — no paid key on client!
 */
object InsecureNetworkClient {

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("HTTP_TRAFFIC", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    suspend fun sendTestRequest(url: String, authToken: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(url.trim())
                    .addHeader("Authorization", "Bearer ${authToken.ifBlank { "demo_jwt_token_12345" }}")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyPreview = response.body?.string()?.take(500).orEmpty()
                    "HTTP ${response.code} (${response.protocol})\n$bodyPreview"
                }
            }
        }
}
