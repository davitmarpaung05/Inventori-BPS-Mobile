package com.example.inventori_bps.data.api

import com.example.inventori_bps.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API interface — semua endpoint /api/v1/
 */
interface ApiService {

    // ── AUTH ──

    @POST("login")
    suspend fun login(@Body body: @JvmSuppressWildcards Map<String, String>): Response<ApiResponse<LoginData>>

    @POST("logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("user")
    suspend fun getUser(): Response<ApiResponse<User>>

    // ── DASHBOARD ──

    @GET("dashboard")
    suspend fun getDashboard(
        @Query("filter") filter: String? = null,
        @Query("q") q: String? = null,
        @Query("per_page") perPage: Int = 100,
    ): Response<ApiResponse<DashboardData>>

    // ── BARANG ──

    @GET("barang")
    suspend fun getBarangTersedia(): Response<ApiResponse<List<Barang>>>

    // ── PEMAKAIAN ──

    @GET("pemakaian")
    suspend fun getPemakaian(
        @Query("per_page") perPage: Int = 100,
    ): Response<ApiResponse<PaginatedPemakaian>>

    @POST("pemakaian")
    suspend fun storePemakaian(@Body body: @JvmSuppressWildcards Map<String, Any>): Response<ApiResponse<Any>>

    // ── PENGADAAN ──

    @GET("pengadaan")
    suspend fun getPengadaan(
        @Query("per_page") perPage: Int = 100,
    ): Response<ApiResponse<PaginatedPengadaan>>

    @POST("pengadaan")
    suspend fun storePengadaan(@Body body: @JvmSuppressWildcards Map<String, Any>): Response<ApiResponse<Any>>

    // ── PROFIL ──

    @GET("profil")
    suspend fun getProfil(): Response<ApiResponse<ProfilData>>

    @PATCH("profil")
    suspend fun updateProfil(@Body body: @JvmSuppressWildcards Map<String, String?>): Response<ApiResponse<Any>>

    @PATCH("profil/password")
    suspend fun updatePassword(@Body body: @JvmSuppressWildcards Map<String, String>): Response<ApiResponse<Any>>

    // ── NOTIFIKASI ──

    @GET("notifikasi")
    suspend fun getNotifikasi(): Response<ApiResponse<NotifikasiData>>

    @GET("notifikasi/badge")
    suspend fun getBadgeCount(): Response<ApiResponse<BadgeData>>
}
