package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val GamerDnaColorScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = PureWhite,
    primaryContainer = DeepCrimsonContainer,
    onPrimaryContainer = NeonCrimsonGlow,
    secondary = ChromeSilver,
    onSecondary = ObsidianVoid,
    secondaryContainer = CarbonElevated,
    onSecondaryContainer = PureWhite,
    tertiary = VerifiedEmerald,
    onTertiary = ObsidianVoid,
    tertiaryContainer = VerifiedEmeraldContainer,
    onTertiaryContainer = VerifiedEmerald,
    background = ObsidianVoid,
    onBackground = PureWhite,
    surface = ObsidianSurface,
    onSurface = PureWhite,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = ChromeSilver,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = CarbonElevated,
    surfaceContainerHighest = SteelBorder,
    outline = SteelBorder,
    outlineVariant = CrimsonStroke,
    error = DangerRed,
    onError = PureWhite,
    errorContainer = DangerRedContainer,
    onErrorContainer = NeonCrimsonGlow
)

private val GamerDnaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GamerDnaTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = GamerDnaColorScheme,
        typography = Typography,
        shapes = GamerDnaShapes,
        content = content
    )
}
