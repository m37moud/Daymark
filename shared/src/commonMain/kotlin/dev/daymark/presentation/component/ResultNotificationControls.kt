package dev.daymark.presentation.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.daymark.notifications.ResultNotificationChannel
import dev.daymark.notifications.ResultNotificationStatus
import dev.daymark.resources.Res
import dev.daymark.resources.result_failure_channel_blocked
import dev.daymark.resources.result_failure_channel_enable
import dev.daymark.resources.result_failure_sound
import dev.daymark.resources.result_failure_sound_system_off
import dev.daymark.resources.result_notifications_denied
import dev.daymark.resources.result_notifications_system_settings
import dev.daymark.resources.result_success_channel_blocked
import dev.daymark.settings.str

data class ResultNotificationActions(
    val setSound: (Boolean) -> Unit = {},
    val enableFailureChannel: () -> Unit = {},
    val openSettings: (ResultNotificationChannel?) -> Unit = {}
)

internal data class FailureNotificationControlState(
    val status: ResultNotificationStatus,
    val soundEnabled: Boolean,
    val enabled: Boolean
)

@Composable
internal fun AndroidFailureNotificationControl(
    state: FailureNotificationControlState,
    actions: ResultNotificationActions,
    modifier: Modifier = Modifier
) {
    if (!state.status.appAllowed) return
    if (state.status.legacyChannelOnly) {
        TextButton(
            onClick = actions.enableFailureChannel,
            modifier = modifier,
            enabled = state.enabled && !state.status.successBlocked
        ) {
            Text(text = str(resource = Res.string.result_failure_channel_enable))
        }
    } else {
        AttendanceOption(
            state = AttendanceOptionState(
                label = str(resource = Res.string.result_failure_sound),
                selected = state.soundEnabled,
                enabled = state.enabled
            ),
            onChange = actions.setSound,
            modifier = modifier
        )
    }
}

@Composable
internal fun AndroidResultSettingsLinks(
    status: ResultNotificationStatus,
    enabled: Boolean,
    actions: ResultNotificationActions
) {
    if (!status.appAllowed) {
        ResultSettingsLink(
            message = str(resource = Res.string.result_notifications_denied),
            enabled = enabled
        ) {
            actions.openSettings(null)
        }
        return
    }
    if (status.successBlocked) {
        ResultSettingsLink(
            message = str(resource = Res.string.result_success_channel_blocked),
            enabled = enabled
        ) {
            actions.openSettings(ResultNotificationChannel.SUCCESS)
        }
    }
    if (status.failureBlocked || status.failureChannelSilent) {
        val message = if (status.failureBlocked) Res.string.result_failure_channel_blocked
        else Res.string.result_failure_sound_system_off
        ResultSettingsLink(message = str(resource = message), enabled = enabled) {
            actions.openSettings(ResultNotificationChannel.FAILURE)
        }
    }
}

@Composable
private fun ResultSettingsLink(message: String, enabled: Boolean, openSettings: () -> Unit) {
    Text(text = message, style = MaterialTheme.typography.bodySmall)
    TextButton(onClick = openSettings, enabled = enabled) {
        Text(text = str(resource = Res.string.result_notifications_system_settings))
    }
}
