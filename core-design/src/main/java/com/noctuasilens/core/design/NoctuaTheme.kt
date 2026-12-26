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
import androidx.core.view.WindowCompat
import com.noctuasilens.core.design.designsystem.LocalNoctuaPersonality
import com.noctuasilens.core.design.designsystem.LocalNoctuaShapes
import com.noctuasilens.core.design.designsystem.LocalNoctuaSurfaceStyle
import com.noctuasilens.core.design.designsystem.LocalNoctuaTypography
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaShapes
import com.noctuasilens.core.design.designsystem.NoctuaSpacing
import com.noctuasilens.core.design.designsystem.NoctuaSurfaceStyle
import com.noctuasilens.core.design.designsystem.NoctuaTypographyTokens
import com.noctuasilens.core.design.designsystem.noctuaShapesFor
import com.noctuasilens.core.design.designsystem.noctuaSurfaceStyleFor
import com.noctuasilens.core.design.designsystem.noctuaTypographyFor

/**
 * CompositionLocal providing the active [NoctuaColors] palette.
 */
val LocalNoctuaColors = staticCompositionLocalOf {
    noctuaColorsFor(NoctuaThemeMode.DARK, NoctuaPersonality.CLASSIC)
}

/**
 * Entry point for reading active Noctua design tokens within Compose.
 */
object NoctuaThemeTokens {
    val colors: NoctuaColors
        @Composable
        get() = LocalNoctuaColors.current

    val personality: NoctuaPersonality
        @Composable
        get() = LocalNoctuaPersonality.current

    val surfaceStyle: NoctuaSurfaceStyle
        @Composable
        get() = LocalNoctuaSurfaceStyle.current

    val shapes: NoctuaShapes
        @Composable
        get() = LocalNoctuaShapes.current

    val typography: NoctuaTypographyTokens
        @Composable
        get() = LocalNoctuaTypography.current

    val spacing: NoctuaSpacing = NoctuaSpacing.Default
}

/**
 * Applies the selected Noctua Security [mode] theme and visual [personality]
 * (or [colorsOverride] adapted for app-specific Pro themes) and optionally synchronizes
 * Android 15/16 edge-to-edge system bars without deprecated window color APIs.
 */
@Composable
fun NoctuaTheme(
    mode: NoctuaThemeMode = NoctuaThemeMode.DARK,
    personality: NoctuaPersonality = NoctuaPersonality.CLASSIC,
    applySystemBars: Boolean = true,
    colorsOverride: NoctuaColors? = null,
    content: @Composable () -> Unit
) {
    val colors = colorsOverride?.adaptForPersonality(personality) ?: noctuaColorsFor(mode, personality)
    val surfaceStyle = noctuaSurfaceStyleFor(personality)
    val shapes = noctuaShapesFor(personality)
    val typography = noctuaTypographyFor(personality)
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
            activity?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !colors.isDark
                    isAppearanceLightNavigationBars = !colors.isDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalNoctuaColors provides colors,
        LocalNoctuaPersonality provides personality,
        LocalNoctuaSurfaceStyle provides surfaceStyle,
        LocalNoctuaShapes provides shapes,
        LocalNoctuaTypography provides typography
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = typography.materialTypography,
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
