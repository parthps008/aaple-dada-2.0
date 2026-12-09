package com.aapladada.portal.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SaffronPrimary = Color(0xFFEA580C)
val SaffronDark = Color(0xFFC2410C)
val SaffronSoft = Color(0xFFFFF3EB)
val SaffronBorder = Color(0xFFFED7AA)

val NavyExecutive = Color(0xFF0F172A)
val NavyCard = Color(0xFF1E293B)
val GoldAccent = Color(0xFFF59E0B)

val WarmSurfaceBg = Color(0xFFF6F5F2)
val PureCard = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE2E8F0)

val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)
val InkMuted = Color(0xFF64748B)

val EmeraldSuccess = Color(0xFF059669)
val EmeraldSoft = Color(0xFFECFDF5)
val EmeraldBorder = Color(0xFFA7F3D0)

val AmberWarning = Color(0xFFD97706)
val AmberSoft = Color(0xFFFFFBEB)
val RedUrgent = Color(0xFFDC2626)
val RedSoft = Color(0xFFFEF2F2)
val BlueInfo = Color(0xFF2563EB)
val BlueSoft = Color(0xFFEFF6FF)

private val AaplaDadaColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronSoft,
    onPrimaryContainer = SaffronDark,
    secondary = NavyExecutive,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = InkPrimary,
    tertiary = GoldAccent,
    background = WarmSurfaceBg,
    onBackground = InkPrimary,
    surface = PureCard,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    error = RedUrgent
)

private val AaplaDadaTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun AaplaDadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AaplaDadaColorScheme,
        typography = AaplaDadaTypography,
        content = content
    )
}
