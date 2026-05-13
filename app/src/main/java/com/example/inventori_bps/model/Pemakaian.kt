package com.example.inventori_bps.model

import com.google.gson.annotations.SerializedName

data class PemakaianDetail(
    val id: Int = 0,
    @SerializedName("barang_id") val barangId: Int = 0,
    @SerializedName("nama_barang") val namaBarang: String = "",
    @SerializedName("kode_barang") val kodeBarang: String = "",
    val satuan: String = "",
    val jumlah: Int = 0,
)

data class PemakaianApprovedBy(
    val id: Int = 0,
    val name: String = "",
)

data class Pemakaian(
    val id: Int = 0,
    val status: String = "pending", // "pending", "approved", "rejected"
    @SerializedName("approved_by") val approvedBy: PemakaianApprovedBy? = null,
    @SerializedName("approved_at") val approvedAt: String? = null,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("updated_at") val updatedAt: String = "",
    val details: List<PemakaianDetail> = emptyList(),
)
