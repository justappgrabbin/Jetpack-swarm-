package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun SynthiaSwarmTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SynthiaColorScheme,
        typography = SynthiaTypography,
        shapes = SynthiaShapes,
        content = content,
    )
}
