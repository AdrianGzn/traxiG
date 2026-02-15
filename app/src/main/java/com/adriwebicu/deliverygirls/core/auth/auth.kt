package com.adriwebicu.deliverygirls.core.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject

class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("access_token", token).apply()
    }

    fun getToken(): String? =
        prefs.getString("access_token", null)

    fun clearToken() {
        prefs.edit().clear().apply()
    }

    fun getRoleFromToken(): String? {
        val token = getToken() ?: return null
        val parts = token.split(".")
        if (parts.size < 2) return null

        val payload = String(
            Base64.decode(parts[1], Base64.URL_SAFE),
            Charsets.UTF_8
        )

        val json = JSONObject(payload)
        return json.optString("role", null)
    }
}
