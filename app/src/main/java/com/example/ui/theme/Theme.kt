package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryNeon,
    onPrimary = PaperWhite,
    secondary = SecondaryCyan,
    onSecondary = ObsidianBg,
    tertiary = TertiaryPink,
    background = ObsidianBg,
    onBackground = PaperWhite,
    surface = CardIndigo,
    onSurface = PaperWhite,
    surfaceVariant = ToolBoxBorder,
    onSurfaceVariant = GraphiteMuted,
    outline = ToolBoxBorder,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Standardize on professional dark mode studio look
    dynamicColor: Boolean = false, // Enforce uniform premium color signature
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
