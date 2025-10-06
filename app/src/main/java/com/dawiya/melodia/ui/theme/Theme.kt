package com.dawiya.melodia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MelodiaDarkColorScheme = darkColorScheme(
    primary = MelodiaPurple,
    onPrimary = MelodiaOnBackground,
    primaryContainer = MelodiaPurpleDark,
    onPrimaryContainer = MelodiaPurpleLight,

    secondary = MelodiaDeepPurple,
    onSecondary = MelodiaOnBackground,
    secondaryContainer = MelodiaSurfaceVariant,
    onSecondaryContainer = MelodiaLightGrey,

    tertiary = MelodiaPurpleLight,
    onTertiary = MelodiaBackground,

    background = MelodiaBackground,
    onBackground = MelodiaOnBackground,

    surface = MelodiaSurface,
    onSurface = MelodiaOnSurface,
    surfaceVariant = MelodiaSurfaceVariant,
    onSurfaceVariant = MelodiaOnSurfaceVariant,

    error = MelodiaError,
    onError = MelodiaOnBackground,
)

@Composable
fun MelodiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MelodiaDarkColorScheme,
        typography = Typography,
        content = content
    )
}
