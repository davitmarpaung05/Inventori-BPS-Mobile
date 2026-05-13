package com.example.inventori_bps.model

data class Notifikasi(
    val type: String = "", // "pemakaian" or "pengadaan"
    val id: Int = 0,
    val status: String = "", // "approved", "rejected", "completed", "approved_l2"
    val barangs: String = "", // combined item names "Barang ×5, Barang2 ×3"
    val by: String = "",
    val time: String = "", // ISO8601
)
