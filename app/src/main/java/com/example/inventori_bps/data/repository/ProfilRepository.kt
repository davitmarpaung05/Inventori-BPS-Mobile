package com.example.inventori_bps.data.repository

import com.example.inventori_bps.data.api.ApiResponse
import com.example.inventori_bps.data.api.ProfilData
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.data.api.TokenManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ProfilRepository(private val tokenManager: TokenManager) {

    private val api = RetrofitClient.apiService

    suspend fun getProfil(): Result<ProfilData> {
        return try {
            val response = api.getProfil()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                // Update cached user
                tokenManager.saveUser(data.user)
                Result.success(data)
            } else {
                Result.failure(Exception("Gagal memuat profil"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun updateProfil(
        name: String,
        email: String,
        nip: String?,
        noTelp: String?,
    ): Result<String> {
        return try {
            val body = mapOf(
                "name" to name,
                "email" to email,
                "nip" to nip,
                "no_telp" to noTelp,
            )
            val response = api.updateProfil(body)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.message ?: "Profil berhasil diperbarui")
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    val type = object : TypeToken<ApiResponse<Any>>() {}.type
                    val err = Gson().fromJson<ApiResponse<Any>>(errorBody, type)
                    err.errors?.values?.flatten()?.firstOrNull() ?: err.message ?: "Gagal memperbarui profil"
                } catch (_: Exception) {
                    "Gagal memperbarui profil"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun updatePassword(
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ): Result<String> {
        return try {
            val body = mapOf(
                "current_password" to currentPassword,
                "password" to password,
                "password_confirmation" to passwordConfirmation,
            )
            val response = api.updatePassword(body)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.message ?: "Password berhasil diperbarui")
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    val type = object : TypeToken<ApiResponse<Any>>() {}.type
                    val err = Gson().fromJson<ApiResponse<Any>>(errorBody, type)
                    err.errors?.values?.flatten()?.firstOrNull() ?: err.message ?: "Gagal memperbarui password"
                } catch (_: Exception) {
                    "Gagal memperbarui password"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }
}
