package dev.daymark.android.previews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.daymark.history.AttendancePeriodSettings
import dev.daymark.models.attendance.AttendanceStatus
import dev.daymark.models.attendance.HistoryMonth
import dev.daymark.presentation.features.history.HistoryActions
import dev.daymark.presentation.features.history.HistoryContent
import dev.daymark.presentation.features.history.HistoryUiState
import dev.daymark.settings.AppLanguage
import dev.daymark.settings.LocalAppLanguage
import dev.daymark.settings.ThemePreference
import dev.daymark.settings.WithPlatformLocale
import dev.daymark.ui.theme.DaymarkTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

@Preview(name = "Time off before tracking", heightDp = 950)
@Composable
private fun HistoryAttendancePeriodPreview() {
    HistoryAttendancePeriodSample(theme = ThemePreference.LIGHT, language = AppLanguage.EN)
}

@Preview(name = "Time off before tracking · dark", heightDp = 950)
@Composable
private fun HistoryAttendancePeriodDarkPreview() {
    HistoryAttendancePeriodSample(theme = ThemePreference.DARK, language = AppLanguage.EN)
}

@Preview(
    name = "Time off before tracking · Arabic large text",
    locale = "ar",
    widthDp = 320,
    heightDp = 1100,
    fontScale = 1.5f
)
@Composable
private fun HistoryAttendancePeriodArabicPreview() {
    HistoryAttendancePeriodSample(theme = ThemePreference.DARK, language = AppLanguage.AR)
}

@Composable
private fun HistoryAttendancePeriodSample(theme: ThemePreference, language: AppLanguage) {
    val direction = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    WithPlatformLocale(language = language) {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalLayoutDirection provides direction
        ) {
            DaymarkTheme(preference = theme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    HistoryContent(
                        state = historyPreviewState,
                        onBack = {},
                        onEditTimeOff = {},
                        actions = HistoryActions(selectMonth = { _, _ -> }, saveCorrection = {})
                    )
                }
            }
        }
    }
}

private val previewToday = LocalDate(year = 2026, month = 11, day = 19)
private val previewVacation = LocalDate(year = 2026, month = 11, day = 7)
private val previewHoliday = LocalDate(year = 2026, month = 11, day = 8)
private val historyPreviewState = HistoryUiState(
    year = previewToday.year,
    month = previewToday.month.number,
    history = HistoryMonth(
        records = listOf(previewWorkMissionRecord()),
        present = 0,
        late = 0,
        absent = 0,
        earlierVacationDates = listOf(previewVacation),
        showsWorkMissions = true,
        earlierTimeOff = mapOf(
            previewVacation to AttendanceStatus.VACATION,
            previewHoliday to AttendanceStatus.HOLIDAY
        )
    ),
    ready = true,
    today = previewToday,
    period = AttendancePeriodSettings(closingDay = 20).periodFor(date = previewToday)
)
