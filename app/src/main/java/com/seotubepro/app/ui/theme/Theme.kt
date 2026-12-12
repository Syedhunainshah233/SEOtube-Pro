package com.seotubepro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Neon {
    val Bg = Color(0xFF0A0A0F)
    val Surface = Color(0xFF14141C)
    val SurfaceHigh = Color(0xFF1D1D27)
    val Border = Color(0xFF2A2A36)
    val Red = Color(0xFFFF1E2D)
    val RedDark = Color(0xFFB0000C)
    val Gold = Color(0xFFFFB300)
    val Text = Color(0xFFF5F5F7)
    val Muted = Color(0xFF9A9AAB)
    val Good = Color(0xFF22C55E)
    val Ok = Color(0xFFF59E0B)
    val Bad = Color(0xFFEF4444)

    val RedGradient = Brush.horizontalGradient(listOf(Color(0xFFFF3B47), Red, RedDark))
}

private val colors = darkColorScheme(
    primary = Neon.Red,
    onPrimary = Color.White,
    secondary = Neon.Gold,
    onSecondary = Color.Black,
    background = Neon.Bg,
    onBackground = Neon.Text,
    surface = Neon.Surface,
    onSurface = Neon.Text,
    surfaceVariant = Neon.SurfaceHigh,
    onSurfaceVariant = Neon.Muted,
    outline = Neon.Border,
    error = Neon.Bad,
)

private val typography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 0.2.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 0.3.sp),
)

@Composable
fun SeoTubeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
