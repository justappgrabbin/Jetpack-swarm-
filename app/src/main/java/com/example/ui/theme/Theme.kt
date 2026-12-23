package com.example.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
)

val BgDeep = Color(0xFF070913)
val BgPanel = Color(0xFF101526)
val BgPanelElev = Color(0xFF151E31)
val LineSubtle = Color(0xFF26344C)
val TextPrimary = Color(0xFFEBF2FF)
val TextMuted = Color(0xFF94A8BF)
val CyanAccent = Color(0xFF78DCF4)
val VioletAccent = Color(0xFFE59AFC)
val AmberAccent = Color(0xFFFFD28C)
val MintAccent = Color(0xFF7CF2B8)
val ErrorCoral = Color(0xFFFFB099)

val SynthiaColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = Color(0xFF07121D),
    primaryContainer = Color(0xFF12343F),
    onPrimaryContainer = Color(0xFFB4F3FF),
    secondary = VioletAccent,
    onSecondary = Color(0xFF1F0A29),
    secondaryContainer = Color(0xFF2E1A3D),
    onSecondaryContainer = Color(0xFFF3D7FF),
    tertiary = AmberAccent,
    onTertiary = Color(0xFF271900),
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgPanel,
    onSurface = TextPrimary,
    surfaceVariant = BgPanelElev,
    onSurfaceVariant = TextMuted,
    outline = LineSubtle,
    outlineVariant = Color(0xFF1C273D),
    error = ErrorCoral,
    onError = Color(0xFF290B04),
)

val SynthiaTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 13.sp,
    ),
)

val SynthiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)
