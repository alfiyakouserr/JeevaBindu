package com.jeevabindu.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = RedEmergency,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = BluePrimary,
    tertiary = GreenAvailable
)

private val DarkColors = darkColorScheme(
    primary = RedEmergency,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = BluePrimary,
    tertiary = GreenAvailable
)

@Composable
fun JeevaBinduTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeFont: Boolean = false,
    content: @Composable () -> Unit
) {
    val scale = if (largeFont) 1.25f else 1f
    val typography = if (largeFont) {
        Typography.copy(
            bodyLarge = Typography.bodyLarge.copy(fontSize = Typography.bodyLarge.fontSize * scale),
            titleLarge = Typography.titleLarge.copy(fontSize = Typography.titleLarge.fontSize * scale)
        )
    } else Typography

    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
