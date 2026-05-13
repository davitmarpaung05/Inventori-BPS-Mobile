package com.example.inventori_bps.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SibasColorScheme = lightColorScheme(
    primary = BpsBlue,
    onPrimary = Color.White,
    primaryContainer = BpsBlueLight,
    onPrimaryContainer = BpsBlueDark,
    secondary = BpsOrange,
    onSecondary = Color.White,
    secondaryContainer = BpsOrangeLight,
    onSecondaryContainer = Color(0xFF5C3000),
    tertiary = StatusGreen,
    onTertiary = Color.White,
    error = StatusRed,
    onError = Color.White,
    errorContainer = StatusRedLight,
    background = BackgroundColor,
    onBackground = TextPrimary,
    surface = SurfaceColor,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = DividerColor,
)

@Composable
fun InventoriBPSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SibasColorScheme,
        typography = Typography,
        content = content
    )
}