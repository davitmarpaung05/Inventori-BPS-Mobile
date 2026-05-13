package com.example.inventori_bps.ui.screens.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.inventori_bps.ui.components.*
import com.example.inventori_bps.ui.theme.*
import com.example.inventori_bps.util.DateUtils
import com.example.inventori_bps.util.PrintHelper
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProfilScreen(
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val profilData = uiState.profilData
    val user = profilData.user
    val statistik = profilData.statistik

    val totalPemakaian = statistik.totalPemakaian
    val totalPengadaan = statistik.totalPengadaan
    val pendingCount = statistik.pendingPemakaian + statistik.pendingPengadaan

    var selectedTab by remember { mutableIntStateOf(0) }

    // Info form states
    var name by remember(user.name) { mutableStateOf(user.name) }
    var email by remember(user.email) { mutableStateOf(user.email) }
    var nip by remember(user.nip) { mutableStateOf(user.nip ?: "") }
    var noTelp by remember(user.noTelp) { mutableStateOf(user.noTelp ?: "") }

    // Password form states
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Handle logout
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }

    // Handle update success
    if (uiState.updateSuccess != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(40.dp)) },
            title = { Text("Berhasil!", fontWeight = FontWeight.Bold) },
            text = { Text(uiState.updateSuccess!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearMessages() }, colors = ButtonDefaults.buttonColors(containerColor = BpsBlue)) {
                    Text("OK")
                }
            },
        )
    }

    if (uiState.updateError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            icon = { Icon(Icons.Filled.Error, contentDescription = null, tint = StatusRed, modifier = Modifier.size(40.dp)) },
            title = { Text("Gagal!", fontWeight = FontWeight.Bold) },
            text = { Text(uiState.updateError!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearMessages() }, colors = ButtonDefaults.buttonColors(containerColor = BpsBlue)) {
                    Text("OK")
                }
            },
        )
    }

    if (uiState.passwordSuccess != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages(); oldPassword = ""; newPassword = ""; confirmPassword = "" },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(40.dp)) },
            title = { Text("Berhasil!", fontWeight = FontWeight.Bold) },
            text = { Text(uiState.passwordSuccess!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearMessages(); oldPassword = ""; newPassword = ""; confirmPassword = "" }, colors = ButtonDefaults.buttonColors(containerColor = BpsBlue)) {
                    Text("OK")
                }
            },
        )
    }

    if (uiState.passwordError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            icon = { Icon(Icons.Filled.Error, contentDescription = null, tint = StatusRed, modifier = Modifier.size(40.dp)) },
            title = { Text("Gagal!", fontWeight = FontWeight.Bold) },
            text = { Text(uiState.passwordError!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearMessages() }, colors = ButtonDefaults.buttonColors(containerColor = BpsBlue)) {
                    Text("OK")
                }
            },
        )
    }

    val context = LocalContext.current
    var selectedMonth by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))) }
    var monthDropdownExpanded by remember { mutableStateOf(false) }

    // Generate last 12 months for the dropdown
    val monthOptions = remember {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM")
        val displayFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))
        (0L..11L).map { offset ->
            val ym = YearMonth.now().minusMonths(offset)
            val value = ym.format(formatter)
            val label = ym.format(displayFormatter).replaceFirstChar { it.uppercase() }
            value to label
        }
    }
    val selectedMonthLabel = monthOptions.find { it.first == selectedMonth }?.second ?: selectedMonth

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor),
    ) {
        SibasTopBar(
            title = "Profil Saya",
            subtitle = "Kelola informasi akun dan keamanan Anda",
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BpsBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Profile Hero Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(GradientBlueStart, GradientBlueEnd)
                                ),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .padding(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // Avatar
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(BpsBlue),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = user.name.take(2).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Column {
                                    Text(
                                        text = user.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Shield,
                                            contentDescription = null,
                                            tint = StatusGreen,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Karyawan",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.8f),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Stats row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ProfileStatItem(value = "$totalPemakaian", label = "Total\nPemakaian")
                                ProfileStatItem(value = "$totalPengadaan", label = "Total\nPengadaan")
                                ProfileStatItem(
                                    value = "$pendingCount",
                                    label = "Menunggu\nProses",
                                    valueColor = BpsOrange,
                                )
                            }
                        }
                    }
                }

                // Tab Selector
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    FilterChips(
                        tabs = listOf("Informasi Pribadi", "Ubah Password", "Aktivitas"),
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    )
                }

                // Tab content
                when (selectedTab) {
                    0 -> {
                        // Info Pribadi
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Data Diri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Perbarui informasi profil Anda",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                SibasTextField(value = name, onValueChange = { name = it }, label = "Nama Lengkap", isRequired = true)
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(value = email, onValueChange = { email = it }, label = "Email", isRequired = true, keyboardType = KeyboardType.Email)
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(value = nip, onValueChange = { nip = it }, label = "NIP", placeholder = "Nomor Induk Pegawai")
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(value = noTelp, onValueChange = { noTelp = it }, label = "No. Telepon", placeholder = "Contoh: 08123456789", keyboardType = KeyboardType.Phone)

                                Spacer(modifier = Modifier.height(12.dp))

                                // Role info banner
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = BpsBlueLight),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Filled.Info, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Role akun Anda adalah Karyawan. Hubungi administrator untuk mengubah role.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BpsBlue,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        viewModel.updateProfil(
                                            name = name,
                                            email = email,
                                            nip = nip.ifBlank { null },
                                            noTelp = noTelp.ifBlank { null },
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                                    enabled = !uiState.isUpdating,
                                ) {
                                    if (uiState.isUpdating) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Ubah Password
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = BpsBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ubah Password", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Pastikan password baru kuat dan mudah diingat. Minimal 8 karakter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                SibasTextField(
                                    value = oldPassword,
                                    onValueChange = { oldPassword = it },
                                    label = "Password Lama",
                                    placeholder = "Masukkan password lama",
                                    isRequired = true,
                                    isPassword = true,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = "Password Baru",
                                    placeholder = "Minimal 8 karakter",
                                    isRequired = true,
                                    isPassword = true,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SibasTextField(
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    label = "Konfirmasi Password Baru",
                                    placeholder = "Ulangi password baru",
                                    isRequired = true,
                                    isPassword = true,
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        viewModel.updatePassword(oldPassword, newPassword, confirmPassword)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                                    enabled = !uiState.isChangingPassword,
                                ) {
                                    if (uiState.isChangingPassword) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Perbarui Password", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Aktivitas Terbaru
                        val recentPemakaian = profilData.recentPemakaian
                        val recentPengadaan = profilData.recentPengadaan

                        // ── TAB 2: AKTIVITAS ──
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Print Bar (Matching Web Style)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = BpsBlueLight.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BpsBlue.copy(alpha = 0.1f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Title row
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Print,
                                            contentDescription = null,
                                            tint = BpsBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                "Laporan Aktivitas",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = BpsBlue
                                            )
                                            Text(
                                                "Cetak rekap aktivitas bulanan",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }

                                    // Month selector + Print button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Month dropdown
                                        Box(modifier = Modifier.weight(1f)) {
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { monthDropdownExpanded = true },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    BpsBlue.copy(alpha = 0.3f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Filled.CalendarMonth,
                                                            contentDescription = null,
                                                            tint = BpsBlue,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = selectedMonthLabel,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = TextPrimary
                                                        )
                                                    }
                                                    Icon(
                                                        if (monthDropdownExpanded) Icons.Filled.ArrowDropUp
                                                        else Icons.Filled.ArrowDropDown,
                                                        contentDescription = null,
                                                        tint = TextSecondary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = monthDropdownExpanded,
                                                onDismissRequest = { monthDropdownExpanded = false },
                                                modifier = Modifier
                                                    .background(SurfaceColor)
                                            ) {
                                                monthOptions.forEach { (value, label) ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Filled.CalendarMonth,
                                                                    contentDescription = null,
                                                                    tint = if (value == selectedMonth) BpsBlue else TextTertiary,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Text(
                                                                    text = label,
                                                                    fontWeight = if (value == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                                                    color = if (value == selectedMonth) BpsBlue else TextPrimary
                                                                )
                                                            }
                                                        },
                                                        onClick = {
                                                            selectedMonth = value
                                                            monthDropdownExpanded = false
                                                        },
                                                        colors = MenuDefaults.itemColors(
                                                            textColor = TextPrimary
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        // Print button
                                        Button(
                                            onClick = { PrintHelper.printAktivitas(context, selectedMonth) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BpsBlue),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                        ) {
                                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Print", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Aktivitas Terbaru",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            // Pemakaian Terbaru
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Pemakaian Terbaru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("3 permintaan terakhir", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (recentPemakaian.isEmpty()) {
                                        Text("Belum ada data", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                                    }
                                    recentPemakaian.forEach { p ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${p.id.toString().padStart(5, '0')}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextTertiary,
                                                )
                                                p.items.forEach { d ->
                                                    Text(
                                                        text = "${d.namaBarang} × ${d.jumlah} ${d.satuan}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(11.dp))
                                                    Text(
                                                        text = DateUtils.formatIsoDate(p.createdAt),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextTertiary,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                            val statusText = when (p.status) {
                                                "approved" -> "Disetujui"
                                                "rejected" -> "Ditolak"
                                                else -> "Menunggu"
                                            }
                                            StatusBadge(text = statusText, type = p.status)
                                        }
                                        if (p != recentPemakaian.last()) {
                                            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }

                            // Pengadaan Terbaru
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Pengadaan Terbaru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("3 permintaan terakhir", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (recentPengadaan.isEmpty()) {
                                        Text("Belum ada data", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                                    }
                                    recentPengadaan.forEach { p ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${p.id.toString().padStart(5, '0')}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextTertiary,
                                                )
                                                p.items.forEach { d ->
                                                    Text(
                                                        text = "${d.namaBarang} × ${d.jumlah} ${d.satuan}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(11.dp))
                                                    Text(
                                                        text = DateUtils.formatIsoDate(p.createdAt),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextTertiary,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                            val statusText = when (p.statusLevel2) {
                                                "approved" -> "Disetujui"
                                                "rejected" -> "Ditolak"
                                                else -> "Menunggu"
                                            }
                                            StatusBadge(text = statusText, type = p.statusLevel2)
                                        }
                                        if (p != recentPengadaan.last()) {
                                            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Logout button
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, StatusRed.copy(alpha = 0.3f)),
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    value: String,
    label: String,
    valueColor: Color = Color.White,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}
