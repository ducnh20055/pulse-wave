package com.example.pulsewave.data

import android.content.Context
import android.content.SharedPreferences

data class UserProfileSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String,
    val authProvider: String,
    val isGuest: Boolean,
    val accessToken: String
)

class UserSessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("pulsewave_user_session", Context.MODE_PRIVATE)

    fun saveSession(session: UserProfileSession) {
        prefs.edit()
            .putString("user_id", session.userId)
            .putString("email", session.email)
            .putString("display_name", session.displayName)
            .putString("avatar_url", session.avatarUrl)
            .putString("auth_provider", session.authProvider)
            .putBoolean("is_guest", session.isGuest)
            .putString("access_token", session.accessToken)
            .apply()
    }

    fun getSession(): UserProfileSession? {
        val userId = prefs.getString("user_id", null) ?: return null
        val email = prefs.getString("email", "") ?: ""
        val displayName = prefs.getString("display_name", "") ?: ""
        val avatarUrl = prefs.getString("avatar_url", "") ?: ""
        val authProvider = prefs.getString("auth_provider", "email") ?: "email"
        val isGuest = prefs.getBoolean("is_guest", false)
        val accessToken = prefs.getString("access_token", "") ?: ""

        if (!isGuest && (email == "google.user@gmail.com" || displayName == "Google User" || email.contains("demo") || accessToken.isBlank())) {
            clearSession()
            return null
        }

        val resolvedName = if (displayName.isNotBlank()) displayName else if (email.contains("@")) email.substringBefore("@") else "User"
        val resolvedAvatar = if (avatarUrl.isNotBlank()) avatarUrl else "https://api.dicebear.com/7.x/avataaars/svg?seed=$email"

        return UserProfileSession(
            userId = userId,
            email = email,
            displayName = resolvedName,
            avatarUrl = resolvedAvatar,
            authProvider = authProvider,
            isGuest = isGuest,
            accessToken = accessToken
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
