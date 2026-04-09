package com.example.bazipaipan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Mist,
    secondary = Copper,
    onSecondary = Mist,
    tertiary = GoldDust,
    background = Paper,
    onBackground = Ink,
    surface = Mist,
    onSurface = Ink,
    surfaceVariant = PaperDeep,
    onSurfaceVariant = Slate,
)

@Composable
fun BaziPaipanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
