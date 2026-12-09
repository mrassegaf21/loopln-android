package com.loopln.app.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun LooplnTheme(
    fontOption: AppFontOption = AppFontController.currentOption,
    content: @Composable () -> Unit
) {
    val activeFontFamily = fontOption.fontFamily
    val typography = rememberAppTypography(activeFontFamily)

    CompositionLocalProvider(LocalAppFontFamily provides activeFontFamily) {
        MaterialTheme(
            colorScheme = lightColorScheme(),
            typography = typography
        ) {
            ProvideTextStyle(
                value = LocalTextStyle.current.copy(fontFamily = activeFontFamily),
                content = content
            )
        }
    }
}