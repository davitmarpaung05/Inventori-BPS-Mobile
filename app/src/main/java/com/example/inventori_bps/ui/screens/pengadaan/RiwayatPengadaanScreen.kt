package com.example.inventori_bps.ui.screens.pengadaan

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.inventori_bps.model.Pengadaan
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*
import com.example.inventori_bps.util.DateUtils
import com.example.inventori_bps.util.PrintHelper

@Composable
fun RiwayatPengadaanScreen(
    onNavigateToForm: () -> Unit,
    viewModel: PengadaanViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val pengadaans = uiState.pengadaans
    val context = LocalContext.current

    // Auto-refresh when screen becomes visible (tab switch)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadRiwayat()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val totalSemua = pengadaans.size
    val totalPending = pengadaans.count { it.statusLevel2 == "pending" }
    val totalApproved = pengadaans.count { it.statusLevel2 == "approved" }
    val totalRejected = pengadaans.count { it.statusLevel2 == "rejected" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        item {
            SibasTopBar(
                title = "Riwayat Pengadaan",
                subtitle = "Daftar semua permintaan pengadaan barang Anda",
            )
        }

        if (uiState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BpsOrange)
                }
            }
        }

        if (!uiState.isLoading) {
            // Stats
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard(
                            icon = Icons.Filled.ShoppingBag,
                            value = "$totalSemua",
                            label = "Total Pengadaan",
                            subtitle = "Semua permintaan",
                            iconBgColor = BpsBlueLight,
                            iconColor = BpsBlue,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            icon = Icons.Filled.HourglassBottom,
                            value = "$totalPending",
                            label = "Menunggu",
                            subtitle = "Belum diproses",
                            iconBgColor = BpsOrangeLight,
                            iconColor = BpsOrange,
                            valueColor = Color(0xFFD97706),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard(
                            icon = Icons.Filled.CheckCircle,
                            value = "$totalApproved",
                            label = "Disetujui",
                            subtitle = "Diteruskan ke PBJ",
                            iconBgColor = StatusGreenLight,
                            iconColor = StatusGreen,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            icon = Icons.Filled.Cancel,
                            value = "$totalRejected",
                            label = "Ditolak",
                            subtitle = "Tidak disetujui",
                            iconBgColor = StatusRedLight,
                            iconColor = StatusRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // List header
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Daftar Permintaan",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "$totalSemua permintaan ditemukan",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Button(
                            onClick = onNavigateToForm,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BpsOrange),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ajukan Baru", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Items
            items(pengadaans) { pengadaan ->
                PengadaanItem(
                    pengadaan = pengadaan,
                    onPrint = { PrintHelper.printPengadaan(context, pengadaan.id) },
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PengadaanItem(
    pengadaan: Pengadaan,
    onPrint: () -> Unit,
) {
    val statusDivUmumText = when (pengadaan.statusLevel2) {
        "approved" -> "Disetujui"
        "rejected" -> "Ditolak"
        else -> "Menunggu"
    }

    val statusPbjText = when {
        pengadaan.statusLevel2 == "rejected" -> "—"
        pengadaan.statusLevel2 == "pending" -> "—"
        pengadaan.statusLevel3 == "terverifikasi" -> "Terverifikasi"
        pengadaan.statusLevel3 == "rejected" -> "Ditolak PBJ"
        pengadaan.statusLevel3 == "completed" -> "Selesai"
        pengadaan.statusLevel3 == "processing" -> "Diproses PBJ"
        else -> "Menunggu"
    }

    val pbjType = when {
        pengadaan.statusLevel2 != "approved" -> "none"
        pengadaan.statusLevel3 == "terverifikasi" || pengadaan.statusLevel3 == "completed" -> "approved"
        pengadaan.statusLevel3 == "rejected" -> "rejected"
        else -> "pending"
    }

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#${pengadaan.id.toString().padStart(5, '0')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = DateUtils.formatIsoDate(pengadaan.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 10.sp,
                    )
                    // Print button
                    IconButton(
                        onClick = onPrint,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            Icons.Filled.Print,
                            contentDescription = "Print",
                            tint = BpsOrange,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            pengadaan.details.forEach { detail ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${detail.namaBarang} × ${detail.jumlah} ${detail.satuan}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    if (detail.tipeItem == "baru") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(StatusYellowLight)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "BARU",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF92400E),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dual status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Divisi Umum",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 10.sp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    StatusBadge(text = statusDivUmumText, type = pengadaan.statusLevel2)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Status PBJ",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 10.sp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (pbjType == "none") {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                        )
                    } else {
                        StatusBadge(text = statusPbjText, type = pbjType)
                    }
                }
            }
        }
        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
    }
}
