package com.danielsapps.airmile1337.data.model

import com.danielsapps.airmile1337.data.repository.Preceding7DaysSummary
import com.danielsapps.airmile1337.data.repository.RestComplianceCheck
import com.danielsapps.airmile1337.ui.viewmodel.ShiftComplianceState

data class ShiftComplianceUiState(
    val activeShift: ShortHaulShiftEntity? = null,
    val driverSettings: DriverSettingsEntity = DriverSettingsEntity(),
    val complianceState: ShiftComplianceState = ShiftComplianceState.OFF_DUTY,
    val restCompliance: RestComplianceCheck = RestComplianceCheck(compliant = true, offDutyMinutes = 600, lastSignOutTimeMillis = null),
    val precedingSummary: Preceding7DaysSummary = Preceding7DaysSummary(totalMinutes = 0, daysCount = 0, shifts = emptyList()),
    val elapsedShiftMillis: Long = 0L,
    val remaining14hMillis: Long = 14L * 60 * 60 * 1000L,
    val remaining16hWindowMillis: Long = 16L * 60 * 60 * 1000L,
    val exemption8in30DaysCount: Int = 0,
    val is16HourExemptionEligible: Boolean = false
)
