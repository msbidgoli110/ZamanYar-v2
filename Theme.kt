package ir.forsat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

// پالت رنگی چشم‌نواز، پویا و آرامش‌بخش (بدون زرد)
object ForsatPalette {
    val TealPrimary = Color(0xFF229A94)
    val MintFresh = Color(0xFF2EB88A)
    val IndigoSoft = Color(0xFF6B6CE6)
    val SkyCalm = Color(0xFF39A9DB)
    val CoralSoft = Color(0xFFEA6D6D)
    val DeepTeal = Color(0xFF1A7A76)

    // رنگ‌های کم‌رنگ برای کارت‌ها و تگ‌ها
    val MintTint = Color(0xFFE7F7F2)
    val IndigoTint = Color(0xFFEEEEFC)
    val SkyTint = Color(0xFFE6F4FB)
    val CoralTint = Color(0xFFFDEEEE)

    val HeroGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF6267DF), Color(0xFF2BB0A6))
    )

    val PathHeroGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF1F8E8A), Color(0xFF5D69D8))
    )

    val AnnualBannerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF32B2A2), Color(0xFF6E72E5))
    )

    val AccentList = listOf(MintFresh, IndigoSoft, SkyCalm, CoralSoft, DeepTeal)
    val AccentTintList = listOf(MintTint, IndigoTint, SkyTint, CoralTint, Color(0xFFE2F3F2))

    fun accentAt(index: Int): Color = AccentList[Math.floorMod(index, AccentList.size)]
    fun tintAt(index: Int): Color = AccentTintList[Math.floorMod(index, AccentTintList.size)]
}

private val LightColors = lightColorScheme(
    primary = ForsatPalette.TealPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF3F1),
    onPrimaryContainer = Color(0xFF0E4946),
    secondary = ForsatPalette.IndigoSoft,
    onSecondary = Color.White,
    secondaryContainer = ForsatPalette.IndigoTint,
    onSecondaryContainer = Color(0xFF2F3080),
    tertiary = ForsatPalette.CoralSoft,
    onTertiary = Color.White,
    background = Color(0xFFF5F8FB),
    onBackground = Color(0xFF19222B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF19222B),
    surfaceVariant = Color(0xFFEBF0F5),
    onSurfaceVariant = Color(0xFF5E6D7A),
    outlineVariant = Color(0xFFE1E8EF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4ECBC4),
    onPrimary = Color(0xFF072B29),
    primaryContainer = Color(0xFF173F3D),
    onPrimaryContainer = Color(0xFFDDF3F1),
    secondary = Color(0xFF9396F5),
    onSecondary = Color(0xFF1A1B52),
    secondaryContainer = Color(0xFF272959),
    onSecondaryContainer = Color(0xFFEEEEFC),
    tertiary = Color(0xFFF28B8B),
    onTertiary = Color(0xFF4A1212),
    background = Color(0xFF10161D),
    onBackground = Color(0xFFE8EFF5),
    surface = Color(0xFF18212B),
    onSurface = Color(0xFFE8EFF5),
    surfaceVariant = Color(0xFF222E3B),
    onSurfaceVariant = Color(0xFF9AAAB8),
    outlineVariant = Color(0xFF2B3847)
)

@Composable
fun ForsatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ForsatTypography,
            content = content
        )
    }
}
