package com.example.inventori_bps.data.repository

import com.example.inventori_bps.data.api.ApiResponse
import com.example.inventori_bps.data.api.LoginData
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.model.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AuthRepository(private val tokenManager: TokenManager) {

    private val api = RetrofitClient.apiService

    suspend fun login(email: String, password: String): Result<LoginData> {
        return try {
            val response = api.login(mapOf("email" to email, "password" to password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.data != null) {
                    // Save token & user
                    tokenManager.saveToken(body.data.token)
                    tokenManager.saveUser(body.data.user)
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body?.message ?: "Login gagal"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    val type = object : TypeToken<ApiResponse<Any>>() {}.type
                    val err = Gson().fromJson<ApiResponse<Any>>(errorBody, type)
                    err.errors?.values?.flatten()?.firstOrNull() ?: err.message ?: "Login gagal"
                } catch (_: Exception) {
                    "Login gagal (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan server berjalan."))
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            api.logout()
            tokenManager.clearSession()
            Result.success(Unit)
        } catch (_: Exception) {
            // Clear session even on network error
            tokenManager.clearSession()
            Result.success(Unit)
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getCachedUser(): User? = tokenManager.getUser()
}
