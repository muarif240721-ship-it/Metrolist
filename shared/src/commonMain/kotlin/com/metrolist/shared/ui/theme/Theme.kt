package com.metrolist.shared.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF8055E8),
        onPrimary = Color.White,
        secondary = Color(0xFF7555B8),
        onSecondary = Color.White,
        background = Color(0xFFF6F2FF),
        onBackground = Color(0xFF211A2D),
        surface = Color(0xFFF9F6FF),
        onSurface = Color(0xFF211A2D),
        error = Color(0xFFB3261E),
        onError = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFB69BFF),
        onPrimary = Color(0xFF21113D),
        secondary = Color(0xFFA58BE8),
        onSecondary = Color(0xFF21113D),
        background = Color(0xFF090711),
        onBackground = Color(0xFFF4F0FF),
        surface = Color(0xFF100B1D),
        onSurface = Color(0xFFF4F0FF),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = (if (useDarkTheme) DarkColors else LightColors).withMuvibeGlassSurfaces(useDarkTheme)

    val motionScheme = remember { MotionScheme.expressive() }
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(colors, motionScheme),
        motionScheme = motionScheme,
        typography = Typography(),
        content = { MetrolistHapticsProvider(content) },
    )
}
