package com.example.poketrainer.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
private val LightColorScheme = lightColorScheme(
    primary = PokePrimaryLight,
    onPrimary = PokeOnPrimaryLight,
    primaryContainer = PokePrimaryContainerLight,
    onPrimaryContainer = PokeOnPrimaryContainerLight,
    secondary = PokeSecondaryLight,
    onSecondary = PokeOnSecondaryLight,
    secondaryContainer = PokeSecondaryContainerLight,
    onSecondaryContainer = PokeOnSecondaryContainerLight,
    tertiary = PokeTertiaryLight,
    onTertiary = PokeOnTertiaryLight,
    tertiaryContainer = PokeTertiaryContainerLight,
    onTertiaryContainer = PokeOnTertiaryContainerLight,
    background = PokeBackgroundLight,
    onBackground = PokeOnBackgroundLight,
    surface = PokeSurfaceLight,
    onSurface = PokeOnSurfaceLight,
    surfaceVariant = PokeSurfaceVariantLight,
    onSurfaceVariant = PokeOnSurfaceVariantLight,
    surfaceContainerLowest = PokeSurfaceContainerLowestLight,
    surfaceContainerLow = PokeSurfaceContainerLowLight,
    surfaceContainer = PokeSurfaceContainerLight,
    surfaceContainerHigh = PokeSurfaceContainerHighLight,
    surfaceContainerHighest = PokeSurfaceContainerHighestLight,
    outline = PokeOutlineLight,
    outlineVariant = PokeOutlineVariantLight,
    error = PokeErrorLight,
    onError = PokeOnErrorLight,
    errorContainer = PokeErrorContainerLight,
    onErrorContainer = PokeOnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = PokePrimaryDark,
    onPrimary = PokeOnPrimaryDark,
    primaryContainer = PokePrimaryContainerDark,
    onPrimaryContainer = PokeOnPrimaryContainerDark,
    secondary = PokeSecondaryDark,
    onSecondary = PokeOnSecondaryDark,
    secondaryContainer = PokeSecondaryContainerDark,
    onSecondaryContainer = PokeOnSecondaryContainerDark,
    tertiary = PokeTertiaryDark,
    onTertiary = PokeOnTertiaryDark,
    tertiaryContainer = PokeTertiaryContainerDark,
    onTertiaryContainer = PokeOnTertiaryContainerDark,
    background = PokeBackgroundDark,
    onBackground = PokeOnBackgroundDark,
    surface = PokeSurfaceDark,
    onSurface = PokeOnSurfaceDark,
    surfaceVariant = PokeSurfaceVariantDark,
    onSurfaceVariant = PokeOnSurfaceVariantDark,
    surfaceContainerLowest = PokeSurfaceContainerLowestDark,
    surfaceContainerLow = PokeSurfaceContainerLowDark,
    surfaceContainer = PokeSurfaceContainerDark,
    surfaceContainerHigh = PokeSurfaceContainerHighDark,
    surfaceContainerHighest = PokeSurfaceContainerHighestDark,
    outline = PokeOutlineDark,
    outlineVariant = PokeOutlineVariantDark,
    error = PokeErrorDark,
    onError = PokeOnErrorDark,
    errorContainer = PokeErrorContainerDark,
    onErrorContainer = PokeOnErrorContainerDark,
)

@Composable
fun PokeTrainerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PokeTrainerTypography,
        shapes = PokeTrainerShapes,
        content = content,
    )
}