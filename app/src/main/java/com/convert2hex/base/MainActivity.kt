package com.convert2hex.base

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.convert2hex.base.ui.ConverterScreen
import com.convert2hex.base.ui.theme.AppThemeMode
import com.convert2hex.base.ui.theme.Convert2HexTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialMode = prefs.getString(KEY_THEME_MODE, AppThemeMode.WHITE.name)
            ?.let { saved -> AppThemeMode.entries.firstOrNull { it.name == saved } }
            ?: AppThemeMode.WHITE

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(initialMode) }

            Convert2HexTheme(themeMode = themeMode) {
                ConverterScreen(
                    themeMode = themeMode,
                    onThemeChange = { newMode ->
                        themeMode = newMode
                        prefs.edit().putString(KEY_THEME_MODE, newMode.name).apply()
                    }
                )
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "convert2hex_prefs"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
