package com.seotubepro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** SEOtube Pro design tokens: clean white surfaces with a neon red-to-orange brand gradient. */
object Neon {
    val Bg = Color(0xFFF6F7FB)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceAlt = Color(0xFFF1F2F7)
    val Border = Color(0xFFE6E7EF)
    val Text = Color(0xFF12121A)
    val Muted = Color(0xFF6B6F80)
    val Red = Color(0xFFFF1E3C)
    val RedDeep = Color(0xFFD6002A)
    val Orange = Color(0xFFFF6A3D)
    val Pink = Color(0xFFFF2D6F)
    val Gold = Color(0xFFFFB300)
    val Good = Color(0xFF16A34A)
    val Ok = Color(0xFFF59E0B)
    val Bad = Color(0xFFE11D48)

    // Kept for older call sites.
    val SurfaceHigh = SurfaceAlt
    val RedDark = RedDeep

    val Brand = Brush.linearGradient(listOf(Pink, Red, Orange), start = Offset.Zero, end = Offset.Infinite)
    val BrandHorizontal = Brush.horizontalGradient(listOf(Pink, Red, Orange))
    val RedGradient = BrandHorizontal
    val Hero = Brush.linearGradient(
        listOf(Color(0xFFFF2D55), Color(0xFFFF1E3C), Color(0xFFFF7A45)),
        start = Offset.Zero, end = Offset.Infinite,
    )
}

private val colors = lightColorScheme(
    primary = Neon.Red,
    onPrimary = Color.White,
    secondary = Neon.Gold,
    onSecondary = Color.Black,
    background = Neon.Bg,
    onBackground = Neon.Text,
    surface = Neon.Surface,
    onSurface = Neon.Text,
    surfaceVariant = Neon.SurfaceAlt,
    onSurfaceVariant = Neon.Muted,
    outline = Neon.Border,
    error = Neon.Bad,
    surfaceContainerHigh = Neon.Surface,
    surfaceContainer = Neon.Surface,
)

private val typography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 0.2.sp),
)

@Composable
fun SeoTubeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
