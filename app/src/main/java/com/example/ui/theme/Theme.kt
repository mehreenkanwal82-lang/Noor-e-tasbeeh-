package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NoorLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldDark,
    tertiary = EmeraldMedium,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldTint,
    onTertiaryContainer = EmeraldDeep,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = CreamSurface,
    onSurface = InkPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = Color(0xFFF6F2E8),
    surfaceContainerHigh = CreamSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE8E1D1),
    outline = CreamOutline,
    outlineVariant = CreamOutlineSubtle,
    error = RoseError,
    onError = Color.White
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = GoldLuminous,
    onPrimary = NightBackground,
    primaryContainer = NightSurfaceVariant,
    onPrimaryContainer = GoldLuminous,
    secondary = EmeraldMedium,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1A3A2E),
    onSecondaryContainer = IvoryPrimary,
    tertiary = GoldAntique,
    onTertiary = NightBackground,
    tertiaryContainer = Color(0xFF282112),
    onTertiaryContainer = GoldLuminous,
    background = NightBackground,
    onBackground = IvoryPrimary,
    surface = NightSurface,
    onSurface = IvoryPrimary,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = IvorySecondary,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceElevated,
    surfaceContainerHigh = NightSurfaceVariant,
    surfaceContainerHighest = Color(0xFF224637),
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
    error = RoseErrorDark,
    onError = NightBackground
)

val NoorShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun NoorTasbeehTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) NoorDarkColorScheme else NoorLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NoorShapes,
        content = content
    )
}
