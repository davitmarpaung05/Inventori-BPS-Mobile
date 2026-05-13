package com.example.inventori_bps.data.repository

import android.util.Log
import com.example.inventori_bps.data.api.ApiResponse
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.model.Pengadaan
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PengadaanRepository {

    private val api = RetrofitClient.apiService

    suspend fun getRiwayat(): Result<List<Pengadaan>> {
        return try {
            val response = api.getPengadaan(perPage = 100)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!.data)
            } else {
                Result.failure(Exception("Gagal memuat riwayat pengadaan"))
            }
        } catch (e: Exception) {
            Log.e("PengadaanRepo", "getRiwayat error", e)
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }

    suspend fun store(body: Map<String, Any>): Result<String> {
        return try {
            val response = api.storePengadaan(body)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.message ?: "Berhasil!")
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    val type = object : TypeToken<ApiResponse<Any>>() {}.type
                    val err = Gson().fromJson<ApiResponse<Any>>(errorBody, type)
                    err.errors?.values?.flatten()?.firstOrNull() ?: err.message ?: "Gagal mengirim permintaan"
                } catch (_: Exception) {
                    "Gagal mengirim permintaan"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e("PengadaanRepo", "store error", e)
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }
}
