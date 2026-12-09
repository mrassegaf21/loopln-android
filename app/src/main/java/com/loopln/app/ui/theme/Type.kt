package com.loopln.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.loopln.app.R

val FredokaFontFamily = FontFamily(
    Font(resId = R.font.fredoka_regular, weight = FontWeight.Normal),
    Font(resId = R.font.fredoka_medium, weight = FontWeight.Medium),
    Font(resId = R.font.fredoka_medium, weight = FontWeight.SemiBold),
    Font(resId = R.font.fredoka_medium, weight = FontWeight.Bold)
)

enum class AppFontOption(
    val label: String,
    val fontFamily: FontFamily
) {
    FREDOKA("Fredoka", FredokaFontFamily),
    SANS_SERIF("Sans Serif", FontFamily.SansSerif)
}

object AppFontController {
    var currentOption by mutableStateOf(AppFontOption.FREDOKA)
        private set

    fun selectFont(option: AppFontOption) {
        currentOption = option
    }

    fun toggleFont() {
        currentOption = if (currentOption == AppFontOption.FREDOKA) {
            AppFontOption.SANS_SERIF
        } else {
            AppFontOption.FREDOKA
        }
    }
}

val LocalAppFontFamily = compositionLocalOf { AppFontController.currentOption.fontFamily }

@Composable
fun rememberAppTypography(fontFamily: FontFamily = LocalAppFontFamily.current): Typography {
    return remember(fontFamily) {
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
        )
    }
}