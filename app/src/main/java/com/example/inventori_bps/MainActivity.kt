package com.example.inventori_bps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.inventori_bps.data.api.RetrofitClient
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.navigation.NavGraph
import com.example.inventori_bps.navigation.Screen
import com.example.inventori_bps.notification.NotificationHelper
import com.example.inventori_bps.notification.NotificationPollingWorker
import com.example.inventori_bps.ui.components.BottomNavBar
import com.example.inventori_bps.ui.screens.notifikasi.NotifikasiViewModel
import com.example.inventori_bps.ui.theme.InventoriBPSTheme
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    // Permission request launcher for Android 13+
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted — schedule the polling worker
            scheduleNotificationPolling()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize RetrofitClient with TokenManager
        val tokenManager = TokenManager(this)
        RetrofitClient.init(tokenManager)

        // Create notification channel (wajib untuk Android 8.0+)
        NotificationHelper.createNotificationChannel(this)

        // Request notification permission & schedule polling
        requestNotificationPermissionAndSchedule()

        enableEdgeToEdge()
        setContent {
            InventoriBPSTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Splash.route

                // Determine where to go after splash based on saved token
                val intendedDestination = if (tokenManager.isLoggedIn()) {
                    Screen.Dashboard.route
                } else {
                    Screen.Login.route
                }

                // Shared NotifikasiViewModel for badge count
                val notifikasiViewModel: NotifikasiViewModel = viewModel()
                val notifikasiState by notifikasiViewModel.uiState.collectAsState()

                // Bottom nav routes — show bottom bar only on these
                val bottomNavRoutes = listOf(
                    Screen.Dashboard.route,
                    Screen.RiwayatPemakaian.route,
                    Screen.RiwayatPengadaan.route,
                    Screen.Notifikasi.route,
                    Screen.Profil.route,
                )

                val showBottomBar = currentRoute in bottomNavRoutes

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    if (route != currentRoute) {
                                        navController.navigate(route) {
                                            popUpTo(Screen.Dashboard.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                notifCount = notifikasiState.badgeCount,
                            )
                        }
                    },
                ) { innerPadding ->
                    NavGraph(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        intendedDestination = intendedDestination,
                        bottomBarPadding = if (showBottomBar) Modifier.padding(innerPadding) else Modifier,
                        notifikasiViewModel = notifikasiViewModel,
                    )
                }
            }
        }
    }

    /**
     * Minta izin POST_NOTIFICATIONS di Android 13+.
     * Jika sudah granted atau OS < 13, langsung schedule polling.
     */
    private fun requestNotificationPermissionAndSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Already granted
                    scheduleNotificationPolling()
                }
                else -> {
                    // Request permission
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Android < 13, no runtime permission needed
            scheduleNotificationPolling()
        }
    }

    /**
     * Menjadwalkan WorkManager untuk polling notifikasi setiap 15 menit.
     * KEEP = jika worker sudah ada, jangan buat baru.
     */
    private fun scheduleNotificationPolling() {
        val workRequest = PeriodicWorkRequestBuilder<NotificationPollingWorker>(
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            NotificationPollingWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest,
        )
    }
}