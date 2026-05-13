package com.example.inventori_bps.ui.screens.pemakaian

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.inventori_bps.model.Pemakaian
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*
import com.example.inventori_bps.util.DateUtils
import com.example.inventori_bps.util.PrintHelper

@Composable
fun RiwayatPemakaianScreen(
    onNavigateToForm: () -> Unit,
    viewModel: PemakaianViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val pemakaians = uiState.pemakaians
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

    val totalSemua = pemakaians.size
    val totalPending = pemakaians.count { it.status == "pending" }
    val totalApproved = pemakaians.count { it.status == "approved" }
    val totalRejected = pemakaians.count { it.status == "rejected" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        item {
            SibasTopBar(
                title = "Riwayat Pemakaian",
                subtitle = "Daftar semua permintaan pemakaian barang Anda",
            )
        }

        // Loading
        if (uiState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BpsBlue)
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
                            icon = Icons.Filled.ShoppingCart,
                            value = "$totalSemua",
                            label = "Total Permintaan",
                            subtitle = "Semua pemakaian",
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
                            subtitle = "Berhasil diproses",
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

            // List header with button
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
                            colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ajukan Baru", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Pemakaian items
            items(pemakaians) { pemakaian ->
                PemakaianItem(
                    pemakaian = pemakaian,
                    onPrint = { PrintHelper.printPemakaian(context, pemakaian.id) },
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PemakaianItem(
    pemakaian: Pemakaian,
    onPrint: () -> Unit,
) {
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
                    text = "#${pemakaian.id.toString().padStart(5, '0')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    fontWeight = FontWeight.Medium,
                )
                val statusText = when (pemakaian.status) {
                    "approved" -> "Disetujui"
                    "rejected" -> "Ditolak"
                    else -> "Menunggu"
                }
                StatusBadge(text = statusText, type = pemakaian.status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            pemakaian.details.forEach { detail ->
                Text(
                    text = "${detail.namaBarang} × ${detail.jumlah} ${detail.satuan}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(13.dp))
                    Text(
                        text = DateUtils.formatIsoDate(pemakaian.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 11.sp,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (pemakaian.approvedBy != null) {
                        Text(
                            text = pemakaian.approvedBy.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    // Print button
                    IconButton(
                        onClick = onPrint,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            Icons.Filled.Print,
                            contentDescription = "Print",
                            tint = BpsBlue,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
    }
}
