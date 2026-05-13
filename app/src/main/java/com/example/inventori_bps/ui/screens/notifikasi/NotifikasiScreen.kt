package com.example.inventori_bps.ui.screens.notifikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventori_bps.model.Notifikasi
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import java.time.Duration
import java.time.ZonedDateTime

private fun timeAgo(iso: String): String {
    return try {
        val time = ZonedDateTime.parse(iso)
        val now = ZonedDateTime.now()
        val duration = Duration.between(time, now)
        val minutes = duration.toMinutes()
        val hours = duration.toHours()
        val days = duration.toDays()
        when {
            minutes < 1 -> "Baru saja"
            minutes < 60 -> "$minutes menit lalu"
            hours < 24 -> "$hours jam lalu"
            days < 7 -> "$days hari lalu"
            days < 30 -> "${days / 7} minggu lalu"
            days < 365 -> "${days / 30} bulan lalu"
            else -> "${days / 365} tahun lalu"
        }
    } catch (_: Exception) {
        iso
    }
}

@Composable
fun NotifikasiScreen(
    viewModel: NotifikasiViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val allNotifikasi = uiState.notifikasis
    var selectedFilter by remember { mutableIntStateOf(0) }

    // Auto-refresh when screen becomes visible (tab switch)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadNotifikasi()
                viewModel.loadBadgeCount()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val filteredNotifikasi = when (selectedFilter) {
        1 -> allNotifikasi.filter { it.type == "pemakaian" }
        2 -> allNotifikasi.filter { it.type == "pengadaan" }
        else -> allNotifikasi
    }

    val totalNotif = allNotifikasi.size
    val newCount = uiState.unreadCount
    val approvedCount = allNotifikasi.count { it.status == "approved" || it.status == "completed" || it.status == "approved_l2" }
    val rejectedCount = allNotifikasi.count { it.status == "rejected" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        item {
            SibasTopBar(
                title = "Notifikasi",
                subtitle = "Pembaruan status permintaan pemakaian dan pengadaan Anda",
            )
        }

        if (uiState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BpsBlue)
                }
            }
        }

        if (!uiState.isLoading) {
            // Summary badges
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotifSummaryCard(
                            icon = Icons.Filled.Notifications,
                            value = "$totalNotif",
                            label = "Total Notifikasi",
                            bgColor = BpsBlueLight,
                            iconColor = BpsBlue,
                            modifier = Modifier.weight(1f),
                        )
                        NotifSummaryCard(
                            icon = Icons.Filled.AutoAwesome,
                            value = "$newCount",
                            label = "7 Hari Terakhir",
                            bgColor = Color(0xFFF3E8FF),
                            iconColor = Color(0xFF8B5CF6),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotifSummaryCard(
                            icon = Icons.Filled.CheckCircle,
                            value = "$approvedCount",
                            label = "Disetujui",
                            bgColor = StatusGreenLight,
                            iconColor = StatusGreen,
                            modifier = Modifier.weight(1f),
                        )
                        NotifSummaryCard(
                            icon = Icons.Filled.Cancel,
                            value = "$rejectedCount",
                            label = "Ditolak",
                            bgColor = StatusRedLight,
                            iconColor = StatusRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Section title
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Text(
                        text = "Semua Notifikasi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Diurutkan dari yang terbaru",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Filter chips card
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    FilterChips(
                        tabs = listOf("Semua", "Pemakaian", "Pengadaan"),
                        selectedIndex = selectedFilter,
                        onTabSelected = { selectedFilter = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Notification items
            items(filteredNotifikasi) { notif ->
                NotifItemFromApi(
                    notifikasi = notif,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun NotifItemFromApi(
    notifikasi: Notifikasi,
    modifier: Modifier = Modifier,
) {
    val title = when {
        notifikasi.type == "pemakaian" && notifikasi.status == "approved" -> "Permintaan Pemakaian Disetujui"
        notifikasi.type == "pemakaian" && notifikasi.status == "rejected" -> "Permintaan Pemakaian Ditolak"
        notifikasi.type == "pengadaan" && notifikasi.status == "completed" -> "Pengadaan Selesai Diproses"
        notifikasi.type == "pengadaan" && notifikasi.status == "approved_l2" -> "Pengadaan Disetujui Divisi Umum"
        notifikasi.type == "pengadaan" && notifikasi.status == "rejected" -> "Permintaan Pengadaan Ditolak"
        else -> "Notifikasi"
    }

    val iconColor = when (notifikasi.status) {
        "approved", "completed", "approved_l2" -> StatusGreen
        "rejected" -> StatusRed
        else -> BpsOrange
    }

    val bgColor = when (notifikasi.status) {
        "approved", "completed", "approved_l2" -> StatusGreenLight
        "rejected" -> StatusRedLight
        else -> BpsOrangeLight
    }

    val icon = when (notifikasi.status) {
        "approved", "completed", "approved_l2" -> Icons.Filled.CheckCircle
        "rejected" -> Icons.Filled.Cancel
        else -> Icons.Filled.HourglassBottom
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = notifikasi.barangs,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeAgo(notifikasi.time),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Composable
private fun NotifSummaryCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                )
            }
        }
    }
}
