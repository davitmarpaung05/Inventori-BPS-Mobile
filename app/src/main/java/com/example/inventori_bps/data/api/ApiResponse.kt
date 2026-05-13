package com.example.inventori_bps.data.api

import com.google.gson.annotations.SerializedName
import com.example.inventori_bps.model.*

// ── Generic wrapper ──

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val errors: Map<String, List<String>>? = null,
)

// ── Login ──

data class LoginData(
    val user: User,
    val token: String,
)

// ── Dashboard ──

data class DashboardData(
    val statistik: DashboardStatistik,
    val barangs: PaginatedBarang,
)

data class DashboardStatistik(
    @SerializedName("total_barang") val totalBarang: Int = 0,
    @SerializedName("barang_tersedia") val barangTersedia: Int = 0,
    @SerializedName("barang_hampir_habis") val barangHampirHabis: Int = 0,
    @SerializedName("barang_habis") val barangHabis: Int = 0,
)

data class PaginatedBarang(
    val data: List<Barang> = emptyList(),
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
)

// ── Pemakaian ──

data class PaginatedPemakaian(
    val data: List<Pemakaian> = emptyList(),
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
)

// ── Pengadaan ──

data class PaginatedPengadaan(
    val data: List<Pengadaan> = emptyList(),
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
)

// ── Profil ──

data class ProfilData(
    val user: User = User(),
    val statistik: ProfilStatistik = ProfilStatistik(),
    @SerializedName("recent_pemakaian") val recentPemakaian: List<ProfilRecentPemakaian> = emptyList(),
    @SerializedName("recent_pengadaan") val recentPengadaan: List<ProfilRecentPengadaan> = emptyList(),
)

data class ProfilStatistik(
    @SerializedName("total_pemakaian") val totalPemakaian: Int = 0,
    @SerializedName("total_pengadaan") val totalPengadaan: Int = 0,
    @SerializedName("pending_pemakaian") val pendingPemakaian: Int = 0,
    @SerializedName("pending_pengadaan") val pendingPengadaan: Int = 0,
)

data class ProfilRecentPemakaian(
    val id: Int = 0,
    val status: String = "",
    @SerializedName("created_at") val createdAt: String = "",
    val items: List<ProfilRecentItem> = emptyList(),
)

data class ProfilRecentPengadaan(
    val id: Int = 0,
    @SerializedName("status_level2") val statusLevel2: String = "",
    @SerializedName("status_level3") val statusLevel3: String? = null,
    @SerializedName("created_at") val createdAt: String = "",
    val items: List<ProfilRecentPengadaanItem> = emptyList(),
)

data class ProfilRecentItem(
    @SerializedName("nama_barang") val namaBarang: String = "",
    val jumlah: Int = 0,
    val satuan: String = "",
)

data class ProfilRecentPengadaanItem(
    @SerializedName("tipe_item") val tipeItem: String = "",
    @SerializedName("nama_barang") val namaBarang: String = "",
    val jumlah: Int = 0,
    val satuan: String = "",
)

// ── Notifikasi ──

data class NotifikasiData(
    val notifikasi: List<Notifikasi> = emptyList(),
    @SerializedName("unread_count") val unreadCount: Int = 0,
)

data class BadgeData(
    @SerializedName("badge_count") val badgeCount: Int = 0,
)
