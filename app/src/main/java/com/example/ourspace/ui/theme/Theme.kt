package com.example.ourspace.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val OurSpaceColorScheme = darkColorScheme(
    primary = MoradoAmatista,
    onPrimary = BlancoHumo,
    primaryContainer = LavandaPastel,
    onPrimaryContainer = NegroObsidiana,
    secondary = LavandaPastel,
    onSecondary = NegroObsidiana,
    secondaryContainer = PurpuraCarbonElevado,
    onSecondaryContainer = LavandaPastel,
    tertiary = DoradoChampan,
    onTertiary = NegroObsidiana,
    tertiaryContainer = DoradoChampanOscuro,
    onTertiaryContainer = DoradoChampan,
    background = NegroObsidiana,
    onBackground = BlancoHumo,
    surface = PurpuraCarbon,
    onSurface = BlancoHumo,
    surfaceVariant = PurpuraCarbon,
    onSurfaceVariant = GrisLavanda,
    surfaceContainerLowest = NegroObsidiana,
    surfaceContainerLow = PurpuraCarbon,
    surfaceContainer = PurpuraCarbon,
    surfaceContainerHigh = PurpuraCarbonElevado,
    surfaceContainerHighest = PurpuraCarbonIntenso,
    outline = GrisLavanda,
    outlineVariant = BordeAmatista,
    error = RojoErrorSuave,
    onError = NegroObsidiana
)

@Composable
fun OurSpaceTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = OurSpaceColorScheme,
        typography = Typography,
        content = content
    )
}