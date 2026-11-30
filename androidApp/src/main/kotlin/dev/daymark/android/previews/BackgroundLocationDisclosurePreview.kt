package dev.daymark.android.previews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.daymark.presentation.component.BackgroundLocationDisclosure
import dev.daymark.settings.AppLanguage
import dev.daymark.settings.LocalAppLanguage
import dev.daymark.settings.ThemePreference
import dev.daymark.settings.WithPlatformLocale
import dev.daymark.ui.theme.DaymarkTheme

@Preview(name = "Location disclosure before registering a place", widthDp = 360)
@Composable
private fun BackgroundLocationDisclosureEnglishPreview() {
    DaymarkTheme(preference = ThemePreference.LIGHT) {
        BackgroundLocationDisclosure(onContinue = {}, onDismiss = {})
    }
}

@Preview(
    name = "Background location Arabic dark large text",
    locale = "ar",
    widthDp = 320,
    heightDp = 600,
    fontScale = 2f
)
@Composable
private fun BackgroundLocationDisclosureArabicPreview() {
    WithPlatformLocale(language = AppLanguage.AR) {
        CompositionLocalProvider(
            LocalAppLanguage provides AppLanguage.AR,
            LocalLayoutDirection provides LayoutDirection.Rtl
        ) {
            DaymarkTheme(preference = ThemePreference.DARK) {
                BackgroundLocationDisclosure(onContinue = {}, onDismiss = {})
            }
        }
    }
}
