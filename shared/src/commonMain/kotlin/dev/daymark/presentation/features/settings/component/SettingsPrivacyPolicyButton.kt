package dev.daymark.presentation.features.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.daymark.logging.AppLogger
import dev.daymark.resources.Res
import dev.daymark.resources.privacy_policy
import dev.daymark.resources.privacy_policy_open_failed
import dev.daymark.settings.AppLanguage
import dev.daymark.settings.LocalAppLanguage
import dev.daymark.settings.str

private const val PRIVACY_POLICY_URL = "https://m37moud.github.io/daymark-privacy/"
private const val LOG_TAG = "SettingsPrivacyPolicy"

@Composable
fun SettingsPrivacyPolicyButton(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val url =
        if (LocalAppLanguage.current == AppLanguage.AR) "$PRIVACY_POLICY_URL#ar" else PRIVACY_POLICY_URL
    var openFailed by remember { mutableStateOf(value = false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 4.dp)
    ) {
        TextButton(
            onClick = {
                AppLogger.d(tag = LOG_TAG, message = "Opening privacy policy")
                openFailed = try {
                    uriHandler.openUri(uri = url)
                    false
                } catch (failure: IllegalArgumentException) {
                    AppLogger.e(
                        tag = LOG_TAG,
                        message = "Could not open privacy policy",
                        throwable = failure
                    )
                    true
                }
            },
            modifier = Modifier.fillMaxWidth().testTag(tag = "settings-privacy-policy")
        ) {
            Text(
                text = str(Res.string.privacy_policy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (openFailed) {
            Text(
                text = str(Res.string.privacy_policy_open_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}
