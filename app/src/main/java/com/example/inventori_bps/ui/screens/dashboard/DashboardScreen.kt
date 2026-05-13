package com.example.inventori_bps.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventori_bps.model.Barang
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner

@Composable
fun DashboardScreen(
    onNavigateToFormPemakaian: () -> Unit,
    onNavigateToFormPengadaan: () -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    // Auto-refresh when screen becomes visible (tab switch)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDashboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableIntStateOf(0) }

    val filteredBarangs = uiState.barangs.filter { barang ->
        val matchesSearch = searchQuery.isEmpty() ||
            barang.namaBarang.contains(searchQuery, ignoreCase = true) ||
            barang.kodeBarang.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            1 -> barang.stok > 10  // Tersedia
            2 -> barang.stok in 1..10  // Hampir Habis
            3 -> barang.stok == 0  // Habis
            else -> true  // Semua
        }
        matchesSearch && matchesFilter
    }

    val totalBarang = uiState.statistik.totalBarang
    val tersedia = uiState.statistik.barangTersedia
    val hampirHabis = uiState.statistik.barangHampirHabis
    val habis = uiState.statistik.barangHabis

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        // Top Bar
        item {
            SibasTopBar(
                title = "Selamat Datang, ${uiState.user.name}! 👋",
                subtitle = "Sistem Inventori • Karyawan",
                showSearch = true,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
            )
        }

        // Loading indicator
        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = BpsBlue)
                }
            }
        }

        // Error message
        if (uiState.errorMessage != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusRedLight),
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Error, contentDescription = null, tint = StatusRed)
                        Text(uiState.errorMessage!!, color = StatusRed, style = MaterialTheme.typography.bodySmall)
                    }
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
                            icon = Icons.Filled.Inventory2,
                            value = "$totalBarang",
                            label = "Total Jenis Barang",
                            subtitle = "Terdaftar di inventori",
                            iconBgColor = BpsBlueLight,
                            iconColor = BpsBlue,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            icon = Icons.Filled.CheckCircle,
                            value = "$tersedia",
                            label = "Barang Tersedia",
                            subtitle = "Stok > 10 unit",
                            iconBgColor = StatusGreenLight,
                            iconColor = StatusGreen,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard(
                            icon = Icons.Filled.Warning,
                            value = "$hampirHabis",
                            label = "Hampir Habis",
                            subtitle = "Stok ≤ 10 unit",
                            iconBgColor = BpsOrangeLight,
                            iconColor = BpsOrange,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            icon = Icons.Filled.Cancel,
                            value = "$habis",
                            label = "Stok Habis",
                            subtitle = "Perlu pengadaan",
                            iconBgColor = StatusRedLight,
                            iconColor = StatusRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionCard(
                        icon = Icons.Filled.AddShoppingCart,
                        title = "Ajukan Permintaan Pemakaian",
                        subtitle = "Minta barang dari stok yang tersedia di gudang",
                        iconBgColor = BpsBlueLight,
                        iconColor = BpsBlue,
                        onClick = onNavigateToFormPemakaian,
                    )
                    QuickActionCard(
                        icon = Icons.Filled.ShoppingBag,
                        title = "Ajukan Permintaan Pengadaan",
                        subtitle = "Usulkan restock atau pengadaan barang baru",
                        iconBgColor = BpsOrangeLight,
                        iconColor = BpsOrange,
                        onClick = onNavigateToFormPengadaan,
                    )
                }
            }

            // Stock table header
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Daftar Stok Barang",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "$totalBarang jenis barang terdaftar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FilterChips(
                            tabs = listOf("Semua", "Tersedia", "Hampir Habis", "Habis"),
                            selectedIndex = selectedFilter,
                            onTabSelected = { selectedFilter = it },
                        )
                    }
                }
            }

            // Stock items
            items(filteredBarangs) { barang ->
                BarangItem(
                    barang = barang,
                    onMinta = onNavigateToFormPemakaian,
                    onAdakan = onNavigateToFormPengadaan,
                )
            }

            // Bottom padding
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconBgColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun BarangItem(
    barang: Barang,
    onMinta: () -> Unit,
    onAdakan: () -> Unit,
) {
    val statusLabel: String
    val statusType: String
    val fillColor: Color
    val fillPercent: Float

    when {
        barang.stok == 0 -> {
            statusLabel = "Habis"
            statusType = "rejected"
            fillColor = StatusRed
            fillPercent = 0f
        }
        barang.stok <= 10 -> {
            statusLabel = "Hampir Habis"
            statusType = "pending"
            fillColor = BpsOrange
            fillPercent = (barang.stok / 50f).coerceIn(0f, 1f)
        }
        else -> {
            statusLabel = "Tersedia"
            statusType = "approved"
            fillColor = StatusGreen
            fillPercent = (barang.stok / 50f).coerceIn(0f, 1f)
        }
    }

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = barang.namaBarang,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = barang.kodeBarang,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 11.sp,
                    )
                }
                StatusBadge(text = statusLabel, type = statusType)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    // Stock bar
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFFE2E8F0)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillPercent)
                                .clip(RoundedCornerShape(3.dp))
                                .background(fillColor),
                        )
                    }
                    Text(
                        text = "${barang.stok} ${barang.satuan}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (barang.stok == 0) StatusRed else TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                if (barang.stok > 0) {
                    FilledTonalButton(
                        onClick = onMinta,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = BpsBlueLight,
                            contentColor = BpsBlue,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Minta", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    FilledTonalButton(
                        onClick = onAdakan,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = BpsOrangeLight,
                            contentColor = BpsOrange,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Adakan", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
    }
}
