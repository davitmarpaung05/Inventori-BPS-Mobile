package com.example.inventori_bps.ui.screens.pengadaan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*

@Composable
fun FormPengadaanScreen(
    onBack: () -> Unit,
    viewModel: PengadaanViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val barangs = uiState.barangList
    val barangNames = barangs.map { "${it.namaBarang} (Stok saat ini: ${it.stok} ${it.satuan})" }

    // Load barang on first composition
    LaunchedEffect(Unit) {
        viewModel.loadBarangList()
    }

    var tipePengadaan by remember { mutableStateOf("restock") }
    var selectedBarangIndex by remember { mutableIntStateOf(-1) }
    var jumlah by remember { mutableStateOf("") }
    var alasan by remember { mutableStateOf("") }
    var namaBarangBaru by remember { mutableStateOf("") }
    var satuanBaru by remember { mutableStateOf("") }
    var kategoriBaru by remember { mutableStateOf("") }

    // Handle submit success
    if (uiState.submitSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSubmitState(); onBack() },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(48.dp)) },
            title = { Text("Berhasil!", fontWeight = FontWeight.Bold) },
            text = { Text("Permintaan pengadaan berhasil dikirim ke Divisi Umum dan PBJ untuk diproses.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.resetSubmitState(); onBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = BpsOrange),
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
                    colors = ButtonDefaults.buttonColors(containerColor = BpsOrange),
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
            title = "Permintaan Pengadaan",
            subtitle = "Ajukan restock barang habis atau pengadaan barang baru",
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Warning banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BpsOrangeLight),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = BpsOrange, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Permintaan akan diteruskan ke Divisi Umum, kemudian diproses oleh Pejabat Pengadaan Barang & Jasa (PBJ).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF92400E),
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
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = BpsOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Informasi Pemohon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SibasTextField(value = uiState.user.name, onValueChange = {}, label = "Nama Lengkap", readOnly = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    SibasTextField(value = uiState.user.email, onValueChange = {}, label = "Email", readOnly = true)
                }
            }

            // Jenis Pengadaan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = BpsOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Jenis Pengadaan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Pilih jenis pengadaan yang sesuai",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Toggle buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Restock option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { tipePengadaan = "restock" },
                            shape = RoundedCornerShape(12.dp),
                            border = if (tipePengadaan == "restock")
                                    androidx.compose.foundation.BorderStroke(2.dp, BpsBlue)
                                else
                                    androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            colors = CardDefaults.cardColors(
                                containerColor = if (tipePengadaan == "restock") BpsBlueLight else SurfaceColor
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = if (tipePengadaan == "restock") BpsBlue else TextSecondary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tambah Stok",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tipePengadaan == "restock") BpsBlue else TextPrimary,
                                )
                                Text(
                                    text = "Barang sudah ada",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                )
                            }
                        }

                        // Baru option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { tipePengadaan = "baru" },
                            shape = RoundedCornerShape(12.dp),
                            border = if (tipePengadaan == "baru")
                                    androidx.compose.foundation.BorderStroke(2.dp, BpsOrange)
                                else
                                    androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            colors = CardDefaults.cardColors(
                                containerColor = if (tipePengadaan == "baru") BpsOrangeLight else SurfaceColor
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    Icons.Filled.AddBox,
                                    contentDescription = null,
                                    tint = if (tipePengadaan == "baru") BpsOrange else TextSecondary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Barang Baru",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tipePengadaan == "baru") BpsOrange else TextPrimary,
                                )
                                Text(
                                    text = "Belum terdaftar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Dynamic form
                    if (tipePengadaan == "restock") {
                        if (uiState.isLoadingBarang) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = BpsOrange, modifier = Modifier.size(32.dp))
                            }
                        } else {
                            SibasDropdown(
                                value = if (selectedBarangIndex >= 0 && selectedBarangIndex < barangNames.size) barangNames[selectedBarangIndex] else "",
                                onValueChange = { newVal -> selectedBarangIndex = barangNames.indexOf(newVal) },
                                label = "Pilih Barang",
                                options = barangNames,
                                isRequired = true,
                                placeholder = "-- Pilih Barang --",
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        SibasTextField(
                            value = jumlah,
                            onValueChange = { jumlah = it },
                            label = "Jumlah yang Dibutuhkan",
                            placeholder = "Masukkan jumlah",
                            isRequired = true,
                            keyboardType = KeyboardType.Number,
                        )
                    } else {
                        SibasTextField(
                            value = namaBarangBaru,
                            onValueChange = { namaBarangBaru = it },
                            label = "Nama Barang Baru",
                            placeholder = "Contoh: Printer Canon MG2570S",
                            isRequired = true,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SibasTextField(
                            value = jumlah,
                            onValueChange = { jumlah = it },
                            label = "Jumlah yang Dibutuhkan",
                            placeholder = "Masukkan jumlah",
                            isRequired = true,
                            keyboardType = KeyboardType.Number,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SibasDropdown(
                            value = satuanBaru,
                            onValueChange = { satuanBaru = it },
                            label = "Satuan",
                            options = listOf("Pcs", "Unit", "Rim", "Botol", "Pak", "Dus", "Roll", "Lusin", "Lembar", "Set"),
                            isRequired = true,
                            placeholder = "-- Pilih Satuan --",
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SibasDropdown(
                            value = kategoriBaru,
                            onValueChange = { kategoriBaru = it },
                            label = "Kategori",
                            options = listOf("ATK (Alat Tulis Kantor)", "Elektronik & Komputer", "Kebersihan & Sanitasi", "Peralatan Kantor", "Perlengkapan Lapangan", "Lain-lain"),
                            isRequired = true,
                            placeholder = "-- Pilih Kategori --",
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SibasTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = "Alasan Pengadaan",
                        placeholder = if (tipePengadaan == "restock") "Jelaskan alasan penambahan stok..." else "Jelaskan mengapa barang perlu diadakan...",
                        isRequired = true,
                        singleLine = false,
                        minLines = 3,
                    )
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
                        val body = if (tipePengadaan == "restock") {
                            if (selectedBarangIndex >= 0) {
                                mapOf<String, Any>(
                                    "tipe_pengadaan" to "restock",
                                    "barang_id" to barangs[selectedBarangIndex].id,
                                    "jumlah" to (jumlah.toIntOrNull() ?: 0),
                                    "alasan" to alasan,
                                )
                            } else null
                        } else {
                            mapOf<String, Any>(
                                "tipe_pengadaan" to "baru",
                                "nama_barang_baru" to namaBarangBaru,
                                "jumlah" to (jumlah.toIntOrNull() ?: 0),
                                "satuan_baru" to satuanBaru,
                                "alasan" to alasan,
                            )
                        }
                        if (body != null) {
                            viewModel.submitPengadaan(body)
                        }
                    },
                    modifier = Modifier.weight(1.5f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BpsOrange),
                    enabled = !uiState.isSubmitting,
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim Pengadaan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
