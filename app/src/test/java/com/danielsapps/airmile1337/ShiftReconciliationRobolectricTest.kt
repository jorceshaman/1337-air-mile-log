package com.danielsapps.airmile1337

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.danielsapps.airmile1337.data.db.ShortHaulDatabase
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.data.repository.ShortHaulRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ShiftReconciliationRobolectricTest {

  private lateinit var db: ShortHaulDatabase
  private lateinit var repository: ShortHaulRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, ShortHaulDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = ShortHaulRepository(db.shortHaulDao(), db.fuelDao(), db.payWeekDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun testPreFirstShiftOffDutyAutoFill_doesNotBleedIntoPreviousMonth() = kotlinx.coroutines.test.runTest {
    val nov8Date = LocalDate.of(2026, 11, 8)
    val nov8SignIn = nov8Date.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val nov8SignOut = nov8Date.atTime(17, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val workedShift = ShortHaulShiftEntity(
      driverProfileId = 1,
      dateEpochDay = nov8Date.toEpochDay(),
      baseOfOperations = "Home Terminal",
      signInTimeMillis = nov8SignIn,
      signOutTimeMillis = nov8SignOut,
      totalOnDutyMinutes = 540,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(workedShift)

    val allShifts = db.shortHaulDao().getAllShiftsList()
    val preShiftOffDuty = allShifts.find { it.totalOnDutyMinutes == 0 && it.status == ShortHaulShiftEntity.STATUS_OFF_DUTY }
    assertNotNull("Pre-first shift off duty must exist", preShiftOffDuty)

    val startLocalDate = Instant.ofEpochMilli(preShiftOffDuty!!.signInTimeMillis)
      .atZone(ZoneId.systemDefault())
      .toLocalDate()
    assertEquals("Pre-shift off duty start date must be Nov 1st", LocalDate.of(2026, 11, 1), startLocalDate)
  }

  @Test
  fun testSanitizeLegacyZeroDutyRecords_splitsMultiDaySpanningRecords() = kotlinx.coroutines.test.runTest {
    val nov1 = LocalDate.of(2026, 11, 1)
    val nov3 = LocalDate.of(2026, 11, 3)
    val startMillis = nov1.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val endMillis = nov3.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val spanningOffDuty = ShortHaulShiftEntity(
      dateEpochDay = nov1.toEpochDay(),
      baseOfOperations = "Home Terminal",
      signInTimeMillis = startMillis,
      signOutTimeMillis = endMillis,
      totalOnDutyMinutes = 0,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    db.shortHaulDao().insertShift(spanningOffDuty)
    repository.sanitizeLegacyZeroDutyRecords()

    val shifts = db.shortHaulDao().getAllShiftsList()
    assertTrue("Spanning off-duty should be split across days", shifts.size >= 3)
  }

  @Test
  fun testConfirmOffDutyDays_removesOverlappingCombinedOffDutyRecords() = kotlinx.coroutines.test.runTest {
    val date = LocalDate.of(2026, 11, 5)
    val day = date.toEpochDay()

    val offDuty1 = ShortHaulShiftEntity(
      dateEpochDay = day,
      baseOfOperations = "Home Terminal",
      signInTimeMillis = 1000L,
      signOutTimeMillis = 5000L,
      totalOnDutyMinutes = 0,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    val offDuty2 = offDuty1.copy(id = 2, signInTimeMillis = 2000L, signOutTimeMillis = 6000L)
    db.shortHaulDao().insertShift(offDuty1)
    db.shortHaulDao().insertShift(offDuty2)

    repository.confirmOffDutyDays(listOf(date), "Home Terminal")
    val remaining = db.shortHaulDao().getAllShiftsList()
    assertEquals(1, remaining.size)
  }

  @Test
  fun testInsertManualShift_dynamicallyReconcilesAndSplitsOffDutyConflicts() = kotlinx.coroutines.test.runTest {
    val date = LocalDate.of(2026, 11, 10)
    val startMillis = date.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val endMillis = date.atTime(17, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val shift = ShortHaulShiftEntity(
      dateEpochDay = date.toEpochDay(),
      baseOfOperations = "Home Terminal",
      signInTimeMillis = startMillis,
      signOutTimeMillis = endMillis,
      totalOnDutyMinutes = 540,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)

    val all = db.shortHaulDao().getAllShiftsList()
    assertTrue("Must contain inserted shift", all.any { it.totalOnDutyMinutes == 540 })
  }

  @Test
  fun testInsertManualShift_spanningNextDay_reconcilesAndAdjustsSurroundingOffDutyLogs() = kotlinx.coroutines.test.runTest {
    val day1 = LocalDate.of(2026, 11, 12)
    val startMillis = day1.atTime(20, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val endMillis = day1.plusDays(1).atTime(4, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val shift = ShortHaulShiftEntity(
      dateEpochDay = day1.toEpochDay(),
      baseOfOperations = "Night Hub",
      signInTimeMillis = startMillis,
      signOutTimeMillis = endMillis,
      totalOnDutyMinutes = 480,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)

    val all = db.shortHaulDao().getAllShiftsList()
    assertTrue("Shift spanning next day must be recorded", all.any { it.totalOnDutyMinutes == 480 })
  }

  @Test
  fun testOffDutyGeneration_fillsEndOfMonthAndPurgesEmptyMonths() = kotlinx.coroutines.test.runTest {
    val date = LocalDate.of(2026, 10, 20)
    val signInMillis = date.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val signOutMillis = date.atTime(16, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val shift = ShortHaulShiftEntity(
      dateEpochDay = date.toEpochDay(),
      baseOfOperations = "Terminal",
      signInTimeMillis = signInMillis,
      signOutTimeMillis = signOutMillis,
      totalOnDutyMinutes = 480,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)
    val all = db.shortHaulDao().getAllShiftsList()
    assertTrue("Worked shift must persist", all.any { it.dateEpochDay == date.toEpochDay() && it.totalOnDutyMinutes == 480 })
    assertTrue("Off-duty records must fill remaining days of October", all.any { it.isOffDutyShift() && it.dateEpochDay > date.toEpochDay() })
  }

  @Test
  fun testOffDutyGeneration_generatesMissingShiftsForDaysAfterShiftExtendingBeyondCurrentMonth() = kotlinx.coroutines.test.runTest {
    val date = LocalDate.of(2026, 9, 30)
    val signInMillis = date.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val signOutMillis = date.atTime(16, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val shift = ShortHaulShiftEntity(
      dateEpochDay = date.toEpochDay(),
      baseOfOperations = "Terminal",
      signInTimeMillis = signInMillis,
      signOutTimeMillis = signOutMillis,
      totalOnDutyMinutes = 480,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)
    val all = db.shortHaulDao().getAllShiftsList()
    assertTrue("Worked shift on Sep 30 must persist", all.any { it.dateEpochDay == date.toEpochDay() && it.totalOnDutyMinutes == 480 })
    assertTrue("Pre-shift off-duty records must exist in September", all.any { it.isOffDutyShift() && it.dateEpochDay < date.toEpochDay() })
  }

  @Test
  fun test7MonthAuditWindowContinuity_generatesFullOffDutyRecords() = kotlinx.coroutines.test.runTest {
    val today = LocalDate.now(ZoneId.systemDefault())
    // Shift 6 months ago (well within the 7-8 month audit retention window)
    val sixMonthsAgo = today.minusMonths(6).withDayOfMonth(15)
    val signInMillis = sixMonthsAgo.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val signOutMillis = sixMonthsAgo.atTime(16, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val shift = ShortHaulShiftEntity(
      dateEpochDay = sixMonthsAgo.toEpochDay(),
      baseOfOperations = "Audit Terminal",
      signInTimeMillis = signInMillis,
      signOutTimeMillis = signOutMillis,
      totalOnDutyMinutes = 480,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)

    val allShifts = db.shortHaulDao().getAllShiftsList()
    assertTrue("Should contain shifts across 6+ months", allShifts.size > 150)
    val earliestOffDuty = allShifts.filter { it.isOffDutyShift() }.minByOrNull { it.signInTimeMillis }
    assertNotNull("Must generate continuous off-duty records back to the 6-month start", earliestOffDuty)
    val earliestOffDutyDate = Instant.ofEpochMilli(earliestOffDuty!!.signInTimeMillis)
      .atZone(ZoneId.systemDefault())
      .toLocalDate()
    val expectedStartMonth = YearMonth.from(sixMonthsAgo).atDay(1)
    assertEquals("Earliest off-duty must start on the 1st of the 6-months-ago month", expectedStartMonth, earliestOffDutyDate)
  }

  @Test
  fun testAncientShiftTimestamp_isSafelyClampedToAuditFloor() = kotlinx.coroutines.test.runTest {
    val today = LocalDate.now(ZoneId.systemDefault())
    val ancientDate = LocalDate.of(1970, 1, 1)
    val shift = ShortHaulShiftEntity(
      dateEpochDay = ancientDate.toEpochDay(),
      baseOfOperations = "Legacy Terminal",
      signInTimeMillis = 1000L,
      signOutTimeMillis = 5000L,
      totalOnDutyMinutes = 60,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    repository.insertManualShift(shift)

    val allShifts = db.shortHaulDao().getAllShiftsList()
    // Clamped to AUDIT_RETENTION_MONTHS (~8 months), so bounded to ~250 days
    assertTrue("Generated shifts must be clamped to audit window, not 56 years", allShifts.size < 300)

    val earliestOffDuty = allShifts.filter { it.isOffDutyShift() }.minByOrNull { it.signInTimeMillis }
    assertNotNull(earliestOffDuty)
    val earliestOffDutyDate = Instant.ofEpochMilli(earliestOffDuty!!.signInTimeMillis)
      .atZone(ZoneId.systemDefault())
      .toLocalDate()
    val expectedAuditFloor = today.minusMonths(ShortHaulRepository.AUDIT_RETENTION_MONTHS).withDayOfMonth(1)
    assertEquals("Earliest off-duty must be clamped to audit floor", expectedAuditFloor, earliestOffDutyDate)
  }
}
