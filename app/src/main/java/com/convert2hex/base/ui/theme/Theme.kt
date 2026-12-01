package com.convert2hex.base.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Available visual themes: White (Beyaz), Black (Siyah), and Gray (Gri).
 */
enum class AppThemeMode(val label: String) {
    WHITE("Beyaz"),
    BLACK("Siyah"),
    GRAY("Gri")
}

private val WhiteColorScheme = lightColorScheme(
    primary = Color(0xFF1E5EFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E9FF),
    onPrimaryContainer = Color(0xFF001B5E),
    secondary = Color(0xFF4B5565),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111318),
    surface = Color(0xFFF6F7FB),
    onSurface = Color(0xFF111318),
    surfaceVariant = Color(0xFFEBEEF5),
    onSurfaceVariant = Color(0xFF525866),
    outline = Color(0xFFD5DAE5)
)

private val BlackColorScheme = darkColorScheme(
    primary = Color(0xFF6EA8FE),
    onPrimary = Color(0xFF00245C),
    primaryContainer = Color(0xFF142E5C),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Color(0xFF9CA3AF),
    onSecondary = Color(0xFF111318),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F6FA),
    surface = Color(0xFF111115),
    onSurface = Color(0xFFF5F6FA),
    surfaceVariant = Color(0xFF1B1C22),
    onSurfaceVariant = Color(0xFFA3A8B8),
    outline = Color(0xFF2B2D38)
)

private val GrayColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0A2540),
    primaryContainer = Color(0xFF465A75),
    onPrimaryContainer = Color(0xFFE6F0FF),
    secondary = Color(0xFFC4C9D4),
    onSecondary = Color(0xFF1F2124),
    background = Color(0xFF2A2C30),
    onBackground = Color(0xFFECEEF2),
    surface = Color(0xFF35383E),
    onSurface = Color(0xFFECEEF2),
    surfaceVariant = Color(0xFF42464D),
    onSurfaceVariant = Color(0xFFB8BDC7),
    outline = Color(0xFF545963)
)

@Composable
fun Convert2HexTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.WHITE -> WhiteColorScheme
        AppThemeMode.BLACK -> BlackColorScheme
        AppThemeMode.GRAY -> GrayColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                val useDarkIcons = themeMode == AppThemeMode.WHITE
                controller.isAppearanceLightStatusBars = useDarkIcons
                controller.isAppearanceLightNavigationBars = useDarkIcons
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
