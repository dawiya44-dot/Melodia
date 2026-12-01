package com.dawiya.melodia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

// ── Dark Color Scheme ─────────────────────────────────────────────────────────
private val MelodiaDarkColorScheme = darkColorScheme(
    primary              = MelodiaPurple,
    onPrimary            = MelodiaOnBackground,
    primaryContainer     = MelodiaPurpleDark,
    onPrimaryContainer   = MelodiaPurpleLight,
    secondary            = MelodiaDeepPurple,
    onSecondary          = MelodiaOnBackground,
    secondaryContainer   = MelodiaSurfaceVariant,
    onSecondaryContainer = MelodiaLightGrey,
    tertiary             = MelodiaPurpleLight,
    onTertiary           = MelodiaBackground,
    background           = MelodiaBackground,
    onBackground         = MelodiaOnBackground,
    surface              = MelodiaSurface,
    onSurface            = MelodiaOnSurface,
    surfaceVariant       = MelodiaSurfaceVariant,
    onSurfaceVariant     = MelodiaOnSurfaceVariant,
    error                = MelodiaError,
    onError              = MelodiaOnBackground,
)

// ── Light Color Scheme ────────────────────────────────────────────────────────
private val MelodiaLightColorScheme = lightColorScheme(
    primary              = MelodiaPurple,
    onPrimary            = MelodiaLightSurface,
    primaryContainer     = MelodiaPurpleLight,
    onPrimaryContainer   = MelodiaPurpleDark,
    secondary            = MelodiaDeepPurple,
    onSecondary          = MelodiaLightSurface,
    secondaryContainer   = MelodiaLightSurfaceVariant,
    onSecondaryContainer = MelodiaLightOnSurfaceVariant,
    tertiary             = MelodiaPurpleDark,
    onTertiary           = MelodiaLightSurface,
    background           = MelodiaLightBackground,
    onBackground         = MelodiaLightOnBackground,
    surface              = MelodiaLightSurface,
    onSurface            = MelodiaLightOnSurface,
    surfaceVariant       = MelodiaLightSurfaceVariant,
    onSurfaceVariant     = MelodiaLightOnSurfaceVariant,
    error                = MelodiaError,
    onError              = MelodiaLightSurface,
)

// ── Custom token holder (untuk warna non-Material seperti nav, card, dll) ────
data class MelodiaColorTokens(
    val background: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val surfaceVariant: androidx.compose.ui.graphics.Color,
    val cardBackground: androidx.compose.ui.graphics.Color,
    val navBackground: androidx.compose.ui.graphics.Color,
    val onBackground: androidx.compose.ui.graphics.Color,
    val onSurface: androidx.compose.ui.graphics.Color,
    val onSurfaceVariant: androidx.compose.ui.graphics.Color,
    val subtitle: androidx.compose.ui.graphics.Color,
    val grey: androidx.compose.ui.graphics.Color,
    val lightGrey: androidx.compose.ui.graphics.Color,
    val isDark: Boolean,
)

val LocalMelodiaColors = staticCompositionLocalOf {
    MelodiaColorTokens(
        background       = MelodiaBackground,
        surface          = MelodiaSurface,
        surfaceVariant   = MelodiaSurfaceVariant,
        cardBackground   = MelodiaCardBackground,
        navBackground    = MelodiaNavBackground,
        onBackground     = MelodiaOnBackground,
        onSurface        = MelodiaOnSurface,
        onSurfaceVariant = MelodiaOnSurfaceVariant,
        subtitle         = MelodiaSubtitle,
        grey             = MelodiaGrey,
        lightGrey        = MelodiaLightGrey,
        isDark           = true,
    )
}

@Composable
fun MelodiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MelodiaDarkColorScheme else MelodiaLightColorScheme

    val tokens = if (darkTheme) {
        MelodiaColorTokens(
            background       = MelodiaBackground,
            surface          = MelodiaSurface,
            surfaceVariant   = MelodiaSurfaceVariant,
            cardBackground   = MelodiaCardBackground,
            navBackground    = MelodiaNavBackground,
            onBackground     = MelodiaOnBackground,
            onSurface        = MelodiaOnSurface,
            onSurfaceVariant = MelodiaOnSurfaceVariant,
            subtitle         = MelodiaSubtitle,
            grey             = MelodiaGrey,
            lightGrey        = MelodiaLightGrey,
            isDark           = true,
        )
    } else {
        MelodiaColorTokens(
            background       = MelodiaLightBackground,
            surface          = MelodiaLightSurface,
            surfaceVariant   = MelodiaLightSurfaceVariant,
            cardBackground   = MelodiaLightCardBackground,
            navBackground    = MelodiaLightNavBackground,
            onBackground     = MelodiaLightOnBackground,
            onSurface        = MelodiaLightOnSurface,
            onSurfaceVariant = MelodiaLightOnSurfaceVariant,
            subtitle         = MelodiaLightSubtitle,
            grey             = MelodiaLightGrey2,
            lightGrey        = MelodiaLightLightGrey,
            isDark           = false,
        )
    }

    CompositionLocalProvider(LocalMelodiaColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = Typography,
            content     = content
        )
    }
}

/** Shortcut untuk akses token warna di composable mana pun */
val melodiaColors: MelodiaColorTokens
    @Composable get() = LocalMelodiaColors.current
