package dev.daymark.android.previews

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.daymark.presentation.features.settings.component.SettingsPrivacyPolicyButton
import dev.daymark.settings.AppLanguage
import dev.daymark.settings.LocalAppLanguage
import dev.daymark.settings.ThemePreference
import dev.daymark.settings.WithPlatformLocale
import dev.daymark.ui.theme.DaymarkTheme

@Preview(name = "Privacy policy · English light", locale = "en", widthDp = 320, fontScale = 2f)
@Preview(
    name = "Privacy policy · English dark",
    locale = "en",
    widthDp = 320,
    fontScale = 2f,
    uiMode = UI_MODE_NIGHT_YES
)
@Preview(name = "Privacy policy · Arabic light", locale = "ar", widthDp = 320, fontScale = 2f)
@Preview(
    name = "Privacy policy · Arabic dark",
    locale = "ar",
    widthDp = 320,
    fontScale = 2f,
    uiMode = UI_MODE_NIGHT_YES
)
@Composable
private fun SettingsPrivacyPolicyPreview() {
    val language =
        if (LocalConfiguration.current.locales[0].language == "ar") AppLanguage.AR else AppLanguage.EN
    val layoutDirection =
        if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    WithPlatformLocale(language = language) {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalLayoutDirection provides layoutDirection
        ) {
            DaymarkTheme(preference = ThemePreference.SYSTEM) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.safeDrawingPadding().padding(all = 20.dp)) {
                        SettingsPrivacyPolicyButton(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
