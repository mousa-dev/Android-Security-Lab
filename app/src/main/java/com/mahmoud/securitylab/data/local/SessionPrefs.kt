package com.mahmoud.securitylab.data.local

import android.content.Context
import android.util.Log

/**
 * ⚠️ STAGE 0 VULNERABILITY (Session 4):
 * Stores Auth Token in plain unencrypted SharedPreferences XML AND prints it to Logcat!
 * Inspect `/data/data/com.mahmoud.securitylab/shared_prefs/user_session_prefs.xml` in Device Explorer.
 *
 * In Stage 4 we will migrate this to Encrypted DataStore backed by Android Keystore (AES-256-GCM).
 */
class SessionPrefs(context: Context) {

    private val prefs = context.getSharedPreferences("user_session_prefs", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
        // ⚠️ Leaking auth token to Logcat!
        Log.d("AUTH_DEBUG", "Saved user auth_token in plain SharedPreferences: $token")
    }

    fun getAuthToken(): String {
        return prefs.getString(KEY_AUTH_TOKEN, "") ?: ""
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
    }
}
