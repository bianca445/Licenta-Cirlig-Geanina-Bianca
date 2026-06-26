package com.gymapp.mobile.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context)  {
    private val prefs: SharedPreferences = context.getSharedPreferences("gym_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String){
        prefs.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("auth_token", null)
    }

    fun saveIsActive(status: String) {
        prefs.edit().putString("is_active", status).apply()
    }

    fun isActive(): String {
        return prefs.getString("is_active", "NONE") ?: "NONE"
    }

    fun saveRole(role: String) {
        prefs.edit().putString("user_role", role).apply()
    }

    fun getRole(): String? {
        return prefs.getString("user_role", null)
    }

    fun clearSession(){
        prefs.edit().clear().apply()
    }
}