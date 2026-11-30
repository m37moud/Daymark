package dev.daymark.presentation.features.historydetail

import dev.daymark.history.HistoryMetric
import dev.daymark.history.HistoryRange
import dev.daymark.history.historyMetrics
import dev.daymark.models.attendance.AttendanceStatus
import dev.daymark.models.attendance.DayKey
import kotlinx.datetime.LocalDate

data class HistoryDetailUiState(
    val metric: HistoryMetric,
    val from: LocalDate,
    val through: LocalDate,
    val range: HistoryRange = HistoryRange(emptyList(), null, from),
    val ready: Boolean = false,
    val invalidRange: Boolean = false,
    val storageError: Boolean = false,
    val busy: Boolean = false,
    val invalidCorrection: Boolean = false,
    val noteTooLong: Boolean = false,
    val savedKey: DayKey? = null
) {
    val records
        get() = range.records.filter {
            metric.includes(it) && (metric == HistoryMetric.WORK_MISSION || it.plan.key.date <= range.today)
        }.sortedByDescending { it.plan.key.date }
    private val earlierHolidayDates = range.earlierTimeOff
        .filterValues { it == AttendanceStatus.HOLIDAY }.keys.sortedDescending()
    val earlierTimeOffDates
        get() = when (metric) {
            HistoryMetric.HOLIDAY -> earlierHolidayDates
            HistoryMetric.LEAVE_REST -> range.earlierVacationDates.asReversed()
            else -> emptyList()
        }
    val metrics = historyMetrics(
        records = range.records,
        today = range.today,
        earlierVacationDates = range.earlierVacationDates,
        earlierHolidayCount = earlierHolidayDates.size
    )
    val showWorkDaysLabel get() = range.showsWorkMissions && !metrics.hasNonWorkDays
}
