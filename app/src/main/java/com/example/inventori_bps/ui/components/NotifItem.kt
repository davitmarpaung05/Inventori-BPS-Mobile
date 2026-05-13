package com.example.inventori_bps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventori_bps.model.Notifikasi
import com.example.inventori_bps.ui.theme.*

/**
 * Notification item card for the new API model.
 * Fields used: type, status, barangs, by, time
 */
@Composable
fun NotifItem(
    notifikasi: Notifikasi,
    modifier: Modifier = Modifier,
) {
    val (icon, iconColor, iconBg) = when {
        notifikasi.status == "approved" || notifikasi.status == "completed" || notifikasi.status == "approved_l2" ->
            Triple(Icons.Filled.CheckCircle, StatusGreen, StatusGreenLight)
        notifikasi.status == "rejected" ->
            Triple(Icons.Filled.Cancel, StatusRed, StatusRedLight)
        else ->
            Triple(Icons.Filled.Schedule, BpsOrange, BpsOrangeLight)
    }

    val title = when {
        notifikasi.type == "pemakaian" && notifikasi.status == "approved" -> "Pemakaian Disetujui"
        notifikasi.type == "pemakaian" && notifikasi.status == "rejected" -> "Pemakaian Ditolak"
        notifikasi.type == "pengadaan" && notifikasi.status == "completed" -> "Pengadaan Selesai"
        notifikasi.type == "pengadaan" && notifikasi.status == "approved_l2" -> "Pengadaan Disetujui"
        notifikasi.type == "pengadaan" && notifikasi.status == "rejected" -> "Pengadaan Ditolak"
        else -> "Notifikasi"
    }

    val badgeText = when (notifikasi.status) {
        "approved", "approved_l2" -> "Disetujui"
        "rejected" -> "Ditolak"
        "completed" -> "Selesai"
        else -> notifikasi.status
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notifikasi.barangs,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val typeColor = if (notifikasi.type == "pemakaian") BpsBlue else BpsOrange
                        val typeBg = if (notifikasi.type == "pemakaian") BpsBlueLight else BpsOrangeLight
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(typeBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "${if (notifikasi.type == "pemakaian") "📦" else "🛒"} ${
                                    notifikasi.type.replaceFirstChar { it.uppercase() }
                                } #${notifikasi.id.toString().padStart(5, '0')}",
                                style = MaterialTheme.typography.labelSmall,
                                color = typeColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                            )
                        }
                        StatusBadge(text = badgeText, type = notifikasi.status)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = notifikasi.time,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        fontSize = 10.sp,
                    )
                }
            }
        }
    }
}
