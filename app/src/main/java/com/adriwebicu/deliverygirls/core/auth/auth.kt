package com.adriwebicu.deliverygirls.core.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        Timber.d("TokenManager - Saving token: $token")
        prefs.edit().putString("access_token", token).apply()

        val savedToken = getToken()
        Timber.d("TokenManager - Token saved verification: ${savedToken != null}")

        val role = getRoleFromToken()
        Timber.d("TokenManager - Role from saved token: $role")
    }

    fun getToken(): String? {
        val token = prefs.getString("access_token", null)
        Timber.d("TokenManager - Getting token: ${token != null}")
        return token
    }

    fun clearToken() {
        Timber.d("TokenManager - Clearing token")
        prefs.edit().clear().apply()
    }

    fun getRoleFromToken(): String? {
        val token = getToken() ?: return null
        return try {
            Timber.d("TokenManager - Parsing token for role")
            val parts = token.split(".")
            if (parts.size < 2) {
                Timber.e("TokenManager - Invalid token format")
                return null
            }

            val payload = String(
                Base64.decode(parts[1], Base64.URL_SAFE),
                Charsets.UTF_8
            )
            Timber.d("TokenManager - Token payload: $payload")

            val json = JSONObject(payload)

            val role = json.optString("role") ?:
            json.optString("rol") ?:
            json.optString("user_role") ?:
            json.optString("tipo") ?: null

            Timber.d("TokenManager - Role from token: $role")

            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                Timber.d("TokenManager - Payload field: $key = ${json.opt(key)}")
            }

            role
        } catch (e: Exception) {
            Timber.e(e, "TokenManager - Error parsing token")
            null
        }
    }

    fun isLoggedIn(): Boolean = getToken() != null

    fun getUsernameFromToken(): String? {
        val token = getToken() ?: return null
        return try {
            val parts = token.split(".")
            if (parts.size == 3) {
                val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
                val json = org.json.JSONObject(payload)

                json.optString("username") ?:
                json.optString("preferred_username")
            } else null
        } catch (e: Exception) {
            Timber.e(e, "Error parsing token for username")
            null
        }
    }
}