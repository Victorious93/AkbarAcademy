package com.victorious.akbaracademy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Dark only, on purpose. There is no light scheme. Colors come from Color.kt.
private val NeonNightScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Night,
    primaryContainer = NightLine,
    onPrimaryContainer = NeonGreen,
    secondary = Cyan,
    onSecondary = Night,
    secondaryContainer = NightLine,
    onSecondaryContainer = Cyan,
    tertiary = Cyan,
    onTertiary = Night,
    tertiaryContainer = NightLine,
    onTertiaryContainer = Cyan,
    background = Night,
    onBackground = TextBright,
    surface = Night,
    onSurface = TextBright,
    surfaceVariant = NightRaised,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Night,
    surfaceContainerLow = NightRaised,
    surfaceContainer = NightRaised,
    surfaceContainerHigh = NightRaised,
    surfaceContainerHighest = NightLine,
    inverseSurface = NightLine,
    inverseOnSurface = TextBright,
    outline = NightLine,
    outlineVariant = NightLine,
    error = ErrorRed,
    onError = Night,
)

@Composable
fun AkbarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NeonNightScheme, content = content)
}
