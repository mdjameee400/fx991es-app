package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StudioDarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = StudioBgDeep,
    secondary = ShiftGold,
    onSecondary = StudioBgDeep,
    tertiary = AlphaPink,
    background = StudioBgDeep,
    onBackground = TextPrimary,
    surface = DrawerSurface,
    onSurface = TextPrimary,
    surfaceVariant = DrawerCardBg,
    onSurfaceVariant = TextSecondary,
    outline = DrawerBorder
)

@Composable
fun SciCalcTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        content = content
    )
}
