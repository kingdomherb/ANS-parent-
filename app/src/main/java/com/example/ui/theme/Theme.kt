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

private val AnsLightColorScheme = lightColorScheme(
    primary = AnsBlue,
    onPrimary = Color.White,
    primaryContainer = AnsBlueLight,
    onPrimaryContainer = AnsBlueDark,
    secondary = AnsGreen,
    onSecondary = Color.White,
    secondaryContainer = AnsGreenLight,
    onSecondaryContainer = AnsGreenDark,
    tertiary = AnsGold,
    onTertiary = Color.White,
    tertiaryContainer = AnsGoldLight,
    onTertiaryContainer = Color(0xFF5D4200),
    error = AnsRed,
    onError = Color.White,
    errorContainer = AnsRedLight,
    onErrorContainer = Color(0xFF7D1912),
    background = AnsBackgroundLight,
    onBackground = AnsTextPrimary,
    surface = AnsSurfaceWhite,
    onSurface = AnsTextPrimary,
    surfaceVariant = AnsSurfaceVariantLight,
    onSurfaceVariant = AnsTextSecondary,
    outline = AnsOutlineLight,
    outlineVariant = Color(0xFFDDEAF2)
)

private val AnsDarkColorScheme = darkColorScheme(
    primary = AnsBlueDarkMode,
    onPrimary = Color(0xFF003252),
    primaryContainer = Color(0xFF074C78),
    onPrimaryContainer = Color(0xFFDDF1FC),
    secondary = AnsGreenDarkMode,
    onSecondary = Color(0xFF15380E),
    secondaryContainer = Color(0xFF28531E),
    onSecondaryContainer = Color(0xFFD8F4D0),
    tertiary = AnsGoldDarkMode,
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF5B4300),
    onTertiaryContainer = Color(0xFFFFEBA6),
    error = AnsRedDarkMode,
    onError = Color(0xFF5F0E0A),
    errorContainer = Color(0xFF8A1F18),
    onErrorContainer = Color(0xFFFFDAD6),
    background = AnsBackgroundDark,
    onBackground = AnsTextPrimaryDark,
    surface = AnsSurfaceDark,
    onSurface = AnsTextPrimaryDark,
    surfaceVariant = AnsSurfaceVariantDark,
    onSurfaceVariant = AnsTextSecondaryDark,
    outline = AnsOutlineDark,
    outlineVariant = Color(0xFF263E54)
)

val AnsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ANSParentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AnsDarkColorScheme else AnsLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AnsShapes,
        content = content
    )
}
