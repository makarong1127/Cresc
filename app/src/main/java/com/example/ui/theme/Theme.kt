package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CrescDarkColorScheme = darkColorScheme(
    primary = AppColors.Workout,
    onPrimary = AppColors.BgRoot,
    secondary = AppColors.Sleep,
    onSecondary = AppColors.BgRoot,
    tertiary = AppColors.Meal,
    onTertiary = AppColors.BgRoot,
    background = AppColors.BgRoot,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.SurfaceCard,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.BgElevated,
    onSurfaceVariant = AppColors.TextMuted,
    outline = AppColors.Border,
    outlineVariant = AppColors.BorderStrong,
    error = AppColors.Danger,
    onError = AppColors.TextPrimary
)

private val CrescShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun CrescTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CrescDarkColorScheme,
        typography = CrescTypography,
        shapes = CrescShapes,
        content = content
    )
}
