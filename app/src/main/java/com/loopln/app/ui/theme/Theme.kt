package com.loopln.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class LiColors(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color   // teks penting
)

/** Satu palet tetap (terang): dasar putih, kartu mint, teks navy. */
object LiTheme {
    val colors = LiColors(
        background = Snow,
        surface = Mint,
        surfaceHigh = MintSoft,
        outline = Outline,
        text = NavyDeep,
        textSecondary = Slate,
        accent = NavyDeep
    )
}

@Composable
fun LooplnTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Snow.toArgb()
            window.navigationBarColor = Snow.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = true       // ikon status bar gelap
            controller.isAppearanceLightNavigationBars = true   // ikon navigasi gelap
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Orange, onPrimary = NavyDeep,
            secondary = NavyDeep, onSecondary = Color.White,
            background = Snow, onBackground = NavyDeep,
            surface = Mint, onSurface = NavyDeep,
            surfaceVariant = MintSoft, onSurfaceVariant = Slate,
            outline = Outline
        ),
        content = content
    )
}