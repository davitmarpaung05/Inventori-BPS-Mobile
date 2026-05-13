package com.example.inventori_bps.data.repository

import android.util.Log
import com.example.inventori_bps.data.api.ApiResponse
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.model.Barang
import com.example.inventori_bps.model.Pemakaian
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PemakaianRepository {

    private val api = RetrofitClient.apiService

    suspend fun getRiwayat(): Result<List<Pemakaian>> {
        return try {
            val response = api.getPemakaian(perPage = 100)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!.data)
            } else {
                Result.failure(Exception("Gagal memuat riwayat pemakaian"))
            }
        } catch (e: Exception) {
            Log.e("PemakaianRepo", "getRiwayat error", e)
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }

    suspend fun getBarangTersedia(): Result<List<Barang>> {
        return try {
            val response = api.getBarangTersedia()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal memuat daftar barang"))
            }
        } catch (e: Exception) {
            Log.e("PemakaianRepo", "getBarangTersedia error", e)
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }

    suspend fun store(items: List<Map<String, Any>>): Result<String> {
        return try {
            val body = mapOf<String, Any>("items" to items)
            val response = api.storePemakaian(body)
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
            Log.e("PemakaianRepo", "store error", e)
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.javaClass.simpleName} - ${e.message}"))
        }
    }
}
