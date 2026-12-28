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
    onPrimary = Color(0xFFFDFBF7),
    primaryContainer = OxfordNavyContainer,
    onPrimaryContainer = OnOxfordNavyContainer,
    secondary = BurnishedGold,
    onSecondary = Color(0xFFFDFBF7),
    secondaryContainer = BurnishedGoldContainer,
    onSecondaryContainer = OnBurnishedGoldContainer,
    tertiary = EmeraldSage,
    onTertiary = Color(0xFFFDFBF7),
    tertiaryContainer = EmeraldSageContainer,
    onTertiaryContainer = OnEmeraldSageContainer,
    background = ParchmentBg,
    onBackground = InkPrimary,
    surface = ParchmentSurface,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurfaceLow,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color(0xFFFFFDF9),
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
    primary = SkyLedger,
    onPrimary = Color(0xFF0E261E),
    primaryContainer = SkyLedgerContainer,
    onPrimaryContainer = OnSkyLedgerContainer,
    secondary = SoftGold,
    onSecondary = Color(0xFF3A1A10),
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = OnSoftGoldContainer,
    tertiary = SoftSage,
    onTertiary = Color(0xFF0A2920),
    tertiaryContainer = SoftSageContainer,
    onTertiaryContainer = OnSoftSageContainer,
    background = MidnightBg,
    onBackground = ParchmentInkDark,
    surface = MidnightSurface,
    onSurface = ParchmentInkDark,
    surfaceVariant = MidnightSurfaceLow,
    onSurfaceVariant = SlateInkDark,
    surfaceContainerLowest = Color(0xFF0E1210),
    surfaceContainerLow = MidnightSurfaceLow,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = HairlineDark,
    outlineVariant = HairlineSubtleDark,
    error = ErrorDark,
    onError = Color(0xFF451410),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val MaestroShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp)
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
