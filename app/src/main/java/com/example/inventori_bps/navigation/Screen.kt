package com.example.inventori_bps.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object FormPemakaian : Screen("form_pemakaian")
    object FormPengadaan : Screen("form_pengadaan")
    object RiwayatPemakaian : Screen("riwayat_pemakaian")
    object RiwayatPengadaan : Screen("riwayat_pengadaan")
    object Notifikasi : Screen("notifikasi")
    object Profil : Screen("profil")
}
