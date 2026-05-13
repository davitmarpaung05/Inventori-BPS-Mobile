package com.example.inventori_bps.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val nip: String? = null,
    @SerializedName("no_telp") val noTelp: String? = null,
    val bagian: String? = null,
    val jabatan: String? = null,
)
