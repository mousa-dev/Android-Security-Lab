package com.mahmoud.securitylab.data.network

import android.util.Log
import com.mahmoud.securitylab.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor

/**
 * ⚠️ STAGE 0 VULNERABILITIES (Session 3):
 * 1. HttpLoggingInterceptor.Level.BODY enabled unconditionally (even in Release!).
 * 2. No Certificate Pinning (vulnerable to MITM proxies on untrusted networks).
 * 3. Sends BuildConfig.PAID_API_KEY and user token over cleartext HTTP if URL is http://.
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
                    .addHeader("X-Api-Key", BuildConfig.PAID_API_KEY)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyPreview = response.body?.string()?.take(500).orEmpty()
                    "HTTP ${response.code} (${response.protocol})\n$bodyPreview"
                }
            }
        }
}
