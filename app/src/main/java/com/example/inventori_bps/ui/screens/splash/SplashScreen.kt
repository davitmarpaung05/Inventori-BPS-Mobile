package com.example.inventori_bps.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventori_bps.R
import com.example.inventori_bps.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
) {
    // ── Animations ──
    val logoScale = remember { Animatable(0.3f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    // Shimmer animation for decorative line
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmerAlpha",
    )

    LaunchedEffect(Unit) {
        // Logo scale-up with spring
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    LaunchedEffect(Unit) {
        // Logo fade-in
        logoAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        )

        // Title text fade-in
        delay(200)
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )

        // Subtitle text fade-in
        delay(100)
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )

        // Wait then navigate
        delay(1500)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GradientBlueStart,
                        BpsBlue,
                        GradientBlueEnd,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        // ── Decorative top-right circle ──
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-40).dp)
                .size(180.dp)
                .alpha(0.08f)
                .background(Color.White, shape = androidx.compose.foundation.shape.CircleShape),
        )

        // ── Decorative bottom-left circle ──
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-50).dp, y = 50.dp)
                .size(220.dp)
                .alpha(0.06f)
                .background(Color.White, shape = androidx.compose.foundation.shape.CircleShape),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 40.dp),
        ) {
            // ── BPS Logo ──
            Image(
                painter = painterResource(id = R.drawable.logo_bps),
                contentDescription = "Logo BPS",
                modifier = Modifier
                    .size(160.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── App Title ──
            Text(
                text = "SIBAS",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(textAlpha.value),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Decorative divider line ──
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(3.dp)
                    .alpha(shimmerAlpha)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                BpsOrange,
                                Color.White,
                                BpsOrange,
                            ),
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                    ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── App Subtitle ──
            Text(
                text = "Sistem Inventori Barang\nBPS Kota Pekanbaru",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.alpha(subtitleAlpha.value),
            )
        }

        // ── Bottom version text ──
        Text(
            text = "v1.0.0",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
        )
    }
}
