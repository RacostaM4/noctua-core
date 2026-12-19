package com.noctuasilens.core.design

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

/**
 * CompositionLocal providing the active [NoctuaColors] palette.
 */
val LocalNoctuaColors = staticCompositionLocalOf {
    noctuaColorsFor(NoctuaThemeMode.DARK)
}

/**
 * Entry point for reading active Noctua design tokens within Compose.
 */
object NoctuaThemeTokens {
    val colors: NoctuaColors
        @Composable
        get() = LocalNoctuaColors.current
}

/**
 * Applies the selected Noctua Security [mode] theme and optionally synchronizes
 * Android 15/16 edge-to-edge system bars without deprecated window color APIs.
 */
@Composable
fun NoctuaTheme(
    mode: NoctuaThemeMode = NoctuaThemeMode.DARK,
    applySystemBars: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = noctuaColorsFor(mode)
    val view = LocalView.current

    if (applySystemBars && !view.isInEditMode) {
        val activity = LocalContext.current.findComponentActivity()
        SideEffect {
            val barStyle = if (colors.isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    AndroidColor.TRANSPARENT,
                    AndroidColor.TRANSPARENT
                )
            }
            activity?.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle
            )
        }
    }

    CompositionLocalProvider(LocalNoctuaColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            content = content
        )
    }
}

private fun Context.findComponentActivity(): ComponentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        val base = current.baseContext
        if (base == null || base === current) return null
        current = base
    }
    return current as? ComponentActivity
}
