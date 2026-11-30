package dev.daymark.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.daymark.resources.Res
import dev.daymark.resources.background_location_disclosure_body
import dev.daymark.resources.background_location_disclosure_continue
import dev.daymark.resources.background_location_disclosure_details
import dev.daymark.resources.background_location_disclosure_title
import dev.daymark.resources.cancel
import dev.daymark.settings.str

internal enum class BackgroundLocationAction {
    ENABLE_AUTOMATION,
    OPEN_SETTINGS
}

@Composable
fun BackgroundLocationDisclosure(
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        modifier = modifier.testTag(tag = "background-location-disclosure"),
        onDismissRequest = onDismiss,
        title = { Text(text = str(resource = Res.string.background_location_disclosure_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(state = rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp)
            ) {
                Text(text = str(resource = Res.string.background_location_disclosure_body))
                Text(
                    text = str(resource = Res.string.background_location_disclosure_details),
                    modifier = Modifier.testTag(tag = "background-location-details")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onContinue,
                modifier = Modifier.testTag(tag = "background-location-confirm")
            ) {
                Text(text = str(resource = Res.string.background_location_disclosure_continue))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(tag = "background-location-dismiss")
            ) {
                Text(text = str(resource = Res.string.cancel))
            }
        }
    )
}
