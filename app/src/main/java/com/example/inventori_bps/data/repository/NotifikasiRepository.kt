package com.example.inventori_bps.data.repository

import com.example.inventori_bps.data.api.NotifikasiData
import com.example.inventori_bps.data.api.RetrofitClient

class NotifikasiRepository {

    private val api = RetrofitClient.apiService

    suspend fun getNotifikasi(): Result<NotifikasiData> {
        return try {
            val response = api.getNotifikasi()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Gagal memuat notifikasi"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun getBadgeCount(): Result<Int> {
        return try {
            val response = api.getBadgeCount()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!.badgeCount)
            } else {
                Result.success(0)
            }
        } catch (_: Exception) {
            Result.success(0)
        }
    }
}
