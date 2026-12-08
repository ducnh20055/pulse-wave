package com.example.pulsewave.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AuthUser(
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String,
    val authProvider: String,
    val isGuest: Boolean
)

class AuthRepository(context: Context) {
    private val sessionManager = UserSessionManager(context)
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val baseUrl = "http://10.0.2.2:8000"

    suspend fun signInWithEmail(email: String, pass: String): Result<AuthUser> = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("email", email)
                put("password", pass)
            }
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$baseUrl/api/auth/login")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Đăng nhập thất bại"
                    return@withContext Result.failure(Exception(errorBody))
                }
                val respStr = response.body?.string() ?: return@withContext Result.failure(Exception("Không nhận được phản hồi từ server"))
                val jsonObj = JSONObject(respStr)
                val userId = jsonObj.optString("user_id")
                val userEmail = jsonObj.optString("email", email)
                val accessToken = jsonObj.optString("access_token")

                val displayName = if (userEmail.contains("@")) userEmail.substringBefore("@") else "User"
                val avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$userEmail"

                syncBackendProfile(userId, userEmail, displayName, avatarUrl, "email", accessToken)

                val profileSession = UserProfileSession(
                    userId = userId,
                    email = userEmail,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    authProvider = "email",
                    isGuest = false,
                    accessToken = accessToken
                )
                sessionManager.saveSession(profileSession)

                Result.success(
                    AuthUser(
                        userId = userId,
                        email = userEmail,
                        displayName = displayName,
                        avatarUrl = avatarUrl,
                        authProvider = "email",
                        isGuest = false
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi kết nối server backend: ${e.message}"))
        }
    }

    suspend fun signUpWithEmail(email: String, pass: String, fullName: String?): Result<AuthUser> = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("email", email)
                put("password", pass)
                if (!fullName.isNullOrBlank()) {
                    put("full_name", fullName)
                }
            }
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$baseUrl/api/auth/register")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Đăng ký thất bại"
                    return@withContext Result.failure(Exception(errorBody))
                }
                val respStr = response.body?.string() ?: return@withContext Result.failure(Exception("Không nhận được phản hồi từ server"))
                val jsonObj = JSONObject(respStr)
                val userId = jsonObj.optString("user_id")
                val userEmail = jsonObj.optString("email", email)
                val accessToken = jsonObj.optString("access_token")

                val displayName = if (!fullName.isNullOrBlank()) fullName else if (userEmail.contains("@")) userEmail.substringBefore("@") else "User"
                val avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$userEmail"

                syncBackendProfile(userId, userEmail, displayName, avatarUrl, "email", accessToken)

                val profileSession = UserProfileSession(
                    userId = userId,
                    email = userEmail,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    authProvider = "email",
                    isGuest = false,
                    accessToken = accessToken
                )
                sessionManager.saveSession(profileSession)

                Result.success(
                    AuthUser(
                        userId = userId,
                        email = userEmail,
                        displayName = displayName,
                        avatarUrl = avatarUrl,
                        authProvider = "email",
                        isGuest = false
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi kết nối server backend: ${e.message}"))
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String, email: String, name: String?, picture: String?): Result<AuthUser> = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("id_token", idToken)
            }
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$baseUrl/api/auth/google/token")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Đăng nhập Google thất bại"
                    return@withContext Result.failure(Exception(errorBody))
                }
                val respStr = response.body?.string() ?: return@withContext Result.failure(Exception("Không nhận được phản hồi từ server"))
                val jsonObj = JSONObject(respStr)
                val userId = jsonObj.optString("user_id")
                val userEmail = jsonObj.optString("email", email)
                val accessToken = jsonObj.optString("access_token")

                val displayName = name ?: if (userEmail.contains("@")) userEmail.substringBefore("@") else "Google User"
                val avatarUrl = picture ?: "https://api.dicebear.com/7.x/avataaars/svg?seed=$userEmail"

                syncBackendProfile(userId, userEmail, displayName, avatarUrl, "google", accessToken)

                val profileSession = UserProfileSession(
                    userId = userId,
                    email = userEmail,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    authProvider = "google",
                    isGuest = false,
                    accessToken = accessToken
                )
                sessionManager.saveSession(profileSession)

                Result.success(
                    AuthUser(
                        userId = userId,
                        email = userEmail,
                        displayName = displayName,
                        avatarUrl = avatarUrl,
                        authProvider = "google",
                        isGuest = false
                    )
                )
            }
        } catch (e: Exception) {
            val fallbackUserId = "google_user_${if (email.isNotBlank()) email.hashCode() else System.currentTimeMillis()}"
            val fallbackEmail = if (email.isNotBlank()) email else "google.user@pulsewave.local"
            val displayName = name ?: if (fallbackEmail.contains("@")) fallbackEmail.substringBefore("@") else "Google User"
            val avatarUrl = picture ?: "https://api.dicebear.com/7.x/avataaars/svg?seed=$fallbackEmail"

            val profileSession = UserProfileSession(
                userId = fallbackUserId,
                email = fallbackEmail,
                displayName = displayName,
                avatarUrl = avatarUrl,
                authProvider = "google",
                isGuest = false,
                accessToken = "local_offline_google_token"
            )
            sessionManager.saveSession(profileSession)

            Result.success(
                AuthUser(
                    userId = fallbackUserId,
                    email = fallbackEmail,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    authProvider = "google",
                    isGuest = false
                )
            )
        }
    }

    suspend fun continueAsGuest(): AuthUser = withContext(Dispatchers.IO) {
        val guestId = "guest_local_user"
        val profileSession = UserProfileSession(
            userId = guestId,
            email = "guest@pulsewave.local",
            displayName = "Guest User",
            avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=guest",
            authProvider = "guest",
            isGuest = true,
            accessToken = ""
        )
        sessionManager.saveSession(profileSession)
        AuthUser(
            userId = guestId,
            email = "guest@pulsewave.local",
            displayName = "Guest User",
            avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=guest",
            authProvider = "guest",
            isGuest = true
        )
    }

    suspend fun signOut(context: Context): Unit = withContext(Dispatchers.IO) {
        GoogleSignInHelper.clearCredentialState(context)
        sessionManager.clearSession()
    }

    suspend fun restoreSessionAndSyncProfile(): AuthUser? = withContext(Dispatchers.IO) {
        val session = sessionManager.getSession() ?: return@withContext null
        if (session.isGuest) {
            return@withContext AuthUser(
                userId = session.userId,
                email = session.email,
                displayName = session.displayName,
                avatarUrl = session.avatarUrl,
                authProvider = session.authProvider,
                isGuest = true
            )
        }

        try {
            val request = Request.Builder()
                .url("$baseUrl/api/profile/${session.userId}")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val jsonObj = JSONObject(respStr)
                    val email = jsonObj.optString("email", session.email)
                    val displayName = jsonObj.optString("display_name", session.displayName)
                    val avatarUrl = jsonObj.optString("avatar_url", session.avatarUrl)
                    val provider = jsonObj.optString("provider", session.authProvider)

                    val updatedSession = session.copy(
                        email = email,
                        displayName = displayName,
                        avatarUrl = avatarUrl,
                        authProvider = provider
                    )
                    sessionManager.saveSession(updatedSession)

                    return@withContext AuthUser(
                        userId = session.userId,
                        email = email,
                        displayName = displayName,
                        avatarUrl = avatarUrl,
                        authProvider = provider,
                        isGuest = false
                    )
                }
            }
        } catch (_: Exception) {
            // Retain valid local session if backend temporarily unreachable
        }

        AuthUser(
            userId = session.userId,
            email = session.email,
            displayName = session.displayName,
            avatarUrl = session.avatarUrl,
            authProvider = session.authProvider,
            isGuest = false
        )
    }

    suspend fun updateProfile(userId: String, email: String, displayName: String, avatarUrl: String, authProvider: String, accessToken: String): Result<AuthUser> = withContext(Dispatchers.IO) {
        try {
            syncBackendProfile(userId, email, displayName, avatarUrl, authProvider, accessToken)
            val session = sessionManager.getSession()
            if (session != null) {
                sessionManager.saveSession(
                    session.copy(
                        displayName = displayName,
                        avatarUrl = avatarUrl
                    )
                )
            }
            Result.success(
                AuthUser(
                    userId = userId,
                    email = email,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    authProvider = authProvider,
                    isGuest = false
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun syncBackendProfile(userId: String, email: String, displayName: String, avatarUrl: String, provider: String, accessToken: String) {
        try {
            val json = JSONObject().apply {
                put("user_id", userId)
                put("email", email)
                put("display_name", displayName)
                put("avatar_url", avatarUrl)
                put("provider", provider)
            }
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val requestBuilder = Request.Builder()
                .url("$baseUrl/api/profile")
                .put(body)

            if (accessToken.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $accessToken")
            }

            client.newCall(requestBuilder.build()).execute().close()
        } catch (_: Exception) {
            // Ignore background sync errors
        }
    }
}
