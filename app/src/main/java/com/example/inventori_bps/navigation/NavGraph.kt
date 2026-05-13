package com.example.inventori_bps.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.inventori_bps.ui.screens.dashboard.DashboardScreen
import com.example.inventori_bps.ui.screens.login.LoginScreen
import com.example.inventori_bps.ui.screens.notifikasi.NotifikasiScreen
import com.example.inventori_bps.ui.screens.notifikasi.NotifikasiViewModel
import com.example.inventori_bps.ui.screens.pemakaian.FormPemakaianScreen
import com.example.inventori_bps.ui.screens.pemakaian.PemakaianViewModel
import com.example.inventori_bps.ui.screens.pemakaian.RiwayatPemakaianScreen
import com.example.inventori_bps.ui.screens.pengadaan.FormPengadaanScreen
import com.example.inventori_bps.ui.screens.pengadaan.PengadaanViewModel
import com.example.inventori_bps.ui.screens.pengadaan.RiwayatPengadaanScreen
import com.example.inventori_bps.ui.screens.profil.ProfilScreen
import com.example.inventori_bps.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    intendedDestination: String = Screen.Login.route,
    bottomBarPadding: Modifier = Modifier,
    notifikasiViewModel: NotifikasiViewModel,
) {
    // Shared ViewModels scoped at NavGraph level so data persists across form ↔ riwayat navigation
    val pemakaianViewModel: PemakaianViewModel = viewModel()
    val pengadaanViewModel: PengadaanViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(intendedDestination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Dashboard.route) {
            Box(modifier = bottomBarPadding) {
                DashboardScreen(
                    onNavigateToFormPemakaian = {
                        navController.navigate(Screen.FormPemakaian.route)
                    },
                    onNavigateToFormPengadaan = {
                        navController.navigate(Screen.FormPengadaan.route)
                    },
                )
            }
        }

        composable(Screen.FormPemakaian.route) {
            FormPemakaianScreen(
                onBack = {
                    pemakaianViewModel.loadRiwayat() // Refresh on return
                    navController.popBackStack()
                },
                viewModel = pemakaianViewModel,
            )
        }

        composable(Screen.FormPengadaan.route) {
            FormPengadaanScreen(
                onBack = {
                    pengadaanViewModel.loadRiwayat() // Refresh on return
                    navController.popBackStack()
                },
                viewModel = pengadaanViewModel,
            )
        }

        composable(Screen.RiwayatPemakaian.route) {
            Box(modifier = bottomBarPadding) {
                RiwayatPemakaianScreen(
                    onNavigateToForm = {
                        navController.navigate(Screen.FormPemakaian.route)
                    },
                    viewModel = pemakaianViewModel,
                )
            }
        }

        composable(Screen.RiwayatPengadaan.route) {
            Box(modifier = bottomBarPadding) {
                RiwayatPengadaanScreen(
                    onNavigateToForm = {
                        navController.navigate(Screen.FormPengadaan.route)
                    },
                    viewModel = pengadaanViewModel,
                )
            }
        }

        composable(Screen.Notifikasi.route) {
            Box(modifier = bottomBarPadding) {
                NotifikasiScreen(viewModel = notifikasiViewModel)
            }
        }

        composable(Screen.Profil.route) {
            Box(modifier = bottomBarPadding) {
                ProfilScreen(
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}
