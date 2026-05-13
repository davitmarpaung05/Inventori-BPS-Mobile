package com.example.inventori_bps.model

import com.google.gson.annotations.SerializedName

data class Barang(
    val id: Int = 0,
    @SerializedName("nama_barang") val namaBarang: String = "",
    @SerializedName("kode_barang") val kodeBarang: String = "",
    val stok: Int = 0,
    val satuan: String = "",
    val kategori: String = "",
)
