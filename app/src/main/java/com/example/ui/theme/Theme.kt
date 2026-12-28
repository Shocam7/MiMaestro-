package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = OxfordNavy,
    onPrimary = Color.White,
    primaryContainer = OxfordNavyContainer,
    onPrimaryContainer = OnOxfordNavyContainer,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = BurnishedGoldContainer,
    onSecondaryContainer = OnBurnishedGoldContainer,
    tertiary = EmeraldSage,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSageContainer,
    onTertiaryContainer = OnEmeraldSageContainer,
    background = ParchmentBg,
    onBackground = InkPrimary,
    surface = ParchmentSurface,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurfaceLow,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = HairlineLight,
    outlineVariant = HairlineSubtleLight,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftGold,
    onPrimary = Color(0xFF1F1600),
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = OnSoftGoldContainer,
    secondary = SkyLedger,
    onSecondary = Color(0xFF0E1B33),
    secondaryContainer = SkyLedgerContainer,
    onSecondaryContainer = OnSkyLedgerContainer,
    tertiary = SoftSage,
    onTertiary = Color(0xFF00241A),
    tertiaryContainer = SoftSageContainer,
    onTertiaryContainer = OnSoftSageContainer,
    background = MidnightBg,
    onBackground = ParchmentInkDark,
    surface = MidnightSurface,
    onSurface = ParchmentInkDark,
    surfaceVariant = MidnightSurfaceLow,
    onSurfaceVariant = SlateInkDark,
    surfaceContainerLowest = Color(0xFF0B0F16),
    surfaceContainerLow = MidnightSurfaceLow,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = HairlineDark,
    outlineVariant = HairlineSubtleDark,
    error = ErrorDark,
    onError = Color(0xFF410E0B),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val MaestroShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MiMaestroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaestroTypography,
        shapes = MaestroShapes,
        content = content
    )
}
