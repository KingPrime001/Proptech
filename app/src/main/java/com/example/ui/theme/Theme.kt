package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PropPrimaryDark,
    secondary = PropSecondaryDark,
    tertiary = PropTertiaryDark,
    background = PropBackgroundDark,
    surface = PropSurfaceDark,
    onBackground = PropOnBackgroundDark,
    onSurface = PropOnSurfaceDark,
    surfaceVariant = PropSurfaceVariantDark,
    onSurfaceVariant = PropOnSurfaceVariantDark,
    outline = PropOutlineDark,
    primaryContainer = PropPrimaryContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = PropPrimary,
    secondary = PropSecondary,
    tertiary = PropTertiary,
    background = PropBackground,
    surface = PropSurface,
    onBackground = PropOnBackground,
    onSurface = PropOnSurface,
    surfaceVariant = PropSurfaceVariant,
    onSurfaceVariant = PropOnSurfaceVariant,
    outline = PropOutline,
    primaryContainer = PropPrimaryContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to force our curated executive colors
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
