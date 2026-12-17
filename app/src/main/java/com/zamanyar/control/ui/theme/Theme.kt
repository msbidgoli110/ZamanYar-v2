package com.zamanyar.control.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandPrimary = Color(0xFF2563EB)
val BrandPrimaryDark = Color(0xFF1D4ED8)
val BrandSecondary = Color(0xFF0D9488)
val SurfaceBackground = Color(0xFFF8FAFC)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)
val SuccessGreen = Color(0xFF16A34A)
val SuccessBg = Color(0xFFDCFCE7)
val WarningAmber = Color(0xFFD97706)
val WarningBg = Color(0xFFFEF3C7)
val DangerRed = Color(0xFFDC2626)
val DangerBg = Color(0xFFFEE2E2)
val SoftBorder = Color(0xFFE2E8F0)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = BrandSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF115E59),
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun ZamanYarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
