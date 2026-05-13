package com.example.inventori_bps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventori_bps.ui.theme.*

@Composable
fun StatusBadge(
    text: String,
    type: String, // "approved", "rejected", "pending", "processing", "completed", "terverifikasi", "ditolak_pbj"
    modifier: Modifier = Modifier,
) {
    val (bgColor, textColor) = when (type) {
        "approved", "completed", "terverifikasi" -> StatusGreenLight to StatusGreen
        "rejected", "ditolak_pbj" -> StatusRedLight to StatusRed
        "pending", "processing" -> StatusYellowLight to Color(0xFFD97706)
        else -> Color(0xFFF1F5F9) to TextSecondary
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(textColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                fontSize = 11.sp,
            )
        }
    }
}
