package dev.daymark.presentation.features.setup.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.daymark.location.canRunAutomaticCheck
import dev.daymark.presentation.component.AndroidFailureNotificationControl
import dev.daymark.presentation.component.AndroidResultSettingsLinks
import dev.daymark.presentation.component.AutomaticAttemptPicker
import dev.daymark.presentation.component.AttendanceOption
import dev.daymark.presentation.component.AttendanceOptionState
import dev.daymark.presentation.component.BackgroundLocationAction
import dev.daymark.presentation.component.BackgroundLocationDisclosure
import dev.daymark.presentation.component.FailureNotificationControlState
import dev.daymark.presentation.features.setup.SetupUiState
import dev.daymark.resources.Res
import dev.daymark.resources.automation
import dev.daymark.resources.automation_denied
import dev.daymark.resources.onboarding_automation_help
import dev.daymark.resources.open_settings
import dev.daymark.resources.result_notifications
import dev.daymark.resources.result_notifications_android_help
import dev.daymark.settings.str

@Composable
internal fun SetupAutomation(state: SetupUiState, actions: SetupActions) {
    val available = !state.interactionBusy && !state.completed
    var pendingDisclosure by rememberSaveable { mutableStateOf<BackgroundLocationAction?>(value = null) }
    AttendanceOption(
        state = AttendanceOptionState(
            label = str(Res.string.automation),
            selected = state.draft.automaticEnabled,
            description = str(Res.string.onboarding_automation_help),
            enabled = available
        ),
        onChange = { enabled ->
            if (enabled) pendingDisclosure = BackgroundLocationAction.ENABLE_AUTOMATION
            else actions.setAutomaticCheck(false)
        }
    )
    if (state.draft.automaticEnabled) {
        AutomaticAttemptPicker(
            limit = state.draft.automaticAttemptLimit,
            enabled = available,
            onSelect = { limit -> actions.updateDraft(state.draft.copy(automaticAttemptLimit = limit)) }
        )
    }
    if (state.draft.automaticEnabled && state.automationCapabilities?.canRunAutomaticCheck == false) {
        Text(text = str(Res.string.automation_denied), style = MaterialTheme.typography.bodySmall)
        TextButton(
            onClick = { pendingDisclosure = BackgroundLocationAction.OPEN_SETTINGS },
            enabled = available
        ) {
            Text(text = str(Res.string.open_settings))
        }
    }
    SetupResultNotifications(state = state, actions = actions, enabled = available)
    pendingDisclosure?.let { action ->
        BackgroundLocationDisclosure(
            onContinue = {
                pendingDisclosure = null
                when (action) {
                    BackgroundLocationAction.ENABLE_AUTOMATION -> actions.setAutomaticCheck(true)
                    BackgroundLocationAction.OPEN_SETTINGS -> actions.openSettings()
                }
            },
            onDismiss = { pendingDisclosure = null }
        )
    }
}

@Composable
private fun SetupResultNotifications(state: SetupUiState, actions: SetupActions, enabled: Boolean) {
    AttendanceOption(
        state = AttendanceOptionState(
            label = str(resource = Res.string.result_notifications),
            selected = state.draft.resultNotificationsEnabled,
            description = str(resource = Res.string.result_notifications_android_help),
            enabled = enabled
        ),
        onChange = actions.setResultNotifications
    )
    val status = state.resultNotificationStatus ?: return
    if (!state.draft.resultNotificationsEnabled) return
    AndroidFailureNotificationControl(
        state = FailureNotificationControlState(
            status = status,
            soundEnabled = state.draft.resultFailureSoundEnabled,
            enabled = enabled
        ),
        actions = actions.resultNotificationActions
    )
    AndroidResultSettingsLinks(
        status = status,
        enabled = enabled,
        actions = actions.resultNotificationActions
    )
}
