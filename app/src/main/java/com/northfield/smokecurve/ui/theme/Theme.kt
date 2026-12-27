package com.northfield.smokecurve.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val SmokeCurveLightColors = lightColorScheme(
    primary = HickoryEmber,
    onPrimary = Color.White,
    primaryContainer = HickoryContainer,
    onPrimaryContainer = HickoryOnContainer,
    secondary = SmokehouseSlate,
    onSecondary = Color.White,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = SlateOnContainer,
    tertiary = OakAmber,
    onTertiary = Color.White,
    tertiaryContainer = OakContainer,
    onTertiaryContainer = OakOnContainer,
    background = SmokedParchment,
    onBackground = CharcoalBark,
    surface = SmokedParchment,
    onSurface = CharcoalBark,
    surfaceVariant = ParchmentMid,
    onSurfaceVariant = SmokedAsh,
    surfaceContainerLow = ParchmentLow,
    surfaceContainer = ParchmentMid,
    surfaceContainerHigh = ParchmentHigh,
    outline = InstrumentOutlineLight,
    outlineVariant = InstrumentOutlineVariantLight,
)

private val SmokeCurveDarkColors = darkColorScheme(
    primary = GlowingCoal,
    onPrimary = GlowingCoalOn,
    primaryContainer = GlowingCoalContainer,
    onPrimaryContainer = GlowingCoalOnContainer,
    secondary = CoolSteel,
    onSecondary = CoolSteelOn,
    secondaryContainer = CoolSteelContainer,
    onSecondaryContainer = CoolSteelOnContainer,
    tertiary = WarmAmberDark,
    onTertiary = WarmAmberDarkOn,
    tertiaryContainer = WarmAmberDarkContainer,
    onTertiaryContainer = WarmAmberDarkOnContainer,
    background = PitCoal,
    onBackground = WarmBone,
    surface = PitCoal,
    onSurface = WarmBone,
    surfaceVariant = CoalMid,
    onSurfaceVariant = AshTextDark,
    surfaceContainerLow = CoalLow,
    surfaceContainer = CoalMid,
    surfaceContainerHigh = CoalHigh,
    outline = InstrumentOutlineDark,
    outlineVariant = InstrumentOutlineVariantDark,
)

@Composable
fun SmokeCurveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SmokeCurveDarkColors
        else -> SmokeCurveLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SmokeCurveTypography,
        content = content,
    )
}
