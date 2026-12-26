package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun buildJesaLuxuryScheme(brandPrimary: Color, brandSecondary: Color) = darkColorScheme(
    primary = brandPrimary,
    onPrimary = PureWhite,
    primaryContainer = brandPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = ElectricBlue400,
    secondary = ElectricBlue400,
    onSecondary = MatteBlack,
    secondaryContainer = Navy800,
    onSecondaryContainer = ElectricBlue400,
    tertiary = brandSecondary,
    onTertiary = PureWhite,
    background = MatteBlack,
    onBackground = PureWhite,
    surface = Navy900,
    onSurface = CrispInk,
    surfaceVariant = Navy850,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = AbyssBlack,
    surfaceContainerLow = MatteBlack,
    surfaceContainer = Navy900,
    surfaceContainerHigh = Navy850,
    surfaceContainerHighest = Navy800,
    outline = Color(0xFF28477E),
    outlineVariant = Color(0xFF1A2F58),
    error = StatusExpiredDarkText,
    onError = Color(0xFF3A0A0A),
    errorContainer = StatusExpiredDarkBg,
    onErrorContainer = StatusExpiredDarkText,
    scrim = Color(0xCC04060B)
)

/**
 * JESA GYM AI enforces its signature luxury dark black, navy, and electric-blue identity
 * across every screen. [darkTheme] toggles only the ambient neon glow intensity
 * (true = Electric Navy Glow, false = Stealth Matte Obsidian) — never a white background.
 */
@Composable
fun JesaGymTheme(
    darkTheme: Boolean = true,
    brandPrimary: Color = ElectricBlue500,
    brandSecondary: Color = ElectricBlue700,
    content: @Composable () -> Unit
) {
    val safePrimary = if (brandPrimary == Obsidian800) ElectricBlue500 else brandPrimary
    val colorScheme = buildJesaLuxuryScheme(
        brandPrimary = safePrimary,
        brandSecondary = brandSecondary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
