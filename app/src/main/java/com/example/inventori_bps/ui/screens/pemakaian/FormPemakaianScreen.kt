package com.example.inventori_bps.ui.screens.pemakaian

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*

@Composable
fun FormPemakaianScreen(
    onBack: () -> Unit,
    viewModel: PemakaianViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val barangs = uiState.barangList
    val barangNames = barangs.map { "${it.namaBarang} — Stok: ${it.stok} ${it.satuan}" }

    // Load barang tersedia on first composition
    LaunchedEffect(Unit) {
        viewModel.loadBarangTersedia()
    }

    data class FormItem(
        var selectedBarangIndex: Int = -1,
        var jumlah: String = "",
    )

    var formItems by remember { mutableStateOf(listOf(FormItem())) }

    // Handle submit success
    if (uiState.submitSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSubmitState(); onBack() },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(48.dp)) },
            title = { Text("Berhasil!", fontWeight = FontWeight.Bold) },
            text = { Text("Permintaan pemakaian berhasil dikirim ke Admin Gudang untuk diproses.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.resetSubmitState(); onBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                ) {
                    Text("OK")
                }
            },
        )
    }

    // Handle submit error
    if (uiState.submitError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSubmitState() },
            icon = { Icon(Icons.Filled.Error, contentDescription = null, tint = StatusRed, modifier = Modifier.size(48.dp)) },
            title = { Text("Gagal!", fontWeight = FontWeight.Bold) },
            text = { Text(uiState.submitError!!) },
            confirmButton = {
                Button(
                    onClick = { viewModel.resetSubmitState() },
                    colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                ) {
                    Text("OK")
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        SibasTopBar(
            title = "Permintaan Pemakaian",
            subtitle = "Ajukan permintaan pemakaian barang dari gudang inventori",
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Info banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BpsBlueLight),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Permintaan akan dikirimkan ke Admin Gudang (Divisi Umum) untuk diproses dan disetujui.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BpsBlue,
                    )
                }
            }

            // Info Pemohon
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Informasi Pemohon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Data diisi otomatis berdasarkan akun yang masuk",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    SibasTextField(value = uiState.user.name, onValueChange = {}, label = "Nama Lengkap", readOnly = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    SibasTextField(value = uiState.user.email, onValueChange = {}, label = "Email", readOnly = true)
                }
            }

            // Loading barang
            if (uiState.isLoadingBarang) {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BpsBlue, modifier = Modifier.size(32.dp))
                }
            }

            // Daftar Barang
            if (!uiState.isLoadingBarang) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Daftar Barang yang Diminta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Tambahkan satu atau lebih barang",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        formItems.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DividerColor)
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Barang #${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BpsBlue,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (index > 0) {
                                        IconButton(
                                            onClick = {
                                                formItems = formItems.toMutableList().also { it.removeAt(index) }
                                            },
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = StatusRed, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                SibasDropdown(
                                    value = if (item.selectedBarangIndex >= 0 && item.selectedBarangIndex < barangNames.size) barangNames[item.selectedBarangIndex] else "",
                                    onValueChange = { newVal ->
                                        val idx = barangNames.indexOf(newVal)
                                        formItems = formItems.toMutableList().also {
                                            it[index] = it[index].copy(selectedBarangIndex = idx)
                                        }
                                    },
                                    label = "Pilih Barang",
                                    options = barangNames,
                                    isRequired = true,
                                    placeholder = "-- Pilih Barang --",
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(
                                    value = item.jumlah,
                                    onValueChange = { newVal ->
                                        formItems = formItems.toMutableList().also {
                                            it[index] = it[index].copy(jumlah = newVal)
                                        }
                                    },
                                    label = "Jumlah",
                                    placeholder = "Masukkan jumlah",
                                    isRequired = true,
                                    keyboardType = KeyboardType.Number,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {
                                formItems = formItems + FormItem()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BpsBlue),
                        ) {
                            Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tambah Barang", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Bottom Actions
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Batal")
                }
                Button(
                    onClick = {
                        // Build items array for API
                        val items = formItems.mapNotNull { item ->
                            if (item.selectedBarangIndex >= 0 && item.jumlah.isNotBlank()) {
                                val barang = barangs[item.selectedBarangIndex]
                                mapOf<String, Any>(
                                    "barang_id" to barang.id,
                                    "jumlah" to (item.jumlah.toIntOrNull() ?: 0),
                                )
                            } else null
                        }
                        if (items.isNotEmpty()) {
                            viewModel.submitPemakaian(items)
                        }
                    },
                    modifier = Modifier.weight(1.5f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                    enabled = !uiState.isSubmitting,
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim Permintaan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
