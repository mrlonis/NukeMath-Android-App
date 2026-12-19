package com.example.nukemath.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Material 3 with dynamic color from the user's wallpaper, light or dark to match the system.
 *
 * Every supported device runs Android 12 (API 31) or later, so there's no static fallback scheme.
 * Don't hard-code colors anywhere: use the color scheme's roles. The iOS app's orange accent maps
 * to `primary` and `primaryContainer`.
 */
@Composable
fun NukeMathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    MaterialTheme(colorScheme = colorScheme, content = content)
}
