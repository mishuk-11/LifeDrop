package com.life.drop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.life.drop.R // Required to access colors.xml resources

// Helper function to load colors from resources and convert to Compose Color
@Composable
private fun loadColorResource(id: Int): Color {
    val context = LocalContext.current
    // FIX 1: Use the deprecated getColor(id) which is compatible with API 21 (Lollipop)
    @Suppress("DEPRECATION")
    return Color(context.resources.getColor(id))
}

// -----------------------------------------------------------------------------
// DARK COLOR SCHEME DEFINITION
// -----------------------------------------------------------------------------
@Composable
private fun getDarkColorScheme(): ColorScheme {
    return darkColorScheme(
        primary = loadColorResource(R.color.dark_primary),
        onPrimary = loadColorResource(R.color.dark_on_primary),
        secondary = loadColorResource(R.color.dark_secondary),
        onSecondary = loadColorResource(R.color.dark_on_secondary),
        background = loadColorResource(R.color.dark_background),
        surface = loadColorResource(R.color.dark_surface),
        onSurface = loadColorResource(R.color.dark_on_surface),
        error = loadColorResource(R.color.dark_error)
        // Add more colors here if needed (e.g., surfaceVariant, outline)
    )
}

// -----------------------------------------------------------------------------
// LIGHT COLOR SCHEME DEFINITION
// -----------------------------------------------------------------------------
@Composable
private fun getLightColorScheme(): ColorScheme {
    return lightColorScheme(
        primary = loadColorResource(R.color.light_primary),
        onPrimary = loadColorResource(R.color.light_on_primary),
        secondary = loadColorResource(R.color.light_secondary),
        onSecondary = loadColorResource(R.color.light_on_secondary),
        background = loadColorResource(R.color.light_background),
        surface = loadColorResource(R.color.light_surface),
        onSurface = loadColorResource(R.color.light_on_surface),
        error = loadColorResource(R.color.light_error)
    )
}

// -----------------------------------------------------------------------------
// MAIN THEME COMPOSABLE
// -----------------------------------------------------------------------------
@Composable
fun LifeDropTheme(
    // FIX: This parameter controls the theme mode based on external state (Settings/System)
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Enable/Disable Material You dynamic colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Condition for enabling Material You dynamic colors (Android 12+)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Fallback to custom defined Dark/Light schemes
        darkTheme -> getDarkColorScheme()
        else -> getLightColorScheme()
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        // Sets the status bar color and ensures status bar icons are readable
        SideEffect {
            val window = (view.context as Activity).window
            // Use dark status bar icons if in Light Theme, light icons if in Dark Theme
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Assumes your Typography object exists in the package
        content = content
    )
}

// FIX 2: Define a basic Typography object to resolve the Unresolved reference and type mismatch.
val Typography = androidx.compose.material3.Typography()
