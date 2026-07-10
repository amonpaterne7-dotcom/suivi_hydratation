package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = OnTurquoisePrimary,
    primaryContainer = TurquoiseContainer,
    secondary = TurquoiseSecondary,
    tertiary = TurquoiseTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = OnDarkBackground,
    onSurface = OnDarkSurface,
    onSurfaceVariant = OnDarkSurfaceVariant
)

// Standard light color scheme as a fallback (using clean teal-turquoise shades)
private val LightColorScheme = lightColorScheme(
    primary = TurquoisePrimary,
    secondary = TurquoiseSecondary,
    tertiary = TurquoiseTertiary,
    background = DarkBackground, // Default to dark for a consistent immersive feel
    surface = DarkSurface,
    onBackground = OnDarkBackground,
    onSurface = OnDarkSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to true as a dark theme was requested
    dynamicColor: Boolean = false, // Disable dynamic colors by default to preserve the gorgeous turquoise theme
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
