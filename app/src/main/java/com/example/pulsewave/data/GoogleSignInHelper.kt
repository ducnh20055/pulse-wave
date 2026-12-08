package com.example.pulsewave.data

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

data class RealGoogleCredentialResult(
    val idToken: String,
    val email: String,
    val displayName: String?,
    val avatarUrl: String?
)

object GoogleSignInHelper {
    private const val TAG = "PulseWaveGoogleAuth"

    suspend fun launchRealGoogleSignIn(
        context: Context,
        webClientId: String
    ): Result<RealGoogleCredentialResult> {
        val cleanClientId = webClientId.trim()
        if (cleanClientId.isBlank() || cleanClientId.contains("placeholder") || cleanClientId.contains("YOUR_WEB_CLIENT_ID")) {
            Log.e(TAG, "Lỗi: GOOGLE_WEB_CLIENT_ID chưa được cấu hình chuẩn")
            return Result.failure(Exception("Chưa cấu hình GOOGLE_WEB_CLIENT_ID chuẩn từ Google Cloud Console"))
        }

        val credentialManager = CredentialManager.create(context)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(cleanClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            Log.d(TAG, "Đang mở hộp thoại hệ thống chọn tài khoản Google...")
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                try {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken
                    val email = googleIdTokenCredential.id
                    val displayName = googleIdTokenCredential.displayName
                    val avatarUrl = googleIdTokenCredential.profilePictureUri?.toString()

                    if (idToken.isNotBlank()) {
                        Log.d(TAG, "Đăng nhập Google thành công với tài khoản: $email")
                        Result.success(
                            RealGoogleCredentialResult(
                                idToken = idToken,
                                email = email,
                                displayName = displayName,
                                avatarUrl = avatarUrl
                            )
                        )
                    } else {
                        Log.e(TAG, "Lỗi: Không nhận được idToken từ Google Credential Result")
                        Result.failure(Exception("Không nhận được Google ID Token hợp lệ"))
                    }
                } catch (e: GoogleIdTokenParsingException) {
                    Log.e(TAG, "Lỗi parse GoogleIdTokenCredential: ${e.message}", e)
                    Result.failure(Exception("Lỗi xử lý dữ liệu Google Credential: ${e.message}"))
                }
            } else {
                Log.e(TAG, "Lỗi: Credential type không hỗ trợ: ${credential.type}")
                Result.failure(Exception("Kiểu xác thực không hỗ trợ"))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Người dùng đã hủy chọn tài khoản Google")
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "NoCredentialException: Thiết bị chưa đăng nhập tài khoản Google hoặc chưa khớp Client ID / SHA-1", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi xác thực Google Credential Manager: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun clearCredentialState(context: Context) {
        try {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
            Log.d(TAG, "Đã xóa Credential State để yêu cầu chọn tài khoản Google cho lần đăng nhập sau")
        } catch (e: Exception) {
            Log.w(TAG, "Không thể xóa Credential State: ${e.message}")
        }
    }
}
