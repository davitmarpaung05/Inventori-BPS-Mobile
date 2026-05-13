package com.example.inventori_bps.model

import com.google.gson.annotations.SerializedName

data class PengadaanDetail(
    val id: Int = 0,
    @SerializedName("tipe_item") val tipeItem: String = "restock",
    @SerializedName("barang_id") val barangId: Int? = null,
    @SerializedName("nama_barang") val namaBarang: String = "",
    @SerializedName("kode_barang") val kodeBarang: String = "",
    val satuan: String = "",
    val jumlah: Int = 0,
    @SerializedName("jumlah_realisasi") val jumlahRealisasi: Int? = null,
    val alasan: String? = null,
)

data class Pengadaan(
    val id: Int = 0,
    @SerializedName("status_level2") val statusLevel2: String = "pending",
    @SerializedName("status_level3") val statusLevel3: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("updated_at") val updatedAt: String = "",
    val details: List<PengadaanDetail> = emptyList(),
)
