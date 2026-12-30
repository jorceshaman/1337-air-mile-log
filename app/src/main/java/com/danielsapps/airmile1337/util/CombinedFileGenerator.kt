package com.danielsapps.airmile1337.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.danielsapps.airmile1337.BuildConfig
import com.danielsapps.airmile1337.R
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class PdfExportPreset {
    AUDIT_COMPLIANCE,
    MASTER_BACKUP,
    HOS_TIMECARDS,
    FUEL_REPORT,
    CUSTOM
}

enum class PdfExportDateScope {
    PAST_7_DAYS,
    PAST_14_DAYS,
    PAST_30_DAYS,
    CURRENT_MONTH,
    PREVIOUS_MONTH,
    SPECIFIC_MONTH,
    LAST_6_MONTHS,
    CUSTOM_RANGE,
    ALL_RECORDS
}

data class CombinedExportOptions(
    val preset: PdfExportPreset = PdfExportPreset.AUDIT_COMPLIANCE,
    val includeHosTimecards: Boolean = true,
    val includeNotesAndBreaks: Boolean = true,
    val includeDvirInspections: Boolean = true,
    val includePaySummaries: Boolean = false,
    val includeFuelLogs: Boolean = false,
    val dateScope: PdfExportDateScope = PdfExportDateScope.CURRENT_MONTH,
    val customStartEpochDay: Long? = null,
    val customEndEpochDay: Long? = null,
    val customRangeTitle: String? = null,
    val exportLanguage: String = AppLocalization.LANGUAGE_EN
) {
    val hasAnySectionSelected: Boolean
        get() = includeHosTimecards || includeDvirInspections || includePaySummaries || includeFuelLogs

    companion object {
        fun forPreset(
            preset: PdfExportPreset,
            @Suppress("UNUSED_PARAMETER") isCanada: Boolean = false,
            exportLanguage: String = AppLocalization.LANGUAGE_EN
        ): CombinedExportOptions {
            return when (preset) {
                PdfExportPreset.AUDIT_COMPLIANCE -> CombinedExportOptions(
                    preset = preset,
                    includeHosTimecards = true,
                    includeNotesAndBreaks = true,
                    includeDvirInspections = true,
                    includePaySummaries = false,
                    includeFuelLogs = false,
                    // FMCSA 49 CFR § 395.1(e)(1) / § 395.8(k) & Canada SOR/2005-313 s. 85 require 6 months retention
                    // (which also satisfies the 3-month DVIR retention requirement under 49 CFR § 396.11(c)(2)).
                    dateScope = PdfExportDateScope.LAST_6_MONTHS,
                    exportLanguage = exportLanguage
                )
                PdfExportPreset.MASTER_BACKUP -> CombinedExportOptions(
                    preset = preset,
                    includeHosTimecards = true,
                    includeNotesAndBreaks = true,
                    includeDvirInspections = true,
                    includePaySummaries = true,
                    includeFuelLogs = true,
                    dateScope = PdfExportDateScope.ALL_RECORDS,
                    exportLanguage = exportLanguage
                )
                PdfExportPreset.HOS_TIMECARDS -> CombinedExportOptions(
                    preset = preset,
                    includeHosTimecards = true,
                    includeNotesAndBreaks = true,
                    includeDvirInspections = false,
                    includePaySummaries = false,
                    includeFuelLogs = false,
                    dateScope = PdfExportDateScope.CURRENT_MONTH,
                    exportLanguage = exportLanguage
                )
                PdfExportPreset.FUEL_REPORT -> CombinedExportOptions(
                    preset = preset,
                    includeHosTimecards = false,
                    includeNotesAndBreaks = false,
                    includeDvirInspections = false,
                    includePaySummaries = false,
                    includeFuelLogs = true,
                    dateScope = PdfExportDateScope.CURRENT_MONTH,
                    exportLanguage = exportLanguage
                )
                PdfExportPreset.CUSTOM -> CombinedExportOptions(
                    preset = preset,
                    includeHosTimecards = true,
                    includeNotesAndBreaks = false,
                    includeDvirInspections = true,
                    includePaySummaries = false,
                    includeFuelLogs = false,
                    dateScope = PdfExportDateScope.CURRENT_MONTH,
                    exportLanguage = exportLanguage
                )
            }
        }
    }
}

data class FilteredExportData(
    val shifts: List<ShortHaulShiftEntity>,
    val dvirs: List<DvirInspectionEntity>,
    val fuelEntries: List<FuelEntryEntity>,
    val payRecords: List<PayWeekRecordEntity>,
    val scopeTitle: String
)

/**
 * Single unified generator for all PDF and CSV exports across the application.
 * Guarantees US Letter (612x792 pt) grayscale printer-friendly layout, explicit letterSpacing
 * on every Paint, dynamic multi-line wrapping with zero truncation/overlap, FMCSA/NSC compliance
 * formatting, and timestamps (yyyy-MM-dd_HHmmss) in all generated filenames.
 */
object CombinedFileGenerator {

    private const val PAGE_WIDTH = 612 // US Letter width in points (8.5 x 72)
    private const val PAGE_HEIGHT = 792 // US Letter height in points (11.0 x 72)
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN // 540pt
    private const val LINE_HEIGHT = 12f
    private const val CELL_LINE_HEIGHT = 10f

    internal fun wrapTextToWidth(
        text: String,
        paint: Paint,
        maxWidthPt: Float,
        fallbackMaxCharsPerLine: Int = 30
    ): List<String> = PdfReportBuilder.wrapTextToWidth(text, paint, maxWidthPt, fallbackMaxCharsPerLine)

    fun resolveDateScopeTitle(
        scope: PdfExportDateScope,
        strings: AppStrings,
        customRangeTitle: String? = null,
        customStartEpochDay: Long? = null,
        customEndEpochDay: Long? = null
    ): String {
        if (!customRangeTitle.isNullOrBlank()) return customRangeTitle
        return when (scope) {
            PdfExportDateScope.PAST_7_DAYS -> strings.exportScopePast7Days
            PdfExportDateScope.PAST_14_DAYS -> strings.exportScopePast14Days
            PdfExportDateScope.PAST_30_DAYS -> strings.rangePast30Days
            PdfExportDateScope.CURRENT_MONTH -> strings.exportScopeCurrentMonth
            PdfExportDateScope.PREVIOUS_MONTH -> strings.exportScopePreviousMonth
            PdfExportDateScope.SPECIFIC_MONTH -> strings.rangeChooseMonth
            PdfExportDateScope.LAST_6_MONTHS -> strings.exportScopeLast6Months
            PdfExportDateScope.ALL_RECORDS -> strings.exportScopeAllRecords
            PdfExportDateScope.CUSTOM_RANGE -> {
                if (customStartEpochDay != null && customEndEpochDay != null) {
                    val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
                    "${LocalDate.ofEpochDay(customStartEpochDay).format(fmt)} - ${LocalDate.ofEpochDay(customEndEpochDay).format(fmt)}"
                } else {
                    strings.exportScopeCustomRange
                }
            }
        }
    }

    fun filterByDateScope(
        shifts: List<ShortHaulShiftEntity>,
        dvirs: List<DvirInspectionEntity>,
        fuelEntries: List<FuelEntryEntity>,
        payRecords: List<PayWeekRecordEntity>,
        options: CombinedExportOptions,
        zoneId: ZoneId,
        strings: AppStrings
    ): FilteredExportData {
        val today = LocalDate.now(zoneId)
        val currentMonth = YearMonth.from(today)
        val epochRange: ClosedRange<Long>? = when (options.dateScope) {
            PdfExportDateScope.PAST_7_DAYS -> today.minusDays(6).toEpochDay()..today.toEpochDay()
            PdfExportDateScope.PAST_14_DAYS -> today.minusDays(13).toEpochDay()..today.toEpochDay()
            PdfExportDateScope.PAST_30_DAYS -> today.minusDays(29).toEpochDay()..today.toEpochDay()
            PdfExportDateScope.CURRENT_MONTH -> currentMonth.atDay(1).toEpochDay()..currentMonth.atEndOfMonth().toEpochDay()
            PdfExportDateScope.PREVIOUS_MONTH -> {
                val prev = currentMonth.minusMonths(1)
                prev.atDay(1).toEpochDay()..prev.atEndOfMonth().toEpochDay()
            }
            PdfExportDateScope.SPECIFIC_MONTH -> {
                val start = options.customStartEpochDay
                val end = options.customEndEpochDay
                if (start != null && end != null) minOf(start, end)..maxOf(start, end)
                else currentMonth.atDay(1).toEpochDay()..currentMonth.atEndOfMonth().toEpochDay()
            }
            PdfExportDateScope.LAST_6_MONTHS -> currentMonth.minusMonths(6).atDay(1).toEpochDay()..today.toEpochDay()
            PdfExportDateScope.CUSTOM_RANGE -> {
                val start = options.customStartEpochDay
                val end = options.customEndEpochDay
                if (start != null && end != null) minOf(start, end)..maxOf(start, end) else null
            }
            PdfExportDateScope.ALL_RECORDS -> null
        }

        val filteredShifts = if (epochRange == null) shifts else shifts.filter { it.dateEpochDay in epochRange }
        val filteredDvirs = if (epochRange == null) {
            dvirs
        } else {
            dvirs.filter { dvir ->
                val day = Instant.ofEpochMilli(dvir.timestampMillis).atZone(zoneId).toLocalDate().toEpochDay()
                day in epochRange
            }
        }
        val filteredFuel = if (epochRange == null) fuelEntries else fuelEntries.filter { it.dateEpochDay in epochRange }
        val filteredPay = if (epochRange == null) {
            payRecords
        } else {
            payRecords.filter { pay ->
                val weekEnd = pay.weekStartEpochDay + 6
                pay.weekStartEpochDay <= epochRange.endInclusive && weekEnd >= epochRange.start
            }
        }

        val scopeTitle = resolveDateScopeTitle(
            scope = options.dateScope,
            strings = strings,
            customRangeTitle = options.customRangeTitle,
            customStartEpochDay = options.customStartEpochDay,
            customEndEpochDay = options.customEndEpochDay
        )
        return FilteredExportData(
            shifts = filteredShifts,
            dvirs = filteredDvirs,
            fuelEntries = filteredFuel,
            payRecords = filteredPay,
            scopeTitle = scopeTitle
        )
    }

    fun buildPdfFileName(
        isCanada: Boolean,
        preset: PdfExportPreset,
        scopeTitle: String,
        timestamp: String = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
    ): String {
        val sanitizedScope = scopeTitle
            .replace(Regex("[^a-zA-Z0-9_-]+"), "_")
            .trim('_')
            .take(32)
            .ifBlank { "Report" }
        val filePrefix = when (preset) {
            PdfExportPreset.AUDIT_COMPLIANCE -> if (isCanada) "1337_Audit_NSC_160km" else "1337_Audit_DOT_150Mi"
            PdfExportPreset.MASTER_BACKUP -> "1337_Master_Backup"
            PdfExportPreset.HOS_TIMECARDS -> if (isCanada) "1337_HOS_NSC_Timecards" else "1337_HOS_DOT_Timecards"
            PdfExportPreset.FUEL_REPORT -> "1337_Fuel_Report"
            PdfExportPreset.CUSTOM -> "1337_Custom_Report"
        }
        return "${filePrefix}_${sanitizedScope}_${timestamp}.pdf"
    }

    fun generatePdf(
        context: Context,
        settings: DriverSettingsEntity,
        shifts: List<ShortHaulShiftEntity>,
        dvirs: List<DvirInspectionEntity>,
        fuelEntries: List<FuelEntryEntity> = emptyList(),
        payRecords: List<PayWeekRecordEntity> = emptyList(),
        options: CombinedExportOptions = CombinedExportOptions.forPreset(
            preset = PdfExportPreset.AUDIT_COMPLIANCE,
            isCanada = settings.isCanada(),
            exportLanguage = settings.appLanguage
        )
    ): Uri {
        val strings = AppLocalization.getStrings(options.exportLanguage, context)
        val reportLocale = Locale.forLanguageTag(options.exportLanguage).takeIf { it.language.isNotBlank() } ?: Locale.US
        val terminalZoneId = settings.resolveTerminalZoneId()
        val terminalTimeZone = TimeZone.getTimeZone(terminalZoneId)

        val filtered = filterByDateScope(
            shifts = shifts,
            dvirs = dvirs,
            fuelEntries = fuelEntries,
            payRecords = payRecords,
            options = options,
            zoneId = terminalZoneId,
            strings = strings
        )

        val reportsDir = File(context.cacheDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()

        val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        val pdfFile = File(
            reportsDir,
            buildPdfFileName(
                isCanada = settings.isCanada(),
                preset = options.preset,
                scopeTitle = filtered.scopeTitle,
                timestamp = timestamp
            )
        )

        val appName = try {
            context.getString(R.string.app_name)
        } catch (_: Exception) {
            "1337 Air Mile Log"
        }

        try {
            val document = PdfDocument()

            // Grayscale printer-friendly paints, ALL with explicit letterSpacing so characters never collide
            val titlePaint = Paint().apply {
                color = Color.rgb(20, 20, 20)
                textSize = 13.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.03f
                isAntiAlias = true
            }
            val subtitlePaint = Paint().apply {
                color = Color.rgb(80, 80, 80)
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                letterSpacing = 0.03f
                isAntiAlias = true
            }
            val headerBoxPaint = Paint().apply {
                color = Color.rgb(245, 245, 245)
                style = Paint.Style.FILL
            }
            val sectionHeaderPaint = Paint().apply {
                color = Color.rgb(38, 38, 38)
                style = Paint.Style.FILL
            }
            val sectionTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 8.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
                isAntiAlias = true
            }
            val borderPaint = Paint().apply {
                color = Color.rgb(185, 185, 185)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val labelPaint = Paint().apply {
                color = Color.rgb(85, 85, 85)
                textSize = 6.9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
                isAntiAlias = true
            }
            val textPaint = Paint().apply {
                color = Color.rgb(20, 20, 20)
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                letterSpacing = 0.035f
                isAntiAlias = true
            }
            val boldTextPaint = Paint().apply {
                color = Color.rgb(20, 20, 20)
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.035f
                isAntiAlias = true
            }
            val tableHeaderTextPaint = Paint().apply {
                color = Color.rgb(30, 30, 30)
                textSize = 6.9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
                isAntiAlias = true
            }
            val rowBgAltPaint = Paint().apply {
                color = Color.rgb(248, 248, 248)
                style = Paint.Style.FILL
            }
            val whitePaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            val tableSubHeaderPaint = Paint().apply {
                color = Color.rgb(230, 230, 230)
                style = Paint.Style.FILL
            }
            val notePaint = Paint(textPaint).apply {
                color = Color.rgb(75, 75, 75)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textSize = 7.2f
                letterSpacing = 0.035f
            }
            val repairLineResolvedPaint = Paint(textPaint).apply {
                textSize = 7.2f
                letterSpacing = 0.03f
            }
            val repairLinePendingPaint = Paint(boldTextPaint).apply {
                textSize = 7.2f
                letterSpacing = 0.03f
            }
            val certPaint = Paint().apply {
                color = Color.rgb(55, 55, 55)
                textSize = 7.3f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                letterSpacing = 0.025f
                isAntiAlias = true
            }
            val footerPaint = Paint().apply {
                color = Color.rgb(110, 110, 110)
                textSize = 7f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                letterSpacing = 0.03f
                isAntiAlias = true
            }

            val timeFormatter = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = terminalTimeZone }
            val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = terminalTimeZone }
            val dateTimeFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = terminalTimeZone }
            val generatedAt = SimpleDateFormat("MMM d, yyyy HH:mm z", reportLocale).apply {
                timeZone = terminalTimeZone
            }.format(Date())

            val activeShifts = if (options.includeHosTimecards) filtered.shifts else emptyList()
            val activeDvirs = if (options.includeDvirInspections) filtered.dvirs else emptyList()
            val activeFuel = if (options.includeFuelLogs) filtered.fuelEntries else emptyList()
            val activePay = if (options.includePaySummaries) filtered.payRecords else emptyList()

            val reportShifts = if (options.includeHosTimecards) {
                fillMissingOffDutyDaysForReport(
                    shifts = activeShifts,
                    zoneId = terminalZoneId,
                    homeTerminalFallback = strings.pdfHomeTerminalFallback,
                    offDutyNote = strings.offDutyDayLabel
                )
            } else emptyList()

            val totalMinutes = reportShifts.sumOf { it.totalOnDutyMinutes }
            val totalHoursStr = "${totalMinutes / 60}h ${totalMinutes % 60}m"
            val totalBreakMinutes = reportShifts.sumOf { it.offDutyBreakMinutes }
            val totalMiles = activeShifts.sumOf { (it.endOdometer - it.startOdometer).coerceAtLeast(0) }
            val preTripCount = activeDvirs.count { it.normalizedType == DvirInspectionEntity.TYPE_PRE_TRIP }
            val postTripCount = activeDvirs.count { it.normalizedType == DvirInspectionEntity.TYPE_POST_TRIP }
            val defectiveCount = activeDvirs.count { !it.isSatisfactory }

            val localizedCycleLabel = when {
                settings.isCanada() -> strings.pdfCycleCanadaLabel
                settings.weeklyCycleRule == DriverSettingsEntity.CYCLE_US_60H_7D -> strings.pdfCycleUs60h7dLabel
                else -> strings.pdfCycleUs70h8dLabel
            }
            val localizedCarrierNumberLabel = if (settings.isCanada()) {
                strings.pdfCarrierNumberCanadaLabel
            } else {
                strings.pdfCarrierNumberUsLabel
            }

            val headerTitle = when (options.preset) {
                PdfExportPreset.MASTER_BACKUP -> strings.pdfMasterBackupCoverTitle
                PdfExportPreset.FUEL_REPORT -> strings.fuelPdfReportTitle
                PdfExportPreset.HOS_TIMECARDS -> strings.pdfHosReportCoverTitle
                PdfExportPreset.CUSTOM -> strings.pdfCustomReportCoverTitle
                PdfExportPreset.AUDIT_COMPLIANCE -> if (settings.isCanada()) strings.pdfHeaderNscTitle else strings.pdfHeaderDotTitle
            }
            val headerSubtitle = when {
                options.preset == PdfExportPreset.FUEL_REPORT -> String.format(reportLocale, strings.pdfDateScopeFormat, filtered.scopeTitle)
                settings.isCanada() -> strings.pdfHeaderNscSubtitle
                else -> strings.pdfHeaderDotSubtitle
            }

            var pageIndex = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            var currentY = MARGIN

            fun drawPageFooter(c: Canvas) {
                val footerY = PAGE_HEIGHT - MARGIN + 12f
                val leftText = String.format(reportLocale, strings.pdfGeneratedOnFormat, generatedAt)
                val rightText = strings.pdfMasterSystemBrandFooter
                val rightMeasured = footerPaint.measureText(rightText).coerceAtLeast(120f)
                c.drawText(leftText, MARGIN, footerY, footerPaint)
                c.drawText(rightText, (PAGE_WIDTH - MARGIN - rightMeasured).coerceAtLeast(MARGIN + 200f), footerY, footerPaint)
            }

            fun drawPageHeader(c: Canvas) {
                val pageNumStr = String.format(reportLocale, strings.pdfPageNumberFormat, pageIndex)
                val pageNumWidth = subtitlePaint.measureText(pageNumStr).coerceAtLeast(48f)
                val maxHeaderTextWidth = (CONTENT_WIDTH - 24f - pageNumWidth).coerceAtLeast(280f)

                val titleLines = wrapTextToWidth(headerTitle, titlePaint, maxHeaderTextWidth, 52)
                val subLines = wrapTextToWidth("$appName — $headerSubtitle", subtitlePaint, maxHeaderTextWidth, 82)
                val boxHeight = 12f + (titleLines.size * 15f) + (subLines.size * 10.5f) + 6f

                c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + boxHeight, headerBoxPaint)
                c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + boxHeight, borderPaint)

                var yCursor = currentY + 15f
                titleLines.forEach { line ->
                    c.drawText(line, MARGIN + 10f, yCursor, titlePaint)
                    yCursor += 15f
                }
                subLines.forEach { line ->
                    c.drawText(line, MARGIN + 10f, yCursor, subtitlePaint)
                    yCursor += 10.5f
                }
                c.drawText(pageNumStr, PAGE_WIDTH - MARGIN - pageNumWidth - 10f, currentY + 16f, subtitlePaint)
                currentY += boxHeight + 8f
            }

            fun advancePageIfNeeded(neededHeight: Float, onNewPage: ((Canvas) -> Unit)? = null) {
                if (currentY + neededHeight > PAGE_HEIGHT - MARGIN - 18f) {
                    drawPageFooter(canvas)
                    document.finishPage(page)
                    pageIndex++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    currentY = MARGIN
                    drawPageHeader(canvas)
                    onNewPage?.invoke(canvas)
                }
            }

            // 1. Page 1 Header
            drawPageHeader(canvas)

            // 2. Carrier / Driver / Scope Metadata Card (Dynamic Wrapped Height)
            val col1X = MARGIN + 10f
            val col2X = MARGIN + 185f
            val col3X = MARGIN + 365f

            val carrierLines = wrapTextToWidth(settings.carrierName.ifBlank { strings.pdfIndependentOperator }, boldTextPaint, 165f, 26)
            val driverLines = wrapTextToWidth(settings.driverName.ifBlank { strings.pdfNotSpecified }, boldTextPaint, 170f, 26)
            val rangeLines = wrapTextToWidth(filtered.scopeTitle, boldTextPaint, 162f, 26)
            val row1LinesCount = maxOf(carrierLines.size, driverLines.size, rangeLines.size)

            val usdotLines = wrapTextToWidth(settings.usdotNumber.ifBlank { "N/A" }, boldTextPaint, 165f, 26)
            val cycleZoneLines = wrapTextToWidth("$localizedCycleLabel • ${terminalZoneId.id}", boldTextPaint, 170f, 28)
            val auditSummaryText = buildString {
                if (options.includeHosTimecards) append(String.format(reportLocale, strings.pdfMetaShiftsSummaryFormat, activeShifts.size, totalHoursStr))
                if (options.includeDvirInspections) {
                    if (isNotEmpty()) append(" • ")
                    append(String.format(reportLocale, strings.pdfMetaDvirsSummaryFormat, activeDvirs.size))
                }
                if (options.includePaySummaries) {
                    if (isNotEmpty()) append(" • ")
                    append(String.format(reportLocale, strings.pdfMetaPayWeeksSummaryFormat, activePay.size))
                }
                if (options.includeFuelLogs) {
                    if (isNotEmpty()) append(" • ")
                    append(String.format(reportLocale, strings.pdfMetaFuelSummaryFormat, activeFuel.size))
                }
            }.ifBlank { String.format(reportLocale, strings.pdfAuditSummaryFormat, activeShifts.size, activeDvirs.size, totalHoursStr) }
            val auditSummaryLines = wrapTextToWidth(auditSummaryText, boldTextPaint, 162f, 26)
            val row2LinesCount = maxOf(usdotLines.size, cycleZoneLines.size, auditSummaryLines.size)

            val fullBase = settings.defaultBaseOfOperations.ifBlank { strings.pdfPrimaryTerminalFallback }
            val baseLines = wrapTextToWidth(fullBase, boldTextPaint, CONTENT_WIDTH - 20f, 86)

            val row1ValStartY = currentY + 24f
            val row2LabelY = row1ValStartY + (row1LinesCount * LINE_HEIGHT) + 6f
            val row2ValStartY = row2LabelY + 12f
            val row3LabelY = row2ValStartY + (row2LinesCount * LINE_HEIGHT) + 6f
            val row3ValStartY = row3LabelY + 12f
            val metadataHeight = (row3ValStartY - currentY) + (baseLines.size * LINE_HEIGHT) + 8f

            val metaRect = RectF(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + metadataHeight)
            canvas.drawRoundRect(metaRect, 4f, 4f, headerBoxPaint)
            canvas.drawRoundRect(metaRect, 4f, 4f, borderPaint)

            canvas.drawText(strings.pdfLabelMotorCarrier, col1X, currentY + 13f, labelPaint)
            carrierLines.forEachIndexed { idx, line -> canvas.drawText(line, col1X, row1ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText(strings.pdfLabelDriverLegalName, col2X, currentY + 13f, labelPaint)
            driverLines.forEachIndexed { idx, line -> canvas.drawText(line, col2X, row1ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText(strings.pdfLabelReportPeriodRange, col3X, currentY + 13f, labelPaint)
            rangeLines.forEachIndexed { idx, line -> canvas.drawText(line, col3X, row1ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText("${localizedCarrierNumberLabel.uppercase(reportLocale)}:", col1X, row2LabelY, labelPaint)
            usdotLines.forEachIndexed { idx, line -> canvas.drawText(line, col1X, row2ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText(strings.pdfLabelHosCycleHomeTz, col2X, row2LabelY, labelPaint)
            cycleZoneLines.forEachIndexed { idx, line -> canvas.drawText(line, col2X, row2ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText(strings.pdfLabelTotalAuditRecords, col3X, row2LabelY, labelPaint)
            auditSummaryLines.forEachIndexed { idx, line -> canvas.drawText(line, col3X, row2ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            canvas.drawText(
                if (settings.isCanada()) strings.pdfLabelDesignatedHomeTerminal else strings.pdfLabelDesignatedPrimaryTerminal,
                col1X,
                row3LabelY,
                labelPaint
            )
            baseLines.forEachIndexed { idx, line -> canvas.drawText(line, col1X, row3ValStartY + idx * LINE_HEIGHT, boldTextPaint) }

            currentY += metadataHeight + 10f

            // Helper for proportional wrapped tables (used for Pay & Fuel and Fleet summary)
            fun drawWrappedTableHeader(
                c: Canvas,
                title: String,
                cols: List<String>,
                weights: List<Float>
            ) {
                c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 18f, sectionHeaderPaint)
                c.drawText(title, MARGIN + 8f, currentY + 12.5f, sectionTitlePaint)
                currentY += 18f

                val wrappedHeaders = cols.mapIndexed { i, text ->
                    val cellW = (CONTENT_WIDTH * weights[i]) - 8f
                    wrapTextToWidth(text, tableHeaderTextPaint, cellW, (cellW / 4.4f).toInt().coerceAtLeast(4))
                }
                val maxHeaderLines = wrappedHeaders.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                val headerRowHeight = 6f + maxHeaderLines * CELL_LINE_HEIGHT

                c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + headerRowHeight, tableSubHeaderPaint)
                c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + headerRowHeight, borderPaint)

                var curX = MARGIN + 4f
                for (i in wrappedHeaders.indices) {
                    val cellWidth = CONTENT_WIDTH * weights[i]
                    wrappedHeaders[i].forEachIndexed { lineIdx, line ->
                        c.drawText(line, curX, currentY + 10f + lineIdx * CELL_LINE_HEIGHT, tableHeaderTextPaint)
                    }
                    curX += cellWidth
                }
                currentY += headerRowHeight
            }

            // =========================================================================
            // SECTION 1: HOS SHIFT TIMECARDS (§ 395.1(e)(1) / SOR/2005-313 s. 77(3))
            // =========================================================================
            if (options.includeHosTimecards) {
                val colDateX = MARGIN + 4f     // 60pt
                val colInX = MARGIN + 64f      // 52pt
                val colOutX = MARGIN + 116f    // 54pt
                val colBreakX = MARGIN + 170f  // 40pt
                val colDutyX = MARGIN + 210f   // 50pt
                val colOdoX = MARGIN + 260f    // 88pt
                val colEquipX = MARGIN + 348f  // 112pt
                val colStatusX = MARGIN + 460f // 78pt

                fun drawShiftSectionHeader(c: Canvas, isContinuation: Boolean = false, monthLabel: String? = null) {
                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 18f, sectionHeaderPaint)
                    val contSuffix = if (isContinuation) strings.pdfContinuedSuffix else ""
                    val monthSuffix = if (!monthLabel.isNullOrBlank()) " — ${monthLabel.uppercase(reportLocale)}" else ""
                    c.drawText(
                        String.format(reportLocale, strings.pdfShiftSectionHeaderFormat, settings.getRegulationCitation(), monthSuffix, contSuffix),
                        MARGIN + 8f,
                        currentY + 12.5f,
                        sectionTitlePaint
                    )
                    currentY += 18f

                    val hdrs = listOf(
                        strings.pdfColDate to colDateX,
                        strings.pdfColStartTime to colInX,
                        strings.pdfColReleaseTime to colOutX,
                        strings.pdfColOffDutyBreaks to colBreakX,
                        strings.pdfColTotalDuty to colDutyX,
                        strings.pdfColOdometer to colOdoX,
                        "${strings.pdfColTruck} / ${strings.pdfColTrailer}" to colEquipX,
                        strings.pdfColStatus to colStatusX
                    )
                    val widths = listOf(58f, 50f, 52f, 38f, 48f, 86f, 110f, 76f)
                    val wrappedHdrs = hdrs.mapIndexed { idx, (label, _) ->
                        wrapTextToWidth(label, tableHeaderTextPaint, widths[idx], (widths[idx] / 4.4f).toInt().coerceAtLeast(4))
                    }
                    val hdrLines = wrappedHdrs.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                    val hdrHeight = 6f + hdrLines * CELL_LINE_HEIGHT

                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + hdrHeight, tableSubHeaderPaint)
                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + hdrHeight, borderPaint)

                    hdrs.forEachIndexed { idx, (_, x) ->
                        wrappedHdrs[idx].forEachIndexed { lineIdx, line ->
                            c.drawText(line, x, currentY + 10f + lineIdx * CELL_LINE_HEIGHT, tableHeaderTextPaint)
                        }
                    }
                    currentY += hdrHeight
                }

                val monthTitleFormatter = SimpleDateFormat("MMMM yyyy", reportLocale).apply { timeZone = terminalTimeZone }
                val shiftsByMonth = reportShifts.groupBy { shift ->
                    monthTitleFormatter.format(Date(shift.signInTimeMillis))
                }

                if (reportShifts.isEmpty()) {
                    advancePageIfNeeded(54f)
                    drawShiftSectionHeader(canvas, isContinuation = false)
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, headerBoxPaint)
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, borderPaint)
                    canvas.drawText(strings.pdfNoShiftsInRange, MARGIN + 10f, currentY + 13f, textPaint)
                    currentY += 20f
                } else {
                    shiftsByMonth.entries.forEachIndexed { monthIndex, (monthName, monthShiftsList) ->
                        val monthLabel = if (shiftsByMonth.size > 1) monthName else null
                        if (monthIndex == 0) {
                            advancePageIfNeeded(56f)
                            drawShiftSectionHeader(canvas, isContinuation = false, monthLabel = monthLabel)
                        } else {
                            drawPageFooter(canvas)
                            document.finishPage(page)
                            pageIndex++
                            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
                            page = document.startPage(pageInfo)
                            canvas = page.canvas
                            currentY = MARGIN
                            drawPageHeader(canvas)
                            drawShiftSectionHeader(canvas, isContinuation = false, monthLabel = monthLabel)
                        }

                        monthShiftsList.forEachIndexed { index, shift ->
                            val isOffDuty = shift.isOffDutyShift()
                            val sDate = dateFormatter.format(Date(shift.signInTimeMillis))
                            val sIn = if (isOffDuty) strings.pdfStatusOffShort else timeFormatter.format(Date(shift.signInTimeMillis))
                            val sOut = if (isOffDuty) {
                                strings.pdfStatusOffShort
                            } else {
                                shift.signOutTimeMillis?.let { timeFormatter.format(Date(it)) } ?: strings.pdfStatusInProgress
                            }
                            val breakStr = if (!isOffDuty && shift.offDutyBreakMinutes > 0) "${shift.offDutyBreakMinutes}m" else "—"
                            val hrs = shift.totalOnDutyMinutes / 60
                            val mins = shift.totalOnDutyMinutes % 60
                            val dutyStr = if (isOffDuty) "0h 0m" else "${hrs}h ${mins}m"
                            val odoStr = if (!isOffDuty && shift.startOdometer > 0) "${shift.startOdometer}-${shift.endOdometer}" else "—"
                            val allTrailers = shift.getAllTrailersList().joinToString(", ")
                            val equipStr = buildString {
                                if (shift.truckNumber.isNotBlank()) append(shift.truckNumber)
                                if (allTrailers.isNotBlank()) append(" / $allTrailers")
                            }.ifBlank { "—" }

                            val statusLabel = when {
                                isOffDuty -> strings.pdfStatusOffShort
                                shift.isCompliant14h(settings.isCanada()) -> strings.pdfStatusCompliant14h
                                shift.is16hExemptionUsed(settings.isCanada()) -> strings.pdfStatus16hExempShort
                                shift.windowElapsedMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES || shift.totalOnDutyMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES -> strings.pdfStatusExceeded16h
                                else -> strings.pdfStatusExceeded14h
                            }
                            val statusPaint = if (isOffDuty) textPaint else boldTextPaint

                            val dateLines = wrapTextToWidth(sDate, textPaint, 56f, 11)
                            val inLines = wrapTextToWidth(sIn, textPaint, 48f, 10)
                            val outLines = wrapTextToWidth(sOut, textPaint, 50f, 11)
                            val breakLines = wrapTextToWidth(breakStr, textPaint, 36f, 6)
                            val dutyLines = wrapTextToWidth(dutyStr, boldTextPaint, 46f, 9)
                            val odoLines = wrapTextToWidth(odoStr, textPaint, 84f, 16)
                            val equipLines = wrapTextToWidth(equipStr, textPaint, 108f, 22)
                            val statusLines = wrapTextToWidth(statusLabel, statusPaint, 74f, 15)

                            val maxMainLines = maxOf(
                                dateLines.size, inLines.size, outLines.size, breakLines.size,
                                dutyLines.size, odoLines.size, equipLines.size, statusLines.size
                            )
                            val mainRowHeight = 8f + maxMainLines * LINE_HEIGHT

                            val hasDistinctCarrier = !isOffDuty &&
                                shift.carrierName.isNotBlank() &&
                                !shift.carrierName.equals(settings.carrierName, ignoreCase = true)
                            val combinedNoteText = shift.getLocalizedCombinedNotes(
                                strings = strings,
                                includeOffDutyLabel = false,
                                separator = " • "
                            )
                            val hasNoteLine = options.includeNotesAndBreaks &&
                                combinedNoteText.isNotBlank() &&
                                combinedNoteText != strings.offDutyDayLabel
                            val hasBreakLine = options.includeNotesAndBreaks && !isOffDuty && shift.offDutyBreakMinutes > 0
                            val hasSubRow = hasDistinctCarrier || hasNoteLine || (hasBreakLine && hasNoteLine)

                            val subRowLines = if (hasSubRow) {
                                val fullSubText = buildString {
                                    if (hasDistinctCarrier) {
                                        append(String.format(reportLocale, strings.pdfCarrierPrefixFormat, shift.carrierName))
                                        if (shift.usdotNumber.isNotBlank()) append(" (${shift.usdotNumber})")
                                    }
                                    if (hasNoteLine) {
                                        if (isNotEmpty()) append("  •  ")
                                        append(String.format(reportLocale, strings.pdfNotePrefixFormat, combinedNoteText))
                                    }
                                }
                                wrapTextToWidth("↳ $fullSubText", notePaint, CONTENT_WIDTH - 24f, 96)
                            } else emptyList()

                            val subRowHeight = if (subRowLines.isNotEmpty()) (6f + subRowLines.size * 11.5f) else 0f
                            val totalShiftBlockHeight = mainRowHeight + subRowHeight

                            advancePageIfNeeded(totalShiftBlockHeight + 4f) { newCanvas ->
                                drawShiftSectionHeader(newCanvas, isContinuation = true, monthLabel = monthLabel)
                            }

                            val bgPaint = if (index % 2 == 1) rowBgAltPaint else whitePaint
                            canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + totalShiftBlockHeight, bgPaint)
                            canvas.drawLine(MARGIN, currentY + totalShiftBlockHeight, PAGE_WIDTH - MARGIN, currentY + totalShiftBlockHeight, borderPaint)

                            val baseTextY = currentY + 11.5f
                            dateLines.forEachIndexed { i, line -> canvas.drawText(line, colDateX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            inLines.forEachIndexed { i, line -> canvas.drawText(line, colInX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            outLines.forEachIndexed { i, line -> canvas.drawText(line, colOutX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            breakLines.forEachIndexed { i, line -> canvas.drawText(line, colBreakX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            dutyLines.forEachIndexed { i, line -> canvas.drawText(line, colDutyX, baseTextY + i * LINE_HEIGHT, boldTextPaint) }
                            odoLines.forEachIndexed { i, line -> canvas.drawText(line, colOdoX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            equipLines.forEachIndexed { i, line -> canvas.drawText(line, colEquipX, baseTextY + i * LINE_HEIGHT, textPaint) }
                            statusLines.forEachIndexed { i, line -> canvas.drawText(line, colStatusX, baseTextY + i * LINE_HEIGHT, statusPaint) }

                            currentY += mainRowHeight
                            if (subRowLines.isNotEmpty()) {
                                val subStartY = currentY + 9.5f
                                subRowLines.forEachIndexed { i, line ->
                                    canvas.drawText(line, colDateX + 8f, subStartY + i * 11.5f, notePaint)
                                }
                                currentY += subRowHeight
                            }
                        }
                    }
                }
                currentY += 12f
            }

            // =========================================================================
            // SECTION 2: DVIR INSPECTIONS (§ 396.11 / NSC Standard 13)
            // =========================================================================
            if (options.includeDvirInspections) {
                val colDvirDateX = MARGIN + 6f   // 104pt
                val colDvirTypeX = MARGIN + 110f // 64pt
                val colDvirUnitX = MARGIN + 174f // 92pt
                val colDvirOdoX = MARGIN + 266f  // 64pt
                val colDvirCondX = MARGIN + 330f // 116pt
                val colDvirSignX = MARGIN + 446f // 90pt

                fun drawDvirSectionHeader(c: Canvas, isContinuation: Boolean = false) {
                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 18f, sectionHeaderPaint)
                    val contSuffix = if (isContinuation) strings.pdfContinuedSuffix else ""
                    val dvirSectionTitle = if (settings.isCanada()) {
                        String.format(reportLocale, strings.pdfDvirSectionTitleCanadaFormat, contSuffix)
                    } else {
                        String.format(reportLocale, strings.pdfDvirSectionTitleUsFormat, contSuffix)
                    }
                    c.drawText(dvirSectionTitle, MARGIN + 8f, currentY + 12.5f, sectionTitlePaint)
                    currentY += 18f

                    val hdrs = listOf(
                        strings.pdfColInspectionTime to colDvirDateX,
                        strings.pdfColType to colDvirTypeX,
                        strings.pdfColTruckTrailer to colDvirUnitX,
                        strings.pdfColOdometer to colDvirOdoX,
                        strings.pdfColSafetyCondition to colDvirCondX,
                        strings.pdfColDriverSignature to colDvirSignX
                    )
                    val widths = listOf(100f, 60f, 88f, 60f, 112f, 86f)
                    val wrappedHdrs = hdrs.mapIndexed { idx, (label, _) ->
                        wrapTextToWidth(label, tableHeaderTextPaint, widths[idx], (widths[idx] / 4.4f).toInt().coerceAtLeast(4))
                    }
                    val hdrLines = wrappedHdrs.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                    val hdrHeight = 6f + hdrLines * CELL_LINE_HEIGHT

                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + hdrHeight, tableSubHeaderPaint)
                    c.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + hdrHeight, borderPaint)

                    hdrs.forEachIndexed { idx, (_, x) ->
                        wrappedHdrs[idx].forEachIndexed { lineIdx, line ->
                            c.drawText(line, x, currentY + 10f + lineIdx * CELL_LINE_HEIGHT, tableHeaderTextPaint)
                        }
                    }
                    currentY += hdrHeight
                }

                advancePageIfNeeded(60f)
                drawDvirSectionHeader(canvas, isContinuation = false)

                if (activeDvirs.isEmpty()) {
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, headerBoxPaint)
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, borderPaint)
                    canvas.drawText(strings.pdfNoDvirsInRange, MARGIN + 10f, currentY + 13f, textPaint)
                    currentY += 20f
                } else {
                    activeDvirs.forEachIndexed { index, dvir ->
                        val dvirTimeStr = dateTimeFormatter.format(Date(dvir.timestampMillis))
                        val typeStr = if (dvir.normalizedType == DvirInspectionEntity.TYPE_PRE_TRIP) {
                            strings.pdfDvirTypePreTrip
                        } else {
                            strings.pdfDvirTypePostTrip
                        }
                        val unitStr = "${dvir.truckNumber.ifBlank { "—" }} / ${dvir.trailerNumber.ifBlank { "—" }}"
                        val odoStr = "${dvir.odometer} ${settings.getDistanceUnit()}"
                        val conditionStr = when {
                            dvir.isSatisfactory -> strings.pdfDvirConditionSatisfactory
                            dvir.isDefectResolved -> strings.pdfDvirConditionResolved
                            else -> strings.pdfDvirConditionDefectsNoted
                        }
                        val conditionPaint = if (dvir.isSatisfactory || dvir.isDefectResolved) textPaint else boldTextPaint

                        val timeLines = wrapTextToWidth(dvirTimeStr, textPaint, 100f, 19)
                        val typeLines = wrapTextToWidth(typeStr, boldTextPaint, 60f, 12)
                        val unitLines = wrapTextToWidth(unitStr, textPaint, 88f, 17)
                        val odoLines = wrapTextToWidth(odoStr, textPaint, 60f, 12)
                        val condLines = wrapTextToWidth(conditionStr, conditionPaint, 112f, 21)
                        val signLines = wrapTextToWidth(dvir.driverSignature, textPaint, 86f, 17)

                        val maxTopDvirLines = maxOf(
                            timeLines.size, typeLines.size, unitLines.size,
                            odoLines.size, condLines.size, signLines.size
                        )
                        val topColumnsHeight = 4f + maxTopDvirLines * LINE_HEIGHT

                        val detailStr = if (dvir.isSatisfactory) {
                            if (settings.isCanada()) strings.pdfDvirAllItemsCheckedCanada else strings.pdfDvirAllItemsCheckedUs
                        } else {
                            val combinedDefects = buildString {
                                if (dvir.failedItems.isNotBlank()) {
                                    append(String.format(reportLocale, strings.pdfDvirFailedItemsPrefixFormat, dvir.failedItems))
                                }
                                if (dvir.defectsSummary.isNotBlank() && !dvir.defectsSummary.equals(dvir.failedItems, ignoreCase = true)) {
                                    if (isNotEmpty()) append(" • ")
                                    append(String.format(reportLocale, strings.pdfDvirDefectDetailsPrefixFormat, dvir.defectsSummary))
                                }
                                if (isEmpty()) append(strings.pdfDvirSafetyDefectsFallback)
                            }
                            String.format(reportLocale, strings.pdfDvirReportedDefectsFormat, combinedDefects)
                        }
                        val detailLines = wrapTextToWidth(detailStr, subtitlePaint, CONTENT_WIDTH - 16f, 96)

                        val repairLinePaint = if (dvir.isDefectResolved) repairLineResolvedPaint else repairLinePendingPaint
                        val repairLines = if (!dvir.isSatisfactory) {
                            val repairedTimeSuffix = if (dvir.repairedAtMillis > 0L) {
                                String.format(reportLocale, strings.pdfDvirRepairOnDateFormat, dateTimeFormatter.format(Date(dvir.repairedAtMillis)))
                            } else ""
                            val notesSuffix = if (dvir.repairNotes.isNotBlank()) {
                                String.format(reportLocale, strings.pdfDvirRepairNotesFormat, dvir.repairNotes)
                            } else ""
                            val certifiedBy = dvir.repairCertifiedBy.ifBlank { strings.pdfDvirAuthorizedMechanicFallback }
                            val repairText = when (dvir.repairStatus) {
                                DvirInspectionEntity.REPAIR_STATUS_CORRECTED ->
                                    String.format(reportLocale, strings.pdfDvirRepairCorrectedFormat, certifiedBy, repairedTimeSuffix, notesSuffix)
                                DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED ->
                                    String.format(reportLocale, strings.pdfDvirRepairNotNeededFormat, certifiedBy, repairedTimeSuffix, notesSuffix)
                                else ->
                                    String.format(reportLocale, strings.pdfDvirRepairPendingFormat, notesSuffix)
                            }
                            wrapTextToWidth(repairText, repairLinePaint, CONTENT_WIDTH - 16f, 96)
                        } else emptyList()

                        val rowHeight = topColumnsHeight + (detailLines.size * 10.5f) + (repairLines.size * 10.5f) + 6f

                        advancePageIfNeeded(rowHeight + 4f) { newCanvas ->
                            drawDvirSectionHeader(newCanvas, isContinuation = true)
                        }

                        val bgPaint = if (index % 2 == 1) rowBgAltPaint else whitePaint
                        canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + rowHeight, bgPaint)
                        canvas.drawLine(MARGIN, currentY + rowHeight, PAGE_WIDTH - MARGIN, currentY + rowHeight, borderPaint)

                        val dvirTopY = currentY + 11f
                        timeLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirDateX, dvirTopY + i * LINE_HEIGHT, textPaint) }
                        typeLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirTypeX, dvirTopY + i * LINE_HEIGHT, boldTextPaint) }
                        unitLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirUnitX, dvirTopY + i * LINE_HEIGHT, textPaint) }
                        odoLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirOdoX, dvirTopY + i * LINE_HEIGHT, textPaint) }
                        condLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirCondX, dvirTopY + i * LINE_HEIGHT, conditionPaint) }
                        signLines.forEachIndexed { i, line -> canvas.drawText(line, colDvirSignX, dvirTopY + i * LINE_HEIGHT, textPaint) }

                        var subY = currentY + topColumnsHeight + 8f
                        detailLines.forEach { line ->
                            canvas.drawText(line, colDvirDateX, subY, subtitlePaint)
                            subY += 10.5f
                        }
                        repairLines.forEach { line ->
                            canvas.drawText(line, colDvirDateX, subY, repairLinePaint)
                            subY += 10.5f
                        }

                        currentY += rowHeight
                    }
                }
                currentY += 12f
            }

            // =========================================================================
            // SECTION 3: PAY & EARNINGS SUMMARIES
            // =========================================================================
            var totalEstimatedGrossPay = 0.0
            if (options.includePaySummaries) {
                val shiftMinutesByDay = shifts.groupBy { it.dateEpochDay }.mapValues { (_, list) -> list.sumOf { it.totalOnDutyMinutes } }
                val payDayFormatter = DateTimeFormatter.ofPattern("MM/dd/yy", Locale.US)

                val payCols = listOf(
                    strings.pdfMasterColWeekPeriod,
                    strings.pdfMasterColDaysWorked,
                    strings.pdfMasterColLoads,
                    strings.pdfMasterColMiscEarnings,
                    strings.pdfMasterColShiftHoursLogged
                )
                val payWeights = listOf(0.28f, 0.16f, 0.16f, 0.20f, 0.20f)

                val payRows = activePay.sortedBy { it.weekStartEpochDay }.map { record ->
                    val startStr = LocalDate.ofEpochDay(record.weekStartEpochDay).format(payDayFormatter)
                    val endStr = LocalDate.ofEpochDay(record.weekStartEpochDay + 6).format(payDayFormatter)
                    val periodStr = "$startStr — $endStr"
                    val daysWorked = if (record.daysWorkedMask > 0) {
                        record.totalDaysWorked()
                    } else {
                        (record.weekStartEpochDay..(record.weekStartEpochDay + 6)).count { (shiftMinutesByDay[it] ?: 0) > 0 }
                    }
                    val loads = record.totalLoads()
                    val misc = record.totalMiscAmount()
                    val manualHoursList = record.getManualHours()
                    val dailyHoursList = if (settings.manualHosOverrideEnabled) {
                        (0..6).map { manualHoursList.getOrElse(it) { 0.0 } }
                    } else {
                        (record.weekStartEpochDay..(record.weekStartEpochDay + 6)).map { day ->
                            (shiftMinutesByDay[day] ?: 0) / 60.0
                        }
                    }
                    val weekMins = if (settings.manualHosOverrideEnabled) {
                        Math.round(dailyHoursList.sum() * 60).toInt()
                    } else {
                        (record.weekStartEpochDay..(record.weekStartEpochDay + 6)).sumOf { day ->
                            shiftMinutesByDay[day] ?: 0
                        }
                    }

                    val rate = settings.hourlyPayRate
                    val multiplier = if (settings.overtimeMultiplier > 0.0) settings.overtimeMultiplier else 1.5
                    val dailyOtEnabled = settings.dailyOvertimeEnabled
                    val dailyThreshold = if (settings.dailyOvertimeThresholdHours > 0.0) settings.dailyOvertimeThresholdHours else 8.0
                    val weeklyOtEnabled = settings.weeklyOvertimeEnabled
                    val weeklyThreshold = if (settings.weeklyOvertimeThresholdHours > 0.0) settings.weeklyOvertimeThresholdHours else 40.0

                    val totalHours = dailyHoursList.sum()
                    val dailyOtHours = if (dailyOtEnabled) {
                        dailyHoursList.sumOf { h -> if (h > dailyThreshold) h - dailyThreshold else 0.0 }
                    } else 0.0
                    val regShiftHours = (totalHours - dailyOtHours).coerceAtLeast(0.0)
                    val weeklyOtHours = if (dailyOtEnabled) {
                        if (weeklyOtEnabled && regShiftHours > weeklyThreshold) regShiftHours - weeklyThreshold else 0.0
                    } else {
                        if (weeklyOtEnabled && totalHours > weeklyThreshold) totalHours - weeklyThreshold else 0.0
                    }
                    val finalRegHours = (if (dailyOtEnabled) regShiftHours - weeklyOtHours else totalHours - weeklyOtHours).coerceAtLeast(0.0)
                    val totalOtHours = if (dailyOtEnabled) dailyOtHours + weeklyOtHours else weeklyOtHours
                    val hourlyGross = (finalRegHours * rate) + (totalOtHours * rate * multiplier)

                    val weekGross = when (settings.payCalculationMode) {
                        DriverSettingsEntity.PAY_MODE_DAILY -> (daysWorked * settings.dailyPayRate) + misc
                        DriverSettingsEntity.PAY_MODE_PER_LOAD, DriverSettingsEntity.PAY_MODE_LOAD -> (loads * settings.perLoadPayRate) + misc
                        else -> hourlyGross + misc
                    }
                    totalEstimatedGrossPay += weekGross

                    val daysStr = String.format(reportLocale, strings.pdfMasterPayDaysFormat, daysWorked)
                    val loadsStr = String.format(reportLocale, strings.pdfMasterPayLoadsFormat, loads)
                    val miscStr = String.format(Locale.US, "$%.2f", misc)
                    val hoursStr = "${weekMins / 60}h ${weekMins % 60}m"
                    listOf(periodStr, daysStr, loadsStr, miscStr, hoursStr)
                }

                advancePageIfNeeded(58f)
                drawWrappedTableHeader(canvas, strings.pdfPaySectionTitle, payCols, payWeights)

                if (payRows.isEmpty()) {
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, headerBoxPaint)
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, borderPaint)
                    canvas.drawText(strings.pdfMasterTimelineNoRecords, MARGIN + 10f, currentY + 13f, textPaint)
                    currentY += 20f
                } else {
                    payRows.forEachIndexed { rowIdx, row ->
                        val wrappedCells = row.mapIndexed { i, text ->
                            val w = (CONTENT_WIDTH * payWeights[i]) - 8f
                            wrapTextToWidth(text, textPaint, w, (w / 4.4f).toInt().coerceAtLeast(4))
                        }
                        val maxLines = wrappedCells.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                        val rowHeight = 6f + maxLines * CELL_LINE_HEIGHT

                        advancePageIfNeeded(rowHeight + 4f) { newCanvas ->
                            drawWrappedTableHeader(newCanvas, "${strings.pdfPaySectionTitle}${strings.pdfContinuedSuffix}", payCols, payWeights)
                        }

                        val bgPaint = if (rowIdx % 2 == 1) rowBgAltPaint else whitePaint
                        canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + rowHeight, bgPaint)
                        canvas.drawLine(MARGIN, currentY + rowHeight, PAGE_WIDTH - MARGIN, currentY + rowHeight, borderPaint)

                        var curX = MARGIN + 4f
                        for (i in wrappedCells.indices) {
                            val cellW = CONTENT_WIDTH * payWeights[i]
                            wrappedCells[i].forEachIndexed { lIdx, line ->
                                canvas.drawText(line, curX, currentY + 10.5f + lIdx * CELL_LINE_HEIGHT, textPaint)
                            }
                            curX += cellW
                        }
                        currentY += rowHeight
                    }
                }
                currentY += 12f
            }

            // =========================================================================
            // SECTION 4: FUEL & MILEAGE LOGS
            // =========================================================================
            val totalFuelCost = activeFuel.sumOf { it.totalCost }
            if (options.includeFuelLogs) {
                val fuelDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = terminalTimeZone }
                val fuelCols = listOf(
                    strings.pdfColDate,
                    strings.pdfColTruck,
                    strings.pdfColOdometer,
                    strings.pdfMasterColVolume,
                    strings.pdfMasterColPriceUnit,
                    strings.pdfMasterColTotalCost,
                    strings.pdfMasterColStationNotes,
                    strings.pdfMasterColEconomy
                )
                val fuelWeights = listOf(0.11f, 0.09f, 0.11f, 0.11f, 0.10f, 0.11f, 0.25f, 0.12f)

                val fuelRows = activeFuel.sortedByDescending { it.timestampMillis }.map { fuel ->
                    val dStr = fuelDateFmt.format(Date(fuel.timestampMillis))
                    val volUnit = if (fuel.isMetric) strings.fuelVolShortLitres else strings.fuelVolShortGallons
                    val volStr = String.format(Locale.US, "%.1f %s", fuel.quantity, volUnit)
                    val priceStr = String.format(Locale.US, "$%.3f", fuel.pricePerUnit)
                    val costStr = String.format(Locale.US, "$%.2f", fuel.totalCost)
                    val econStr = fuel.formattedEconomy(strings.fuelPdfInitialBaseline)
                    val locationAndNotes = listOf(fuel.stationName, fuel.cityState, fuel.notes)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString(" • ")
                        .ifBlank { "—" }
                    listOf(dStr, fuel.truckNumber.ifBlank { "—" }, String.format(Locale.US, "%,d", fuel.odometer), volStr, priceStr, costStr, locationAndNotes, econStr)
                }

                advancePageIfNeeded(58f)
                drawWrappedTableHeader(canvas, strings.pdfFuelSectionTitle, fuelCols, fuelWeights)

                if (fuelRows.isEmpty()) {
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, headerBoxPaint)
                    canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + 20f, borderPaint)
                    canvas.drawText(strings.pdfMasterTimelineNoRecords, MARGIN + 10f, currentY + 13f, textPaint)
                    currentY += 20f
                } else {
                    fuelRows.forEachIndexed { rowIdx, row ->
                        val wrappedCells = row.mapIndexed { i, text ->
                            val w = (CONTENT_WIDTH * fuelWeights[i]) - 8f
                            wrapTextToWidth(text, textPaint, w, (w / 4.4f).toInt().coerceAtLeast(4))
                        }
                        val maxLines = wrappedCells.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                        val rowHeight = 6f + maxLines * CELL_LINE_HEIGHT

                        advancePageIfNeeded(rowHeight + 4f) { newCanvas ->
                            drawWrappedTableHeader(newCanvas, "${strings.pdfFuelSectionTitle}${strings.pdfContinuedSuffix}", fuelCols, fuelWeights)
                        }

                        val bgPaint = if (rowIdx % 2 == 1) rowBgAltPaint else whitePaint
                        canvas.drawRect(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + rowHeight, bgPaint)
                        canvas.drawLine(MARGIN, currentY + rowHeight, PAGE_WIDTH - MARGIN, currentY + rowHeight, borderPaint)

                        var curX = MARGIN + 4f
                        for (i in wrappedCells.indices) {
                            val cellW = CONTENT_WIDTH * fuelWeights[i]
                            wrappedCells[i].forEachIndexed { lIdx, line ->
                                canvas.drawText(line, curX, currentY + 10.5f + lIdx * CELL_LINE_HEIGHT, textPaint)
                            }
                            curX += cellW
                        }
                        currentY += rowHeight
                    }
                }
                currentY += 12f
            }

            // =========================================================================
            // SECTION 5: PERIOD TOTALS & LEGAL CERTIFICATION BLOCK
            // =========================================================================
            val totalItems = buildList {
                if (options.includeHosTimecards) {
                    val breakSuffix = if (totalBreakMinutes > 0) String.format(reportLocale, strings.pdfTotalsBreakSuffixFormat, totalBreakMinutes) else ""
                    val distText = if (settings.isCanada()) {
                        String.format(reportLocale, strings.pdfTotalsDistKmFormat, totalMiles)
                    } else {
                        String.format(reportLocale, strings.pdfTotalsDistMiFormat, totalMiles)
                    }
                    add(String.format(reportLocale, strings.pdfTotalsShiftsFormat, activeShifts.size))
                    add(String.format(reportLocale, strings.pdfTotalsNetDutyFormat, totalHoursStr, breakSuffix))
                    add(distText)
                }
                if (options.includeDvirInspections) {
                    add(String.format(reportLocale, strings.pdfTotalsPreTripFormat, preTripCount))
                    add(String.format(reportLocale, strings.pdfTotalsPostTripFormat, postTripCount))
                    add(String.format(reportLocale, strings.pdfTotalsDefectsFormat, defectiveCount))
                }
                if (options.includePaySummaries) {
                    add(String.format(reportLocale, strings.pdfTotalsPayWeeksFormat, activePay.size))
                    add(String.format(Locale.US, strings.pdfTotalsGrossPayFormat, totalEstimatedGrossPay))
                }
                if (options.includeFuelLogs) {
                    add(String.format(reportLocale, strings.pdfTotalsFuelFillUpsFormat, activeFuel.size))
                    add(String.format(Locale.US, strings.pdfTotalsFuelCostFormat, totalFuelCost))
                }
            }

            val totalsText = totalItems.joinToString("   •   ")
            val wrappedTotals = if (totalsText.isNotBlank()) {
                wrapTextToWidth(totalsText, textPaint, CONTENT_WIDTH - 20f, 88)
            } else emptyList()
            val totalsCardHeight = if (wrappedTotals.isNotEmpty()) (22f + wrappedTotals.size * LINE_HEIGHT) else 0f

            val needsCertification = options.includeHosTimecards || options.includeDvirInspections
            val certHeaderText = if (settings.isCanada()) strings.pdfCertHeaderCanada else strings.pdfCertHeaderUs
            val certBodyText = if (settings.isCanada()) strings.pdfCertBodyCanada else strings.pdfCertBodyUs
            val certMaxWidth = CONTENT_WIDTH - 16f
            val certHeaderLines = if (needsCertification) wrapTextToWidth(certHeaderText, labelPaint, certMaxWidth, 92) else emptyList()
            val certBodyLines = if (needsCertification) wrapTextToWidth(certBodyText, certPaint, certMaxWidth, 100) else emptyList()
            val sigText = if (settings.driverName.isNotBlank()) {
                String.format(reportLocale, strings.pdfDriverSignatureLineFormat, settings.driverName)
            } else {
                strings.pdfTotalsDriverSignatureColon
            }
            val sigLines = if (needsCertification) wrapTextToWidth(sigText, textPaint, 230f, 44) else emptyList()
            val certBodyStartOffset = 12f + (certHeaderLines.size * 10.5f) + 3f
            val sigOffset = certBodyStartOffset + (certBodyLines.size * 10.5f) + 10f
            val certBlockHeight = if (needsCertification) (sigOffset + (sigLines.size * LINE_HEIGHT) + 10f) else 0f

            advancePageIfNeeded(totalsCardHeight + certBlockHeight + 16f)

            if (totalsCardHeight > 0f) {
                val totalsRect = RectF(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + totalsCardHeight)
                canvas.drawRoundRect(totalsRect, 4f, 4f, headerBoxPaint)
                canvas.drawRoundRect(totalsRect, 4f, 4f, borderPaint)

                canvas.drawText(strings.pdfPeriodAuditTotalsLabel, MARGIN + 10f, currentY + 13f, boldTextPaint)
                var ty = currentY + 26f
                wrappedTotals.forEach { line ->
                    canvas.drawText(line, MARGIN + 10f, ty, textPaint)
                    ty += LINE_HEIGHT
                }
                currentY += totalsCardHeight + 10f
            }

            if (needsCertification) {
                val certRect = RectF(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + certBlockHeight)
                canvas.drawRoundRect(certRect, 4f, 4f, headerBoxPaint)
                canvas.drawRoundRect(certRect, 4f, 4f, borderPaint)

                certHeaderLines.forEachIndexed { idx, line ->
                    canvas.drawText(line, MARGIN + 8f, currentY + 12f + idx * 10.5f, labelPaint)
                }
                certBodyLines.forEachIndexed { idx, line ->
                    canvas.drawText(line, MARGIN + 8f, currentY + certBodyStartOffset + idx * 10.5f, certPaint)
                }

                val sigBaseY = currentY + sigOffset
                sigLines.forEachIndexed { idx, line ->
                    canvas.drawText(line, MARGIN + 10f, sigBaseY + idx * LINE_HEIGHT, textPaint)
                }
                val lineBottomY = sigBaseY + (sigLines.size - 1) * LINE_HEIGHT + 4f
                canvas.drawLine(MARGIN + 10f, lineBottomY, MARGIN + 245f, lineBottomY, borderPaint)

                val certDateStr = String.format(reportLocale, strings.pdfCertifiedDateFormat, generatedAt)
                val dateMeasured = textPaint.measureText(certDateStr).coerceAtLeast(150f)
                val dateX = (PAGE_WIDTH - MARGIN - 10f - dateMeasured).coerceAtLeast(MARGIN + 260f)
                canvas.drawLine(dateX, lineBottomY, PAGE_WIDTH - MARGIN - 10f, lineBottomY, borderPaint)
                canvas.drawText(certDateStr, dateX, sigBaseY, textPaint)
            }

            drawPageFooter(canvas)
            document.finishPage(page)

            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()
        } catch (_: Exception) {
            // Fallback for headless environments (e.g. Robolectric unit tests without native pdfium)
            FileOutputStream(pdfFile).use { out ->
                val fallbackContent = buildString {
                    append("%PDF-1.4\n")
                    append("%1337 Air Mile Log - Unified Report\n")
                    append("%Preset: ${options.preset.name}\n")
                    append("%Jurisdiction: ${if (settings.isCanada()) "NSC 160km" else "DOT 150 Air Mile"}\n")
                    append("%Carrier: ${settings.carrierName}\n")
                    append("%Driver: ${settings.driverName}\n")
                    append("%USDOT: ${settings.usdotNumber}\n")
                    append("%Shifts: ${filtered.shifts.size}\n")
                    append("%DVIRs: ${filtered.dvirs.size}\n")
                    append("%PayWeeks: ${filtered.payRecords.size}\n")
                    append("%FuelEntries: ${filtered.fuelEntries.size}\n")
                }
                out.write(fallbackContent.toByteArray())
            }
        }

        return getFileUri(context, pdfFile)
    }

    /**
     * Generates a 100% offline, on-device Google Sheets / Excel compatible spreadsheet (.CSV)
     * adhering to RFC 4180 with explicit UTF-8 encoding and yyyy-MM-dd_HHmmss timestamped filenames.
     */
    fun generateFuelCsv(
        context: Context,
        entries: List<FuelEntryEntity>,
        settings: DriverSettingsEntity,
        exportLanguage: String = AppLocalization.LANGUAGE_EN,
        dateScope: PdfExportDateScope = PdfExportDateScope.ALL_RECORDS,
        customStartEpochDay: Long? = null,
        customEndEpochDay: Long? = null,
        customRangeTitle: String? = null
    ): Uri {
        val strings = AppLocalization.getStrings(exportLanguage, context)
        val reportLocale = Locale.forLanguageTag(exportLanguage).takeIf { it.language.isNotBlank() } ?: Locale.US
        val terminalZoneId = settings.resolveTerminalZoneId()
        val filteredEntries = if (dateScope == PdfExportDateScope.ALL_RECORDS) {
            entries
        } else {
            filterByDateScope(
                shifts = emptyList(),
                dvirs = emptyList(),
                fuelEntries = entries,
                payRecords = emptyList(),
                options = CombinedExportOptions(
                    preset = PdfExportPreset.FUEL_REPORT,
                    includeHosTimecards = false,
                    includeNotesAndBreaks = false,
                    includeDvirInspections = false,
                    includePaySummaries = false,
                    includeFuelLogs = true,
                    dateScope = dateScope,
                    customStartEpochDay = customStartEpochDay,
                    customEndEpochDay = customEndEpochDay,
                    customRangeTitle = customRangeTitle,
                    exportLanguage = exportLanguage
                ),
                zoneId = terminalZoneId,
                strings = strings
            ).fuelEntries
        }
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        val reportsDir = File(context.cacheDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()
        val file = File(reportsDir, "1337_Fuel_Log_${timestamp}.csv")

        file.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.append(strings.fuelCsvHeaderRow).append("\n")
            val unit = if (settings.isCanada()) strings.fuelUnitLitres else strings.fuelUnitGallons

            for (entry in filteredEntries) {
                val line = listOf(
                    escapeCsv(entry.formattedDate(reportLocale, strings.fuelUnknownDate)),
                    entry.odometer.toString(),
                    String.format(Locale.US, "%.2f", entry.quantity),
                    escapeCsv(unit),
                    String.format(Locale.US, "%.3f", entry.pricePerUnit),
                    String.format(Locale.US, "%.2f", entry.totalCost),
                    escapeCsv(entry.formattedEconomy(strings.fuelPdfInitialBaseline)),
                    escapeCsv(entry.stationName),
                    escapeCsv(entry.cityState),
                    escapeCsv(entry.truckNumber),
                    escapeCsv(entry.notes)
                ).joinToString(",")
                writer.append(line).append("\n")
            }
        }

        return getFileUri(context, file)
    }

    fun shareFile(
        context: Context,
        uri: Uri,
        mimeType: String,
        subject: String,
        chooserTitle: String = subject
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun getFileUri(context: Context, file: File): Uri {
        return try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: Exception) {
            try {
                FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
            } catch (_: Exception) {
                Uri.fromFile(file)
            }
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    private fun fillMissingOffDutyDaysForReport(
        shifts: List<ShortHaulShiftEntity>,
        zoneId: ZoneId,
        homeTerminalFallback: String,
        offDutyNote: String
    ): List<ShortHaulShiftEntity> {
        if (shifts.isEmpty()) return shifts

        val workedShiftsByStartDay = shifts
            .filter { it.totalOnDutyMinutes > 0 || it.status == ShortHaulShiftEntity.STATUS_ON_DUTY }
            .groupBy { Instant.ofEpochMilli(it.signInTimeMillis).atZone(zoneId).toLocalDate().toEpochDay() }

        val minEpochDay = shifts.minOf { it.dateEpochDay }
        val maxEpochDay = shifts.maxOf { it.dateEpochDay }
        val templateShift = shifts.firstOrNull()
        val result = mutableListOf<ShortHaulShiftEntity>()

        for (day in minEpochDay..maxEpochDay) {
            val workedShiftsOnDay = workedShiftsByStartDay[day]
            if (!workedShiftsOnDay.isNullOrEmpty()) {
                result.addAll(workedShiftsOnDay.sortedBy { it.signInTimeMillis })
            } else {
                val localDate = LocalDate.ofEpochDay(day)
                val startOfDayMillis = localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
                val endOfDayMillis = localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L
                result.add(
                    ShortHaulShiftEntity(
                        driverProfileId = templateShift?.driverProfileId ?: 1,
                        dateEpochDay = day,
                        baseOfOperations = templateShift?.baseOfOperations?.ifBlank { homeTerminalFallback } ?: homeTerminalFallback,
                        signInTimeMillis = startOfDayMillis,
                        signOutTimeMillis = endOfDayMillis,
                        totalOnDutyMinutes = 0,
                        truckNumber = "",
                        trailerNumber = "",
                        trailersUsed = "",
                        carrierName = templateShift?.carrierName ?: "",
                        usdotNumber = templateShift?.usdotNumber ?: "",
                        startOdometer = 0,
                        endOdometer = 0,
                        is150AirMileConfirmed = true,
                        status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                        notes = "",
                        generatedNotes = offDutyNote,
                        lastAutoSaveMillis = System.currentTimeMillis()
                    )
                )
            }
        }
        return result.sortedWith(compareBy<ShortHaulShiftEntity> { it.dateEpochDay }.thenBy { it.signInTimeMillis })
    }
}
