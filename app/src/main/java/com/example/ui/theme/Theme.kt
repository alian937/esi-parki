package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.AppThemeMode

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = SignalEmerald,
    onPrimary = Color(0xFF042218),
    primaryContainer = Color(0xFF0B3B2B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = SignalAmber,
    onSecondary = Color(0xFF281800),
    secondaryContainer = Color(0xFF3E2907),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = SignalCyan,
    onTertiary = Color(0xFF042030),
    tertiaryContainer = Color(0xFF0C344D),
    onTertiaryContainer = Color(0xFFBAE6FD),
    error = SignalCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF3F131B),
    onErrorContainer = Color(0xFFFECDD3),
    background = AsphaltBg,
    onBackground = SlateTextPrimary,
    surface = SlateSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = AsphaltBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceHigh,
    surfaceContainerHigh = SlateSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2E3D50),
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle
)

private val HighContrastLightColorScheme = lightColorScheme(
    primary = SignalEmeraldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = SignalAmberDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = SignalCyanDark,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    error = SignalCrimsonDark,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = ConcreteBg,
    onBackground = ConcreteTextPrimary,
    surface = ConcreteSurface,
    onSurface = ConcreteTextPrimary,
    surfaceVariant = ConcreteSurfaceHigh,
    onSurfaceVariant = ConcreteTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ConcreteSurface,
    surfaceContainer = Color(0xFFEEF2F7),
    surfaceContainerHigh = ConcreteSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDCE4EE),
    outline = ConcreteOutline,
    outlineVariant = ConcreteOutlineSubtle
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EsiParkiTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) IndustrialDarkColorScheme else HighContrastLightColorScheme
    val parkingColors = if (useDark) DarkParkingColors else LightParkingColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalParkingColors provides parkingColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EsiParkiTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
