package com.mechalabs.controller.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Using the same color scheme for both light and dark for Neo-Brutalism to maintain the exact look
private val NeoBrutalismColorScheme = lightColorScheme(
    primary = CautionYellow,
    onPrimary = AbsoluteBlack,
    primaryContainer = CautionYellow,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = AbsoluteBlack,
    onSecondary = StarkWhite,
    secondaryContainer = RawConcrete,
    onSecondaryContainer = AbsoluteBlack,
    tertiary = ConcreteDark,
    onTertiary = StarkWhite,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    error = Error,
    outline = Outline
)

@Composable
fun MechalabsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = NeoBrutalismColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
