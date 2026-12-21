package com.example.psysupport.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Surface,
    primaryContainer = PrimarySoft,
    onPrimaryContainer = PrimaryDark,
    secondary = LavDark,
    secondaryContainer = Lav,
    onSecondaryContainer = LavDark,
    tertiary = SandDark,
    tertiaryContainer = Sand,
    background = Bg,
    onBackground = TextMain,
    surface = Surface,
    onSurface = TextMain,
    surfaceVariant = Bg,
    onSurfaceVariant = TextSecondary,
    outline = Line,
    error = Crisis,
    errorContainer = CrisisSoft
)

// Тема всегда светлая: спокойные цвета из макета, тёмную тему не делаем
@Composable
fun PsySupportTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
