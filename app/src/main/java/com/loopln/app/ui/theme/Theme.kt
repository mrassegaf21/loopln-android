package com.loopln.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

data class LiColors(
    val background: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val surfaceHigh: androidx.compose.ui.graphics.Color,
    val outline: androidx.compose.ui.graphics.Color,
    val text: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color,
    val accent: androidx.compose.ui.graphics.Color   // teks penting: tetap putih
)

/** Satu palet tetap (gelap). Teks hanya putih / abu netral. */
object LiTheme {
    val colors = LiColors(
        background = Ink,
        surface = Surface,
        surfaceHigh = SurfaceHigh,
        outline = Outline,
        text = White,
        textSecondary = TextSecondary,
        accent = White
    )
}

@Composable
fun LooplnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Royal, onPrimary = White,
            secondary = Lime, onSecondary = Ink,
            background = Ink, onBackground = White,
            surface = Surface, onSurface = White,
            outline = Outline
        ),
        content = content
    )
}