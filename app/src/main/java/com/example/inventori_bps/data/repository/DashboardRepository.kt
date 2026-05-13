package com.example.inventori_bps.data.repository

import com.example.inventori_bps.data.api.DashboardData
import com.example.inventori_bps.data.api.RetrofitClient

class DashboardRepository {

    private val api = RetrofitClient.apiService

    suspend fun getDashboard(
        filter: String? = null,
        query: String? = null,
    ): Result<DashboardData> {
        return try {
            val response = api.getDashboard(filter = filter, q = query, perPage = 100)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat dashboard"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }
}
