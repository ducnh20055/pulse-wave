package com.example.pulsewave.data

import android.content.Context

data class UserSession(
    val userId: String,
    val email: String,
    val accessToken: String,
    val isAuthenticated: Boolean,
    val isDemoMode: Boolean = false
)

class PulseWaveSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSession(): UserSession {
        val userId = prefs.getString(KEY_USER_ID, null).orEmpty()
        val email = prefs.getString(KEY_EMAIL, null).orEmpty()
        val token = prefs.getString(KEY_ACCESS_TOKEN, null).orEmpty()
        val isAuthenticated = prefs.getBoolean(KEY_IS_AUTHENTICATED, false)
        val isDemoMode = prefs.getBoolean(KEY_IS_DEMO_MODE, false)

        return if (isAuthenticated && userId.isNotBlank()) {
            UserSession(
                userId = userId,
                email = email,
                accessToken = token,
                isAuthenticated = true,
                isDemoMode = isDemoMode
            )
        } else {
            UserSession(
                userId = GUEST_USER_ID,
                email = "",
                accessToken = "",
                isAuthenticated = false,
                isDemoMode = true
            )
        }
    }

    fun saveSession(session: UserSession) {
        prefs.edit()
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putBoolean(KEY_IS_AUTHENTICATED, session.isAuthenticated)
            .putBoolean(KEY_IS_DEMO_MODE, session.isDemoMode)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "pulsewave_auth_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_IS_AUTHENTICATED = "is_authenticated"
        private const val KEY_IS_DEMO_MODE = "is_demo_mode"
        const val GUEST_USER_ID = "guest_local"
    }
}
