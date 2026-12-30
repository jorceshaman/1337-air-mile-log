package com.danielsapps.airmile1337.util

import java.util.concurrent.ConcurrentHashMap

/**
 * Multilingual support for English, Mexican Spanish, French, and Romanian.
 * Provides comprehensive translations for transportation terminology, FMCSA/Canadian HOS regulations,
 * daily timecards, DVIR vehicle inspections, roadside inspection mode, dashboard countdowns, and settings.
 */
data class LanguageOption(
    val code: String,
    val nativeName: String,
    val flagEmoji: String
)

object AppLocalization {
    const val LANGUAGE_EN = "en"
    const val LANGUAGE_FR = "fr"
    const val LANGUAGE_ZH = "zh"
    const val LANGUAGE_PA = "pa"
    const val LANGUAGE_RO = "ro"
    const val LANGUAGE_ES = "es"
    const val LANGUAGE_TL = "tl"
    const val LANGUAGE_VI = "vi"

    // Top 2 Primary Languages (English & French)
    val PRIMARY_LANGUAGES: List<LanguageOption> = listOf(
        LanguageOption(LANGUAGE_EN, "English", "🇺🇸"),
        LanguageOption(LANGUAGE_FR, "Français (Canada)", "🇨🇦")
    )

    // Backward-compatible alias for primary languages
    val SUPPORTED_LANGUAGES: List<LanguageOption> get() = PRIMARY_LANGUAGES

    @Volatile
    private var appContext: android.content.Context? = null

    private val stringsCache = ConcurrentHashMap<String, AppStrings>()

    fun init(context: android.content.Context) {
        appContext = context.applicationContext
    }

    fun clearCache() {
        stringsCache.clear()
    }

    val ALL_BUILT_IN_LANGUAGES: List<LanguageOption> by lazy {
        PRIMARY_LANGUAGES + AssetLanguageManager.BUNDLED_ASSET_LANGUAGES
            .filter { it.code != LANGUAGE_EN && it.code != LANGUAGE_FR }
            .distinctBy { it.code }
            .sortedBy { it.nativeName }
    }

    fun getAllLanguages(context: android.content.Context? = null): List<LanguageOption> {
        return ALL_BUILT_IN_LANGUAGES
    }

    fun getStrings(languageCode: String, context: android.content.Context? = null): AppStrings {
        val clean = languageCode.lowercase().trim()
        if (clean == LANGUAGE_EN || clean.isBlank()) return EnglishStrings
        val rootCode = clean.split("-")[0].split("_")[0]
        val effectiveContext = context ?: appContext
        return when {
            AssetLanguageManager.isAssetLanguage(clean) || AssetLanguageManager.isAssetLanguage(rootCode) -> {
                val codeToUse = if (AssetLanguageManager.isAssetLanguage(clean)) clean else rootCode
                stringsCache[codeToUse]?.let { return it }
                val assetMap = AssetLanguageManager.getTranslations(effectiveContext, codeToUse)
                if (assetMap.isNotEmpty()) {
                    CustomDynamicStrings(assetMap, EnglishStrings).also { stringsCache[codeToUse] = it }
                } else EnglishStrings
            }
            else -> EnglishStrings
        }
    }

    /**
     * Returns an ordered map of every UI string key and its current English reference text.
     */
    fun getFullEnglishDictionary(): Map<String, String> {
        val strings = EnglishStrings
        val map = linkedMapOf(
            // Language Metadata & Notice
            "languageName" to strings.languageName,
            "aiTranslationNotice" to strings.aiTranslationNotice,

            // Navigation & Footer
            "navShift" to strings.navShift,
            "navDaily" to strings.navDaily,
            "navDvir" to strings.navDvir,
            "navPayday" to strings.navPayday,
            "navFuel" to strings.navFuel,
            "navPayAndFuel" to strings.navPayAndFuel,
            "navExport" to strings.navExport,
            "navSettings" to strings.navSettings,
            "archiveSubTab" to strings.archiveSubTab,
            "logsSubTab" to strings.logsSubTab,
            "complianceSubTab" to strings.complianceSubTab,
            "dvirSubTab" to strings.dvirSubTab,
            "appVersionFormat" to strings.appVersionFormat,
            "appLicenseNotice" to strings.appLicenseNotice,
            "sourceCodeReleasesGithubButton" to strings.sourceCodeReleasesGithubButton,

            // Dashboard
            "statusOffDuty" to strings.statusOffDuty,
            "statusOnDuty" to strings.statusOnDuty,
            "statusDriving" to strings.statusDriving,
            "shiftCountdownTitle" to strings.shiftCountdownTitle,
            "shiftWindowElapsed" to strings.shiftWindowElapsed,
            "mandatoryRestTitle" to strings.mandatoryRestTitle,
            "actionSignIn" to strings.actionSignIn,
            "actionSignOut" to strings.actionSignOut,
            "actionPreTrip" to strings.actionPreTrip,
            "actionPostTrip" to strings.actionPostTrip,
            "baseOfOperationsTitle" to strings.baseOfOperationsTitle,
            "recentActivityTitle" to strings.recentActivityTitle,
            "complianceGood" to strings.complianceGood,
            "complianceWarning" to strings.complianceWarning,
            "complianceViolation" to strings.complianceViolation,
            "airMileRadiusTitle" to strings.airMileRadiusTitle,

            // Daily Summary
            "details" to strings.details,
            "edit" to strings.edit,
            "delete" to strings.delete,
            "generateFormattedPdf" to strings.generateFormattedPdf,
            "pdfSubtitle" to strings.pdfSubtitle,
            "addMissingLog" to strings.addMissingLog,
            "shiftDetailsTitle" to strings.shiftDetailsTitle,
            "totalDutyHours" to strings.totalDutyHours,

            // DVIR Core
            "dvirTitle" to strings.dvirTitle,
            "dvirSubtitle" to strings.dvirSubtitle,
            "preTripTab" to strings.preTripTab,
            "postTripTab" to strings.postTripTab,
            "noDefectsFound" to strings.noDefectsFound,
            "defectsNoted" to strings.defectsNoted,
            "submitDvirButton" to strings.submitDvirButton,
            "truckNumberLabel" to strings.truckNumberLabel,
            "trailerNumberLabel" to strings.trailerNumberLabel,
            "odometerLabel" to strings.odometerLabel,
            "signatureLabel" to strings.signatureLabel,
            "dvirStep0Title" to strings.dvirStep0Title,
            "dvirStep1Title" to strings.dvirStep1Title,
            "dvirStep2Title" to strings.dvirStep2Title,
            "dvirExpressPass" to strings.dvirExpressPass,
            "dvirExpressPassDesc" to strings.dvirExpressPassDesc,
            "dvirItemPass" to strings.dvirItemPass,
            "dvirItemDefect" to strings.dvirItemDefect,

            // DVIR Categories & Items
            "dvirCatInCabTitle" to strings.dvirCatInCabTitle,
            "dvirItemHorn" to strings.dvirItemHorn,
            "dvirItemWipers" to strings.dvirItemWipers,
            "dvirItemMirrors" to strings.dvirItemMirrors,
            "dvirItemAirGauges" to strings.dvirItemAirGauges,
            "dvirCatBrakesTitle" to strings.dvirCatBrakesTitle,
            "dvirItemServiceBrakes" to strings.dvirItemServiceBrakes,
            "dvirItemParkingBrake" to strings.dvirItemParkingBrake,
            "dvirItemTrailerAirLines" to strings.dvirItemTrailerAirLines,
            "dvirCatSteeringTitle" to strings.dvirCatSteeringTitle,
            "dvirItemSteeringPlay" to strings.dvirItemSteeringPlay,
            "dvirItemFrontAxle" to strings.dvirItemFrontAxle,
            "dvirCatLightsTitle" to strings.dvirCatLightsTitle,
            "dvirItemHeadlights" to strings.dvirItemHeadlights,
            "dvirItemTurnSignals" to strings.dvirItemTurnSignals,
            "dvirItemMarkerLights" to strings.dvirItemMarkerLights,
            "dvirItemReflectors" to strings.dvirItemReflectors,
            "dvirCatTiresTitle" to strings.dvirCatTiresTitle,
            "dvirItemTireTread" to strings.dvirItemTireTread,
            "dvirItemWheelsRims" to strings.dvirItemWheelsRims,
            "dvirItemHubOil" to strings.dvirItemHubOil,
            "dvirCatCouplingTitle" to strings.dvirCatCouplingTitle,
            "dvirItemFifthWheel" to strings.dvirItemFifthWheel,
            "dvirItemSafetyLatch" to strings.dvirItemSafetyLatch,
            "dvirItemConnections" to strings.dvirItemConnections,
            "dvirCatEmergencyTitle" to strings.dvirCatEmergencyTitle,
            "dvirItemExtinguisher" to strings.dvirItemExtinguisher,
            "dvirItemTriangles" to strings.dvirItemTriangles,
            "dvirItemFuses" to strings.dvirItemFuses,

            // Roadside DOT / NSC Mode
            "dotRoadsideModeTitle" to strings.dotRoadsideModeTitle,
            "nscRoadsideModeTitle" to strings.nscRoadsideModeTitle,
            "dotExemptionTimeRecord" to strings.dotExemptionTimeRecord,
            "nscExemptionTimeRecord" to strings.nscExemptionTimeRecord,
            "officialIdTitle" to strings.officialIdTitle,
            "driverLicenseLabel" to strings.driverLicenseLabel,
            "currentShiftDutyStatus" to strings.currentShiftDutyStatus,
            "precedingDaysOnDutyTitle" to strings.precedingDaysOnDutyTitle,
            "exportDotPdfButton" to strings.exportDotPdfButton,
            "exportNscPdfButton" to strings.exportNscPdfButton,
            "copyReportTextButton" to strings.copyReportTextButton,
            "shareReportTextButton" to strings.shareReportTextButton,
            "backToSettings" to strings.backToSettings,

            // Settings & Profiles
            "settingsTitle" to strings.settingsTitle,
            "languageSectionTitle" to strings.languageSectionTitle,
            "languageSectionSubtitle" to strings.languageSectionSubtitle,
            "themeSectionTitle" to strings.themeSectionTitle,
            "jurisdictionSectionTitle" to strings.jurisdictionSectionTitle,
            "profileSectionTitle" to strings.profileSectionTitle,
            "carrierSectionTitle" to strings.carrierSectionTitle,
            "paydaySectionTitle" to strings.paydaySectionTitle,
            "saveSettingsButton" to strings.saveSettingsButton,
            "settingsSavedFeedback" to strings.settingsSavedFeedback,
            "editCarrierTitle" to strings.editCarrierTitle,
            "editCarrierSubtitle" to strings.editCarrierSubtitle,
            "linkedTerminalNotice" to strings.linkedTerminalNotice,
            "savedTrailersTitle" to strings.savedTrailersTitle,

            // Common Dialogs & Actions
            "selectLanguageTitle" to strings.selectLanguageTitle,
            "selectLanguageSubtitle" to strings.selectLanguageSubtitle,
            "searchLanguagePlaceholder" to strings.searchLanguagePlaceholder,
            "saveAndContinue" to strings.saveAndContinue,
            "cancel" to strings.cancel,
            "confirm" to strings.confirm,
            "save" to strings.save,
            "close" to strings.close,
            "ok" to strings.ok,
            "editShiftTitle" to strings.editShiftTitle,
            "editShiftSubtitle" to strings.editShiftSubtitle,
            "primaryTrailerLabel" to strings.primaryTrailerLabel,
            "additionalTrailersLabel" to strings.additionalTrailersLabel,
            "removeAllTrailersFromLog" to strings.removeAllTrailersFromLog,

            // Payday & Earnings
            "paydayHeroTitle" to strings.paydayHeroTitle,
            "paydayCurrentWeek" to strings.paydayCurrentWeek,
            "paydayPreviousWeek" to strings.paydayPreviousWeek,
            "paydayTwoWeeksAgo" to strings.paydayTwoWeeksAgo,
            "paydayEstimatedGross" to strings.paydayEstimatedGross,
            "paydaySetHourlyRateBelow" to strings.paydaySetHourlyRateBelow,
            "paydayTotalOnDuty" to strings.paydayTotalOnDuty,
            "paydayRegularHours" to strings.paydayRegularHours,
            "paydayOvertimeHours" to strings.paydayOvertimeHours,
            "paydayOtBreakdownPrefix" to strings.paydayOtBreakdownPrefix,
            "paydayDailyOtNotice" to strings.paydayDailyOtNotice,
            "paydayWeeklyOtNotice" to strings.paydayWeeklyOtNotice,
            "paydayShiftsInPeriodTitle" to strings.paydayShiftsInPeriodTitle,
            "paydayNoShiftsFound" to strings.paydayNoShiftsFound,
            "paydayTruckLabel" to strings.paydayTruckLabel,
            "paydayTrailerLabel" to strings.paydayTrailerLabel,
            "paydayOtBadge" to strings.paydayOtBadge,
            "paydayConfigTitle" to strings.paydayConfigTitle,
            "paydayConfigSubtitle" to strings.paydayConfigSubtitle,
            "paydayStartDayLabel" to strings.paydayStartDayLabel,
            "paydayEndDayLabel" to strings.paydayEndDayLabel,
            "paydayHourlyRateLabel" to strings.paydayHourlyRateLabel,
            "paydayHourlyRatePlaceholder" to strings.paydayHourlyRatePlaceholder,
            "paydayWeeklyOtTitle" to strings.paydayWeeklyOtTitle,
            "paydayWeeklyOtSubtitle" to strings.paydayWeeklyOtSubtitle,
            "paydayOtMultiplierLabel" to strings.paydayOtMultiplierLabel,
            "paydayWeeklyThresholdLabel" to strings.paydayWeeklyThresholdLabel,
            "paydayDailyOtTitle" to strings.paydayDailyOtTitle,
            "paydayDailyOtSubtitle" to strings.paydayDailyOtSubtitle,
            "paydayDailyThresholdLabel" to strings.paydayDailyThresholdLabel,
            "paydaySaveButton" to strings.paydaySaveButton,
            "paydaySavedFeedback" to strings.paydaySavedFeedback,

            // Days of week
            "daySunday" to strings.daySunday,
            "dayMonday" to strings.dayMonday,
            "dayTuesday" to strings.dayTuesday,
            "dayWednesday" to strings.dayWednesday,
            "dayThursday" to strings.dayThursday,
            "dayFriday" to strings.dayFriday,
            "daySaturday" to strings.daySaturday,

            // Profile & Carrier Fields
            "showPayTabTitle" to strings.showPayTabTitle,
            "showPayTabSubtitle" to strings.showPayTabSubtitle,
            "driverProfileSectionTitle" to strings.driverProfileSectionTitle,
            "driverNameLabel" to strings.driverNameLabel,
            "defaultTruckLabel" to strings.defaultTruckLabel,
            "defaultTrailerLabel" to strings.defaultTrailerLabel,
            "addCarrierButtonLabel" to strings.addCarrierButtonLabel,
            "addFirstCarrierPrompt" to strings.addFirstCarrierPrompt,
            "activeBadge" to strings.activeBadge,
            "defaultBadge" to strings.defaultBadge,
            "trailerInputPlaceholder" to strings.trailerInputPlaceholder,
            "addButtonLabel" to strings.addButtonLabel,
            "addCarrierDialogTitle" to strings.addCarrierDialogTitle,
            "carrierNameFieldLabel" to strings.carrierNameFieldLabel,
            "carrierUsdotFieldLabel" to strings.carrierUsdotFieldLabel,
            "carrierTerminalFieldLabel" to strings.carrierTerminalFieldLabel,

            // Themes
            "themeNightLabel" to strings.themeNightLabel,
            "themeDarkOledLabel" to strings.themeDarkOledLabel,
            "themeDayLabel" to strings.themeDayLabel,
            "themeLightLabel" to strings.themeLightLabel,
            "themeAutoSolarLabel" to strings.themeAutoSolarLabel,
            "themeAutoSolarSubtitle" to strings.themeAutoSolarSubtitle,
            "themeDaySubtitle" to strings.themeDaySubtitle,
            "themeNightSubtitle" to strings.themeNightSubtitle,
            "themePaletteConfigTitle" to strings.themePaletteConfigTitle,
            "dayThemePresetLabel" to strings.dayThemePresetLabel,
            "nightThemePresetLabel" to strings.nightThemePresetLabel,
            "presetLightDefault" to strings.presetLightDefault,
            "presetDarkOledDefault" to strings.presetDarkOledDefault,
            "presetHighContrastDay" to strings.presetHighContrastDay,
            "presetHighContrastNight" to strings.presetHighContrastNight,
            "themeCustomLabel" to strings.themeCustomLabel,
            "themeCustomSubtitle" to strings.themeCustomSubtitle,
            "autoPairingTitle" to strings.autoPairingTitle,
            "autoDayThemeLabel" to strings.autoDayThemeLabel,
            "autoNightThemeLabel" to strings.autoNightThemeLabel,
            "themeTargetDayLight" to strings.themeTargetDayLight,
            "themeTargetDayCustom" to strings.themeTargetDayCustom,
            "themeTargetNightDark" to strings.themeTargetNightDark,
            "themeTargetNightCustom" to strings.themeTargetNightCustom,
            "syncDayNightColorsLabel" to strings.syncDayNightColorsLabel,
            "syncDayNightColorsSubtitle" to strings.syncDayNightColorsSubtitle,
            "customDayTab" to strings.customDayTab,
            "customNightTab" to strings.customNightTab,
            "colorCategoryAccent" to strings.colorCategoryAccent,
            "colorCategoryBackground" to strings.colorCategoryBackground,
            "colorCategoryCard" to strings.colorCategoryCard,
            "colorCategoryTextPrimary" to strings.colorCategoryTextPrimary,
            "colorCategoryTextMuted" to strings.colorCategoryTextMuted,
            "colorCategoryBorder" to strings.colorCategoryBorder,
            "colorCategoryStatusGood" to strings.colorCategoryStatusGood,
            "colorCategoryStatusTransit" to strings.colorCategoryStatusTransit,
            "colorCategoryStatusWarning" to strings.colorCategoryStatusWarning,
            "colorCategoryStatusViolation" to strings.colorCategoryStatusViolation,
            "resetAllColorsButton" to strings.resetAllColorsButton,
            "geocoderAndroidOsNotice" to strings.geocoderAndroidOsNotice,
            "legallyRequiredProfileTitle" to strings.legallyRequiredProfileTitle,
            "legallyRequiredSubtitle" to strings.legallyRequiredSubtitle,
            "includeNotesInPdfLabel" to strings.includeNotesInPdfLabel,
            "shiftNotesLabel" to strings.shiftNotesLabel,
            "customizeThemeColorsButton" to strings.customizeThemeColorsButton,
            "carrierUsdotRequiredError" to strings.carrierUsdotRequiredError,
            "offlineAssuranceTitle" to strings.offlineAssuranceTitle,
            "offlineAssuranceSubtitle" to strings.offlineAssuranceSubtitle,
            "coordinateLookupNoticeTitle" to strings.coordinateLookupNoticeTitle,

            // Fuel Tracker
            "fuelTrackerTitle" to strings.fuelTrackerTitle,
            "fuelTrackerSubtitleCanada" to strings.fuelTrackerSubtitleCanada,
            "fuelTrackerSubtitleUs" to strings.fuelTrackerSubtitleUs,
            "fuelConfigureThresholds" to strings.fuelConfigureThresholds,
            "fuelAvgEconomy" to strings.fuelAvgEconomy,
            "fuelBaselinePending" to strings.fuelBaselinePending,
            "fuelTotalSpend" to strings.fuelTotalSpend,
            "fuelTotalVolumeFormat" to strings.fuelTotalVolumeFormat,
            "fuelFillUpsRecordedFormat" to strings.fuelFillUpsRecordedFormat,
            "fuelThresholdsCardTitle" to strings.fuelThresholdsCardTitle,
            "fuelThresholdsDescCanada" to strings.fuelThresholdsDescCanada,
            "fuelThresholdsDescUs" to strings.fuelThresholdsDescUs,
            "fuelTargetL100kmLabel" to strings.fuelTargetL100kmLabel,
            "fuelWarningL100kmLabel" to strings.fuelWarningL100kmLabel,
            "fuelTargetMpgLabel" to strings.fuelTargetMpgLabel,
            "fuelWarningMpgLabel" to strings.fuelWarningMpgLabel,
            "fuelSaveThresholdsButton" to strings.fuelSaveThresholdsButton,
            "fuelThresholdsSavedFeedback" to strings.fuelThresholdsSavedFeedback,
            "fuelQuickFuelDashboardTitle" to strings.fuelQuickFuelDashboardTitle,
            "fuelQuickFuelDashboardSubtitle" to strings.fuelQuickFuelDashboardSubtitle,
            "fuelLogFillUpButton" to strings.fuelLogFillUpButton,
            "fuelExportPdfButton" to strings.fuelExportPdfButton,
            "fuelExportCsvButton" to strings.fuelExportCsvButton,
            "fuelLogsSectionTitle" to strings.fuelLogsSectionTitle,
            "fuelEntriesCountFormat" to strings.fuelEntriesCountFormat,
            "fuelNoLogsTitle" to strings.fuelNoLogsTitle,
            "fuelNoLogsDesc" to strings.fuelNoLogsDesc,
            "fuelDeleteDialogTitle" to strings.fuelDeleteDialogTitle,
            "fuelDeleteDialogText" to strings.fuelDeleteDialogText,
            "fuelFillUpRecorded" to strings.fuelFillUpRecorded,

            // Fuel Dialog
            "fuelFillDialogTitle" to strings.fuelFillDialogTitle,
            "fuelFillDialogSubtitleCanada" to strings.fuelFillDialogSubtitleCanada,
            "fuelFillDialogSubtitleUs" to strings.fuelFillDialogSubtitleUs,
            "fuelTotalCost" to strings.fuelTotalCost,
            "fuelEstimatedEconomyFormat" to strings.fuelEstimatedEconomyFormat,
            "fuelInitialBaseline" to strings.fuelInitialBaseline,
            "fuelFillDateButtonFormat" to strings.fuelFillDateButtonFormat,
            "fuelOdometerLabelCanada" to strings.fuelOdometerLabelCanada,
            "fuelOdometerLabelUs" to strings.fuelOdometerLabelUs,
            "fuelOdometerPlaceholder" to strings.fuelOdometerPlaceholder,
            "fuelQuantityPlaceholderCanada" to strings.fuelQuantityPlaceholderCanada,
            "fuelQuantityPlaceholderUs" to strings.fuelQuantityPlaceholderUs,
            "fuelPricePlaceholderCanada" to strings.fuelPricePlaceholderCanada,
            "fuelPricePlaceholderUs" to strings.fuelPricePlaceholderUs,
            "fuelStationLabel" to strings.fuelStationLabel,
            "fuelStationPlaceholderCanada" to strings.fuelStationPlaceholderCanada,
            "fuelStationPlaceholderUs" to strings.fuelStationPlaceholderUs,
            "fuelCityStateLabelCanada" to strings.fuelCityStateLabelCanada,
            "fuelCityStateLabelUs" to strings.fuelCityStateLabelUs,
            "fuelCityStatePlaceholderCanada" to strings.fuelCityStatePlaceholderCanada,
            "fuelCityStatePlaceholderUs" to strings.fuelCityStatePlaceholderUs,
            "fuelVehicleLabel" to strings.fuelVehicleLabel,
            "fuelNotesLabel" to strings.fuelNotesLabel,
            "fuelErrorOdometer" to strings.fuelErrorOdometer,
            "fuelErrorQuantity" to strings.fuelErrorQuantity,
            "fuelErrorPrice" to strings.fuelErrorPrice,
            "fuelSaveFillUpButton" to strings.fuelSaveFillUpButton,
            "fuelCancelButton" to strings.fuelCancelButton,
            "fuelNoEntriesToExport" to strings.fuelNoEntriesToExport,
            "fuelExportError" to strings.fuelExportError,
            "fuelUnspecifiedLocation" to strings.fuelUnspecifiedLocation,
            "fuelUnitNumberPrefix" to strings.fuelUnitNumberPrefix,
            "fuelOdometerHeader" to strings.fuelOdometerHeader,
            "fuelVolumeHeaderCanada" to strings.fuelVolumeHeaderCanada,
            "fuelVolumeHeaderUs" to strings.fuelVolumeHeaderUs,
            "fuelPriceHeader" to strings.fuelPriceHeader,
            "fuelCostHeader" to strings.fuelCostHeader,

            // Placeholders & Common UI Labels
            "terminalAddressPlaceholder" to strings.terminalAddressPlaceholder,
            "odometerReadingPlaceholder" to strings.odometerReadingPlaceholder,
            "notesWorkSummaryPlaceholder" to strings.notesWorkSummaryPlaceholder,
            "dvirOdometerPlaceholder" to strings.dvirOdometerPlaceholder,
            "dvirDefectsPlaceholder" to strings.dvirDefectsPlaceholder,
            "dvirTruckUnitPlaceholder" to strings.dvirTruckUnitPlaceholder,
            "dvirDriverNamePlaceholder" to strings.dvirDriverNamePlaceholder,
            "trailerSelectOrEnterPlaceholder" to strings.trailerSelectOrEnterPlaceholder,
            "paydayHourlyRatePlaceholderText" to strings.paydayHourlyRatePlaceholderText,
            "paydayDefaultOtMultiplierPlaceholder" to strings.paydayDefaultOtMultiplierPlaceholder,
            "paydayDefaultWeeklyHoursPlaceholder" to strings.paydayDefaultWeeklyHoursPlaceholder,
            "paydayDefaultDailyHoursPlaceholder" to strings.paydayDefaultDailyHoursPlaceholder,
            "paydayHolidayNamePlaceholder" to strings.paydayHolidayNamePlaceholder,
            "paydayHolidayAmountPlaceholder" to strings.paydayHolidayAmountPlaceholder,
            "paydayFlatDayRatePlaceholder" to strings.paydayFlatDayRatePlaceholder,
            "paydayPerDiemPlaceholder" to strings.paydayPerDiemPlaceholder,
            "signInTitle" to strings.signInTitle,
            "signOutTitle" to strings.signOutTitle,
            "terminalLocationRequired" to strings.terminalLocationRequired,
            "truckNumberField" to strings.truckNumberField,
            "trailerNumberField" to strings.trailerNumberField,
            "pullUpDotInspection" to strings.pullUpDotInspection,
            "pullUpNscInspection" to strings.pullUpNscInspection,
            "terminalReportingDesc" to strings.terminalReportingDesc,
            "paySettingsButton" to strings.paySettingsButton,
            "paySettingsSheetTitle" to strings.paySettingsSheetTitle,

            // Hidden menus: Tab visibility & master backup
            "hidePayTabButton" to strings.hidePayTabButton,
            "hidePayTabCardSubtitle" to strings.hidePayTabCardSubtitle,
            "hidePayTabDialogTitle" to strings.hidePayTabDialogTitle,
            "hidePayTabDialogMessage" to strings.hidePayTabDialogMessage,
            "hideFuelTabButton" to strings.hideFuelTabButton,
            "hideFuelTabCardSubtitle" to strings.hideFuelTabCardSubtitle,
            "hideFuelTabDialogTitle" to strings.hideFuelTabDialogTitle,
            "hideFuelTabDialogMessage" to strings.hideFuelTabDialogMessage,
            "hideConfirmButton" to strings.hideConfirmButton,
            "hideCancelButton" to strings.hideCancelButton,
            "tipSupporterThankYou" to strings.tipSupporterThankYou,
            "masterBackupButton" to strings.masterBackupButton,
            "masterBackupSubtitle" to strings.masterBackupSubtitle,
            "masterBackupGenerating" to strings.masterBackupGenerating,
            "masterBackupSuccess" to strings.masterBackupSuccess,

            // Backup & Storage
            "backupLocationTitle" to strings.backupLocationTitle,
            "backupLocationSubtitle" to strings.backupLocationSubtitle,
            "chooseBackupFolderButton" to strings.chooseBackupFolderButton,
            "changeBackupFolderButton" to strings.changeBackupFolderButton,
            "backupFolderNotConfigured" to strings.backupFolderNotConfigured,
            "backupFolderConfiguredPrefix" to strings.backupFolderConfiguredPrefix,
            "scheduledBackupTitle" to strings.scheduledBackupTitle,
            "scheduledBackupSubtitle" to strings.scheduledBackupSubtitle,
            "scheduledFreqOff" to strings.scheduledFreqOff,
            "scheduledFreqWeekly" to strings.scheduledFreqWeekly,
            "scheduledFreqMonthly" to strings.scheduledFreqMonthly,
            "includeBakCheckbox" to strings.includeBakCheckbox,
            "includePdfCheckbox" to strings.includePdfCheckbox,
            "lastScheduledBackupPrefix" to strings.lastScheduledBackupPrefix,
            "neverBackedUp" to strings.neverBackedUp,
            "runScheduledBackupNowButton" to strings.runScheduledBackupNowButton,
            "masterPdfScopeLabel" to strings.masterPdfScopeLabel,
            "masterPdfScopeAll" to strings.masterPdfScopeAll,
            "masterPdfScope6Months" to strings.masterPdfScope6Months,
            "saveToBackupFolderButton" to strings.saveToBackupFolderButton,
            "sharePdfButton" to strings.sharePdfButton,

            // Auto-Purge Hidden Dialog
            "autoPurgeTitle" to strings.autoPurgeTitle,
            "autoPurgeSubtitle" to strings.autoPurgeSubtitle,
            "autoPurgeDialogTitle" to strings.autoPurgeDialogTitle,
            "autoPurgeDialogWarning" to strings.autoPurgeDialogWarning,
            "autoPurgeBackupOffer" to strings.autoPurgeBackupOffer,
            "autoPurgeBackupAndEnable" to strings.autoPurgeBackupAndEnable,
            "autoPurgeEnableOnly" to strings.autoPurgeEnableOnly,
            "autoPurgeSuccessToast" to strings.autoPurgeSuccessToast,
            "autoPurgeDisabledToast" to strings.autoPurgeDisabledToast,

            // Notifications & Samsung Priority
            "notificationPermissionBannerTitle" to strings.notificationPermissionBannerTitle,
            "notificationPermissionBannerDescription" to strings.notificationPermissionBannerDescription,
            "notificationOngoingShiftBullet" to strings.notificationOngoingShiftBullet,
            "notificationBackupBullet" to strings.notificationBackupBullet,
            "notificationEnableButton" to strings.notificationEnableButton,
            "notificationDismissButton" to strings.notificationDismissButton,
            "notificationDismissDialogTitle" to strings.notificationDismissDialogTitle,
            "notificationDismissDialogMessage" to strings.notificationDismissDialogMessage,
            "notificationDismissCheckbox" to strings.notificationDismissCheckbox,
            "notificationDismissConfirmButton" to strings.notificationDismissConfirmButton,
            "notificationDismissCancelButton" to strings.notificationDismissCancelButton,
            "notificationDisabledReminderChip" to strings.notificationDisabledReminderChip,
            "notificationEnableInSettings" to strings.notificationEnableInSettings,
            "notificationStatusActive" to strings.notificationStatusActive,
            "notificationStatusDisabled" to strings.notificationStatusDisabled,
            "resetNotificationReminderButton" to strings.resetNotificationReminderButton,
            "notificationReminderResetToast" to strings.notificationReminderResetToast,
            "notifServiceEngineTitle" to strings.notifServiceEngineTitle,
            "notifServiceEngineDesc" to strings.notifServiceEngineDesc,
            "notifServiceEngineBigText" to strings.notifServiceEngineBigText,
            "settingsNotifTestAlert" to strings.settingsNotifTestAlert,
            "settingsNotifPriorityButton" to strings.settingsNotifPriorityButton,
            "samsungPinToTopTitle" to strings.samsungPinToTopTitle,
            "samsungPinToTopDesc" to strings.samsungPinToTopDesc,
            "samsungPinToTopButton" to strings.samsungPinToTopButton,
            "wizardSamsungTitle" to strings.wizardSamsungTitle,
            "wizardSamsungDesc" to strings.wizardSamsungDesc,
            "wizardSamsungButton" to strings.wizardSamsungButton,
            "samsungPriorityDialogTitle" to strings.samsungPriorityDialogTitle,
            "samsungPriorityDialogMessage" to strings.samsungPriorityDialogMessage,
            "samsungPriorityDialogOpenSettings" to strings.samsungPriorityDialogOpenSettings,
            "samsungLockScreenButton" to strings.samsungLockScreenButton,

            // Roadside Inspection
            "roadsideInspectionTitle" to strings.roadsideInspectionTitle,
            "roadsideInspectionSubtitle" to strings.roadsideInspectionSubtitle,
            "inspectionLanguageLabel" to strings.inspectionLanguageLabel,
            "inspectionLanguageNotice" to strings.inspectionLanguageNotice,
            "precedingRecordsTitle" to strings.precedingRecordsTitle,
            "noPrecedingRecords" to strings.noPrecedingRecords,
            "copyOfficerReportButton" to strings.copyOfficerReportButton,
            "reportCopiedToast" to strings.reportCopiedToast,

            // DVIR Walkarounds
            "dvirVehicleTypeTruck" to strings.dvirVehicleTypeTruck,
            "dvirVehicleTypeTrailer" to strings.dvirVehicleTypeTrailer,
            "dvirVehicleTypeLabel" to strings.dvirVehicleTypeLabel,
            "dvirStartWalkaround" to strings.dvirStartWalkaround,
            "dvirViewDetailsTitle" to strings.dvirViewDetailsTitle,
            "dvirDeleteConfirmTitle" to strings.dvirDeleteConfirmTitle,
            "dvirDeleteConfirmMessage" to strings.dvirDeleteConfirmMessage,
            "dvirDeletedToast" to strings.dvirDeletedToast,
            "dvirTrailerMissingAlert" to strings.dvirTrailerMissingAlert,
            "dvirTrailerPassedNotice" to strings.dvirTrailerPassedNotice,
            "dvirPerformTrailerDvir" to strings.dvirPerformTrailerDvir,
            "dvirPreTripLabel" to strings.dvirPreTripLabel,
            "dvirPostTripLabel" to strings.dvirPostTripLabel,
            "startPreTripButton" to strings.startPreTripButton,
            "startPostTripButton" to strings.startPostTripButton,
            "dvirPreTripDesc" to strings.dvirPreTripDesc,
            "dvirPostTripDesc" to strings.dvirPostTripDesc,
            "dvirBothTruckAndTrailer" to strings.dvirBothTruckAndTrailer,
            "dvirBothBadge" to strings.dvirBothBadge,
            "dvirHistoryArchiveTitle" to strings.dvirHistoryArchiveTitle,
            "dvirArchiveEmptyPrompt" to strings.dvirArchiveEmptyPrompt,
            "dvirWalkaroundChecklistTitle" to strings.dvirWalkaroundChecklistTitle,

            // Net Pay & Taxes
            "netPayEstimationTitle" to strings.netPayEstimationTitle,
            "netPayEstimationSubtitle" to strings.netPayEstimationSubtitle,
            "netPayEstimationDisclaimer" to strings.netPayEstimationDisclaimer,
            "netPayEstimationToggle" to strings.netPayEstimationToggle,
            "federalTaxRateLabel" to strings.federalTaxRateLabel,
            "federalTaxRatePlaceholder" to strings.federalTaxRatePlaceholder,
            "stateProvinceTaxRateLabel" to strings.stateProvinceTaxRateLabel,
            "stateProvinceTaxRatePlaceholder" to strings.stateProvinceTaxRatePlaceholder,
            "cityTaxRateLabel" to strings.cityTaxRateLabel,
            "cityTaxRatePlaceholder" to strings.cityTaxRatePlaceholder,
            "estimatedNetPayLabel" to strings.estimatedNetPayLabel,
            "totalEstimatedTaxesLabel" to strings.totalEstimatedTaxesLabel,
            "estimatedFederalTaxLabel" to strings.estimatedFederalTaxLabel,
            "estimatedStateProvinceTaxLabel" to strings.estimatedStateProvinceTaxLabel,
            "estimatedCityTaxLabel" to strings.estimatedCityTaxLabel,
            "saveTaxRatesButton" to strings.saveTaxRatesButton,
            "taxRatesSavedFeedback" to strings.taxRatesSavedFeedback,
            "netPayEstimationCardNotice" to strings.netPayEstimationCardNotice,

            // Manual Hours Override
            "manualHosOverrideTitle" to strings.manualHosOverrideTitle,
            "manualHosOverrideSubtitle" to strings.manualHosOverrideSubtitle,
            "manualHosOverrideBadge" to strings.manualHosOverrideBadge,
            "manualHoursSectionTitle" to strings.manualHoursSectionTitle,
            "manualHoursSectionSubtitle" to strings.manualHoursSectionSubtitle,
            "manualHoursInputLabel" to strings.manualHoursInputLabel,
            "manualHoursPlaceholder" to strings.manualHoursPlaceholder,
            "manualHoursTotalPrefix" to strings.manualHoursTotalPrefix,
            "manualHoursDayWorkedBadge" to strings.manualHoursDayWorkedBadge,

            // DVIR Warnings & Geofencing
            "dvirWarningsEnabledTitle" to strings.dvirWarningsEnabledTitle,
            "dvirWarningsEnabledSubtitle" to strings.dvirWarningsEnabledSubtitle,
            "dvirTrailerNeutralBadge" to strings.dvirTrailerNeutralBadge,
            "geofencingEnabledTitle" to strings.geofencingEnabledTitle,
            "geofencingEnabledSubtitle" to strings.geofencingEnabledSubtitle,
            "geofencingPrivacyDialogTitle" to strings.geofencingPrivacyDialogTitle,
            "geofencingPrivacyDialogMessage" to strings.geofencingPrivacyDialogMessage,
            "geofencingPrivacyConfirm" to strings.geofencingPrivacyConfirm,
            "geofencingPrivacyCancel" to strings.geofencingPrivacyCancel,
            "geofenceLayersConfigTitle" to strings.geofenceLayersConfigTitle,
            "geofencePingIntervalHub" to strings.geofencePingIntervalHub,
            "geofencePingIntervalCorridor" to strings.geofencePingIntervalCorridor,
            "geofencePingIntervalBuffer" to strings.geofencePingIntervalBuffer,
            "geofencePingIntervalExceeded" to strings.geofencePingIntervalExceeded,
            "geofenceNotifyBufferTitle" to strings.geofenceNotifyBufferTitle,
            "geofenceNotifyBufferSubtitle" to strings.geofenceNotifyBufferSubtitle,
            "geofenceNotifyExceededTitle" to strings.geofenceNotifyExceededTitle,
            "geofenceNotifyExceededSubtitle" to strings.geofenceNotifyExceededSubtitle,
            "radarCardTitle" to strings.radarCardTitle,
            "radarPingButton" to strings.radarPingButton,
            "radarPingingText" to strings.radarPingingText,
            "radarDistanceLabel" to strings.radarDistanceLabel,
            "radarBoundaryLabel" to strings.radarBoundaryLabel,
            "radarLayer1Title" to strings.radarLayer1Title,
            "radarLayer2Title" to strings.radarLayer2Title,
            "radarLayer3Title" to strings.radarLayer3Title,
            "radarLayer4Title" to strings.radarLayer4Title,
            "atTerminalTestLabel" to strings.atTerminalTestLabel,
            "restPeriodIncomplete" to strings.restPeriodIncomplete,
            "restRequiredBeforeNextShift" to strings.restRequiredBeforeNextShift,
            "restTimeLeft" to strings.restTimeLeft,

            // Preceding Days, Odometer, Background Status, Unlogged Days, Pay Weeks, Settings Tabs, Files, Themes, DVIR Warnings, Load Counter
            "precedingDaysTitle" to strings.precedingDaysTitle,
            "rollingDaysTitle" to strings.rollingDaysTitle,
            "activeShiftDaysLogged" to strings.activeShiftDaysLogged,
            "infoOnlyOnDuty" to strings.infoOnlyOnDuty,
            "trailersUsedShift" to strings.trailersUsedShift,
            "noTrailersLoggedShift" to strings.noTrailersLoggedShift,
            "primaryTerminalLocation" to strings.primaryTerminalLocation,
            "truckTrailerLabel" to strings.truckTrailerLabel,
            "startOdometerLabel" to strings.startOdometerLabel,
            "endOdometerLabel" to strings.endOdometerLabel,
            "shiftRestoredNotice" to strings.shiftRestoredNotice,
            "backgroundStatusSaveActive" to strings.backgroundStatusSaveActive,
            "backgroundStatusSavedJustNow" to strings.backgroundStatusSavedJustNow,
            "backgroundStatusSavedAgo" to strings.backgroundStatusSavedAgo,
            "backgroundStatusSavedMinAgo" to strings.backgroundStatusSavedMinAgo,
            "backgroundStatusSavedHrsMinAgo" to strings.backgroundStatusSavedHrsMinAgo,
            "statusSaving" to strings.statusSaving,
            "unloggedDaysTitle" to strings.unloggedDaysTitle,
            "unloggedDaysPrompt" to strings.unloggedDaysPrompt,
            "confirmOffDutyButton" to strings.confirmOffDutyButton,
            "editHoursButton" to strings.editHoursButton,
            "offDutyAutoLoggedToast" to strings.offDutyAutoLoggedToast,
            "offDutyEntryNotes" to strings.offDutyEntryNotes,
            "payWeekCurrent" to strings.payWeekCurrent,
            "payWeekOneAgo" to strings.payWeekOneAgo,
            "payWeeksAgo" to strings.payWeeksAgo,
            "payWeekOneAhead" to strings.payWeekOneAhead,
            "payWeeksAhead" to strings.payWeeksAhead,
            "settingsTabDriverInfo" to strings.settingsTabDriverInfo,
            "settingsTabLanguage" to strings.settingsTabLanguage,
            "settingsTabTheme" to strings.settingsTabTheme,
            "settingsTabFeatures" to strings.settingsTabFeatures,
            "coordinatesLookupInternetNotice" to strings.coordinatesLookupInternetNotice,
            "exportedFilesTitle" to strings.exportedFilesTitle,
            "exportedFilesSubtitle" to strings.exportedFilesSubtitle,
            "fileOpenButton" to strings.fileOpenButton,
            "fileShareButton" to strings.fileShareButton,
            "fileDeleteButton" to strings.fileDeleteButton,
            "fileMissingLabel" to strings.fileMissingLabel,
            "fileRemoveFromListButton" to strings.fileRemoveFromListButton,
            "fileDeleteConfirmTitle" to strings.fileDeleteConfirmTitle,
            "fileDeleteConfirmMessage" to strings.fileDeleteConfirmMessage,
            "noExportedFilesFound" to strings.noExportedFilesFound,
            "fileNotFoundOrMoved" to strings.fileNotFoundOrMoved,
            "themeRuneScapeGodsCategory" to strings.themeRuneScapeGodsCategory,
            "themeSaradomin" to strings.themeSaradomin,
            "themeZamorak" to strings.themeZamorak,
            "themeGuthix" to strings.themeGuthix,
            "themeZaros" to strings.themeZaros,
            "themeBandos" to strings.themeBandos,
            "themeArmadyl" to strings.themeArmadyl,
            "dvirMissingShiftWarningTitle" to strings.dvirMissingShiftWarningTitle,
            "dvirMissingShiftWarningCanada" to strings.dvirMissingShiftWarningCanada,
            "dvirMissingShiftWarningUs" to strings.dvirMissingShiftWarningUs,
            "loadCounterTitle" to strings.loadCounterTitle,
            "loadCounterSubtitle" to strings.loadCounterSubtitle,
            "loadCounterUnit" to strings.loadCounterUnit,
            "loadCounterIncrement" to strings.loadCounterIncrement,
            "loadCounterDecrement" to strings.loadCounterDecrement,
            "loadCounterEditTitle" to strings.loadCounterEditTitle,
            "loadCounterEditPrompt" to strings.loadCounterEditPrompt,

            // Exemptions
            "exemption8in30Title" to strings.exemption8in30Title,
            "exemption8in30Status" to strings.exemption8in30Status,
            "exemption8in30Safe" to strings.exemption8in30Safe,
            "exemption8in30Warning" to strings.exemption8in30Warning,
            "exemption16hTitle" to strings.exemption16hTitle,
            "exemption16hEligible" to strings.exemption16hEligible,
            "exemption16hIneligible" to strings.exemption16hIneligible,

            // Export & Audit Language Selector
            "auditExportLanguageLabel" to strings.auditExportLanguageLabel,
            "auditExportLanguageNotice" to strings.auditExportLanguageNotice,
            "pdfReportLanguageLabel" to strings.pdfReportLanguageLabel,
            "pdfLanguageEnglish" to strings.pdfLanguageEnglish,
            "pdfLanguageFrench" to strings.pdfLanguageFrench,
            "pdfLanguageMore" to strings.pdfLanguageMore,
            "terminalLatLabel" to strings.terminalLatLabel,
            "terminalLngLabel" to strings.terminalLngLabel,
            "lookupTerminalGeofenceCoords" to strings.lookupTerminalGeofenceCoords,
            "noaaLatLabel" to strings.noaaLatLabel,
            "noaaLngLabel" to strings.noaaLngLabel,
            "selectedSolarPresetHub" to strings.selectedSolarPresetHub,
            "offDutyDayLabel" to strings.offDutyDayLabel,
            "offDutyDayDescription" to strings.offDutyDayDescription,

            // Audited Missing UI Labels & Offline Features Screen
            "driverNamePrompt" to strings.driverNamePrompt,
            "reportingTimePrompt" to strings.reportingTimePrompt,
            "releaseTimePrompt" to strings.releaseTimePrompt,
            "totalOnDutyTimePrompt" to strings.totalOnDutyTimePrompt,
            "compliantBadge" to strings.compliantBadge,
            "startingOdometerField" to strings.startingOdometerField,
            "endingOdometerField" to strings.endingOdometerField,
            "shiftNotesRouteSummaryField" to strings.shiftNotesRouteSummaryField,
            "shiftDateField" to strings.shiftDateField,
            "startTimeField" to strings.startTimeField,
            "endTimeField" to strings.endTimeField,
            "hoursField" to strings.hoursField,
            "minutesField" to strings.minutesField,
            "saveChangesButton" to strings.saveChangesButton,
            "deleteRecordButton" to strings.deleteRecordButton,
            "addShiftRecordButton" to strings.addShiftRecordButton,
            "colorWheelOriginal" to strings.colorWheelOriginal,
            "colorWheelNewColor" to strings.colorWheelNewColor,
            "colorWheelHexLabel" to strings.colorWheelHexLabel,
            "colorWheelRgbFormat" to strings.colorWheelRgbFormat,
            "colorWheelApply" to strings.colorWheelApply,
            "dvirStep1OptionsVehicle" to strings.dvirStep1OptionsVehicle,
            "dvirCertifiesBothTractorTrailer" to strings.dvirCertifiesBothTractorTrailer,
            "dvirDefectsPrefix" to strings.dvirDefectsPrefix,
            "dvirNotesPrefix" to strings.dvirNotesPrefix,
            "dvirReportsCount" to strings.dvirReportsCount,
            "appFeaturesTitle" to strings.appFeaturesTitle,
            "appFeaturesSubtitle" to strings.appFeaturesSubtitle,
            "offlineCapabilityTitle" to strings.offlineCapabilityTitle,
            "offlineCapabilitySubtitle" to strings.offlineCapabilitySubtitle,
            "offlineCapabilityIntro" to strings.offlineCapabilityIntro,
            "expandAll" to strings.expandAll,
            "collapseAll" to strings.collapseAll,
            "gotItLetsDrive" to strings.gotItLetsDrive,
            "featRoomTitle" to strings.featRoomTitle,
            "featRoomSummary" to strings.featRoomSummary,
            "featRoomDetails" to strings.featRoomDetails,
            "featRoomBadge" to strings.featRoomBadge,
            "featMultiProfileTitle" to strings.featMultiProfileTitle,
            "featMultiProfileSummary" to strings.featMultiProfileSummary,
            "featMultiProfileDetails" to strings.featMultiProfileDetails,
            "featMultiProfileBadge" to strings.featMultiProfileBadge,
            "featPinTitle" to strings.featPinTitle,
            "featPinSummary" to strings.featPinSummary,
            "featPinDetails" to strings.featPinDetails,
            "featPinBadge" to strings.featPinBadge,
            "featSharedFleetTitle" to strings.featSharedFleetTitle,
            "featSharedFleetSummary" to strings.featSharedFleetSummary,
            "featSharedFleetDetails" to strings.featSharedFleetDetails,
            "featSharedFleetBadge" to strings.featSharedFleetBadge,
            "featGeofencingTitle" to strings.featGeofencingTitle,
            "featGeofencingSummary" to strings.featGeofencingSummary,
            "featGeofencingDetails" to strings.featGeofencingDetails,
            "featGeofencingBadge" to strings.featGeofencingBadge,
            "featHosTimerTitle" to strings.featHosTimerTitle,
            "featHosTimerSummary" to strings.featHosTimerSummary,
            "featHosTimerDetails" to strings.featHosTimerDetails,
            "featHosTimerBadge" to strings.featHosTimerBadge,
            "featPdfTitle" to strings.featPdfTitle,
            "featPdfSummary" to strings.featPdfSummary,
            "featPdfDetails" to strings.featPdfDetails,
            "featPdfBadge" to strings.featPdfBadge,
            "featDvirTitle" to strings.featDvirTitle,
            "featDvirSummary" to strings.featDvirSummary,
            "featDvirDetails" to strings.featDvirDetails,
            "featDvirBadge" to strings.featDvirBadge,
            "featFuelTitle" to strings.featFuelTitle,
            "featFuelSummary" to strings.featFuelSummary,
            "featFuelDetails" to strings.featFuelDetails,
            "featFuelBadge" to strings.featFuelBadge,
            "featPaydayTitle" to strings.featPaydayTitle,
            "featPaydaySummary" to strings.featPaydaySummary,
            "featPaydayDetails" to strings.featPaydayDetails,
            "featPaydayBadge" to strings.featPaydayBadge,
            "featNotificationsTitle" to strings.featNotificationsTitle,
            "featNotificationsSummary" to strings.featNotificationsSummary,
            "featNotificationsDetails" to strings.featNotificationsDetails,
            "featNotificationsBadge" to strings.featNotificationsBadge,
            "featBackupsTitle" to strings.featBackupsTitle,
            "featBackupsSummary" to strings.featBackupsSummary,
            "featBackupsDetails" to strings.featBackupsDetails,
            "featBackupsBadge" to strings.featBackupsBadge,
            "featSolarTitle" to strings.featSolarTitle,
            "featSolarSummary" to strings.featSolarSummary,
            "featSolarDetails" to strings.featSolarDetails,
            "featSolarBadge" to strings.featSolarBadge,
            "featZeroTrackingTitle" to strings.featZeroTrackingTitle,
            "featZeroTrackingSummary" to strings.featZeroTrackingSummary,
            "featZeroTrackingDetails" to strings.featZeroTrackingDetails,
            "featZeroTrackingBadge" to strings.featZeroTrackingBadge,

            // Persistent Notification & Interval
            "persistentNotificationTitle" to strings.persistentNotificationTitle,
            "persistentNotificationSubtitle" to strings.persistentNotificationSubtitle,
            "notifIntervalTitle" to strings.notifIntervalTitle,
            "notifIntervalSubtitle" to strings.notifIntervalSubtitle,
            "notifInterval1Min" to strings.notifInterval1Min,
            "notifInterval5Min" to strings.notifInterval5Min,
            "notifInterval15Min" to strings.notifInterval15Min,
            "batterySaverActiveBadge" to strings.batterySaverActiveBadge,
            "batterySaverActiveDesc" to strings.batterySaverActiveDesc,

            // First Launch Setup Wizard
            "wizardWelcomeTitle" to strings.wizardWelcomeTitle,
            "wizardCabSetupTitle" to strings.wizardCabSetupTitle,
            "wizardOptInPrompt" to strings.wizardOptInPrompt,
            "wizardOptInDesc" to strings.wizardOptInDesc,
            "wizardOptInTimeEstimate" to strings.wizardOptInTimeEstimate,
            "wizardStartButton" to strings.wizardStartButton,
            "wizardSkipButton" to strings.wizardSkipButton,
            "wizardNextButton" to strings.wizardNextButton,
            "wizardBackButton" to strings.wizardBackButton,
            "wizardFinishButton" to strings.wizardFinishButton,
            "wizardFinishEarlyButton" to strings.wizardFinishEarlyButton,
            "wizardStep1Title" to strings.wizardStep1Title,
            "wizardStep1Desc" to strings.wizardStep1Desc,
            "wizardStep2Title" to strings.wizardStep2Title,
            "wizardStep2Desc" to strings.wizardStep2Desc,
            "wizardStep3Title" to strings.wizardStep3Title,
            "wizardStep3Desc" to strings.wizardStep3Desc,
            "wizardStep4Title" to strings.wizardStep4Title,
            "wizardStep4Desc" to strings.wizardStep4Desc,
            "wizardStep5Title" to strings.wizardStep5Title,
            "wizardStep5Desc" to strings.wizardStep5Desc,
            "wizardStep6Title" to strings.wizardStep6Title,
            "wizardStep6Desc" to strings.wizardStep6Desc,
            "wizardStep7Title" to strings.wizardStep7Title,
            "wizardStep7Desc" to strings.wizardStep7Desc,
            "wizardDriverNameRequired" to strings.wizardDriverNameRequired,
            "wizardTerminalAddressRequired" to strings.wizardTerminalAddressRequired,
            "wizardDefaultTruckOptional" to strings.wizardDefaultTruckOptional,
            "wizardDefaultTrailerOptional" to strings.wizardDefaultTrailerOptional,
            "wizardSelectCarrierLabel" to strings.wizardSelectCarrierLabel,
            "wizardAddCarrierButton" to strings.wizardAddCarrierButton,
            "wizardUseExistingCarrierButton" to strings.wizardUseExistingCarrierButton,
            "wizardCarrierNameRequired" to strings.wizardCarrierNameRequired,
            "wizardCarrierNumberRequired" to strings.wizardCarrierNumberRequired,
            "wizardCarrierBaseOptional" to strings.wizardCarrierBaseOptional,
            "wizardSaveCarrierButton" to strings.wizardSaveCarrierButton,
            "wizardNotificationTickerTitle" to strings.wizardNotificationTickerTitle,
            "wizardNotificationTickerSubtitle" to strings.wizardNotificationTickerSubtitle,
            "wizardGrantNotificationButton" to strings.wizardGrantNotificationButton,
            "wizardNotificationsGranted" to strings.wizardNotificationsGranted,
            "wizardMultiDriverTitle" to strings.wizardMultiDriverTitle,
            "wizardMultiDriverSubtitle" to strings.wizardMultiDriverSubtitle,
            "wizardSharedFleetTitle" to strings.wizardSharedFleetTitle,
            "wizardSharedFleetSubtitle" to strings.wizardSharedFleetSubtitle,
            "wizardPayEngineTitle" to strings.wizardPayEngineTitle,
            "wizardPayEngineSubtitle" to strings.wizardPayEngineSubtitle,
            "wizardFuelTrackerTitle" to strings.wizardFuelTrackerTitle,
            "wizardFuelTrackerSubtitle" to strings.wizardFuelTrackerSubtitle,
            "wizardGeofencingGpsTitle" to strings.wizardGeofencingGpsTitle,
            "wizardGeofencingGpsSubtitle" to strings.wizardGeofencingGpsSubtitle,
            "wizardGrantGpsButton" to strings.wizardGrantGpsButton,
            "wizardBackgroundGpsRationaleTitle" to strings.wizardBackgroundGpsRationaleTitle,
            "wizardBackgroundGpsRationaleMessage" to strings.wizardBackgroundGpsRationaleMessage,
            "wizardAllowAllTheTime" to strings.wizardAllowAllTheTime,
            "wizardForegroundOnly" to strings.wizardForegroundOnly,
            "wizardScheduledBackupFolderTitle" to strings.wizardScheduledBackupFolderTitle,
            "wizardChooseFolderButton" to strings.wizardChooseFolderButton,
            "wizardBackupFrequencyLabel" to strings.wizardBackupFrequencyLabel,

            // Multi-Driver Profile Switcher
            "profileSwitcherStartupTitle" to strings.profileSwitcherStartupTitle,
            "profileSwitcherSettingsTitle" to strings.profileSwitcherSettingsTitle,
            "profileSwitcherStartupSubtitle" to strings.profileSwitcherStartupSubtitle,
            "profileSwitcherSettingsSubtitle" to strings.profileSwitcherSettingsSubtitle,
            "profileSwitcherActiveChip" to strings.profileSwitcherActiveChip,
            "profileSwitcherAddProfile" to strings.profileSwitcherAddProfile,
            "profileSwitcherMerge" to strings.profileSwitcherMerge,
            "profileNewDialogTitle" to strings.profileNewDialogTitle,
            "profileDriverNameLabel" to strings.profileDriverNameLabel,
            "profileTruckOptionalLabel" to strings.profileTruckOptionalLabel,
            "profilePinOptionalLabel" to strings.profilePinOptionalLabel,
            "profilePinLeaveBlank" to strings.profilePinLeaveBlank,
            "profileCreateButton" to strings.profileCreateButton,
            "profileEnterPinForTitle" to strings.profileEnterPinForTitle,
            "profileProtectedSubtitle" to strings.profileProtectedSubtitle,
            "profileSwitchDriverButton" to strings.profileSwitchDriverButton,

            // Profile Merge & Import
            "mergeProfilesTitle" to strings.mergeProfilesTitle,
            "mergeProfilesSubtitle" to strings.mergeProfilesSubtitle,
            "mergeProfilesWarning" to strings.mergeProfilesWarning,
            "mergeConfirmButton" to strings.mergeConfirmButton,
            "mergeInProgress" to strings.mergeInProgress,
            "importBackupTitle" to strings.importBackupTitle,
            "importBackupSubtitle" to strings.importBackupSubtitle,
            "importStartButton" to strings.importStartButton,
            "importRestoreSettingsLabel" to strings.importRestoreSettingsLabel,

            // Log History & Summary
            "addMissingShiftButton" to strings.addMissingShiftButton,
            "activeReportRange" to strings.activeReportRange,
            "exportRangeToPdf" to strings.exportRangeToPdf,
            "shiftsCountFormat" to strings.shiftsCountFormat,
            "totalDistance" to strings.totalDistance,
            "exemptionStatus" to strings.exemptionStatus,
            "dvirPassAllButton" to strings.dvirPassAllButton,
            "dvirSignatureNameRequired" to strings.dvirSignatureNameRequired,
            "dvirAutofill" to strings.dvirAutofill,
            "dvirProceedSignoff" to strings.dvirProceedSignoff,
            "carrierLabel" to strings.carrierLabel,
            "applyRange" to strings.applyRange,
            "copySummary" to strings.copySummary,
            "customReportRange" to strings.customReportRange,
            "precedingRestPeriodPrompt" to strings.precedingRestPeriodPrompt,
            "distanceTraveledPrompt" to strings.distanceTraveledPrompt,
            "deleteProfileTitle" to strings.deleteProfileTitle,

            // 16-Hour Shift, Cycle, Intra-Shift Breaks, Pre-Login Rest Check & Time Zone
            "shift16hAvailableTitle" to strings.shift16hAvailableTitle,
            "shift16hUnavailableTitle" to strings.shift16hUnavailableTitle,
            "shift16hAvailableDescUs" to strings.shift16hAvailableDescUs,
            "shift16hUnavailableDescUs" to strings.shift16hUnavailableDescUs,
            "shift16hAvailableDescCanada" to strings.shift16hAvailableDescCanada,
            "shift16hUnavailableDescCanada" to strings.shift16hUnavailableDescCanada,
            "shift16hBadgeYes" to strings.shift16hBadgeYes,
            "shift16hBadgeNo" to strings.shift16hBadgeNo,
            "dutyHours7DayLabel" to strings.dutyHours7DayLabel,
            "dutyHours14DayLabel" to strings.dutyHours14DayLabel,
            "cycleLimitPrefixFormat" to strings.cycleLimitPrefixFormat,
            "cycleResetAppliedFormat" to strings.cycleResetAppliedFormat,
            "cycleUsedFormat" to strings.cycleUsedFormat,
            "cycleRemainingFormat" to strings.cycleRemainingFormat,
            "breakInProgressTitle" to strings.breakInProgressTitle,
            "intraShiftBreaksTitle" to strings.intraShiftBreaksTitle,
            "breakCardSubtitleUs" to strings.breakCardSubtitleUs,
            "breakCardSubtitleCanada" to strings.breakCardSubtitleCanada,
            "breakDurationMaxFormat" to strings.breakDurationMaxFormat,
            "breakMaxLimitInfoUsFormat" to strings.breakMaxLimitInfoUsFormat,
            "breakMaxLimitInfoCanadaFormat" to strings.breakMaxLimitInfoCanadaFormat,
            "breakTimeLeftFormat" to strings.breakTimeLeftFormat,
            "resumeOnDutyButton" to strings.resumeOnDutyButton,
            "startOffDutyBreakButton" to strings.startOffDutyBreakButton,
            "incompleteRestDialogTitleFormat" to strings.incompleteRestDialogTitleFormat,
            "incompleteRestElapsedFormat" to strings.incompleteRestElapsedFormat,
            "incompleteRestRemainingFormat" to strings.incompleteRestRemainingFormat,
            "lastShiftSummaryTitle" to strings.lastShiftSummaryTitle,
            "lastShiftStartedSignedOutFormat" to strings.lastShiftStartedSignedOutFormat,
            "lastShiftRemaining14hFormat" to strings.lastShiftRemaining14hFormat,
            "incompleteRestPromptFormat" to strings.incompleteRestPromptFormat,
            "continueLastShiftButton" to strings.continueLastShiftButton,
            "proceedNewShiftAnywayButton" to strings.proceedNewShiftAnywayButton,
            "cancelStayOffDutyButton" to strings.cancelStayOffDutyButton,
            "restCardHeaderFormat" to strings.restCardHeaderFormat,
            "restInProgressBadge" to strings.restInProgressBadge,
            "restCompliantDescFormat" to strings.restCompliantDescFormat,
            "restInProgressDescFormat" to strings.restInProgressDescFormat,
            "shiftWindow14hTitle" to strings.shiftWindow14hTitle,
            "shiftWindow16hTitle" to strings.shiftWindow16hTitle,
            "shiftWindowCanadaTitle" to strings.shiftWindowCanadaTitle,
            "timeRemainingBeforeRelease" to strings.timeRemainingBeforeRelease,
            "maxOnDutyRemainingCanada" to strings.maxOnDutyRemainingCanada,
            "exceeded14hConsecutive" to strings.exceeded14hConsecutive,
            "exceeded14hOnDutyCanada" to strings.exceeded14hOnDutyCanada,
            "status16hExempt" to strings.status16hExempt,
            "status16hExemptionUsed" to strings.status16hExemptionUsed,
            "note16hExemptionApplied" to strings.note16hExemptionApplied,
            "summary16hExemptionCountFormat" to strings.summary16hExemptionCountFormat,
            "elapsedWindow16hPrefix" to strings.elapsedWindow16hPrefix,

            // Sign-In/Sign-Out, Zone, Inspection, DVIR Repair, PIN, Wizard
            "reportedOnDutyLabel" to strings.reportedOnDutyLabel,
            "elapsedOnDutyLabel" to strings.elapsedOnDutyLabel,
            "reportingTimeHeaderFormat" to strings.reportingTimeHeaderFormat,
            "restMetBannerFormat" to strings.restMetBannerFormat,
            "restCautionBannerFormat" to strings.restCautionBannerFormat,
            "restElapsedBannerDescFormat" to strings.restElapsedBannerDescFormat,
            "saveTrailerToListLabel" to strings.saveTrailerToListLabel,
            "certify150AirMileUs" to strings.certify150AirMileUs,
            "certify160KmCanada" to strings.certify160KmCanada,
            "reportForDutyButton" to strings.reportForDutyButton,
            "releaseTimeHeaderFormat" to strings.releaseTimeHeaderFormat,
            "completeShiftSignOutButton" to strings.completeShiftSignOutButton,
            "useCurrentGpsOfflineButton" to strings.useCurrentGpsOfflineButton,
            "homeTerminalTimeZoneTitle" to strings.homeTerminalTimeZoneTitle,
            "timeZoneAutoDetectedFormat" to strings.timeZoneAutoDetectedFormat,
            "timeZoneLockedFormat" to strings.timeZoneLockedFormat,
            "timeZoneDeviceFallbackFormat" to strings.timeZoneDeviceFallbackFormat,
            "timeZonePreventsMidnightShiftDesc" to strings.timeZonePreventsMidnightShiftDesc,
            "applyZoneButton" to strings.applyZoneButton,
            "lockZoneButton" to strings.lockZoneButton,
            "lockedZoneButton" to strings.lockedZoneButton,
            "officerLockActiveBadge" to strings.officerLockActiveBadge,
            "unlockDriverModeTitle" to strings.unlockDriverModeTitle,
            "unlockDriverModePinSubtitle" to strings.unlockDriverModePinSubtitle,
            "exitInspectionConfirmTitle" to strings.exitInspectionConfirmTitle,
            "exitInspectionConfirmPrompt" to strings.exitInspectionConfirmPrompt,
            "unlockDriverViewButton" to strings.unlockDriverViewButton,
            "stayInInspectionModeButton" to strings.stayInInspectionModeButton,
            "dvirCertifyRepairUsButton" to strings.dvirCertifyRepairUsButton,
            "dvirCertifyRepairCanadaButton" to strings.dvirCertifyRepairCanadaButton,
            "dvirCertifyRepairShortButton" to strings.dvirCertifyRepairShortButton,
            "dvirRepairDialogTitleUs" to strings.dvirRepairDialogTitleUs,
            "dvirRepairDialogTitleCanada" to strings.dvirRepairDialogTitleCanada,
            "dvirDefectsRepairedChoice" to strings.dvirDefectsRepairedChoice,
            "dvirSafeWithoutRepairChoice" to strings.dvirSafeWithoutRepairChoice,
            "dvirMechanicSignatureLabel" to strings.dvirMechanicSignatureLabel,
            "dvirRepairNotesLabel" to strings.dvirRepairNotesLabel,
            "dvirCertifyAndSignButton" to strings.dvirCertifyAndSignButton,
            "pinSecurityTitle" to strings.pinSecurityTitle,
            "pinConfiguredStatus" to strings.pinConfiguredStatus,
            "pinNotSetStatus" to strings.pinNotSetStatus,
            "setPinButton" to strings.setPinButton,
            "changePinButton" to strings.changePinButton,
            "clearPinButton" to strings.clearPinButton,
            "verifyCurrentPinTitle" to strings.verifyCurrentPinTitle,
            "verifyCurrentPinSubtitle" to strings.verifyCurrentPinSubtitle,
            "pinScopeSectionTitle" to strings.pinScopeSectionTitle,
            "pinScopeEnableAll3Label" to strings.pinScopeEnableAll3Label,
            "pinScopeEnableAll3Desc" to strings.pinScopeEnableAll3Desc,
            "pinScopeAppLaunchLabel" to strings.pinScopeAppLaunchLabel,
            "pinScopeAppLaunchDesc" to strings.pinScopeAppLaunchDesc,
            "pinScopeInspectionLabel" to strings.pinScopeInspectionLabel,
            "pinScopeInspectionDesc" to strings.pinScopeInspectionDesc,
            "pinScopePayrollLabel" to strings.pinScopePayrollLabel,
            "pinScopePayrollDesc" to strings.pinScopePayrollDesc,
            "unlockAppLaunchPinTitle" to strings.unlockAppLaunchPinTitle,
            "unlockAppLaunchPinSubtitle" to strings.unlockAppLaunchPinSubtitle,
            "unlockPayrollTabPinTitle" to strings.unlockPayrollTabPinTitle,
            "unlockPayrollTabPinSubtitle" to strings.unlockPayrollTabPinSubtitle,
            "wizardStepLangCountryTitle" to strings.wizardStepLangCountryTitle,
            "wizardStepLangCountryDesc" to strings.wizardStepLangCountryDesc,
            "wizardJurisdictionSectionLabel" to strings.wizardJurisdictionSectionLabel,
            "wizardWeeklyCycleSectionLabel" to strings.wizardWeeklyCycleSectionLabel,
            "wizardUsCycle70h8dTitle" to strings.wizardUsCycle70h8dTitle,
            "wizardUsCycle70h8dDesc" to strings.wizardUsCycle70h8dDesc,
            "wizardUsCycle60h7dTitle" to strings.wizardUsCycle60h7dTitle,
            "wizardUsCycle60h7dDesc" to strings.wizardUsCycle60h7dDesc,
            "wizardCanadaCycle70h7dTitle" to strings.wizardCanadaCycle70h7dTitle,
            "wizardCanadaCycle70h7dDesc" to strings.wizardCanadaCycle70h7dDesc,
            "wizardSecurityAndProfilesTitle" to strings.wizardSecurityAndProfilesTitle,
            "wizardSecurityAndProfilesDesc" to strings.wizardSecurityAndProfilesDesc,
            "wizardToolsAlertsBackupsTitle" to strings.wizardToolsAlertsBackupsTitle,
            "wizardToolsAlertsBackupsDesc" to strings.wizardToolsAlertsBackupsDesc,
            "wizardLoadCounterTitle" to strings.wizardLoadCounterTitle,
            "wizardLoadCounterSubtitle" to strings.wizardLoadCounterSubtitle,
            "wizardViewAllCapabilitiesButton" to strings.wizardViewAllCapabilitiesButton,
            "runSetupWizardTitle" to strings.runSetupWizardTitle,
            "runSetupWizardSubtitle" to strings.runSetupWizardSubtitle,
            "runSetupWizardButton" to strings.runSetupWizardButton,
            "securityAndProfilesCardTitle" to strings.securityAndProfilesCardTitle,
            "securityAndProfilesCardSubtitle" to strings.securityAndProfilesCardSubtitle,
            "startDateField" to strings.startDateField,
            "endDateField" to strings.endDateField,
            "filterByDateRange" to strings.filterByDateRange,
            "selectMonth" to strings.selectMonth,
            "customDateRange" to strings.customDateRange,
            "reportDateRange" to strings.reportDateRange,
            "editDates" to strings.editDates,
            "carrierNameHeader" to strings.carrierNameHeader,
            "offDutyBreaksHeader" to strings.offDutyBreaksHeader,
            "defectsDescription" to strings.defectsDescription,
            "saveTrailerDvir" to strings.saveTrailerDvir,
            "selectPayMethod" to strings.selectPayMethod,
            "hourlyPayTitle" to strings.hourlyPayTitle,
            "hourlyPayDesc" to strings.hourlyPayDesc,
            "dailyPayTitle" to strings.dailyPayTitle,
            "dailyPayDesc" to strings.dailyPayDesc,
            "perLoadPayTitle" to strings.perLoadPayTitle,
            "perLoadPayDesc" to strings.perLoadPayDesc,
            "dailyPayRateLabel" to strings.dailyPayRateLabel,
            "perLoadRateLabel" to strings.perLoadRateLabel,
            "reasonOrNameLabel" to strings.reasonOrNameLabel,
            "amountDollarsLabel" to strings.amountDollarsLabel,
            "loadCounterModuleTitle" to strings.loadCounterModuleTitle,
            "loadCounterModuleSubtitle" to strings.loadCounterModuleSubtitle,
            "fleetTrailersDropdownLabel" to strings.fleetTrailersDropdownLabel,
            "themePresetCollectionLabel" to strings.themePresetCollectionLabel,
            "allRecordsLabel" to strings.allRecordsLabel,
            "audit6MonthsLabel" to strings.audit6MonthsLabel,
            "continueToPermissionButton" to strings.continueToPermissionButton,
            "backgroundGpsRequiredTitle" to strings.backgroundGpsRequiredTitle,
            "allowAllTheTimeButton" to strings.allowAllTheTimeButton,
            "skipBackgroundButton" to strings.skipBackgroundButton,
            "profileNameForImportedData" to strings.profileNameForImportedData,
            "hexColorError" to strings.hexColorError,
            "rgbFormatHint" to strings.rgbFormatHint,
            "enterSourceDriverPin" to strings.enterSourceDriverPin,
            "enterDestinationDriverPin" to strings.enterDestinationDriverPin,
            "fourDigitPinPlaceholder" to strings.fourDigitPinPlaceholder,
            "quickAdd" to strings.quickAdd,
            "enterButton" to strings.enterButton,
            "addDriverTitle" to strings.addDriverTitle,
            "switchDriverTitle" to strings.switchDriverTitle,
            "jurisdictionUsaTitle" to strings.jurisdictionUsaTitle,
            "jurisdictionUsaDesc" to strings.jurisdictionUsaDesc,
            "jurisdictionCanadaTitle" to strings.jurisdictionCanadaTitle,
            "jurisdictionCanadaDesc" to strings.jurisdictionCanadaDesc,
            "designatedHomeTerminal" to strings.designatedHomeTerminal,
            "wizardJurisdictionUsaTitle" to strings.wizardJurisdictionUsaTitle,
            "wizardJurisdictionUsaDesc" to strings.wizardJurisdictionUsaDesc,
            "wizardJurisdictionCanadaTitle" to strings.wizardJurisdictionCanadaTitle,
            "wizardJurisdictionCanadaDesc" to strings.wizardJurisdictionCanadaDesc,

            // PIN Dialog, Sign-Out, Timer, Base, Color Wheel, Country Dialog, Backup Import Dialog
            "pinDialogIncorrectPin" to strings.pinDialogIncorrectPin,
            "pinDialogKeyClear" to strings.pinDialogKeyClear,
            "pinDialogKeyDel" to strings.pinDialogKeyDel,
            "pinDialogSubtitleDefault" to strings.pinDialogSubtitleDefault,
            "signOutShiftUnderLimitFormat" to strings.signOutShiftUnderLimitFormat,
            "signOutShiftExceededLimitFormat" to strings.signOutShiftExceededLimitFormat,
            "signOutTotalDutyTimeFormatUs" to strings.signOutTotalDutyTimeFormatUs,
            "signOutTotalDutyTimeFormatCanada" to strings.signOutTotalDutyTimeFormatCanada,
            "signOutReleaseLocationFormat" to strings.signOutReleaseLocationFormat,
            "signOutCertifyReturnedCanada" to strings.signOutCertifyReturnedCanada,
            "signOutCertifyReturnedUs" to strings.signOutCertifyReturnedUs,
            "timerWindowUnder2h" to strings.timerWindowUnder2h,
            "timerUrgentUnder1h" to strings.timerUrgentUnder1h,
            "timerExceeded14h" to strings.timerExceeded14h,
            "timerExceeded16h" to strings.timerExceeded16h,
            "timerShiftContentDesc" to strings.timerShiftContentDesc,
            "basePrimaryTerminalFallback" to strings.basePrimaryTerminalFallback,
            "baseDesignatedTerminalFormat" to strings.baseDesignatedTerminalFormat,
            "baseUnitNa" to strings.baseUnitNa,
            "baseNotLogged" to strings.baseNotLogged,
            "colorWheelTouchPrompt" to strings.colorWheelTouchPrompt,
            "colorWheelResetDefault" to strings.colorWheelResetDefault,
            "colorWheelBrightness" to strings.colorWheelBrightness,
            "countrySelectionTitle" to strings.countrySelectionTitle,
            "countrySelectionSubtitle" to strings.countrySelectionSubtitle,
            "countryOptionUsaTitle" to strings.countryOptionUsaTitle,
            "countryOptionUsaSubtitle" to strings.countryOptionUsaSubtitle,
            "countryOptionUsaBullet1" to strings.countryOptionUsaBullet1,
            "countryOptionUsaBullet2" to strings.countryOptionUsaBullet2,
            "countryOptionUsaBullet3" to strings.countryOptionUsaBullet3,
            "countryOptionUsaBullet4" to strings.countryOptionUsaBullet4,
            "countryOptionUsaBullet5" to strings.countryOptionUsaBullet5,
            "countryOptionCanadaTitle" to strings.countryOptionCanadaTitle,
            "countryOptionCanadaSubtitle" to strings.countryOptionCanadaSubtitle,
            "countryOptionCanadaBullet1" to strings.countryOptionCanadaBullet1,
            "countryOptionCanadaBullet2" to strings.countryOptionCanadaBullet2,
            "countryOptionCanadaBullet3" to strings.countryOptionCanadaBullet3,
            "countryOptionCanadaBullet4" to strings.countryOptionCanadaBullet4,
            "countryOptionCanadaBullet5" to strings.countryOptionCanadaBullet5,
            "countryContinueCanada" to strings.countryContinueCanada,
            "countryContinueUsa" to strings.countryContinueUsa,
            "backupImportWhereToTitle" to strings.backupImportWhereToTitle,
            "backupImportNewProfileTitle" to strings.backupImportNewProfileTitle,
            "backupImportNewProfileDesc" to strings.backupImportNewProfileDesc,
            "backupImportActiveProfileTitleFormat" to strings.backupImportActiveProfileTitleFormat,
            "backupImportActiveProfileDesc" to strings.backupImportActiveProfileDesc,
            "backupImportMergeRecordsCheckbox" to strings.backupImportMergeRecordsCheckbox,
            "backupImportAutoReconcileNotice" to strings.backupImportAutoReconcileNotice,
            "backupImportDriverFormat" to strings.backupImportDriverFormat,
            "backupImportCarrierFormat" to strings.backupImportCarrierFormat,
            "backupImportRecordsSummaryFormat" to strings.backupImportRecordsSummaryFormat,
            "backupImportDefaultNewName" to strings.backupImportDefaultNewName,
            "backupImportUnnamedDriver" to strings.backupImportUnnamedDriver,
            "backupImportCurrentDriver" to strings.backupImportCurrentDriver,

            // Notifications & Channels
            "notifChannelDutyName" to strings.notifChannelDutyName,
            "notifChannelDutyDesc" to strings.notifChannelDutyDesc,
            "notifShiftActive14hTitle" to strings.notifShiftActive14hTitle,
            "notifTruckUnitActive" to strings.notifTruckUnitActive,
            "notifDutyTruckFormat" to strings.notifDutyTruckFormat,
            "notifDutyContentFormat" to strings.notifDutyContentFormat,
            "notifChannelGeofenceName" to strings.notifChannelGeofenceName,
            "notifChannelGeofenceDesc" to strings.notifChannelGeofenceDesc,
            "notifGeofenceExceededTitle" to strings.notifGeofenceExceededTitle,
            "notifGeofenceExceededMessageFormat" to strings.notifGeofenceExceededMessageFormat,
            "notifGeofenceApproachingTitle" to strings.notifGeofenceApproachingTitle,
            "notifGeofenceApproachingMessageFormat" to strings.notifGeofenceApproachingMessageFormat,
            "notifBackupCompletedTitle" to strings.notifBackupCompletedTitle,
            "notifBackupCompletedMessageFormat" to strings.notifBackupCompletedMessageFormat,
            "notifBackupCleanedRecordsFormat" to strings.notifBackupCleanedRecordsFormat,
            "notifBackupBakAndPdfSummary" to strings.notifBackupBakAndPdfSummary,
            "notifBackupPdfOnlySummary" to strings.notifBackupPdfOnlySummary,
            "notifBackupBakOnlySummary" to strings.notifBackupBakOnlySummary,

            // Legacy PDF Report Headers & Settings Labels
            "pdfHeaderNscTitle" to strings.pdfHeaderNscTitle,
            "pdfHeaderDotTitle" to strings.pdfHeaderDotTitle,
            "pdfHeaderNscSubtitle" to strings.pdfHeaderNscSubtitle,
            "pdfHeaderDotSubtitle" to strings.pdfHeaderDotSubtitle,
            "pdfPageNumberFormat" to strings.pdfPageNumberFormat,
            "pdfColDate" to strings.pdfColDate,
            "pdfColStartTime" to strings.pdfColStartTime,
            "pdfColReleaseTime" to strings.pdfColReleaseTime,
            "pdfColTotalDuty" to strings.pdfColTotalDuty,
            "pdfColOffDutyBreaks" to strings.pdfColOffDutyBreaks,
            "pdfColTruck" to strings.pdfColTruck,
            "pdfColTrailer" to strings.pdfColTrailer,
            "pdfColOdometer" to strings.pdfColOdometer,
            "pdfColRemarks" to strings.pdfColRemarks,
            "pdfAuditCoverTitle" to strings.pdfAuditCoverTitle,
            "pdfMasterBackupCoverTitle" to strings.pdfMasterBackupCoverTitle,
            "pdfCarrierDriverSectionTitle" to strings.pdfCarrierDriverSectionTitle,
            "pdfHosTimecardsSectionTitle" to strings.pdfHosTimecardsSectionTitle,
            "pdfDvirSectionTitle" to strings.pdfDvirSectionTitle,
            "pdfFuelSectionTitle" to strings.pdfFuelSectionTitle,
            "pdfPaySectionTitle" to strings.pdfPaySectionTitle,
            "settingsDriverIdentityTitle" to strings.settingsDriverIdentityTitle,
            "settingsMotorCarrierTitle" to strings.settingsMotorCarrierTitle,
            "settingsMotorCarrierSubtitle" to strings.settingsMotorCarrierSubtitle,
            "settingsNoSavedCarriers" to strings.settingsNoSavedCarriers,
            "settingsEquipmentDefaultsTitle" to strings.settingsEquipmentDefaultsTitle,
            "settingsSavedTrailersTitle" to strings.settingsSavedTrailersTitle,
            "settingsSavedTrailersSubtitle" to strings.settingsSavedTrailersSubtitle,
            "settingsNoSavedTrailers" to strings.settingsNoSavedTrailers,
            "settingsShareFleetTitle" to strings.settingsShareFleetTitle,
            "settingsShareFleetSubtitle" to strings.settingsShareFleetSubtitle,
            "settingsDriversOnTabletTitleFormat" to strings.settingsDriversOnTabletTitleFormat,
            "settingsDefaultTruckFormat" to strings.settingsDefaultTruckFormat,
            "settingsDefaultTruckNotSet" to strings.settingsDefaultTruckNotSet,
            "settingsCabModulesTitle" to strings.settingsCabModulesTitle,
            "settingsStatusBarTitle" to strings.settingsStatusBarTitle,
            "settingsNotifBannerDismissed" to strings.settingsNotifBannerDismissed,
            "settingsNavModulesTitle" to strings.settingsNavModulesTitle,
            "settingsShowFuelNavTitle" to strings.settingsShowFuelNavTitle,
            "settingsShowFuelNavSubtitle" to strings.settingsShowFuelNavSubtitle,
            "settingsShowDvirNavTitle" to strings.settingsShowDvirNavTitle,
            "settingsShowDvirNavSubtitle" to strings.settingsShowDvirNavSubtitle,
            "settingsComplianceWarningsTitle" to strings.settingsComplianceWarningsTitle,
            "settingsHosJurisdictionTitle" to strings.settingsHosJurisdictionTitle,
            "settingsHosJurisdictionSubtitle" to strings.settingsHosJurisdictionSubtitle,
            "settingsUsWeeklyCycleTitle" to strings.settingsUsWeeklyCycleTitle,
            "settingsTimeFormatTitle" to strings.settingsTimeFormatTitle,
            "settingsTimeFormatSubtitle" to strings.settingsTimeFormatSubtitle,
            "settingsTimeFormatNote" to strings.settingsTimeFormatNote,
            "settingsDisplayThemeTitle" to strings.settingsDisplayThemeTitle,
            "settingsDisplayThemeSubtitle" to strings.settingsDisplayThemeSubtitle,
            "settingsBackupManualTitle" to strings.settingsBackupManualTitle,
            "settingsBackupManualSubtitle" to strings.settingsBackupManualSubtitle,
            "settingsBackgroundLocationRationale" to strings.settingsBackgroundLocationRationale,
            "settingsPinClearedToast" to strings.settingsPinClearedToast,
            "settingsPinUpdatedToast" to strings.settingsPinUpdatedToast,
            "settingsEnterPinPromptSubtitle" to strings.settingsEnterPinPromptSubtitle,
            "mergeSourceProfileTitle" to strings.mergeSourceProfileTitle,
            "mergeDestProfileTitle" to strings.mergeDestProfileTitle,

            // Active Driver Fallback & Switch Driver
            "activeDriverChipFormat" to strings.activeDriverChipFormat,
            "switchDriverButton" to strings.switchDriverButton,

            // Shift Dashboard Mandates & Geofence
            "dashboardProfileSetupRequiredTitle" to strings.dashboardProfileSetupRequiredTitle,
            "dashboardProfileSetupRequiredMessageFormat" to strings.dashboardProfileSetupRequiredMessageFormat,
            "dashboardCompleteRequiredSetupButton" to strings.dashboardCompleteRequiredSetupButton,
            "dashboardTrailerPrefix" to strings.dashboardTrailerPrefix,
            "dashboardStatutoryLimitFormat" to strings.dashboardStatutoryLimitFormat,
            "dashboardGeofenceStatusFormat" to strings.dashboardGeofenceStatusFormat,
            "geofenceStatusInactive" to strings.geofenceStatusInactive,
            "geofenceLayerHubTitle" to strings.geofenceLayerHubTitle,
            "geofenceLayerCorridorTitle" to strings.geofenceLayerCorridorTitle,
            "geofenceLayerBufferTitle" to strings.geofenceLayerBufferTitle,
            "geofenceLayerExceededTitle" to strings.geofenceLayerExceededTitle,
            "dashboardTrailerDvirTitleFormat" to strings.dashboardTrailerDvirTitleFormat,
            "dashboardTrailerDvirDescFormat" to strings.dashboardTrailerDvirDescFormat,
            "dashboardTrailerPreTripButton" to strings.dashboardTrailerPreTripButton,
            "dashboardTrailerPostTripButton" to strings.dashboardTrailerPostTripButton,
            "dashboardTrailerDvirStatusSatisfactory" to strings.dashboardTrailerDvirStatusSatisfactory,
            "dashboardTrailerDvirStatusDefects" to strings.dashboardTrailerDvirStatusDefects,
            "dashboardTrailerDvirDefectsLabelFormat" to strings.dashboardTrailerDvirDefectsLabelFormat,
            "dashboardTrailerDvirSignatureLabelFormat" to strings.dashboardTrailerDvirSignatureLabelFormat,

            // Shift Timecard & Management Dialogs
            "shiftDetailsCardTitle" to strings.shiftDetailsCardTitle,
            "shiftDetailsStatusOnDuty" to strings.shiftDetailsStatusOnDuty,
            "shiftDetailsStatusCompliant" to strings.shiftDetailsStatusCompliant,
            "shiftDetailsStatusCompliant16h" to strings.shiftDetailsStatusCompliant16h,
            "shiftDetailsStatusExceeded16h" to strings.shiftDetailsStatusExceeded16h,
            "shiftDetailsStatusExceeded14h" to strings.shiftDetailsStatusExceeded14h,
            "shiftDetailsCarrierHeaderFormat" to strings.shiftDetailsCarrierHeaderFormat,
            "shiftDetailsPrimaryTerminalFormat" to strings.shiftDetailsPrimaryTerminalFormat,
            "shiftDetailsHomeTerminalFormat" to strings.shiftDetailsHomeTerminalFormat,
            "shiftDetailsTruckFormat" to strings.shiftDetailsTruckFormat,
            "shiftDetailsTrailersFormat" to strings.shiftDetailsTrailersFormat,
            "shiftDetailsNone" to strings.shiftDetailsNone,
            "shiftDetailsOdometerFormat" to strings.shiftDetailsOdometerFormat,
            "shiftDetailsDutyRecordTitleFormat" to strings.shiftDetailsDutyRecordTitleFormat,
            "shiftDetailsReportingTimeInFormat" to strings.shiftDetailsReportingTimeInFormat,
            "shiftDetailsReleaseTimeOutFormat" to strings.shiftDetailsReleaseTimeOutFormat,
            "shiftDetailsTotalOffDutyTimeFormat" to strings.shiftDetailsTotalOffDutyTimeFormat,
            "shiftDetailsTotalOnDutyTimeFormat" to strings.shiftDetailsTotalOnDutyTimeFormat,
            "shiftDetailsExemptionStatus16h" to strings.shiftDetailsExemptionStatus16h,
            "shiftDetailsAttachedDvirTitleFormat" to strings.shiftDetailsAttachedDvirTitleFormat,
            "shiftDetailsNoDvirsLinked" to strings.shiftDetailsNoDvirsLinked,
            "shiftDetailsDvirPassSatisfactory" to strings.shiftDetailsDvirPassSatisfactory,
            "shiftDetailsDvirDefectsNoted" to strings.shiftDetailsDvirDefectsNoted,
            "shiftDetailsRemarksNotesTitle" to strings.shiftDetailsRemarksNotesTitle,
            "shiftTimePeriodAm" to strings.shiftTimePeriodAm,
            "shiftTimePeriodPm" to strings.shiftTimePeriodPm,
            "shiftDeleteConfirmMessageFormat" to strings.shiftDeleteConfirmMessageFormat,

            // DVIR Screen
            "dvirReportsCountFormat" to strings.dvirReportsCountFormat,
            "dvirRepairUnnecessary" to strings.dvirRepairUnnecessary,
            "dvirDefectsCorrected" to strings.dvirDefectsCorrected,
            "dvirShowNavBannerTitle" to strings.dvirShowNavBannerTitle,
            "dvirShowNavBannerSubtitle" to strings.dvirShowNavBannerSubtitle,
            "dvirRepairSignOffFormat" to strings.dvirRepairSignOffFormat,
            "dvirStep1OptionsVehicleHeader" to strings.dvirStep1OptionsVehicleHeader,
            "dvirStep3CertificationHeader" to strings.dvirStep3CertificationHeader,
            "dvirCertifiesBothSimultaneously" to strings.dvirCertifiesBothSimultaneously,
            "dvirDefectDescriptionCountFormat" to strings.dvirDefectDescriptionCountFormat,
            "dvirInspectionHeaderFormat" to strings.dvirInspectionHeaderFormat,

            // Payday Screen
            "payCalculationMethodTitle" to strings.payCalculationMethodTitle,
            "payDaysWorkedDailyPayTitle" to strings.payDaysWorkedDailyPayTitle,
            "payDaysWorkedInstruction" to strings.payDaysWorkedInstruction,
            "payShiftLoggedInAppBadge" to strings.payShiftLoggedInAppBadge,
            "payDeliveredLoadsTitle" to strings.payDeliveredLoadsTitle,
            "payDeliveredLoadsInstruction" to strings.payDeliveredLoadsInstruction,
            "payNoDutyShiftsInWeekMessage" to strings.payNoDutyShiftsInWeekMessage,
            "payHolidayMiscTitle" to strings.payHolidayMiscTitle,
            "payHolidayMiscInstruction" to strings.payHolidayMiscInstruction,
            "payEnterTaxRatesTitle" to strings.payEnterTaxRatesTitle,
            "payGrossEarningsLabel" to strings.payGrossEarningsLabel,

            // Fuel & Compliance & Logs
            "fuelUnitLitres" to strings.fuelUnitLitres,
            "fuelUnitGallons" to strings.fuelUnitGallons,
            "fuelUnitPriceLitre" to strings.fuelUnitPriceLitre,
            "fuelUnitPriceGallon" to strings.fuelUnitPriceGallon,
            "fuelUnitL100km" to strings.fuelUnitL100km,
            "fuelUnitMpg" to strings.fuelUnitMpg,
            "fuelShareSpreadsheetTitle" to strings.fuelShareSpreadsheetTitle,
            "complianceExemptionRequirementsTitle" to strings.complianceExemptionRequirementsTitle,
            "complianceGenerateReportTitle" to strings.complianceGenerateReportTitle,
            "complianceWorkedDutyDaysFormat" to strings.complianceWorkedDutyDaysFormat,
            "complianceNoLogsInRangeMessage" to strings.complianceNoLogsInRangeMessage,
            "complianceOverLimitWarningFormat" to strings.complianceOverLimitWarningFormat,
            "complianceCustomRangePrompt" to strings.complianceCustomRangePrompt,
            "logsSubtitleText" to strings.logsSubtitleText,
            "logsNoOlderThanFormat" to strings.logsNoOlderThanFormat,
            "logsAllOlderCountFormat" to strings.logsAllOlderCountFormat,
            "logsCountSingle" to strings.logsCountSingle,
            "logsCountPluralFormat" to strings.logsCountPluralFormat,
            "logs16hExemptionUsedBadge" to strings.logs16hExemptionUsedBadge,
            "logsTruckDistanceFormat" to strings.logsTruckDistanceFormat,

            // Roadside Text Report (DOT / NSC)
            "dotReportExemptionBadge16h" to strings.dotReportExemptionBadge16h,
            "dotReportClipboardLabel" to strings.dotReportClipboardLabel,
            "dotReportCarrierHeaderFormat" to strings.dotReportCarrierHeaderFormat,
            "dotReportDriverHeaderFormat" to strings.dotReportDriverHeaderFormat,
            "dotReportDateHeaderFormat" to strings.dotReportDateHeaderFormat,
            "dotReportNoOnDutyShiftToday" to strings.dotReportNoOnDutyShiftToday,
            "dotReportPrecedingTotalFormat" to strings.dotReportPrecedingTotalFormat,
            "dotReportPrecedingCycleFormat" to strings.dotReportPrecedingCycleFormat,
            "dotReportNoDvirsLogged" to strings.dotReportNoDvirsLogged,
            "dotReportConditionSatisfactory" to strings.dotReportConditionSatisfactory,
            "dotReportConditionResolvedFormat" to strings.dotReportConditionResolvedFormat,
            "dotReportConditionDefectsNotedFormat" to strings.dotReportConditionDefectsNotedFormat,
            "dotReportTruckTrailerFormat" to strings.dotReportTruckTrailerFormat,

            // Settings, Modals, Profiles & Storage
            "wizardMinutesMinFormat" to strings.wizardMinutesMinFormat,
            "wizardErrorCarrierNameRequired" to strings.wizardErrorCarrierNameRequired,
            "wizardErrorCarrierNumberRequired" to strings.wizardErrorCarrierNumberRequired,
            "profileTruckDisplayFormat" to strings.profileTruckDisplayFormat,
            "profileCreateErrorNameRequired" to strings.profileCreateErrorNameRequired,
            "profileCreateErrorPinDigits" to strings.profileCreateErrorPinDigits,
            "profileDeleteConfirmMessageFormat" to strings.profileDeleteConfirmMessageFormat,
            "profileStatusDeletedToast" to strings.profileStatusDeletedToast,
            "carrierDialogMandatoryNotice" to strings.carrierDialogMandatoryNotice,
            "exportedFilesTitleCountFormat" to strings.exportedFilesTitleCountFormat,
            "exportedFilesTabAllCountFormat" to strings.exportedFilesTabAllCountFormat,
            "exportedFilesTabBackupsCountFormat" to strings.exportedFilesTabBackupsCountFormat,
            "exportedFilesTabPdfsCountFormat" to strings.exportedFilesTabPdfsCountFormat,
            "exportedFilesTabCsvsCountFormat" to strings.exportedFilesTabCsvsCountFormat,
            "exportedFilesEmptyCategoryMessage" to strings.exportedFilesEmptyCategoryMessage,
            "timeZoneAtlantic" to strings.timeZoneAtlantic,
            "timeZoneEastern" to strings.timeZoneEastern,
            "timeZoneCentral" to strings.timeZoneCentral,
            "timeZoneMountain" to strings.timeZoneMountain,
            "timeZonePacific" to strings.timeZonePacific,
            "timeZoneAlaskaYukon" to strings.timeZoneAlaskaYukon,
            "storageNotConfigured" to strings.storageNotConfigured,
            "storageSelectedFolder" to strings.storageSelectedFolder,
            "storageShareBackupChooserTitle" to strings.storageShareBackupChooserTitle,
            "backupStatusStorageFolderSetFormat" to strings.backupStatusStorageFolderSetFormat,
            "backupStatusCreatedSuccessFormat" to strings.backupStatusCreatedSuccessFormat,
            "backupStatusSafetyBackupRestoredFormat" to strings.backupStatusSafetyBackupRestoredFormat,
            "backupErrorSafetyBackupFailedFormat" to strings.backupErrorSafetyBackupFailedFormat,
            "backupErrorSafetySaveFailed" to strings.backupErrorSafetySaveFailed,
            "backupErrorSafetyCancelled" to strings.backupErrorSafetyCancelled,
            "backupStatusAutoCompletedFormat" to strings.backupStatusAutoCompletedFormat,
            "backupStatusProfilesExportedFormat" to strings.backupStatusProfilesExportedFormat,
            "backupStatusFolderSavedFormat" to strings.backupStatusFolderSavedFormat,
            "backupErrorMasterPdfFailedFormat" to strings.backupErrorMasterPdfFailedFormat,
            "backupStatusMasterPdfSavedFormat" to strings.backupStatusMasterPdfSavedFormat,
            "backupErrorSavePdfFailedFormat" to strings.backupErrorSavePdfFailedFormat,
            "backupErrorCannotOpenFileFormat" to strings.backupErrorCannotOpenFileFormat,
            "backupErrorCannotShareFileFormat" to strings.backupErrorCannotShareFileFormat,
            "backupStatusRestoreCompletedFormat" to strings.backupStatusRestoreCompletedFormat,
            "backupErrorRestoreFailedFormat" to strings.backupErrorRestoreFailedFormat,
            "scheduledBackupDriverProfilesCountFormat" to strings.scheduledBackupDriverProfilesCountFormat,
            "solarLocationCustomPreset" to strings.solarLocationCustomPreset,
            "solarGpsStatusFormat" to strings.solarGpsStatusFormat,
            "solarPresetStatusMessageFormat" to strings.solarPresetStatusMessageFormat,
            "solarImportedTerminalStatusFormat" to strings.solarImportedTerminalStatusFormat,
            "terminalGeofenceUpdatedFormat" to strings.terminalGeofenceUpdatedFormat,
            "offlineGpsTerminalSetFormat" to strings.offlineGpsTerminalSetFormat,
            "offlineGpsFixFailedMessage" to strings.offlineGpsFixFailedMessage,
            "backupIncludeScheduledLabel" to strings.backupIncludeScheduledLabel,
            "backupProfilesAutoBackupLabel" to strings.backupProfilesAutoBackupLabel,
            "backupProfileActiveSuffix" to strings.backupProfileActiveSuffix,
            "backupRunNowButton" to strings.backupRunNowButton,
            "backupRunningButton" to strings.backupRunningButton,
            "backupSelectProfilesTitle" to strings.backupSelectProfilesTitle,
            "backupSelectAllButton" to strings.backupSelectAllButton,
            "backupDeselectAllButton" to strings.backupDeselectAllButton,
            "backupSaveBakToFolderButton" to strings.backupSaveBakToFolderButton,
            "backupCreateBakButton" to strings.backupCreateBakButton,
            "backupRestoreBakButton" to strings.backupRestoreBakButton,
            "backupSavingButton" to strings.backupSavingButton,
            "exportedCategoryBak" to strings.exportedCategoryBak,
            "exportedCategoryPdf" to strings.exportedCategoryPdf,
            "exportedCategoryCsv" to strings.exportedCategoryCsv,
            "exportedCategoryOther" to strings.exportedCategoryOther,
            "exportedFilesMoreFormat" to strings.exportedFilesMoreFormat,
            "exportedFilesMore" to strings.exportedFilesMore,
            "exportedFilesViewAllFormat" to strings.exportedFilesViewAllFormat,
            "backupSavedBackupAndPdf" to strings.backupSavedBackupAndPdf,
            "backupSavedPdfReport" to strings.backupSavedPdfReport,
            "backupSavedBackup" to strings.backupSavedBackup,
            "backupStatusScheduledSuccessFormat" to strings.backupStatusScheduledSuccessFormat,
            "timeFormatMatchSystem" to strings.timeFormatMatchSystem,
            "timeFormat12Hour" to strings.timeFormat12Hour,
            "timeFormat24Hour" to strings.timeFormat24Hour,

            // Shared PDF & Regulatory Export Labels
            "pdfCycleCanadaLabel" to strings.pdfCycleCanadaLabel,
            "pdfCycleUs60h7dLabel" to strings.pdfCycleUs60h7dLabel,
            "pdfCycleUs70h8dLabel" to strings.pdfCycleUs70h8dLabel,
            "pdfCarrierNumberCanadaLabel" to strings.pdfCarrierNumberCanadaLabel,
            "pdfCarrierNumberUsLabel" to strings.pdfCarrierNumberUsLabel,
            "pdfDvirStandardCanadaLabel" to strings.pdfDvirStandardCanadaLabel,
            "pdfDvirStandardUsLabel" to strings.pdfDvirStandardUsLabel,
            "pdfPrimaryTerminalFallback" to strings.pdfPrimaryTerminalFallback,
            "pdfHomeTerminalFallback" to strings.pdfHomeTerminalFallback,
            "pdfNotSpecified" to strings.pdfNotSpecified,
            "pdfIndependentOperator" to strings.pdfIndependentOperator,
            "pdfContinuedSuffix" to strings.pdfContinuedSuffix,

            // Daily DOT / NSC Compliance PDF Exporter
            "pdfLabelMotorCarrier" to strings.pdfLabelMotorCarrier,
            "pdfLabelDriverLegalName" to strings.pdfLabelDriverLegalName,
            "pdfLabelReportPeriodRange" to strings.pdfLabelReportPeriodRange,
            "pdfLabelHosCycleHomeTz" to strings.pdfLabelHosCycleHomeTz,
            "pdfLabelTotalAuditRecords" to strings.pdfLabelTotalAuditRecords,
            "pdfAuditSummaryFormat" to strings.pdfAuditSummaryFormat,
            "pdfLabelDesignatedHomeTerminal" to strings.pdfLabelDesignatedHomeTerminal,
            "pdfLabelDesignatedPrimaryTerminal" to strings.pdfLabelDesignatedPrimaryTerminal,
            "pdfShiftSectionHeaderFormat" to strings.pdfShiftSectionHeaderFormat,
            "pdfColStatus" to strings.pdfColStatus,
            "pdfNoShiftsInRange" to strings.pdfNoShiftsInRange,
            "pdfStatusOffShort" to strings.pdfStatusOffShort,
            "pdfStatusInProgress" to strings.pdfStatusInProgress,
            "pdfStatusCompliant14h" to strings.pdfStatusCompliant14h,
            "pdfStatus16hExempShort" to strings.pdfStatus16hExempShort,
            "pdfStatusExceeded16h" to strings.pdfStatusExceeded16h,
            "pdfStatusExceeded14h" to strings.pdfStatusExceeded14h,
            "pdfCarrierPrefixFormat" to strings.pdfCarrierPrefixFormat,
            "pdfNotePrefixFormat" to strings.pdfNotePrefixFormat,
            "pdfDvirSectionTitleCanadaFormat" to strings.pdfDvirSectionTitleCanadaFormat,
            "pdfDvirSectionTitleUsFormat" to strings.pdfDvirSectionTitleUsFormat,
            "pdfColInspectionTime" to strings.pdfColInspectionTime,
            "pdfColType" to strings.pdfColType,
            "pdfColTruckTrailer" to strings.pdfColTruckTrailer,
            "pdfColSafetyCondition" to strings.pdfColSafetyCondition,
            "pdfColDriverSignature" to strings.pdfColDriverSignature,
            "pdfNoDvirsInRange" to strings.pdfNoDvirsInRange,
            "pdfDvirTypePreTrip" to strings.pdfDvirTypePreTrip,
            "pdfDvirTypePostTrip" to strings.pdfDvirTypePostTrip,
            "pdfDvirConditionSatisfactory" to strings.pdfDvirConditionSatisfactory,
            "pdfDvirConditionResolved" to strings.pdfDvirConditionResolved,
            "pdfDvirConditionDefectsNoted" to strings.pdfDvirConditionDefectsNoted,
            "pdfDvirAllItemsCheckedCanada" to strings.pdfDvirAllItemsCheckedCanada,
            "pdfDvirAllItemsCheckedUs" to strings.pdfDvirAllItemsCheckedUs,
            "pdfDvirFailedItemsPrefixFormat" to strings.pdfDvirFailedItemsPrefixFormat,
            "pdfDvirDefectDetailsPrefixFormat" to strings.pdfDvirDefectDetailsPrefixFormat,
            "pdfDvirSafetyDefectsFallback" to strings.pdfDvirSafetyDefectsFallback,
            "pdfDvirReportedDefectsFormat" to strings.pdfDvirReportedDefectsFormat,
            "pdfDvirRepairOnDateFormat" to strings.pdfDvirRepairOnDateFormat,
            "pdfDvirRepairNotesFormat" to strings.pdfDvirRepairNotesFormat,
            "pdfDvirAuthorizedMechanicFallback" to strings.pdfDvirAuthorizedMechanicFallback,
            "pdfDvirRepairCorrectedFormat" to strings.pdfDvirRepairCorrectedFormat,
            "pdfDvirRepairNotNeededFormat" to strings.pdfDvirRepairNotNeededFormat,
            "pdfDvirRepairPendingFormat" to strings.pdfDvirRepairPendingFormat,
            "pdfPeriodAuditTotalsLabel" to strings.pdfPeriodAuditTotalsLabel,
            "pdfTotalsShiftsFormat" to strings.pdfTotalsShiftsFormat,
            "pdfTotalsNetDutyFormat" to strings.pdfTotalsNetDutyFormat,
            "pdfTotalsBreakSuffixFormat" to strings.pdfTotalsBreakSuffixFormat,
            "pdfTotalsDistKmFormat" to strings.pdfTotalsDistKmFormat,
            "pdfTotalsDistMiFormat" to strings.pdfTotalsDistMiFormat,
            "pdfTotalsPreTripFormat" to strings.pdfTotalsPreTripFormat,
            "pdfTotalsPostTripFormat" to strings.pdfTotalsPostTripFormat,
            "pdfTotalsDefectsFormat" to strings.pdfTotalsDefectsFormat,
            "pdfCertHeaderCanada" to strings.pdfCertHeaderCanada,
            "pdfCertBodyCanada" to strings.pdfCertBodyCanada,
            "pdfCertHeaderUs" to strings.pdfCertHeaderUs,
            "pdfCertBodyUs" to strings.pdfCertBodyUs,
            "pdfDriverSignatureLineFormat" to strings.pdfDriverSignatureLineFormat,
            "pdfCertifiedDateFormat" to strings.pdfCertifiedDateFormat,

            // Master Backup & Compliance Archive PDF Exporter
            "pdfMasterScopeAuditFormat" to strings.pdfMasterScopeAuditFormat,
            "pdfMasterScopeAllFormat" to strings.pdfMasterScopeAllFormat,
            "pdfMasterJurisdictionCanadaFormat" to strings.pdfMasterJurisdictionCanadaFormat,
            "pdfMasterJurisdictionUsFormat" to strings.pdfMasterJurisdictionUsFormat,
            "pdfMasterLabelMotorCarrierName" to strings.pdfMasterLabelMotorCarrierName,
            "pdfMasterLabelLegalDriverName" to strings.pdfMasterLabelLegalDriverName,
            "pdfMasterLabelCarrierRegNumber" to strings.pdfMasterLabelCarrierRegNumber,
            "pdfMasterLabelRegExemptionCycleTz" to strings.pdfMasterLabelRegExemptionCycleTz,
            "pdfMasterOverviewSectionTitle" to strings.pdfMasterOverviewSectionTitle,
            "pdfMasterTimelineRangeLabel" to strings.pdfMasterTimelineRangeLabel,
            "pdfMasterTimelineValueFormat" to strings.pdfMasterTimelineValueFormat,
            "pdfMasterTimelineNoRecords" to strings.pdfMasterTimelineNoRecords,
            "pdfMasterShiftsMetricFormat" to strings.pdfMasterShiftsMetricFormat,
            "pdfMasterReportsMetricFormat" to strings.pdfMasterReportsMetricFormat,
            "pdfMasterPayWeeksMetricFormat" to strings.pdfMasterPayWeeksMetricFormat,
            "pdfMasterFuelLogsMetricFormat" to strings.pdfMasterFuelLogsMetricFormat,
            "pdfMasterFuelSpendLabel" to strings.pdfMasterFuelSpendLabel,
            "pdfMasterFuelSpendValueFormat" to strings.pdfMasterFuelSpendValueFormat,
            "pdfMasterTotalMonthlyChaptersLabel" to strings.pdfMasterTotalMonthlyChaptersLabel,
            "pdfMasterMonthsIncludedFormat" to strings.pdfMasterMonthsIncludedFormat,
            "pdfMasterFleetSectionTitle" to strings.pdfMasterFleetSectionTitle,
            "pdfMasterReportingLocationsLabel" to strings.pdfMasterReportingLocationsLabel,
            "pdfMasterPowerUnitsLabel" to strings.pdfMasterPowerUnitsLabel,
            "pdfMasterTrailersLoggedLabel" to strings.pdfMasterTrailersLoggedLabel,
            "pdfMasterUnassigned" to strings.pdfMasterUnassigned,
            "pdfMasterNone" to strings.pdfMasterNone,
            "pdfMasterCoverFooterFormat" to strings.pdfMasterCoverFooterFormat,
            "pdfMasterSystemBrandFooter" to strings.pdfMasterSystemBrandFooter,
            "pdfMasterPageFooterFormat" to strings.pdfMasterPageFooterFormat,
            "pdfMasterSec1HosTitleFormat" to strings.pdfMasterSec1HosTitleFormat,
            "pdfMasterSec1EmptyFormat" to strings.pdfMasterSec1EmptyFormat,
            "pdfMasterSec2DvirTitleFormat" to strings.pdfMasterSec2DvirTitleFormat,
            "pdfMasterSec2EmptyFormat" to strings.pdfMasterSec2EmptyFormat,
            "pdfMasterSec3PayTitle" to strings.pdfMasterSec3PayTitle,
            "pdfMasterSec3EmptyFormat" to strings.pdfMasterSec3EmptyFormat,
            "pdfMasterSec4FuelTitle" to strings.pdfMasterSec4FuelTitle,
            "pdfMasterSec4EmptyFormat" to strings.pdfMasterSec4EmptyFormat,
            "pdfMasterColTrailers" to strings.pdfMasterColTrailers,
            "pdfMasterColBase" to strings.pdfMasterColBase,
            "pdfMasterColSignIn" to strings.pdfMasterColSignIn,
            "pdfMasterColSignOut" to strings.pdfMasterColSignOut,
            "pdfMasterColStartEndOdo" to strings.pdfMasterColStartEndOdo,
            "pdfMasterColNetDuty" to strings.pdfMasterColNetDuty,
            "pdfMasterColDateTime" to strings.pdfMasterColDateTime,
            "pdfMasterColConditionDefects" to strings.pdfMasterColConditionDefects,
            "pdfMasterColDriverSignature" to strings.pdfMasterColDriverSignature,
            "pdfMasterColWeekPeriod" to strings.pdfMasterColWeekPeriod,
            "pdfMasterColDaysWorked" to strings.pdfMasterColDaysWorked,
            "pdfMasterColLoads" to strings.pdfMasterColLoads,
            "pdfMasterColMiscEarnings" to strings.pdfMasterColMiscEarnings,
            "pdfMasterColShiftHoursLogged" to strings.pdfMasterColShiftHoursLogged,
            "pdfMasterColVolume" to strings.pdfMasterColVolume,
            "pdfMasterColPriceUnit" to strings.pdfMasterColPriceUnit,
            "pdfMasterColTotalCost" to strings.pdfMasterColTotalCost,
            "pdfMasterColStationNotes" to strings.pdfMasterColStationNotes,
            "pdfMasterColEconomy" to strings.pdfMasterColEconomy,
            "pdfMasterShiftActive" to strings.pdfMasterShiftActive,
            "pdfMasterShiftOffDuty" to strings.pdfMasterShiftOffDuty,
            "pdfMasterDvirSatisfactory" to strings.pdfMasterDvirSatisfactory,
            "pdfMasterDvirRepairedPrefixFormat" to strings.pdfMasterDvirRepairedPrefixFormat,
            "pdfMasterDvirSafePrefixFormat" to strings.pdfMasterDvirSafePrefixFormat,
            "pdfMasterDvirPendingRepairPrefix" to strings.pdfMasterDvirPendingRepairPrefix,
            "pdfMasterDvirCertifiedFallback" to strings.pdfMasterDvirCertifiedFallback,
            "pdfMasterDvirRepairNotesParenFormat" to strings.pdfMasterDvirRepairNotesParenFormat,
            "pdfMasterDvirDefectsNotedFallback" to strings.pdfMasterDvirDefectsNotedFallback,
            "pdfMasterPayDaysFormat" to strings.pdfMasterPayDaysFormat,
            "pdfMasterPayLoadsFormat" to strings.pdfMasterPayLoadsFormat,
            "pdfMasterShareSubject" to strings.pdfMasterShareSubject,
            "pdfMasterShareChooserTitle" to strings.pdfMasterShareChooserTitle,

            // Fuel Report PDF & CSV Exporter
            "fuelPdfReportTitle" to strings.fuelPdfReportTitle,
            "fuelPdfUnitsCanada" to strings.fuelPdfUnitsCanada,
            "fuelPdfUnitsUs" to strings.fuelPdfUnitsUs,
            "fuelPdfBannerSubFormat" to strings.fuelPdfBannerSubFormat,
            "fuelPdfGeneratedPageFormat" to strings.fuelPdfGeneratedPageFormat,
            "fuelPdfFooterFormat" to strings.fuelPdfFooterFormat,
            "fuelPdfInfoDriverFormat" to strings.fuelPdfInfoDriverFormat,
            "fuelPdfInfoCarrierFormat" to strings.fuelPdfInfoCarrierFormat,
            "fuelPdfInfoUsdotFormat" to strings.fuelPdfInfoUsdotFormat,
            "fuelPdfInfoTotalEntriesFormat" to strings.fuelPdfInfoTotalEntriesFormat,
            "fuelPdfSummaryTotalLitres" to strings.fuelPdfSummaryTotalLitres,
            "fuelPdfSummaryTotalGallons" to strings.fuelPdfSummaryTotalGallons,
            "fuelPdfInitialBaseline" to strings.fuelPdfInitialBaseline,
            "fuelPdfColLitres" to strings.fuelPdfColLitres,
            "fuelPdfColGallons" to strings.fuelPdfColGallons,
            "fuelPdfColPriceUnit" to strings.fuelPdfColPriceUnit,
            "fuelPdfColTotal" to strings.fuelPdfColTotal,
            "fuelPdfColEconomy" to strings.fuelPdfColEconomy,
            "fuelPdfColStationNotes" to strings.fuelPdfColStationNotes,
            "fuelCsvHeaderRow" to strings.fuelCsvHeaderRow,

            // Unified Export Tab, Dialog, Combined File Generator, Footer & Screen Localization
            "exportTabTitle" to strings.exportTabTitle,
            "exportTabSubtitle" to strings.exportTabSubtitle,
            "exportSectionCreateTitle" to strings.exportSectionCreateTitle,
            "exportSectionSetupTitle" to strings.exportSectionSetupTitle,
            "exportUnifiedPdfCardTitle" to strings.exportUnifiedPdfCardTitle,
            "exportUnifiedPdfCardSubtitle" to strings.exportUnifiedPdfCardSubtitle,
            "exportCreatePdfButton" to strings.exportCreatePdfButton,
            "exportFuelSpreadsheetTitle" to strings.exportFuelSpreadsheetTitle,
            "exportFuelSpreadsheetSubtitle" to strings.exportFuelSpreadsheetSubtitle,
            "exportSaveCsvToFolderButton" to strings.exportSaveCsvToFolderButton,
            "exportDialogTitle" to strings.exportDialogTitle,
            "exportDialogSubtitle" to strings.exportDialogSubtitle,
            "exportPresetLabel" to strings.exportPresetLabel,
            "exportPresetAudit" to strings.exportPresetAudit,
            "exportPresetMaster" to strings.exportPresetMaster,
            "exportPresetHos" to strings.exportPresetHos,
            "exportPresetFuel" to strings.exportPresetFuel,
            "exportPresetCustom" to strings.exportPresetCustom,
            "exportSectionsLabel" to strings.exportSectionsLabel,
            "exportSectionHos" to strings.exportSectionHos,
            "exportSectionNotes" to strings.exportSectionNotes,
            "exportSectionDvir" to strings.exportSectionDvir,
            "exportSectionPay" to strings.exportSectionPay,
            "exportSectionFuel" to strings.exportSectionFuel,
            "exportMinSectionWarning" to strings.exportMinSectionWarning,
            "exportDateRangeLabel" to strings.exportDateRangeLabel,
            "exportScopePast7Days" to strings.exportScopePast7Days,
            "exportScopePast14Days" to strings.exportScopePast14Days,
            "exportScopeCurrentMonth" to strings.exportScopeCurrentMonth,
            "exportScopePreviousMonth" to strings.exportScopePreviousMonth,
            "exportScopeLast6Months" to strings.exportScopeLast6Months,
            "exportScopeCustomRange" to strings.exportScopeCustomRange,
            "exportScopeAllRecords" to strings.exportScopeAllRecords,
            "exportGeneratingPdf" to strings.exportGeneratingPdf,
            "exportPdfShareSubjectFormat" to strings.exportPdfShareSubjectFormat,
            "exportPdfShareChooserTitle" to strings.exportPdfShareChooserTitle,
            "exportPdfSavedFolderSuccessFormat" to strings.exportPdfSavedFolderSuccessFormat,
            "exportPdfPresetSuccessFormat" to strings.exportPdfPresetSuccessFormat,
            "exportPdfPresetSavedFolderSuccessFormat" to strings.exportPdfPresetSavedFolderSuccessFormat,
            "exportCsvSavedFolderSuccessFormat" to strings.exportCsvSavedFolderSuccessFormat,
            "exportPdfErrorFormat" to strings.exportPdfErrorFormat,
            "complianceCanadaTitle" to strings.complianceCanadaTitle,
            "complianceUsTitle" to strings.complianceUsTitle,
            "complianceCanadaIntro" to strings.complianceCanadaIntro,
            "complianceUsIntro" to strings.complianceUsIntro,
            "complianceCanadaReq1" to strings.complianceCanadaReq1,
            "complianceCanadaReq2" to strings.complianceCanadaReq2,
            "complianceCanadaReq3" to strings.complianceCanadaReq3,
            "complianceCanadaReq4" to strings.complianceCanadaReq4,
            "complianceUsReq1" to strings.complianceUsReq1,
            "complianceUsReq2" to strings.complianceUsReq2,
            "complianceUsReq3" to strings.complianceUsReq3,
            "complianceUsReq4" to strings.complianceUsReq4,
            "complianceStep1" to strings.complianceStep1,
            "complianceStep2" to strings.complianceStep2,
            "complianceStep3" to strings.complianceStep3,
            "complianceOpenExportButton" to strings.complianceOpenExportButton,
            "rangeThisMonthFormat" to strings.rangeThisMonthFormat,
            "rangeLastMonthFormat" to strings.rangeLastMonthFormat,
            "rangeChooseMonth" to strings.rangeChooseMonth,
            "rangePast30Days" to strings.rangePast30Days,
            "rangeCustomDateEllipsis" to strings.rangeCustomDateEllipsis,
            "rangeCustomDateWithBoundsFormat" to strings.rangeCustomDateWithBoundsFormat,
            "rangeAllRecordedLogsCountFormat" to strings.rangeAllRecordedLogsCountFormat,
            "complianceStartBeforeEndError" to strings.complianceStartBeforeEndError,
            "complianceInvalidDateFormatError" to strings.complianceInvalidDateFormatError,
            "dotDesignatedHomeTerminalLabel" to strings.dotDesignatedHomeTerminalLabel,
            "dotPrimaryTerminalLabel" to strings.dotPrimaryTerminalLabel,
            "dotHomeTerminalTzFormat" to strings.dotHomeTerminalTzFormat,
            "dotTodaysTimecardTitle" to strings.dotTodaysTimecardTitle,
            "dotStatusOnDutyActive" to strings.dotStatusOnDutyActive,
            "dotStatusReleasedToday" to strings.dotStatusReleasedToday,
            "dotPendingReleaseActive" to strings.dotPendingReleaseActive,
            "dotShiftComplianceStatusLabel" to strings.dotShiftComplianceStatusLabel,
            "dotCanadaLimitLabel" to strings.dotCanadaLimitLabel,
            "dotUsLimitLabel" to strings.dotUsLimitLabel,
            "dotOffDutyTodayDesc" to strings.dotOffDutyTodayDesc,
            "dotNoDvirsInWindow" to strings.dotNoDvirsInWindow,
            "dotDvirBadgeSafe" to strings.dotDvirBadgeSafe,
            "dotDvirBadgeRepaired" to strings.dotDvirBadgeRepaired,
            "dotDvirBadgeDefect" to strings.dotDvirBadgeDefect,
            "dotTotalDutyDaysFormat" to strings.dotTotalDutyDaysFormat,
            "pdfCustomReportCoverTitle" to strings.pdfCustomReportCoverTitle,
            "pdfHosReportCoverTitle" to strings.pdfHosReportCoverTitle,
            "pdfGeneratedOnFormat" to strings.pdfGeneratedOnFormat,
            "pdfDateScopeFormat" to strings.pdfDateScopeFormat,
            "pdfTotalsFuelFillUpsFormat" to strings.pdfTotalsFuelFillUpsFormat,
            "pdfTotalsFuelCostFormat" to strings.pdfTotalsFuelCostFormat,
            "pdfTotalsPayWeeksFormat" to strings.pdfTotalsPayWeeksFormat,
            "pdfTotalsGrossPayFormat" to strings.pdfTotalsGrossPayFormat,
            "pdfTotalsDriverSignatureColon" to strings.pdfTotalsDriverSignatureColon,

            // Zero-Hardcoded-Strings Audit Additions
            "exemptionRadiusCanadaLabel" to strings.exemptionRadiusCanadaLabel,
            "exemptionRadiusUsLabel" to strings.exemptionRadiusUsLabel,
            "restFirstShiftNoPrevSignOut" to strings.restFirstShiftNoPrevSignOut,
            "geofenceStatusUpdated" to strings.geofenceStatusUpdated,
            "geofenceStatusFixUnavailable" to strings.geofenceStatusFixUnavailable,
            "geofenceLimitCanada" to strings.geofenceLimitCanada,
            "geofenceLimitUs" to strings.geofenceLimitUs,
            "fuelUnknownDate" to strings.fuelUnknownDate,
            "fuelVolShortLitres" to strings.fuelVolShortLitres,
            "fuelVolShortGallons" to strings.fuelVolShortGallons,
            "notifChannelServiceName" to strings.notifChannelServiceName,
            "notifChannelServiceDesc" to strings.notifChannelServiceDesc,
            "notifGpsPrefixFormat" to strings.notifGpsPrefixFormat,
            "notifTestAlertTitle" to strings.notifTestAlertTitle,
            "notifTestAlertDesc" to strings.notifTestAlertDesc,
            "notifTestAlertBigText" to strings.notifTestAlertBigText,
            "notifChannelBackupName" to strings.notifChannelBackupName,
            "notifChannelBackupDesc" to strings.notifChannelBackupDesc,
            "notifActionShareSend" to strings.notifActionShareSend,
            "backupErrorInvalidArchiveFormat" to strings.backupErrorInvalidArchiveFormat,
            "backupErrorChecksumMismatch" to strings.backupErrorChecksumMismatch,
            "backupErrorUnableOpenOutput" to strings.backupErrorUnableOpenOutput,
            "backupErrorUnableOpenSelected" to strings.backupErrorUnableOpenSelected,
            "backupErrorSaveFileFailed" to strings.backupErrorSaveFileFailed,
            "backupErrorInspectFileFailed" to strings.backupErrorInspectFileFailed,
            "backupImportBuildFormat" to strings.backupImportBuildFormat,
            "refreshActionDesc" to strings.refreshActionDesc,
            "pdfMetaShiftsSummaryFormat" to strings.pdfMetaShiftsSummaryFormat,
            "pdfMetaDvirsSummaryFormat" to strings.pdfMetaDvirsSummaryFormat,
            "pdfMetaPayWeeksSummaryFormat" to strings.pdfMetaPayWeeksSummaryFormat,
            "pdfMetaFuelSummaryFormat" to strings.pdfMetaFuelSummaryFormat,
            "profileFallbackDriverName" to strings.profileFallbackDriverName,
            "pinErrorIncorrectForDriverFormat" to strings.pinErrorIncorrectForDriverFormat,
            "mergeErrorIncorrectSourcePinFormat" to strings.mergeErrorIncorrectSourcePinFormat,
            "mergeErrorIncorrectDestPinFormat" to strings.mergeErrorIncorrectDestPinFormat,
            "mergeSuccessIntoDestFormat" to strings.mergeSuccessIntoDestFormat,
            "mergeErrorSameProfile" to strings.mergeErrorSameProfile,
            "mergeErrorSourcePinRequired" to strings.mergeErrorSourcePinRequired,
            "mergeErrorDestPinRequired" to strings.mergeErrorDestPinRequired,
            "mergeSuccessDefault" to strings.mergeSuccessDefault,
            "mergeErrorFailedDefault" to strings.mergeErrorFailedDefault,
            "pinDialogDefaultTitle" to strings.pinDialogDefaultTitle,
            "pinBackspaceDesc" to strings.pinBackspaceDesc,
            "pinProtectedDesc" to strings.pinProtectedDesc,
            "loadCounterRatePerLoadFormat" to strings.loadCounterRatePerLoadFormat,
            "loadCounterEstimatedPayFormat" to strings.loadCounterEstimatedPayFormat,
            "dvirCompletePreTripNowButton" to strings.dvirCompletePreTripNowButton,
            "dashboardMotorCarrierFallback" to strings.dashboardMotorCarrierFallback,
            "dashboardProfileNotConfigured" to strings.dashboardProfileNotConfigured,
            "nscCycle1ShortLabel" to strings.nscCycle1ShortLabel,
            "removeTrailerFromShiftDescFormat" to strings.removeTrailerFromShiftDescFormat,
            "selectSavedTrailerDesc" to strings.selectSavedTrailerDesc,
            "radarLayerBadgeFormat" to strings.radarLayerBadgeFormat,
            "radarGpsPositionTerminalFormat" to strings.radarGpsPositionTerminalFormat,
            "dotReportPrecedingShiftLineFormat" to strings.dotReportPrecedingShiftLineFormat,
            "dotShareSubjectCanadaFormat" to strings.dotShareSubjectCanadaFormat,
            "dotShareSubjectUsFormat" to strings.dotShareSubjectUsFormat,
            "dotShareChooserTitleCanada" to strings.dotShareChooserTitleCanada,
            "dotShareChooserTitleUs" to strings.dotShareChooserTitleUs,
            "dvirBadgeRepairedCertified" to strings.dvirBadgeRepairedCertified,
            "dvirCertifiedByPrefix" to strings.dvirCertifiedByPrefix,
            "dvirMechanicNotesFormat" to strings.dvirMechanicNotesFormat,
            "dvirRepairCertNoticeCanada" to strings.dvirRepairCertNoticeCanada,
            "dvirRepairCertNoticeUs" to strings.dvirRepairCertNoticeUs,
            "dvirPopupSubtitleCanada" to strings.dvirPopupSubtitleCanada,
            "dvirPopupSubtitleUs" to strings.dvirPopupSubtitleUs,
            "dvirAllItemsSatisfactoryHeader" to strings.dvirAllItemsSatisfactoryHeader,
            "dvirDefectsRecordedCountFormat" to strings.dvirDefectsRecordedCountFormat,
            "dvirCertifiedSafeUnderFormat" to strings.dvirCertifiedSafeUnderFormat,
            "dvirSignCertNoticeCanada" to strings.dvirSignCertNoticeCanada,
            "dvirSignCertNoticeUs" to strings.dvirSignCertNoticeUs,
            "dvirErrorTruckRequired" to strings.dvirErrorTruckRequired,
            "dvirErrorTrailerRequired" to strings.dvirErrorTrailerRequired,
            "dvirSignatureOnFileFallback" to strings.dvirSignatureOnFileFallback,
            "dvirCertifySubmitSatisfactoryButton" to strings.dvirCertifySubmitSatisfactoryButton,
            "dvirSubmitWithDefectsButton" to strings.dvirSubmitWithDefectsButton,
            "dvirUnitTruckFormat" to strings.dvirUnitTruckFormat,
            "dvirUnitTrailerFormat" to strings.dvirUnitTrailerFormat,
            "logsHeaderTitleCanada" to strings.logsHeaderTitleCanada,
            "logsHeaderTitleUs" to strings.logsHeaderTitleUs,
            "logsFilterCurrentMonthFormat" to strings.logsFilterCurrentMonthFormat,
            "logsFilterPreviousMonthFormat" to strings.logsFilterPreviousMonthFormat,
            "logsFilterOlderCountFormat" to strings.logsFilterOlderCountFormat,
            "logsFilterOlderLabel" to strings.logsFilterOlderLabel,
            "logsStatOnDutyDays" to strings.logsStatOnDutyDays,
            "logsStatDistance" to strings.logsStatDistance,
            "logsEmptyAll" to strings.logsEmptyAll,
            "logsEmptyForMonthFormat" to strings.logsEmptyForMonthFormat,
            "logsOlderMonthsDropdownDesc" to strings.logsOlderMonthsDropdownDesc,
            "paySummaryDaysWorkedFormat" to strings.paySummaryDaysWorkedFormat,
            "paySummaryTotalLoadsFormat" to strings.paySummaryTotalLoadsFormat,
            "paySummaryManualHoursFormat" to strings.paySummaryManualHoursFormat,
            "paySummaryTotalHoursFormat" to strings.paySummaryTotalHoursFormat,
            "payBreakdownDailyCalcFormat" to strings.payBreakdownDailyCalcFormat,
            "payBreakdownLoadCalcFormat" to strings.payBreakdownLoadCalcFormat,
            "payBreakdownHourlyCalcFormat" to strings.payBreakdownHourlyCalcFormat,
            "payMiscHolidaySummaryFormat" to strings.payMiscHolidaySummaryFormat,
            "payEstTaxesDeductionFormat" to strings.payEstTaxesDeductionFormat,
            "payCombinedTaxRateFormat" to strings.payCombinedTaxRateFormat,
            "payRatePerDayFormat" to strings.payRatePerDayFormat,
            "payRatePerLoadFormat" to strings.payRatePerLoadFormat,
            "payDayLoadTotalFormat" to strings.payDayLoadTotalFormat,
            "payLoggedShiftsThisWeekTitle" to strings.payLoggedShiftsThisWeekTitle,
            "payRatePerHourFormat" to strings.payRatePerHourFormat,
            "payManualDayBreakdownFormat" to strings.payManualDayBreakdownFormat,
            "payLoggedShiftBreakdownFormat" to strings.payLoggedShiftBreakdownFormat,
            "decreaseDesc" to strings.decreaseDesc,
            "increaseDesc" to strings.increaseDesc,
            "wizardErrorDriverNameRequiredCanada" to strings.wizardErrorDriverNameRequiredCanada,
            "wizardErrorDriverNameRequiredUs" to strings.wizardErrorDriverNameRequiredUs,
            "wizardErrorTerminalAddressRequired" to strings.wizardErrorTerminalAddressRequired,
            "placeholderDriverExample" to strings.placeholderDriverExample,
            "placeholderTerminalAddressCanada" to strings.placeholderTerminalAddressCanada,
            "placeholderTerminalAddressUs" to strings.placeholderTerminalAddressUs,
            "wizardGpsFixFormat" to strings.wizardGpsFixFormat,
            "wizardGpsUnavailableMessage" to strings.wizardGpsUnavailableMessage,
            "placeholderTruckUnitExample" to strings.placeholderTruckUnitExample,
            "placeholderTrailerUnit" to strings.placeholderTrailerUnit,
            "carrierNumberShortPrefixCanadaFormat" to strings.carrierNumberShortPrefixCanadaFormat,
            "carrierNumberShortPrefixUsFormat" to strings.carrierNumberShortPrefixUsFormat,
            "placeholderCarrierName" to strings.placeholderCarrierName,
            "placeholderCarrierNumber" to strings.placeholderCarrierNumber,
            "placeholderCityState" to strings.placeholderCityState,
            "shiftInProgressOnDuty" to strings.shiftInProgressOnDuty,
            "shiftEditInvalidDateTimeError" to strings.shiftEditInvalidDateTimeError,
            "addMissingShiftSubtitleCanada" to strings.addMissingShiftSubtitleCanada,
            "addMissingShiftSubtitleUs" to strings.addMissingShiftSubtitleUs,
            "offDutyDayHiddenInputsNotice" to strings.offDutyDayHiddenInputsNotice,
            "selectStartDateDesc" to strings.selectStartDateDesc,
            "selectEndDateDesc" to strings.selectEndDateDesc,
            "selectStartTimeDesc" to strings.selectStartTimeDesc,
            "selectEndTimeDesc" to strings.selectEndTimeDesc,
            "clearTrailerDesc" to strings.clearTrailerDesc,
            "clearAdditionalTrailersDesc" to strings.clearAdditionalTrailersDesc,
            "settingsRoadsideDescCanada" to strings.settingsRoadsideDescCanada,
            "settingsRoadsideDescUs" to strings.settingsRoadsideDescUs,
            "settingsTerminalCoordsStored" to strings.settingsTerminalCoordsStored,
            "settingsTerminalCoordsChangedPrompt" to strings.settingsTerminalCoordsChangedPrompt,
            "settingsTzSetFormat" to strings.settingsTzSetFormat,
            "settingsTzReturnedAuto" to strings.settingsTzReturnedAuto,
            "editCarrierDesc" to strings.editCarrierDesc,
            "deleteCarrierDesc" to strings.deleteCarrierDesc,
            "deleteTrailerDesc" to strings.deleteTrailerDesc,
            "removeActionDesc" to strings.removeActionDesc,
            "deleteProfileDesc" to strings.deleteProfileDesc,
            "changeLanguageDesc" to strings.changeLanguageDesc,
            "editColorCategoryDescFormat" to strings.editColorCategoryDescFormat,
            "settingsDefaultTrailerFormat" to strings.settingsDefaultTrailerFormat,
            "settingsSavedTrailersCountFormat" to strings.settingsSavedTrailersCountFormat,
            "notifStatusTrackingShift" to strings.notifStatusTrackingShift,
            "notifStatusStandby" to strings.notifStatusStandby,
            "notifTestAlertSentToast" to strings.notifTestAlertSentToast,
            "notifTestAlertFailedFormat" to strings.notifTestAlertFailedFormat,
            "settingsBatteryOptimizedTitle" to strings.settingsBatteryOptimizedTitle,
            "settingsBatteryOptimizedDesc" to strings.settingsBatteryOptimizedDesc,
            "settingsBatteryUnrestrictButton" to strings.settingsBatteryUnrestrictButton,
            "settingsTapToChangeLanguage" to strings.settingsTapToChangeLanguage,
            "settingsJurisdictionDropdownCanada" to strings.settingsJurisdictionDropdownCanada,
            "settingsJurisdictionDropdownUs" to strings.settingsJurisdictionDropdownUs,
            "settingsCycle70h8dChip" to strings.settingsCycle70h8dChip,
            "settingsCycle60h7dChip" to strings.settingsCycle60h7dChip,
            "solarBadgeCustomSolar" to strings.solarBadgeCustomSolar,
            "solarDaylightActiveBanner" to strings.solarDaylightActiveBanner,
            "solarNightActiveBanner" to strings.solarNightActiveBanner,
            "solarSunriseFormat" to strings.solarSunriseFormat,
            "solarSunsetFormat" to strings.solarSunsetFormat,
            "solarPresetHeaderLabel" to strings.solarPresetHeaderLabel,
            "solarCustomCoordsFormat" to strings.solarCustomCoordsFormat,
            "solarHomeTerminalCoordsFormat" to strings.solarHomeTerminalCoordsFormat,
            "solarStoredTerminalSuffix" to strings.solarStoredTerminalSuffix,
            "solarUseHomeTerminalCoordsFormat" to strings.solarUseHomeTerminalCoordsFormat,
            "solarUsingStoredHomeTerminalNotice" to strings.solarUsingStoredHomeTerminalNotice,
            "solarCoordsDisclaimer" to strings.solarCoordsDisclaimer,
            "presetDetroitDefault" to strings.presetDetroitDefault,
            "countryCanadaName" to strings.countryCanadaName,
            "countryUsaName" to strings.countryUsaName,
            "customDaylightPaletteName" to strings.customDaylightPaletteName,
            "customNightPaletteName" to strings.customNightPaletteName,
            "customizeIndividualElementsFormat" to strings.customizeIndividualElementsFormat,
            "presetLightDefaultDesc" to strings.presetLightDefaultDesc,
            "presetHighContrastDayDesc" to strings.presetHighContrastDayDesc,
            "presetHighwayCobaltDay" to strings.presetHighwayCobaltDay,
            "presetHighwayCobaltDayDesc" to strings.presetHighwayCobaltDayDesc,
            "presetInspectionEmeraldDay" to strings.presetInspectionEmeraldDay,
            "presetInspectionEmeraldDayDesc" to strings.presetInspectionEmeraldDayDesc,
            "presetFleetSlateDay" to strings.presetFleetSlateDay,
            "presetFleetSlateDayDesc" to strings.presetFleetSlateDayDesc,
            "presetSaradominDay" to strings.presetSaradominDay,
            "presetSaradominDayDesc" to strings.presetSaradominDayDesc,
            "presetZamorakDay" to strings.presetZamorakDay,
            "presetZamorakDayDesc" to strings.presetZamorakDayDesc,
            "presetGuthixDay" to strings.presetGuthixDay,
            "presetGuthixDayDesc" to strings.presetGuthixDayDesc,
            "presetZarosDay" to strings.presetZarosDay,
            "presetZarosDayDesc" to strings.presetZarosDayDesc,
            "presetBandosDay" to strings.presetBandosDay,
            "presetBandosDayDesc" to strings.presetBandosDayDesc,
            "presetArmadylDay" to strings.presetArmadylDay,
            "presetArmadylDayDesc" to strings.presetArmadylDayDesc,
            "presetDarkOledDefaultDesc" to strings.presetDarkOledDefaultDesc,
            "presetHighContrastNightDesc" to strings.presetHighContrastNightDesc,
            "presetHighwayCobaltNight" to strings.presetHighwayCobaltNight,
            "presetHighwayCobaltNightDesc" to strings.presetHighwayCobaltNightDesc,
            "presetInspectionEmeraldNight" to strings.presetInspectionEmeraldNight,
            "presetInspectionEmeraldNightDesc" to strings.presetInspectionEmeraldNightDesc,
            "presetSignalOrangeNight" to strings.presetSignalOrangeNight,
            "presetSignalOrangeNightDesc" to strings.presetSignalOrangeNightDesc,
            "presetFleetCharcoalNight" to strings.presetFleetCharcoalNight,
            "presetFleetCharcoalNightDesc" to strings.presetFleetCharcoalNightDesc,
            "presetSaradominNight" to strings.presetSaradominNight,
            "presetSaradominNightDesc" to strings.presetSaradominNightDesc,
            "presetZamorakNight" to strings.presetZamorakNight,
            "presetZamorakNightDesc" to strings.presetZamorakNightDesc,
            "presetGuthixNight" to strings.presetGuthixNight,
            "presetGuthixNightDesc" to strings.presetGuthixNightDesc,
            "presetZarosNight" to strings.presetZarosNight,
            "presetZarosNightDesc" to strings.presetZarosNightDesc,
            "presetBandosNight" to strings.presetBandosNight,
            "presetBandosNightDesc" to strings.presetBandosNightDesc,
            "presetArmadylNight" to strings.presetArmadylNight,
            "presetArmadylNightDesc" to strings.presetArmadylNightDesc,
            "regInfoBoxTitleCanada" to strings.regInfoBoxTitleCanada,
            "regInfoBoxBodyCanada" to strings.regInfoBoxBodyCanada,
            "regInfoBoxTitleUs" to strings.regInfoBoxTitleUs,
            "regInfoBoxBodyUs" to strings.regInfoBoxBodyUs
        )
        strings.offlineFeatureItems.forEachIndexed { idx, (title, desc) ->
            map["offlineItem${idx}Title"] = title
            map["offlineItem${idx}Desc"] = desc
        }
        return map
    }
}

interface AppStrings {
    val languageName: String
    val aiTranslationNotice: String

    // Navigation Tabs
    val navShift: String
    val navDaily: String
    val navDvir: String
    val navPayday: String
    val navFuel: String get() = "Fuel"
    val navPayAndFuel: String get() = "Pay & Fuel"
    val navExport: String get() = "Export"
    val navSettings: String
    val archiveSubTab: String
    val logsSubTab: String get() = "Logs"
    val complianceSubTab: String get() = "Compliance"

    // Dashboard Screen
    val statusOffDuty: String
    val statusOnDuty: String
    val statusDriving: String
    val shiftCountdownTitle: String
    val shiftWindowElapsed: String
    val mandatoryRestTitle: String
    val actionSignIn: String
    val actionSignOut: String
    val actionPreTrip: String
    val actionPostTrip: String
    val baseOfOperationsTitle: String
    val recentActivityTitle: String
    val complianceGood: String
    val complianceWarning: String
    val complianceViolation: String
    val airMileRadiusTitle: String

    // Daily Summary Screen
    val details: String
    val edit: String
    val delete: String
    val generateFormattedPdf: String
    val pdfSubtitle: String
    val addMissingLog: String
    val shiftDetailsTitle: String
    val totalDutyHours: String

    // DVIR Screen
    val dvirTitle: String
    val dvirSubtitle: String
    val preTripTab: String
    val postTripTab: String
    val noDefectsFound: String
    val defectsNoted: String
    val submitDvirButton: String
    val truckNumberLabel: String
    val trailerNumberLabel: String
    val odometerLabel: String
    val signatureLabel: String
    val dvirStep0Title: String
    val dvirStep1Title: String
    val dvirStep2Title: String
    val dvirExpressPass: String
    val dvirExpressPassDesc: String
    val dvirItemPass: String
    val dvirItemDefect: String

    // DVIR Checklist Categories & Items
    val dvirCatInCabTitle: String
    val dvirItemHorn: String
    val dvirItemWipers: String
    val dvirItemMirrors: String
    val dvirItemAirGauges: String

    val dvirCatBrakesTitle: String
    val dvirItemServiceBrakes: String
    val dvirItemParkingBrake: String
    val dvirItemTrailerAirLines: String

    val dvirCatSteeringTitle: String
    val dvirItemSteeringPlay: String
    val dvirItemFrontAxle: String

    val dvirCatLightsTitle: String
    val dvirItemHeadlights: String
    val dvirItemTurnSignals: String
    val dvirItemMarkerLights: String
    val dvirItemReflectors: String

    val dvirCatTiresTitle: String
    val dvirItemTireTread: String
    val dvirItemWheelsRims: String
    val dvirItemHubOil: String

    val dvirCatCouplingTitle: String
    val dvirItemFifthWheel: String
    val dvirItemSafetyLatch: String
    val dvirItemConnections: String

    val dvirCatEmergencyTitle: String
    val dvirItemExtinguisher: String
    val dvirItemTriangles: String
    val dvirItemFuses: String

    // Roadside DOT / NSC Mode
    val dotRoadsideModeTitle: String
    val nscRoadsideModeTitle: String
    val dotExemptionTimeRecord: String
    val nscExemptionTimeRecord: String
    val officialIdTitle: String
    val driverLicenseLabel: String
    val currentShiftDutyStatus: String
    val precedingDaysOnDutyTitle: String
    val exportDotPdfButton: String
    val exportNscPdfButton: String
    val copyReportTextButton: String
    val shareReportTextButton: String
    val backToSettings: String

    // Settings Screen & Sub-elements
    val settingsTitle: String
    val languageSectionTitle: String
    val languageSectionSubtitle: String
    val themeSectionTitle: String
    val jurisdictionSectionTitle: String
    val profileSectionTitle: String
    val carrierSectionTitle: String
    val paydaySectionTitle: String
    val saveSettingsButton: String
    val settingsSavedFeedback: String
    val editCarrierTitle: String
    val editCarrierSubtitle: String
    val linkedTerminalNotice: String
    val savedTrailersTitle: String

    // Dialogs & Common
    val selectLanguageTitle: String
    val selectLanguageSubtitle: String
    val searchLanguagePlaceholder: String get() = "Search language or country..."
    val saveAndContinue: String
    val cancel: String
    val confirm: String
    val save: String
    val close: String
    val editShiftTitle: String
    val editShiftSubtitle: String
    val primaryTrailerLabel: String
    val additionalTrailersLabel: String
    val removeAllTrailersFromLog: String

    // Payday & Weekly Earnings
    val paydayHeroTitle: String
    val paydayCurrentWeek: String
    val paydayPreviousWeek: String
    val paydayTwoWeeksAgo: String
    val paydayEstimatedGross: String
    val paydaySetHourlyRateBelow: String
    val paydayTotalOnDuty: String
    val paydayRegularHours: String
    val paydayOvertimeHours: String
    val paydayOtBreakdownPrefix: String
    val paydayDailyOtNotice: String
    val paydayWeeklyOtNotice: String
    val paydayShiftsInPeriodTitle: String
    val paydayNoShiftsFound: String
    val paydayTruckLabel: String
    val paydayTrailerLabel: String
    val paydayOtBadge: String
    val paydayConfigTitle: String
    val paydayConfigSubtitle: String
    val paydayStartDayLabel: String
    val paydayEndDayLabel: String
    val paydayHourlyRateLabel: String
    val paydayHourlyRatePlaceholder: String
    val paydayWeeklyOtTitle: String
    val paydayWeeklyOtSubtitle: String
    val paydayOtMultiplierLabel: String
    val paydayWeeklyThresholdLabel: String
    val paydayDailyOtTitle: String
    val paydayDailyOtSubtitle: String
    val paydayDailyThresholdLabel: String
    val paydaySaveButton: String
    val paydaySavedFeedback: String

    // Day of week names (Sunday-first)
    val daySunday: String
    val dayMonday: String
    val dayTuesday: String
    val dayWednesday: String
    val dayThursday: String
    val dayFriday: String
    val daySaturday: String

    fun getDayOfWeekName(dayOfWeek: java.time.DayOfWeek): String {
        return when (dayOfWeek) {
            java.time.DayOfWeek.SUNDAY -> daySunday
            java.time.DayOfWeek.MONDAY -> dayMonday
            java.time.DayOfWeek.TUESDAY -> dayTuesday
            java.time.DayOfWeek.WEDNESDAY -> dayWednesday
            java.time.DayOfWeek.THURSDAY -> dayThursday
            java.time.DayOfWeek.FRIDAY -> dayFriday
            java.time.DayOfWeek.SATURDAY -> daySaturday
        }
    }

    // Additional Settings & Common Strings
    val showPayTabTitle: String
    val showPayTabSubtitle: String
    val driverProfileSectionTitle: String
    val driverNameLabel: String
    val defaultTruckLabel: String
    val defaultTrailerLabel: String
    val addCarrierButtonLabel: String
    val addFirstCarrierPrompt: String
    val activeBadge: String
    val defaultBadge: String
    val trailerInputPlaceholder: String
    val addButtonLabel: String
    val addCarrierDialogTitle: String
    val carrierNameFieldLabel: String
    val carrierUsdotFieldLabel: String
    val carrierTerminalFieldLabel: String
    val themeNightLabel: String
    val themeDarkOledLabel: String
    val themeDayLabel: String
    val themeLightLabel: String
    val themeAutoSolarLabel: String
    val themeAutoSolarSubtitle: String

    val themeDaySubtitle: String
    val themeNightSubtitle: String
    val themePaletteConfigTitle: String
    val dayThemePresetLabel: String
    val nightThemePresetLabel: String
    val presetLightDefault: String
    val presetDarkOledDefault: String
    val presetHighContrastDay: String
    val presetHighContrastNight: String

    // Custom Theme & Auto Switcher Targets
    val themeCustomLabel: String
    val themeCustomSubtitle: String
    val autoPairingTitle: String
    val autoDayThemeLabel: String
    val autoNightThemeLabel: String
    val themeTargetDayLight: String
    val themeTargetDayCustom: String
    val themeTargetNightDark: String
    val themeTargetNightCustom: String
    val syncDayNightColorsLabel: String
    val syncDayNightColorsSubtitle: String
    val customDayTab: String
    val customNightTab: String
    val colorCategoryAccent: String
    val colorCategoryBackground: String
    val colorCategoryCard: String
    val colorCategoryTextPrimary: String
    val colorCategoryTextMuted: String
    val colorCategoryBorder: String
    val colorCategoryStatusGood: String
    val colorCategoryStatusTransit: String
    val colorCategoryStatusWarning: String
    val colorCategoryStatusViolation: String
    val resetAllColorsButton: String
    val geocoderAndroidOsNotice: String

    val legallyRequiredProfileTitle: String
    val legallyRequiredSubtitle: String
    val includeNotesInPdfLabel: String
    val shiftNotesLabel: String
    val customizeThemeColorsButton: String
    val carrierUsdotRequiredError: String

    // 100% Offline Capability Notice & Subsystems
    val offlineAssuranceTitle: String
    val offlineAssuranceSubtitle: String
    val offlineFeatureItems: List<Pair<String, String>>
    val coordinateLookupNoticeTitle: String

    // Fuel & Mileage Tracker
    val fuelTrackerTitle: String
    val fuelTrackerSubtitleCanada: String
    val fuelTrackerSubtitleUs: String
    val fuelConfigureThresholds: String
    val fuelAvgEconomy: String
    val fuelBaselinePending: String
    val fuelTotalSpend: String
    val fuelTotalVolumeFormat: String
    val fuelFillUpsRecordedFormat: String
    val fuelThresholdsCardTitle: String
    val fuelThresholdsDescCanada: String
    val fuelThresholdsDescUs: String
    val fuelTargetL100kmLabel: String
    val fuelWarningL100kmLabel: String
    val fuelTargetMpgLabel: String
    val fuelWarningMpgLabel: String
    val fuelSaveThresholdsButton: String
    val fuelThresholdsSavedFeedback: String
    val fuelQuickFuelDashboardTitle: String
    val fuelQuickFuelDashboardSubtitle: String
    val fuelLogFillUpButton: String
    val fuelExportPdfButton: String
    val fuelExportCsvButton: String
    val fuelLogsSectionTitle: String
    val fuelEntriesCountFormat: String
    val fuelNoLogsTitle: String
    val fuelNoLogsDesc: String
    val fuelDeleteDialogTitle: String
    val fuelDeleteDialogText: String
    val fuelFillUpRecorded: String

    // Fuel Fill Dialog
    val fuelFillDialogTitle: String
    val fuelFillDialogSubtitleCanada: String
    val fuelFillDialogSubtitleUs: String
    val fuelTotalCost: String
    val fuelEstimatedEconomyFormat: String
    val fuelInitialBaseline: String
    val fuelFillDateButtonFormat: String
    val fuelOdometerLabelCanada: String
    val fuelOdometerLabelUs: String
    val fuelOdometerPlaceholder: String
    val fuelQuantityPlaceholderCanada: String
    val fuelQuantityPlaceholderUs: String
    val fuelPricePlaceholderCanada: String
    val fuelPricePlaceholderUs: String
    val fuelStationLabel: String
    val fuelStationPlaceholderCanada: String
    val fuelStationPlaceholderUs: String
    val fuelCityStateLabelCanada: String
    val fuelCityStateLabelUs: String
    val fuelCityStatePlaceholderCanada: String
    val fuelCityStatePlaceholderUs: String
    val fuelVehicleLabel: String
    val fuelNotesLabel: String
    val fuelErrorOdometer: String
    val fuelErrorQuantity: String
    val fuelErrorPrice: String
    val fuelSaveFillUpButton: String
    val fuelCancelButton: String
    val fuelNoEntriesToExport: String
    val fuelExportError: String
    val fuelUnspecifiedLocation: String
    val fuelUnitNumberPrefix: String
    val fuelOdometerHeader: String
    val fuelVolumeHeaderCanada: String
    val fuelVolumeHeaderUs: String
    val fuelPriceHeader: String
    val fuelCostHeader: String

    // Missing UI Textbox Placeholders & Common Labels
    val terminalAddressPlaceholder: String
    val odometerReadingPlaceholder: String
    val notesWorkSummaryPlaceholder: String
    val dvirOdometerPlaceholder: String
    val dvirDefectsPlaceholder: String
    val dvirTruckUnitPlaceholder: String
    val dvirDriverNamePlaceholder: String
    val trailerSelectOrEnterPlaceholder: String
    val paydayHourlyRatePlaceholderText: String
    val paydayDefaultOtMultiplierPlaceholder: String
    val paydayDefaultWeeklyHoursPlaceholder: String
    val paydayDefaultDailyHoursPlaceholder: String
    val paydayHolidayNamePlaceholder: String
    val paydayHolidayAmountPlaceholder: String
    val paydayFlatDayRatePlaceholder: String
    val paydayPerDiemPlaceholder: String
    val signInTitle: String
    val signOutTitle: String
    val terminalLocationRequired: String
    val truckNumberField: String
    val trailerNumberField: String
    val persistentNotificationTitle: String
    val persistentNotificationSubtitle: String
    val notifIntervalTitle: String get() = "Duty Timer Alert Frequency"
    val notifIntervalSubtitle: String get() = "Choose how often the duty timer updates to save phone battery"
    val notifInterval1Min: String get() = "1 Minute (Standard)"
    val notifInterval5Min: String get() = "5 Minutes (Balanced)"
    val notifInterval15Min: String get() = "15 Minutes (Power Saver)"
    val batterySaverActiveBadge: String get() = "Battery Saver Active"
    val batterySaverActiveDesc: String get() = "GPS and background timers operating in energy-conserving mode"
    val pullUpDotInspection: String
    val pullUpNscInspection: String
    val terminalReportingDesc: String
    val paySettingsButton: String get() = "Configure Pay Rates & Overtime"
    val paySettingsSheetTitle: String get() = "Pay & Overtime Configuration"
    val hidePayTabButton: String get() = "Hide Pay Tab"
    val hidePayTabCardSubtitle: String get() = "You can re-enable this tab anytime in Settings > Tab Visibility"
    val hidePayTabDialogTitle: String get() = "Hide Pay Tab?"
    val hidePayTabDialogMessage: String get() = "The Pay tab will be hidden from the bottom navigation bar. You can turn it back on anytime in Settings."
    val hideFuelTabButton: String get() = "Hide Fuel Tab"
    val hideFuelTabCardSubtitle: String get() = "You can re-enable this tab anytime in Settings > Tab Visibility"
    val hideFuelTabDialogTitle: String get() = "Hide Fuel Tab?"
    val hideFuelTabDialogMessage: String get() = "The Fuel tab will be hidden from the bottom navigation bar. You can turn it back on anytime in Settings."
    val hideConfirmButton: String get() = "Hide Tab"
    val hideCancelButton: String get() = "Cancel"
    val tipSupporterThankYou: String get() = "Thank you for your support!"
    val masterBackupButton: String get() = "Export Master PDF Audit Report"
    val masterBackupSubtitle: String get() = "All-in-one monthly report: HOS logs, DVIRs, pay sheets, and fuel receipts with summary cover page"
    val masterBackupGenerating: String get() = "Generating consolidated master backup PDF..."
    val masterBackupSuccess: String get() = "Master backup PDF exported successfully!"

    val backupLocationTitle: String get() = "Backup Storage Location"
    val backupLocationSubtitle: String get() = "Unified folder where scheduled and manual backups and PDFs are saved"
    val chooseBackupFolderButton: String get() = "Choose Backup Folder"
    val changeBackupFolderButton: String get() = "Change Folder"
    val backupFolderNotConfigured: String get() = "Not Configured (Tap to choose folder)"
    val backupFolderConfiguredPrefix: String get() = "📁 "

    val scheduledBackupTitle: String get() = "Scheduled Automatic Backups"
    val scheduledBackupSubtitle: String get() = "Automatically create and save backups to device storage"
    val scheduledFreqOff: String get() = "Disabled"
    val scheduledFreqWeekly: String get() = "Weekly"
    val scheduledFreqMonthly: String get() = "Monthly"
    val includeBakCheckbox: String get() = "Database Archive (.bak)"
    val includePdfCheckbox: String get() = "Master PDF Report (.pdf)"
    val lastScheduledBackupPrefix: String get() = "Last automatic backup: "
    val neverBackedUp: String get() = "Never"
    val runScheduledBackupNowButton: String get() = "Run Automatic Backup Now"

    val masterPdfScopeLabel: String get() = "Report Date Range Scope"
    val masterPdfScopeAll: String get() = "All Saved Records (Complete History)"
    val masterPdfScope6Months: String get() = "Current Month + Last 6 Months (Audit Requirement)"
    val saveToBackupFolderButton: String get() = "Save to Backup Folder"
    val sharePdfButton: String get() = "Share / Export PDF"

    val autoPurgeTitle: String get() = "Clean Up Records Older Than 8 Months"
    val autoPurgeSubtitle: String get() = "Automatically deletes old records past 240 days (DOT only requires 6 months)"
    val autoPurgeDialogTitle: String get() = "Enable 8-Month Record Auto-Purge?"
    val autoPurgeDialogWarning: String get() = "FMCSA regulations require retaining short-haul records for 6 months. Enabling this setting will permanently purge shifts, DVIRs, fuel entries, and pay records older than 8 months (240 days) from your device.\n\nThis action cannot be undone."
    val autoPurgeBackupOffer: String get() = "Would you like to generate a backup of all current records before turning on auto-purge?"
    val autoPurgeBackupAndEnable: String get() = "Backup First & Enable"
    val autoPurgeEnableOnly: String get() = "Enable Without Backup"
    val autoPurgeSuccessToast: String get() = "Auto-purge enabled. Expired records will be cleaned on startup and backups."
    val autoPurgeDisabledToast: String get() = "Auto-purge disabled."

    // Notification Permission Rationale & Dismissible Reminder
    val notificationPermissionBannerTitle: String get() = "Enable Duty & Backup Notifications"
    val notificationPermissionBannerDescription: String get() = "Notifications are required to maintain live status while on duty and to alert you when automated compliance backups complete."
    val notificationOngoingShiftBullet: String get() = "Live Shift Status: Displays elapsed duty time and 14-hour limit in your status bar."
    val notificationBackupBullet: String get() = "Backup Alerts: Delivers completion confirmations and one-tap share for master reports."
    val notificationEnableButton: String get() = "Grant Permission"
    val notificationDismissButton: String get() = "Dismiss"
    val notificationDismissDialogTitle: String get() = "Dismiss Notification Alerts?"
    val notificationDismissDialogMessage: String get() = "You can re-enable shift status and backup alerts at any time in the Settings tab or your Android system settings."
    val notificationDismissCheckbox: String get() = "I understand that ongoing shift timers and backup completion notifications will be silenced."
    val notificationDismissConfirmButton: String get() = "Dismiss Reminder"
    val notificationDismissCancelButton: String get() = "Keep Visible"
    val notificationDisabledReminderChip: String get() = "Notifications Off • Alerts Suppressed"
    val notificationEnableInSettings: String get() = "Enable in Android Settings"
    val notificationStatusActive: String get() = "Active • Alerts enabled"
    val notificationStatusDisabled: String get() = "Disabled • Alerts suppressed"
    val resetNotificationReminderButton: String get() = "Reset Notification Reminder Banner"
    val notificationReminderResetToast: String get() = "Notification reminder banner restored to dashboard."

    // Roadside Inspection Mode & Language Selection
    val roadsideInspectionTitle: String get() = "Roadside Inspection Mode"
    val roadsideInspectionSubtitle: String get() = "Official tamper-evident timecard view for law enforcement and DOT / NSC officers"
    val inspectionLanguageLabel: String get() = "Inspection Language"
    val inspectionLanguageNotice: String get() = "Only changes the language displayed on this inspection report"
    val precedingRecordsTitle: String get() = "Preceding On-Duty Records"
    val noPrecedingRecords: String get() = "No preceding on-duty records logged"
    val copyOfficerReportButton: String get() = "Copy Officer Text Report"
    val reportCopiedToast: String get() = "Roadside inspection report copied to clipboard"

    // DVIR Separated Vehicle Types, Details, & Deletion
    val dvirVehicleTypeTruck: String get() = "Truck / Power Unit"
    val dvirVehicleTypeTrailer: String get() = "Trailer Unit"
    val dvirVehicleTypeLabel: String get() = "Vehicle Inspected"
    val dvirStartWalkaround: String get() = "Start Full Walkaround Check"
    val dvirViewDetailsTitle: String get() = "Inspection Details"
    val dvirDeleteConfirmTitle: String get() = "Delete DVIR Inspection?"
    val dvirDeleteConfirmMessage: String get() = "Are you sure you want to permanently delete this vehicle inspection report? This action cannot be undone."
    val dvirDeletedToast: String get() = "Inspection report deleted successfully."
    val dvirTrailerMissingAlert: String get() = "Missing DVIR for this trailer!"
    val dvirTrailerPassedNotice: String get() = "DVIR completed for this trailer"
    val dvirPerformTrailerDvir: String get() = "Perform Trailer DVIR"
    val dvirPreTripLabel: String get() = "Pre-Trip Inspection"
    val dvirPostTripLabel: String get() = "Post-Trip Inspection"

    // HOS & Shift Tab Localized Fields
    val precedingDaysTitle: String get() = "Preceding %d Days On-Duty"
    val rollingDaysTitle: String get() = "Last %d Days On-Duty (Incl. Today)"
    val activeShiftDaysLogged: String get() = "%d active shift days logged"
    val infoOnlyOnDuty: String get() = "Information only visible while on duty"
    val trailersUsedShift: String get() = "Trailers Used This Shift"
    val noTrailersLoggedShift: String get() = "No trailers logged for this shift yet."
    val primaryTerminalLocation: String get() = "Home Terminal / Yard"
    val truckTrailerLabel: String get() = "Truck / Trailer"
    val startOdometerLabel: String get() = "Start Odometer"
    val endOdometerLabel: String get() = "End Odometer"
    val shiftRestoredNotice: String get() = "Shift Restored From Previous Session"
    val backgroundStatusSaveActive: String get() = "Background Status Save Active"
    val backgroundStatusSavedJustNow: String get() = "Background Status Save: Just now"
    val backgroundStatusSavedAgo: String get() = "Background Status Save: %ds ago"
    val backgroundStatusSavedMinAgo: String get() = "Background Status Save: %dm ago"
    val backgroundStatusSavedHrsMinAgo: String get() = "Background Status Save: %dh %dm ago"
    val statusSaving: String get() = "Saving status..."

    // Off-Duty Day Gaps & Driver Prompt
    val unloggedDaysTitle: String get() = "Unlogged Days Detected"
    val unloggedDaysPrompt: String get() = "You have no duty records entered for %s. Did you take these days off duty?"
    val confirmOffDutyButton: String get() = "Confirm Off Duty"
    val editHoursButton: String get() = "Edit Hours (HOS)"
    val offDutyAutoLoggedToast: String get() = "Off-duty records logged for %s"
    val offDutyEntryNotes: String get() = "Off Duty (No hours worked)"

    // Pay Tab Week Navigation Labels
    val payWeekCurrent: String get() = "Current Week"
    val payWeekOneAgo: String get() = "1 week ago"
    val payWeeksAgo: String get() = "%d weeks ago"
    val payWeekOneAhead: String get() = "1 week ahead"
    val payWeeksAhead: String get() = "%d weeks ahead"

    // Settings Screen Top Tabs & File Manager
    val settingsTabDriverInfo: String get() = "Driver Info"
    val settingsTabLanguage: String get() = "Language"
    val settingsTabTheme: String get() = "Theme"
    val settingsTabFeatures: String get() = "Features"
    val coordinatesLookupInternetNotice: String get() = "Note: Coordinate lookup connects to the internet to query postal addresses."
    val exportedFilesTitle: String get() = "Exported Compliance & Backup Files"
    val exportedFilesSubtitle: String get() = "Manage PDF reports, .bak archives, and CSV logs saved on your device"
    val fileOpenButton: String get() = "Open"
    val fileShareButton: String get() = "Share"
    val fileDeleteButton: String get() = "Delete"
    val fileMissingLabel: String get() = "File Missing from Storage"
    val fileRemoveFromListButton: String get() = "Remove from List"
    val fileDeleteConfirmTitle: String get() = "Delete Exported File?"
    val fileDeleteConfirmMessage: String get() = "Are you sure you want to permanently delete %s from device storage?"
    val noExportedFilesFound: String get() = "No exported files found yet."
    val fileNotFoundOrMoved: String get() = "File not found or moved from storage."

    // RuneScape God Themes
    val themeRuneScapeGodsCategory: String get() = "RuneScape God Palettes"
    val themeSaradomin: String get() = "Saradomin (Divine Blue & Gold)"
    val themeZamorak: String get() = "Zamorak (Chaos Crimson & Ash)"
    val themeGuthix: String get() = "Guthix (Balance Emerald & Bronze)"
    val themeZaros: String get() = "Zaros (Ancient Shadow Purple)"
    val themeBandos: String get() = "Bandos (War Ogre Olive & Iron)"
    val themeArmadyl: String get() = "Armadyl (Law Aviansie Sky Cyan)"

    // DVIR Shift Start Check & Warning Banner
    val dvirMissingShiftWarningTitle: String get() = "WARNING: PRE-TRIP DVIR NOT LOGGED FOR THIS SHIFT"
    val dvirMissingShiftWarningCanada: String get() = "NSC Standard 13 requires a vehicle safety inspection report before or during driving operations for this shift."
    val dvirMissingShiftWarningUs: String get() = "FMCSA § 396.11 requires a pre-trip vehicle safety inspection report before or during driving operations for this shift."

    // Load Counter (Shift Tab)
    val loadCounterTitle: String get() = "Load Counter"
    val loadCounterSubtitle: String get() = "Delivered loads for this shift • Synced with Pay tab"
    val loadCounterUnit: String get() = "Loads"
    val loadCounterIncrement: String get() = "Add load"
    val loadCounterDecrement: String get() = "Subtract load"
    val loadCounterEditTitle: String get() = "Set Shift Load Count"
    val loadCounterEditPrompt: String get() = "Enter total completed loads for this shift:"

    // DVIR Screen Redesign (Single screen, popups, both truck & trailer)
    val startPreTripButton: String get() = "Start Pre-Trip Inspection"
    val startPostTripButton: String get() = "Start Post-Trip Inspection"
    val dvirPreTripDesc: String get() = "Mandatory safety walkaround before driving"
    val dvirPostTripDesc: String get() = "End-of-shift safety inspection & defect reporting"
    val dvirBothTruckAndTrailer: String get() = "Inspect both Truck & Trailer at once"
    val dvirBothBadge: String get() = "TRUCK + TRAILER"
    val dvirHistoryArchiveTitle: String get() = "Inspection Archive & History"
    val dvirArchiveEmptyPrompt: String get() = "No vehicle inspections recorded yet. Tap Start Pre-Trip or Post-Trip above to create your first report."
    val dvirWalkaroundChecklistTitle: String get() = "Walkaround Safety Check"

    // Net Pay Estimation (Payroll Tab)
    val netPayEstimationTitle: String get() = "Net Pay Estimation"
    val netPayEstimationSubtitle: String get() = "Estimate take-home pay based on your entered federal, state/provincial, and city tax rates"
    val netPayEstimationDisclaimer: String get() = "Note: This is for estimation purposes only and not legal withholding amount."
    val netPayEstimationToggle: String get() = "Enable Net Estimation"
    val federalTaxRateLabel: String get() = "Federal Tax Rate (%)"
    val federalTaxRatePlaceholder: String get() = "e.g. 12.0"
    val stateProvinceTaxRateLabel: String get() = "State / Province Tax Rate (%)"
    val stateProvinceTaxRatePlaceholder: String get() = "e.g. 5.0"
    val cityTaxRateLabel: String get() = "City / Local Tax Rate (%)"
    val cityTaxRatePlaceholder: String get() = "e.g. 1.5"
    val estimatedNetPayLabel: String get() = "Estimated Net Pay"
    val totalEstimatedTaxesLabel: String get() = "Total Estimated Taxes"
    val estimatedFederalTaxLabel: String get() = "Est. Federal Tax"
    val estimatedStateProvinceTaxLabel: String get() = "Est. State/Province Tax"
    val estimatedCityTaxLabel: String get() = "Est. City/Local Tax"
    val saveTaxRatesButton: String get() = "Save Tax Rates"
    val taxRatesSavedFeedback: String get() = "Tax rates saved successfully."
    val netPayEstimationCardNotice: String get() = "Configure rates below or in Pay Settings to compute estimated take-home pay."

    // Manual Hours Override (Non-driver / Anyone calculator mode)
    val manualHosOverrideTitle: String get() = "Override HOS Hours (Manual Entry)"
    val manualHosOverrideSubtitle: String get() = "Manually enter hours worked each day instead of pulling from HOS logs"
    val manualHosOverrideBadge: String get() = "MANUAL HOURS OVERRIDE"
    val manualHoursSectionTitle: String get() = "MANUALLY ENTERED HOURS WORKED"
    val manualHoursSectionSubtitle: String get() = "Enter hours worked for each day below. Allows paycheck calculations for anyone without logging driving shifts."
    val manualHoursInputLabel: String get() = "Hours"
    val manualHoursPlaceholder: String get() = "0.0"
    val manualHoursTotalPrefix: String get() = "Total Manual Hours:"

    // Zero-Hardcoded-Strings Audit Additions
    val exemptionRadiusCanadaLabel: String get() = "160 km Radius"
    val exemptionRadiusUsLabel: String get() = "150 Air-Mile (172.6 mi)"
    val restFirstShiftNoPrevSignOut: String get() = "First shift / No previous sign out"
    val geofenceStatusUpdated: String get() = "Updated"
    val geofenceStatusFixUnavailable: String get() = "Fix unavailable"
    val geofenceLimitCanada: String get() = "160 km"
    val geofenceLimitUs: String get() = "172.6 statutory miles (150 air miles)"
    val fuelUnknownDate: String get() = "Unknown Date"
    val fuelVolShortLitres: String get() = "L"
    val fuelVolShortGallons: String get() = "gal"
    val notifChannelServiceName: String get() = "Duty Background Service"
    val notifChannelServiceDesc: String get() = "Internal service keeping active on-duty tracking alive in the background"
    val notifGpsPrefixFormat: String get() = "GPS: %s"
    val notifTestAlertTitle: String get() = "1337 Air Mile Log • Test Alert"
    val notifTestAlertDesc: String get() = "Notifications active! The 14-hour duty timer will display here when on-duty."
    val notifTestAlertBigText: String get() = "Notifications are active and configured properly! The 14-hour countdown ticker and truck duty timer will show here whenever you are signed in on duty."
    val notifChannelBackupName: String get() = "Automatic Backups & Compliance Archives"
    val notifChannelBackupDesc: String get() = "Notifications for completed scheduled backups and data exports"
    val notifActionShareSend: String get() = "Share / Send"
    val backupErrorInvalidArchiveFormat: String get() = "Invalid file format. Not a valid 1337 Air Mile backup archive."
    val backupErrorChecksumMismatch: String get() = "Archive corrupted or altered (SHA-256 checksum mismatch)."
    val backupErrorUnableOpenOutput: String get() = "Unable to open output destination for writing."
    val backupErrorUnableOpenSelected: String get() = "Unable to open selected backup file."
    val backupErrorSaveFileFailed: String get() = "Failed to save backup file."
    val backupErrorInspectFileFailed: String get() = "Failed to inspect backup file."
    val backupImportBuildFormat: String get() = "Build #%d (%s)"
    val refreshActionDesc: String get() = "Refresh"
    val pdfMetaShiftsSummaryFormat: String get() = "%d Shifts (%s)"
    val pdfMetaDvirsSummaryFormat: String get() = "%d DVIRs"
    val pdfMetaPayWeeksSummaryFormat: String get() = "%d Pay Wks"
    val pdfMetaFuelSummaryFormat: String get() = "%d Fuel"
    val profileFallbackDriverName: String get() = "Driver"
    val pinErrorIncorrectForDriverFormat: String get() = "Incorrect 4-digit PIN for %s"
    val mergeErrorIncorrectSourcePinFormat: String get() = "Incorrect PIN for source profile (%s)"
    val mergeErrorIncorrectDestPinFormat: String get() = "Incorrect PIN for destination profile (%s)"
    val mergeSuccessIntoDestFormat: String get() = "Successfully merged records into %s"
    val mergeErrorSameProfile: String get() = "Source and Destination profiles must be different."
    val mergeErrorSourcePinRequired: String get() = "Please enter the PIN for the source profile."
    val mergeErrorDestPinRequired: String get() = "Please enter the PIN for the destination profile."
    val mergeSuccessDefault: String get() = "Profiles successfully merged"
    val mergeErrorFailedDefault: String get() = "Merge failed. Please check PIN(s)."
    val pinDialogDefaultTitle: String get() = "Enter Driver PIN"
    val pinBackspaceDesc: String get() = "Backspace"
    val pinProtectedDesc: String get() = "PIN Protected"
    val loadCounterRatePerLoadFormat: String get() = "$%.2f/load"
    val loadCounterEstimatedPayFormat: String get() = "Est: $%.2f"
    val dvirCompletePreTripNowButton: String get() = "Complete Pre-Trip DVIR Now"
    val dashboardMotorCarrierFallback: String get() = "Motor Carrier"
    val dashboardProfileNotConfigured: String get() = "Profile Not Configured"
    val nscCycle1ShortLabel: String get() = "NSC Cycle 1"
    val removeTrailerFromShiftDescFormat: String get() = "Remove trailer %s from shift"
    val selectSavedTrailerDesc: String get() = "Select saved trailer"
    val radarLayerBadgeFormat: String get() = "LAYER %d: %s"
    val radarGpsPositionTerminalFormat: String get() = "GPS Position: %.5f°N, %.5f°W  •  Terminal: %.5f°N, %.5f°W"
    val dotReportPrecedingShiftLineFormat: String get() = "%s | In: %s | Out: %s | Duty: %s | Base: %s"
    val dotShareSubjectCanadaFormat: String get() = "NSC 160 km Short-Haul Time Record - %s"
    val dotShareSubjectUsFormat: String get() = "FMCSA 150 Air-Mile Time Record - %s"
    val dotShareChooserTitleCanada: String get() = "Share NSC Time Record"
    val dotShareChooserTitleUs: String get() = "Share DOT Time Record"
    val dvirBadgeRepairedCertified: String get() = "REPAIRED / CERTIFIED"
    val dvirCertifiedByPrefix: String get() = "Certified By:"
    val dvirMechanicNotesFormat: String get() = "Mechanic Notes: %s"
    val dvirRepairCertNoticeCanada: String get() = "Before operating a vehicle with noted defects, a mechanic or authorized carrier agent must certify that the defect has been repaired or does not affect safe operation (NSC Standard 13)."
    val dvirRepairCertNoticeUs: String get() = "Under 49 CFR § 396.11(a)(3), before requiring or permitting a driver to operate a vehicle with reported defects, the motor carrier or mechanic must certify that the defect has been repaired or that repair is unnecessary for safe operation."
    val dvirPopupSubtitleCanada: String get() = "NSC Standard 13 Daily Vehicle Inspection"
    val dvirPopupSubtitleUs: String get() = "FMCSA § 396.11 Driver Vehicle Inspection Report"
    val dvirAllItemsSatisfactoryHeader: String get() = "ALL SAFETY ITEMS SATISFACTORY"
    val dvirDefectsRecordedCountFormat: String get() = "%d DEFECT(S) RECORDED"
    val dvirCertifiedSafeUnderFormat: String get() = "Vehicle certified safe to operate under %s"
    val dvirSignCertNoticeCanada: String get() = "Pursuant to Canadian NSC Standard 13, the driver must complete a daily vehicle inspection and sign certifying the vehicle is safe to operate or defects have been noted."
    val dvirSignCertNoticeUs: String get() = "Pursuant to 49 CFR § 396.11, the driver must sign the report certifying that in their judgment the safety components are in good working order or defects have been noted."
    val dvirErrorTruckRequired: String get() = "Truck number is required. Please enter your Truck #."
    val dvirErrorTrailerRequired: String get() = "Trailer number is required. Please enter your Trailer #."
    val dvirSignatureOnFileFallback: String get() = "Driver Signature On File"
    val dvirCertifySubmitSatisfactoryButton: String get() = "Certify & Submit DVIR (Satisfactory)"
    val dvirSubmitWithDefectsButton: String get() = "Submit DVIR with Defects"
    val dvirUnitTruckFormat: String get() = "Truck #%s"
    val dvirUnitTrailerFormat: String get() = "Trailer #%s"
    val logsHeaderTitleCanada: String get() = "160 KM SHORT-HAUL TIME RECORDS"
    val logsHeaderTitleUs: String get() = "150 AIR MILE TIME RECORDS"
    val logsFilterCurrentMonthFormat: String get() = "Current: %s (%d)"
    val logsFilterPreviousMonthFormat: String get() = "Previous: %s (%d)"
    val logsFilterOlderCountFormat: String get() = "Older (%d)"
    val logsFilterOlderLabel: String get() = "Older"
    val logsStatOnDutyDays: String get() = "ON-DUTY DAYS"
    val logsStatDistance: String get() = "DISTANCE"
    val logsEmptyAll: String get() = "No duty logs recorded yet"
    val logsEmptyForMonthFormat: String get() = "No duty logs found for %s"
    val logsOlderMonthsDropdownDesc: String get() = "Older months dropdown"
    val paySummaryDaysWorkedFormat: String get() = "%d Days Worked"
    val paySummaryTotalLoadsFormat: String get() = "%d Total Loads"
    val paySummaryManualHoursFormat: String get() = "%.1f Manual Hrs"
    val paySummaryTotalHoursFormat: String get() = "%.1f Total Hrs"
    val payBreakdownDailyCalcFormat: String get() = "%d days × $%.2f: $%.2f"
    val payBreakdownLoadCalcFormat: String get() = "%d loads × $%.2f: $%.2f"
    val payBreakdownHourlyCalcFormat: String get() = "Reg: $%.2f + OT: $%.2f"
    val payMiscHolidaySummaryFormat: String get() = "Misc/Holiday: +$%.2f"
    val payEstTaxesDeductionFormat: String get() = "-$%.2f Est. Taxes"
    val payCombinedTaxRateFormat: String get() = "Combined Rate: %.2f%%"
    val payRatePerDayFormat: String get() = "$%.2f / day"
    val payRatePerLoadFormat: String get() = "$%.2f / load"
    val payDayLoadTotalFormat: String get() = "$%.2f total"
    val payLoggedShiftsThisWeekTitle: String get() = "LOGGED SHIFTS THIS WEEK"
    val payRatePerHourFormat: String get() = "$%.2f / hr"
    val payManualDayBreakdownFormat: String get() = "Reg: %.1f hrs • OT: %.1f hrs • $%.2f"
    val payLoggedShiftBreakdownFormat: String get() = "%.1f hrs (Reg: %.1f, OT: %.1f)"
    val decreaseDesc: String get() = "Decrease"
    val increaseDesc: String get() = "Increase"
    val wizardErrorDriverNameRequiredCanada: String get() = "Please enter your Driver Legal Name to comply with SOR/2005-313."
    val wizardErrorDriverNameRequiredUs: String get() = "Please enter your Driver Legal Name to comply with 49 CFR § 395.8(c)."
    val wizardErrorTerminalAddressRequired: String get() = "Please enter your Home Terminal reporting address."
    val placeholderDriverExample: String get() = "e.g. John Doe"
    val placeholderTerminalAddressCanada: String get() = "e.g. 1000 Intermodal Dr, Brampton, ON"
    val placeholderTerminalAddressUs: String get() = "e.g. 1200 Clark Ave, Detroit, MI"
    val wizardGpsFixFormat: String get() = "GPS Fix: %.5f°N, %.5f°W (%s)"
    val wizardGpsUnavailableMessage: String get() = "GPS unavailable — please enter your actual terminal address above."
    val placeholderTruckUnitExample: String get() = "e.g. Unit 408"
    val placeholderTrailerUnit: String get() = "Van 53"
    val carrierNumberShortPrefixCanadaFormat: String get() = "NSC/CVOR: %s"
    val carrierNumberShortPrefixUsFormat: String get() = "USDOT: %s"
    val placeholderCarrierName: String get() = "e.g. Acme Transport LLC"
    val placeholderCarrierNumber: String get() = "e.g. 1234567"
    val placeholderCityState: String get() = "City, State"
    val shiftInProgressOnDuty: String get() = "In Progress (On Duty)"
    val shiftEditInvalidDateTimeError: String get() = "Invalid input: Please use valid date and time formats."
    val addMissingShiftSubtitleCanada: String get() = "Backfill a completed short-haul shift timecard (SOR/2005-313 s. 77(3)):"
    val addMissingShiftSubtitleUs: String get() = "Backfill a completed short-haul shift timecard (§ 395.1(e)(1)):"
    val offDutyDayHiddenInputsNotice: String get() = "24-hour off-duty rest recorded. Equipment and odometer inputs are hidden."
    val selectStartDateDesc: String get() = "Select Start Date"
    val selectEndDateDesc: String get() = "Select End Date"
    val selectStartTimeDesc: String get() = "Select Start Time"
    val selectEndTimeDesc: String get() = "Select End Time"
    val clearTrailerDesc: String get() = "Clear trailer"
    val clearAdditionalTrailersDesc: String get() = "Clear additional trailers"
    val settingsRoadsideDescCanada: String get() = "Official tamper-evident timecard view for law enforcement and NSC / CVOR inspectors, showing today's reporting/release times, home terminal, and preceding 14 days on-duty records (SOR/2005-313 s. 77(3))."
    val settingsRoadsideDescUs: String get() = "Official tamper-evident timecard view for law enforcement and DOT officers, showing today's reporting/release times, primary terminal location, and preceding 7 days on-duty records (§ 395.1(e)(1))."
    val settingsTerminalCoordsStored: String get() = "Coordinates stored for this terminal (Geofencing active)"
    val settingsTerminalCoordsChangedPrompt: String get() = "Terminal address changed — tap lookup to grab updated coordinates"
    val settingsTzSetFormat: String get() = "Home Terminal Time Zone set to %s."
    val settingsTzReturnedAuto: String get() = "Home Terminal Time Zone returned to Automatic."
    val editCarrierDesc: String get() = "Edit Carrier"
    val deleteCarrierDesc: String get() = "Delete Carrier"
    val deleteTrailerDesc: String get() = "Delete Trailer"
    val removeActionDesc: String get() = "Remove"
    val deleteProfileDesc: String get() = "Delete Profile"
    val changeLanguageDesc: String get() = "Change Language"
    val editColorCategoryDescFormat: String get() = "Edit %s"
    val settingsDefaultTrailerFormat: String get() = "Default Trailer: %s"
    val settingsSavedTrailersCountFormat: String get() = "Saved Fleet Trailers (%d registered)"
    val notifStatusTrackingShift: String get() = "Active • Tracking On-Duty Shift"
    val notifStatusStandby: String get() = "Standby • Activates when signed in on duty"
    val notifTestAlertSentToast: String get() = "Test alert sent! Check notification drawer."
    val notifTestAlertFailedFormat: String get() = "Unable to post test notification: %s"
    val settingsBatteryOptimizedTitle: String get() = "Battery: Optimized (Samsung One UI)"
    val settingsBatteryOptimizedDesc: String get() = "Set to 'Unrestricted' so the duty timer is never killed in the background."
    val settingsBatteryUnrestrictButton: String get() = "Unrestrict"
    val settingsTapToChangeLanguage: String get() = "Tap to change language"
    val settingsJurisdictionDropdownCanada: String get() = "🇨🇦 Canada — 160 km Radius (SOR/2005-313)"
    val settingsJurisdictionDropdownUs: String get() = "🇺🇸 USA — 150 Air-Mile (49 CFR § 395.1(e)(1))"
    val settingsCycle70h8dChip: String get() = "70 Hours / 8 Days (7-day carrier)"
    val settingsCycle60h7dChip: String get() = "60 Hours / 7 Days"
    val solarBadgeCustomSolar: String get() = "Custom Solar"
    val solarDaylightActiveBanner: String get() = "DAYLIGHT ACTIVE — Light Theme Applied"
    val solarNightActiveBanner: String get() = "NIGHT ACTIVE — OLED Dark Theme Applied"
    val solarSunriseFormat: String get() = "☀️ Sunrise: %s"
    val solarSunsetFormat: String get() = "🌙 Sunset: %s"
    val solarPresetHeaderLabel: String get() = "Solar Location Preset (East to West by Time Zone):"
    val solarCustomCoordsFormat: String get() = "📍 Custom Coordinates (%.5f°N, %.5f°W)"
    val solarHomeTerminalCoordsFormat: String get() = "📍 %s (%.5f°N, %.5f°W)"
    val solarStoredTerminalSuffix: String get() = "Stored Terminal"
    val solarUseHomeTerminalCoordsFormat: String get() = "Use Home Terminal Coordinates (%.5f°N, %.5f°W)"
    val solarUsingStoredHomeTerminalNotice: String get() = "Using stored Home Terminal coordinates for Auto Theme"
    val solarCoordsDisclaimer: String get() = "NOAA solar coordinates are used strictly for sunrise/sunset theme switching and never modify your Home Terminal coordinates."
    val presetDetroitDefault: String get() = "Detroit (default)"
    val countryCanadaName: String get() = "Canada"
    val countryUsaName: String get() = "USA"
    val customDaylightPaletteName: String get() = "Custom Daylight Palette"
    val customNightPaletteName: String get() = "Custom Night Palette"
    val customizeIndividualElementsFormat: String get() = "Customize Individual UI Elements (%s):"
    val presetLightDefaultDesc: String get() = "Original factory crisp light theme with amber safety accents"
    val presetHighContrastDayDesc: String get() = "Maximum outdoor visibility with pure white background and solid black text"
    val presetHighwayCobaltDay: String get() = "Highway Cobalt Day"
    val presetHighwayCobaltDayDesc: String get() = "Clean daylight theme with vibrant royal cobalt blue accents"
    val presetInspectionEmeraldDay: String get() = "Inspection Emerald Day"
    val presetInspectionEmeraldDayDesc: String get() = "Crisp daytime theme with prominent inspection green accents"
    val presetFleetSlateDay: String get() = "Fleet Slate Day"
    val presetFleetSlateDayDesc: String get() = "Neutral daylight theme with industrial steel slate tones"
    val presetSaradominDay: String get() = "Saradomin (Divine Blue & Gold) Day"
    val presetSaradominDayDesc: String get() = "Divine royal blue with radiant holy gold accents and celestial light styling"
    val presetZamorakDay: String get() = "Zamorak (Chaos Crimson & Ash) Day"
    val presetZamorakDayDesc: String get() = "Chaotic crimson red with volcanic ash tones and fiery daytime contrast"
    val presetGuthixDay: String get() = "Guthix (Balance Emerald & Bronze) Day"
    val presetGuthixDayDesc: String get() = "Equilibrium natural emerald green paired with terrestrial bronze accents"
    val presetZarosDay: String get() = "Zaros (Ancient Shadow Purple) Day"
    val presetZarosDayDesc: String get() = "Imperial shadow purple of the Ancient pantheon on crisp daylight parchment"
    val presetBandosDay: String get() = "Bandos (War Ogre Olive & Iron) Day"
    val presetBandosDayDesc: String get() = "Brutal war ogre olive-khaki accented with forged iron trim"
    val presetArmadylDay: String get() = "Armadyl (Law Aviansie Sky Cyan) Day"
    val presetArmadylDayDesc: String get() = "Celestial law and justice aviansie sky cyan with pristine white plumage highlights"
    val presetDarkOledDefaultDesc: String get() = "Original factory OLED true black theme with amber safety accents"
    val presetHighContrastNightDesc: String get() = "Zero glare pitch black with razor-sharp white borders and luminous accents"
    val presetHighwayCobaltNight: String get() = "Highway Cobalt Night"
    val presetHighwayCobaltNightDesc: String get() = "Deep slate night theme with vivid highway cobalt accents"
    val presetInspectionEmeraldNight: String get() = "Inspection Emerald Night"
    val presetInspectionEmeraldNightDesc: String get() = "Dark neutral theme with glowing emerald compliance indicators"
    val presetSignalOrangeNight: String get() = "Signal Orange Night"
    val presetSignalOrangeNightDesc: String get() = "Heavy-duty night theme with high-visibility caution orange accents"
    val presetFleetCharcoalNight: String get() = "Fleet Charcoal Night"
    val presetFleetCharcoalNightDesc: String get() = "Balanced charcoal dark theme with steel slate accents"
    val presetSaradominNight: String get() = "Saradomin (Divine Blue & Gold) Night"
    val presetSaradominNightDesc: String get() = "Divine royal blue with radiant holy gold borders on obsidian dark card surfaces"
    val presetZamorakNight: String get() = "Zamorak (Chaos Crimson & Ash) Night"
    val presetZamorakNightDesc: String get() = "Chaotic crimson glow with volcanic ash charcoal and deep shadow background"
    val presetGuthixNight: String get() = "Guthix (Balance Emerald & Bronze) Night"
    val presetGuthixNightDesc: String get() = "Luminous emerald balance and dark bronze trim on deep nocturnal nature darks"
    val presetZarosNight: String get() = "Zaros (Ancient Shadow Purple) Night"
    val presetZarosNightDesc: String get() = "Ancient shadow empire royal purple glowing against an absolute obsidian void"
    val presetBandosNight: String get() = "Bandos (War Ogre Olive & Iron) Night"
    val presetBandosNightDesc: String get() = "Forged iron night with high-visibility battle khaki-olive indicators"
    val presetArmadylNight: String get() = "Armadyl (Law Aviansie Sky Cyan) Night"
    val presetArmadylNightDesc: String get() = "Law and sky cyan aviansie luminescence over deep twilight aeronautical darks"
    val regInfoBoxTitleCanada: String get() = "FULL CANADIAN 160 KM EXEMPTION REGULATIONS"
    val regInfoBoxBodyCanada: String get() = "• 160 km Operating Radius: Driver operates exclusively within a 160-kilometer radius of the home terminal (SOR/2005-313 s. 77(3)).\n\n• 14-Hour On-Duty Constraint: Driver does not exceed 14 hours of total on-duty time in a work shift (s. 13(2)).\n\n• 16-Hour Elapsed Window: Driving is prohibited after 16 hours have elapsed from the start of the work shift (s. 13(3)).\n\n• 8 Consecutive Hours Off-Duty: Driver takes at least 8 consecutive hours of off-duty rest prior to each work shift.\n\n• ELD Mandate Exemption: Qualified short-haul drivers operating under the 160 km exemption are legally exempt from standard ELDs and RODS logbooks."
    val regInfoBoxTitleUs: String get() = "FULL FMCSA 150 AIR-MILE EXEMPTION REGULATIONS"
    val regInfoBoxBodyUs: String get() = "• 150 Air-Mile Radius: Driver operates exclusively within a 150 nautical air-mile radius (~172.6 statute miles) of the designated normal work reporting location (49 CFR § 395.1(e)(1)).\n\n• 14 Consecutive Hour Limit: Driver returns to the normal work reporting location and is released from duty within 14 consecutive hours.\n\n• 10 Consecutive Hours Off-Duty: At least 10 consecutive hours off duty must separate each 14-hour on-duty shift.\n\n• 30-Minute Rest Break Exemption: Qualified drivers operating under § 395.1(e)(1) are completely exempt from mandatory 30-minute breaks.\n\n• ELD Mandate Exemption: Qualified short-haul drivers are legally exempt from using Electronic Logging Devices (ELDs) and standard RODS logbook grids."
    val manualHoursDayWorkedBadge: String get() = "hrs"

    // DVIR Warnings Setting & Trailer Badge States
    val dvirWarningsEnabledTitle: String get() = "Daily DVIR Missing Warnings"
    val dvirWarningsEnabledSubtitle: String get() = "Show red banner when shift pre-trip DVIR is missing and color trailer chips red/green. (Default: Off)"
    val dvirTrailerNeutralBadge: String get() = "Trailer"

    // Geofencing & 8-in-30 Days Exemption
    val geofencingEnabledTitle: String get() = "Geofencing & 8-in-30 Short-Haul Radius"
    val geofencingEnabledSubtitle: String get() = "Monitor 172.6 statutory mile (160 km) short-haul perimeter with battery-conserving adaptive GPS pings while on duty. (Default: Off)"
    val geofencingPrivacyDialogTitle: String get() = "Enable Short-Haul Geofencing"
    val geofencingPrivacyDialogMessage: String get() = "GPS is ONLY active while you are ON DUTY and while this feature is turned on.\n\n• Adaptive Pings: GPS checks your position periodically (50-60 min in terminal hub, 15-25 min on highway corridor, 3-5 min near the boundary) to maximize battery life.\n• Exemption Tracking: Automatically checks 172.6 statutory miles (or 160 km in Canada) and tracks the 49 CFR § 395.8(a)(1)(iii)(A)(1) 8-times-in-30-days exemption limit.\n• Background GPS: Requires background location permission to monitor perimeter boundaries while the screen is off or another app is open."
    val geofencingPrivacyConfirm: String get() = "Accept & Grant Permissions"
    val geofencingPrivacyCancel: String get() = "Keep Disabled"
    val geofenceLayersConfigTitle: String get() = "Geofence Layers & Ping Cadence"
    val geofencePingIntervalHub: String get() = "Layer 1 (Terminal Hub) Ping Interval"
    val geofencePingIntervalCorridor: String get() = "Layer 2 (Safe Corridor) Ping Interval"
    val geofencePingIntervalBuffer: String get() = "Layer 3 (Warning Buffer) Ping Interval"
    val geofencePingIntervalExceeded: String get() = "Layer 4 (Boundary Exceeded) Ping Interval"
    val geofenceNotifyBufferTitle: String get() = "Warning Buffer Notifications"
    val geofenceNotifyBufferSubtitle: String get() = "Notify when entering outer warning buffer"
    val geofenceNotifyExceededTitle: String get() = "Boundary Exceeded Notifications"
    val geofenceNotifyExceededSubtitle: String get() = "Notify when traveling past statutory radius"

    // Geofencing Radar Card
    val radarCardTitle: String get() = "150 Air-Mile Zone Monitor"
    val radarPingButton: String get() = "Ping GPS Now"
    val radarPingingText: String get() = "Acquiring GPS..."
    val radarDistanceLabel: String get() = "Distance from Yard:"
    val radarBoundaryLabel: String get() = "Air-Mile Limit:"
    val radarLayer1Title: String get() = "Layer 1: Terminal Hub (0-5 mi • 55m pings)"
    val radarLayer2Title: String get() = "Layer 2: Safe Corridor (5-140 mi • 20m pings)"
    val radarLayer3Title: String get() = "Layer 3: Warning Buffer (140-172.6 mi • 4m pings)"
    val radarLayer4Title: String get() = "Layer 4: Boundary Exceeded (>172.6 mi • 45m pings)"
    val atTerminalTestLabel: String get() = "At Terminal (Test)"
    val restPeriodIncomplete: String get() = "REST PERIOD INCOMPLETE"
    val restRequiredBeforeNextShift: String get() = "%dh rest required before next shift"
    val restTimeLeft: String get() = "%s left"

    // 8-in-30 Days & 16-Hour Exemption Tracking
    val exemption8in30Title: String get() = "8-in-30 Day Paper Log Rule"
    val exemption8in30Status: String get() = "%d of 8 short-haul log exemptions used in last 30 days"
    val exemption8in30Safe: String get() = "Short-haul exemption compliant (49 CFR § 395.8)"
    val exemption8in30Warning: String get() = "Approaching 8 days past 150 miles (ELD required if over 8 days in 30)"
    val exemption16hTitle: String get() = "16-Hour Short-Haul Exemption (49 CFR § 395.1(o))"
    val exemption16hEligible: String get() = "ELIGIBLE: Shift timer extended to 16 hours (0 days past 14h in last 5 duty days)"
    val exemption16hIneligible: String get() = "INELIGIBLE: %d day(s) exceeded 14h in last 5 duty days (standard 14h limit active)"

    // Audit & Export Language
    val auditExportLanguageLabel: String get() = "Official Audit & Export Language"
    val auditExportLanguageNotice: String get() = "Defaulted to English for official DOT / CVOR audits. Select French (Canada) or other language if required."
    val pdfReportLanguageLabel: String get() = "PDF REPORT LANGUAGE"
    val pdfLanguageEnglish: String get() = "English \uD83C\uDDFA\uD83C\uDDF8"
    val pdfLanguageFrench: String get() = "Français \uD83C\uDDE8\uD83C\uDDE6"
    val pdfLanguageMore: String get() = "More..."
    val terminalLatLabel: String get() = "Terminal Lat (°N)"
    val terminalLngLabel: String get() = "Terminal Lng (°W)"
    val lookupTerminalGeofenceCoords: String get() = "LOOKUP TERMINAL GEOFENCE COORDINATES"
    val noaaLatLabel: String get() = "NOAA Lat (°N)"
    val noaaLngLabel: String get() = "NOAA Lng (°W)"
    val selectedSolarPresetHub: String get() = "Selected Solar Preset Hub"
    val offDutyDayLabel: String get() = "Off-Duty Day"
    val offDutyDayDescription: String get() = "No truck, trailer, or odometer required"

    // Audited Missing UI Labels
    val driverNamePrompt: String get() = "Driver Legal Name:"
    val reportingTimePrompt: String get() = "Reporting Time (Sign In):"
    val releaseTimePrompt: String get() = "Release Time (Sign Out):"
    val totalOnDutyTimePrompt: String get() = "Total On-Duty Time:"
    val compliantBadge: String get() = "COMPLIANT"
    val startingOdometerField: String get() = "Starting Odometer"
    val endingOdometerField: String get() = "Ending Odometer"
    val shiftNotesRouteSummaryField: String get() = "Shift Notes / Route Summary (Optional)"
    val shiftDateField: String get() = "Shift Date (YYYY-MM-DD)"
    val startTimeField: String get() = "Start Time (HH:mm)"
    val endTimeField: String get() = "End Time (HH:mm)"
    val hoursField: String get() = "Hours"
    val minutesField: String get() = "Minutes"
    val saveChangesButton: String get() = "Save Changes"
    val deleteRecordButton: String get() = "Delete Record"
    val addShiftRecordButton: String get() = "Add Shift Record"
    val colorWheelOriginal: String get() = "ORIGINAL"
    val colorWheelNewColor: String get() = "NEW COLOR"
    val colorWheelHexLabel: String get() = "Hexadecimal Color Code"
    val colorWheelRgbFormat: String get() = "Standard RGB format (e.g. #F59E0B)"
    val colorWheelApply: String get() = "Apply Color"
    val dvirStep1OptionsVehicle: String get() = "STEP 1: INSPECTION OPTIONS & VEHICLE"
    val dvirCertifiesBothTractorTrailer: String get() = "Certifies both tractor and trailer safety checklists simultaneously."
    val dvirDefectsPrefix: String get() = "Defects:"
    val dvirNotesPrefix: String get() = "Notes:"
    val dvirReportsCount: String get() = "%d Reports"

    // Offline Features Module Strings
    val appFeaturesTitle: String get() = "App Features & Offline Guarantee"
    val appFeaturesSubtitle: String get() = "Zero Cloud Tracking • 100% On-Device Sovereignty"
    val offlineCapabilityTitle: String get() = "100% OFFLINE & ZERO-TRACKING PRIVACY"
    val offlineCapabilitySubtitle: String get() = "Complete data sovereignty • Remote cab reliability"
    val offlineCapabilityIntro: String get() = "This application is engineered for strict driver privacy and uninterrupted operation without cellular reception. Tap any feature below to inspect technical details."
    val expandAll: String get() = "Expand All"
    val collapseAll: String get() = "Collapse All"
    val gotItLetsDrive: String get() = "Got It — Let's Drive"

    // 14 Offline Features Item Strings
    val featRoomTitle: String get() = "Room SQLite Database"
    val featRoomSummary: String get() = "All shift records, 14-hour timers, and driver profiles stored 100% on-device."
    val featRoomDetails: String get() = "Your data lives exclusively in an encrypted, structured Room SQLite database inside application private sandbox storage. No cloud database, no sync accounts, and zero remote servers are ever queried."
    val featRoomBadge: String get() = "Private Storage"

    val featMultiProfileTitle: String get() = "Multiple Driver Profiles"
    val featMultiProfileSummary: String get() = "Cab tablet sharing with isolated timecards, DVIRs, fuel, and pay records."
    val featMultiProfileDetails: String get() = "Allows multiple drivers to safely share a single company cab tablet. Each driver has dedicated, partitioned records and timecards. Drivers cannot view or alter another driver's HOS history without switching profiles."
    val featMultiProfileBadge: String get() = "Cab Sharing"

    val featPinTitle: String get() = "Driver PIN Protection & Merge"
    val featPinSummary: String get() = "4-digit security code locking and duplicate profile recovery."
    val featPinDetails: String get() = "Optional 4-digit PIN verification secures each profile against accidental access. If a driver creates a duplicate profile or forgets their PIN then remembers, the built-in profile merge engine safely reconciles records with an automated pre-merge backup."
    val featPinBadge: String get() = "PIN Security"

    val featSharedFleetTitle: String get() = "Shared Fleet Synchronization"
    val featSharedFleetSummary: String get() = "Live local sync for motor carriers, trailers, and base terminal coordinates."
    val featSharedFleetDetails: String get() = "When enabled, changes to authorized carrier USDOT/NSC numbers, saved trailer inventories, and home terminal coordinates automatically synchronize across all on-device profiles while keeping individual duty records strictly isolated."
    val featSharedFleetBadge: String get() = "Fleet Sync"

    val featGeofencingTitle: String get() = "Distance Compliance Geofencing"
    val featGeofencingSummary: String get() = "Precision local 150 air-mile (172.6 mi / 160 km) perimeter monitoring."
    val featGeofencingDetails: String get() = "Calculates exact geodesic distance from your home terminal reporting address using on-device GPS without uploading coordinates to any server. Displays live boundary layer alerts. Duty status is NEVER automatically altered—sign-in and sign-out remain strictly manual driver actions."
    val featGeofencingBadge: String get() = "FMCSA § 395.1(e)"

    val featHosTimerTitle: String get() = "HOS 14-Hour Shift & 16-Hour Exemption"
    val featHosTimerSummary: String get() = "Short-haul duty countdowns and 8-in-30 days rolling exemption tracker."
    val featHosTimerDetails: String get() = "Automated real-time calculation of daily 14-hour consecutive on-duty windows, Canadian 16-hour elapsed windows (SOR/2005-313), 16-hour non-CDL exemption eligibility (49 CFR § 395.1(o)), and 8-in-30 days logbook threshold tracking."
    val featHosTimerBadge: String get() = "14h Window"

    val featPdfTitle: String get() = "Official DOT & NSC PDF Reports"
    val featPdfSummary: String get() = "FMCSA and Canadian compliance reports generated offline via Android print spooler."
    val featPdfDetails: String get() = "Vector-drawn, audit-ready daily and master timecard PDFs with statutory regulatory citations, driver signatures, odometer readings, and DVIR inspection summaries rendered entirely on-device without internet access."
    val featPdfBadge: String get() = "Audit-Ready PDF"

    val featDvirTitle: String get() = "DVIR Vehicle Safety Inspections"
    val featDvirSummary: String get() = "Pre-trip and post-trip safety checklists saved locally."
    val featDvirDetails: String get() = "Comprehensive multi-point vehicle safety checklist adhering to FMCSA § 396.11 and Canadian NSC Standard 13, complete with defect tracking, corrective repair logging, and electronic driver signatures."
    val featDvirBadge: String get() = "FMCSA § 396.11"

    val featFuelTitle: String get() = "Vehicle Fuel & Mileage Tracker"
    val featFuelSummary: String get() = "Local fuel receipts, automated MPG / L/100km economy, and CSV/PDF export."
    val featFuelDetails: String get() = "Log fill-ups with station name, gallons/liters, price per unit, and odometer readings. Automatically computes rolling fuel economy, cost per mile, and generates consolidated IFTA-friendly fuel audit reports."
    val featFuelBadge: String get() = "MPG & L/100km"

    val featPaydayTitle: String get() = "Driver Payday & Overtime Engine"
    val featPaydaySummary: String get() = "Weekly and daily overtime gross earnings computed locally on device."
    val featPaydayDetails: String get() = "Configurable pay periods, hourly/daily/per-load pay rates, statutory weekly 40-hour overtime thresholds (1.5x multiplier), daily overtime rules, and optional estimated net pay tax calculators."
    val featPaydayBadge: String get() = "Payroll Engine"

    val featNotificationsTitle: String get() = "Periodic Duty Notifications & Alerts"
    val featNotificationsSummary: String get() = "Status bar ticker updating live on-duty elapsed time and 14h alerts."
    val featNotificationsDetails: String get() = "Ongoing status bar notification updates periodically with on-duty hours, assigned truck unit, terminal distance, and countdown to 14-hour limit. Triggers compliance alerts at 2 hours and 30 minutes before expiration."
    val featNotificationsBadge: String get() = "Live Ticker"

    val featBackupsTitle: String get() = "Selective Local Backups & Auto-Backup"
    val featBackupsSummary: String get() = "Encrypted .bak archives and scheduled exports to device or SD card storage."
    val featBackupsDetails: String get() = "Export or restore all shifts, DVIRs, fuel records, and settings via self-contained .bak archives. Supports selective multi-driver backups and automatic scheduled weekly or monthly exports to user-selected folders."
    val featBackupsBadge: String get() = "Data Sovereignty"

    val featSolarTitle: String get() = "Solar Astronomy Engine"
    val featSolarSummary: String get() = "Astronomical sunrise and sunset calculations run entirely on-device."
    val featSolarDetails: String get() = "High-precision solar position calculations using local NOAA mathematical algorithms to determine dusk, dawn, and daylight hours based on your terminal coordinates without network API calls."
    val featSolarBadge: String get() = "NOAA Algorithm"

    val featZeroTrackingTitle: String get() = "Zero-Tracking Privacy Guarantee"
    val featZeroTrackingSummary: String get() = "Zero analytics, zero tracking SDKs, zero cloud telemetry."
    val featZeroTrackingDetails: String get() = "1337 Air Mile contains zero third-party advertising trackers, no user analytics libraries, and no telemetry SDKs. Your identity, routes, and logs never leave this tablet."
    val featZeroTrackingBadge: String get() = "100% Private"

    // First Launch Setup Wizard Strings
    val wizardWelcomeTitle: String get() = "Welcome to 1337 Air Mile"
    val wizardCabSetupTitle: String get() = "Cab Setup Wizard (%d/%d)"
    val wizardOptInPrompt: String get() = "Would you like to walk through quick setup prompts now?"
    val wizardOptInDesc: String get() = "We will configure your required driver and terminal information, select your motor carrier, and walk through optional features (notifications, multiple drivers, fuel/pay, distance alerts, and backups)."
    val wizardOptInTimeEstimate: String get() = "Takes about 1 minute. All choices can be adjusted at any time in Settings."
    val wizardStartButton: String get() = "Yes, Start Setup"
    val wizardSkipButton: String get() = "Skip for Now"
    val wizardNextButton: String get() = "Next"
    val wizardBackButton: String get() = "Back"
    val wizardFinishButton: String get() = "Save & Finish"
    val wizardFinishEarlyButton: String get() = "Finish Early"
    val wizardStep1Title: String get() = "Driver Identity & Terminal"
    val wizardStep1Desc: String get() = "Mandatory information required on all FMCSA / Canadian short-haul timecards."
    val wizardStep2Title: String get() = "Motor Carrier Selection"
    val wizardStep2Desc: String get() = "Select your authorized motor carrier or add a new carrier to this cab's roster."
    val wizardStep3Title: String get() = "Notifications & 14-Hour Alerts"
    val wizardStep3Desc: String get() = "Stay aware of remaining shift duty time with status bar updates."
    val wizardStep4Title: String get() = "Multi-Driver Tablet Setup"
    val wizardStep4Desc: String get() = "Configure shared tablet isolation or single driver mode."
    val wizardStep5Title: String get() = "Pay & Fuel Tracking"
    val wizardStep5Desc: String get() = "Optional tracking modules for driver payroll and vehicle fuel economy."
    val wizardStep6Title: String get() = "Distance Compliance Geofencing"
    val wizardStep6Desc: String get() = "Automated 150 air-mile (160 km) radius perimeter compliance."
    val wizardStep7Title: String get() = "Automatic Local Backups"
    val wizardStep7Desc: String get() = "Scheduled safety archives to tablet or SD card storage."
    val wizardDriverNameRequired: String get() = "Driver Full Legal Name *"
    val wizardTerminalAddressRequired: String get() = "Home Terminal Reporting Address *"
    val wizardDefaultTruckOptional: String get() = "Default Truck Number (Optional)"
    val wizardDefaultTrailerOptional: String get() = "Default Trailer Number (Optional)"
    val wizardSelectCarrierLabel: String get() = "Select Assigned Motor Carrier"
    val wizardAddCarrierButton: String get() = "Add New Motor Carrier"
    val wizardUseExistingCarrierButton: String get() = "Choose Existing Carrier"
    val wizardCarrierNameRequired: String get() = "Carrier Name *"
    val wizardCarrierNumberRequired: String get() = "USDOT or NSC # *"
    val wizardCarrierBaseOptional: String get() = "Base Terminal (Optional)"
    val wizardSaveCarrierButton: String get() = "Add Carrier to Cab Roster"
    val wizardNotificationTickerTitle: String get() = "Enable Status Bar Live Duty Ticker"
    val wizardNotificationTickerSubtitle: String get() = "Updates periodically on-duty hours, assigned truck, and 14h limit"
    val wizardGrantNotificationButton: String get() = "Grant Notification Permission"
    val wizardNotificationsGranted: String get() = "Notification Permission Granted"
    val wizardMultiDriverTitle: String get() = "Multi-Driver Shared Cab Mode"
    val wizardMultiDriverSubtitle: String get() = "Isolated timecards, fuel, and DVIRs for multiple drivers on this tablet"
    val wizardSharedFleetTitle: String get() = "Shared Fleet Synchronization"
    val wizardSharedFleetSubtitle: String get() = "Keep carrier roster and trailers synchronized across all drivers"
    val wizardPayEngineTitle: String get() = "Pay & Overtime Engine"
    val wizardPayEngineSubtitle: String get() = "Gross earnings and overtime calculations (Off by default)"
    val wizardFuelTrackerTitle: String get() = "Vehicle Fuel & Mileage Tracker"
    val wizardFuelTrackerSubtitle: String get() = "Log fill-ups and compute MPG / L/100km (Off by default)"
    val wizardGeofencingGpsTitle: String get() = "Distance Compliance Geofencing"
    val wizardGeofencingGpsSubtitle: String get() = "Geofencing strictly monitors statutory perimeter. Never changes duty status automatically."
    val wizardGrantGpsButton: String get() = "Request GPS Permission"
    val wizardBackgroundGpsRationaleTitle: String get() = "Background GPS Required"
    val wizardBackgroundGpsRationaleMessage: String get() = "To monitor the 150 air-mile (172.6 mi / 160 km) statutory boundary while on duty when navigation maps are open or screen is locked, select 'Allow all the time'. Reminder: Geofencing strictly calculates distance from your home terminal and will NEVER automatically alter duty status."
    val wizardAllowAllTheTime: String get() = "Allow All the Time"
    val wizardForegroundOnly: String get() = "Foreground Only"
    val wizardScheduledBackupFolderTitle: String get() = "Select Backup Folder on Tablet / SD Card"
    val wizardChooseFolderButton: String get() = "Choose Backup Folder"
    val wizardBackupFrequencyLabel: String get() = "Backup Frequency"

    // Multi-Driver Profile Switcher Strings
    val profileSwitcherStartupTitle: String get() = "Who is driving this shift?"
    val profileSwitcherSettingsTitle: String get() = "Switch Driver Profile"
    val profileSwitcherStartupSubtitle: String get() = "Select your profile to begin"
    val profileSwitcherSettingsSubtitle: String get() = "Shared Tablet • Isolated HOS Logs"
    val profileSwitcherActiveChip: String get() = "Active"
    val profileSwitcherAddProfile: String get() = "Add Profile"
    val profileSwitcherMerge: String get() = "Merge"
    val profileNewDialogTitle: String get() = "New Driver Profile"
    val profileDriverNameLabel: String get() = "Driver Full Legal Name"
    val profileTruckOptionalLabel: String get() = "Default Truck # (Optional)"
    val profilePinOptionalLabel: String get() = "4-Digit PIN (Optional)"
    val profilePinLeaveBlank: String get() = "Leave blank for no PIN"
    val profileCreateButton: String get() = "Create Profile"
    val profileEnterPinForTitle: String get() = "Enter PIN for %s"
    val profileProtectedSubtitle: String get() = "Protected Profile"
    val profileSwitchDriverButton: String get() = "Switch Driver"

    // Profile Merge & Import Strings
    val mergeProfilesTitle: String get() = "Merge Driver Profiles"
    val mergeProfilesSubtitle: String get() = "Consolidate duplicate records into one profile"
    val mergeProfilesWarning: String get() = "All shifts, DVIRs, fuel entries, and pay logs from the source profile will be re-assigned into the destination profile. A safety backup is saved automatically before merging."
    val mergeConfirmButton: String get() = "Confirm & Merge"
    val mergeInProgress: String get() = "Merging..."
    val importBackupTitle: String get() = "Import Driver Backup"
    val importBackupSubtitle: String get() = "Choose import destination"
    val importStartButton: String get() = "Start Import"
    val importRestoreSettingsLabel: String get() = "Restore driver settings & preferences"

    // Log History & Summary Strings
    val addMissingShiftButton: String get() = "Add Missing / Past Shift Log"
    val activeReportRange: String get() = "ACTIVE REPORT RANGE"
    val exportRangeToPdf: String get() = "EXPORT RANGE TO PDF"
    val shiftsCountFormat: String get() = "%d Shifts"
    val totalDistance: String get() = "Total Distance"
    val exemptionStatus: String get() = "Exemption Status"

    // UI Dialogs & Flow Strings
    val dvirPassAllButton: String get() = "Pass All Items"
    val dvirSignatureNameRequired: String get() = "Driver Legal Signature Name *"
    val dvirAutofill: String get() = "Auto-fill"
    val dvirProceedSignoff: String get() = "Proceed to Sign-off"
    val carrierLabel: String get() = "Carrier"
    val applyRange: String get() = "Apply Range"
    val copySummary: String get() = "Copy Summary"
    val customReportRange: String get() = "Custom Report Range"
    val precedingRestPeriodPrompt: String get() = "Preceding Rest Period:"
    val distanceTraveledPrompt: String get() = "Distance Traveled:"
    val deleteProfileTitle: String get() = "Delete Driver Profile"

    // 16-Hour Shift Availability Status (Dashboard)
    val shift16hAvailableTitle: String get() = "✓ 16-Hour Shift Available"
    val shift16hUnavailableTitle: String get() = "✗ 16-Hour Shift Unavailable"
    val shift16hAvailableDescUs: String get() = "49 CFR § 395.1(o) — Eligible for 16h duty window (1× per 7 days)"
    val shift16hUnavailableDescUs: String get() = "49 CFR § 395.1(o) — Used in last 7 days or terminal return required"
    val shift16hAvailableDescCanada: String get() = "SOR/2005-313 — 16h work-shift window eligible (14h max net on-duty)"
    val shift16hUnavailableDescCanada: String get() = "SOR/2005-313 — Daily 14h on-duty or 70h/7d cycle limit reached"
    val shift16hBadgeYes: String get() = "✓ YES"
    val shift16hBadgeNo: String get() = "✗ NO"

    // Weekly Cycle & 34h/36h Reset (Dashboard)
    val dutyHours7DayLabel: String get() = "7-Day Duty Hours:"
    val dutyHours14DayLabel: String get() = "14-Day Duty Hours:"
    val cycleLimitPrefixFormat: String get() = "Cycle Limit (%s):"
    val cycleResetAppliedFormat: String get() = "%dH RESET APPLIED"
    val cycleUsedFormat: String get() = "Used: %s / %dh"
    val cycleRemainingFormat: String get() = "Remaining: %s"

    // Intra-Shift Off-Duty Breaks & Max Break Limit (Dashboard)
    val breakInProgressTitle: String get() = "OFF-DUTY BREAK IN PROGRESS"
    val intraShiftBreaksTitle: String get() = "INTRA-SHIFT OFF-DUTY BREAKS"
    val breakCardSubtitleUs: String get() = "Deducts meal/rest breaks from net On-Duty cycle hours (14h window continues)"
    val breakCardSubtitleCanada: String get() = "Pauses 14h Net On-Duty clock within your 16h work-shift window (SOR/2005-313)"
    val breakDurationMaxFormat: String get() = "%s / %s max"
    val breakMaxLimitInfoUsFormat: String get() = "Max Break: %s (<%dh consecutive off-duty triggers shift reset)"
    val breakMaxLimitInfoCanadaFormat: String get() = "Max Break: %s (<%dh rest reset • 2h max extends 14h→16h window)"
    val breakTimeLeftFormat: String get() = "%dh %dm left"
    val resumeOnDutyButton: String get() = "Resume On-Duty"
    val startOffDutyBreakButton: String get() = "Start Off-Duty Break"

    // Pre-Login Incomplete 10-Hour Break Warning Dialog (Dashboard)
    val incompleteRestDialogTitleFormat: String get() = "%d-Hour Break Not Completed"
    val incompleteRestElapsedFormat: String get() = "Off-Duty Rest Elapsed: %s"
    val incompleteRestRemainingFormat: String get() = "Remaining Rest Needed: %s (of mandatory %dh break)"
    val lastShiftSummaryTitle: String get() = "Last Shift Summary"
    val lastShiftStartedSignedOutFormat: String get() = "Started: %s  •  Signed Out: %s"
    val lastShiftRemaining14hFormat: String get() = "14-Hour Countdown Remaining: %s"
    val incompleteRestPromptFormat: String get() = "Because you have not completed a full %d-hour off-duty break, would you like to continue your last on-duty shift with the same 14-hour countdown (logging the time since %s as an off-duty break), or proceed with starting a new shift anyway?"
    val continueLastShiftButton: String get() = "Continue Last Shift (Keep 14h Countdown)"
    val proceedNewShiftAnywayButton: String get() = "Proceed with New Shift Anyway"
    val cancelStayOffDutyButton: String get() = "Cancel / Stay Off-Duty"

    // Off-Duty Rest Compliance Card (Dashboard)
    val restCardHeaderFormat: String get() = "%d-HOUR OFF-DUTY REST"
    val restInProgressBadge: String get() = "REST IN PROGRESS"
    val restCompliantDescFormat: String get() = "You have satisfied the mandatory %d consecutive hours off duty required by %s before starting your next shift."
    val restInProgressDescFormat: String get() = "Mandatory %d consecutive hours of rest must elapse between short-haul duty windows (%s)."

    // Countdown Timer Card
    val shiftWindow14hTitle: String get() = "14-HOUR SHIFT WINDOW"
    val shiftWindow16hTitle: String get() = "16-HOUR SHIFT WINDOW"
    val shiftWindowCanadaTitle: String get() = "14H ON-DUTY / 16H SHIFT WINDOW"
    val timeRemainingBeforeRelease: String get() = "Time Remaining Before Release Required"
    val maxOnDutyRemainingCanada: String get() = "14-Hour Max On-Duty Remaining"
    val exceeded14hConsecutive: String get() = "EXCEEDED MAXIMUM 14 CONSECUTIVE HOURS"
    val exceeded14hOnDutyCanada: String get() = "EXCEEDED MAXIMUM 14 ON-DUTY HOURS"
    val status16hExempt: String get() = "16H EXEMPT"
    val status16hExemptionUsed: String get() = "COMPLIANT (16H EXEMPTION USED)"
    val note16hExemptionApplied: String get() = "16-Hour Short-Haul Exemption Applied (§ 395.1(o) / SOR/2005-313)"
    val summary16hExemptionCountFormat: String get() = "%d shift(s) utilized 16-Hour Exemption (Compliant)"
    val elapsedWindow16hPrefix: String get() = "16-Hr Elapsed Window: "
    val ok: String get() = "OK"
    val startDateField: String get() = "Start Date (YYYY-MM-DD)"
    val endDateField: String get() = "End Date (YYYY-MM-DD)"
    val filterByDateRange: String get() = "Filter By Date Range"
    val selectMonth: String get() = "Select Month"
    val customDateRange: String get() = "Custom Date Range"
    val reportDateRange: String get() = "Report Date Range"
    val editDates: String get() = "Edit Dates"
    val carrierNameHeader: String get() = "Carrier Name:"
    val offDutyBreaksHeader: String get() = "Off-Duty Meal/Rest Breaks:"
    val defectsDescription: String get() = "Defects Description"
    val saveTrailerDvir: String get() = "Save Trailer DVIR"
    val selectPayMethod: String get() = "Select Pay Method"
    val hourlyPayTitle: String get() = "Hourly Pay"
    val hourlyPayDesc: String get() = "Calculated from shift hours with daily & weekly overtime"
    val dailyPayTitle: String get() = "Daily Pay"
    val dailyPayDesc: String get() = "Fixed day rate × days worked checkmarks per week"
    val perLoadPayTitle: String get() = "Per Load Pay"
    val perLoadPayDesc: String get() = "Rate per load × tally counts for each day"
    val dailyPayRateLabel: String get() = "Daily Pay Rate ($/day)"
    val perLoadRateLabel: String get() = "Per Load Rate ($/load)"
    val reasonOrNameLabel: String get() = "Name / Reason"
    val amountDollarsLabel: String get() = "Amount ($)"
    val loadCounterModuleTitle: String get() = "Load Counter Module"
    val loadCounterModuleSubtitle: String get() = "Track loads on dashboard and append to shift notes (default: Off)"
    val fleetTrailersDropdownLabel: String get() = "Fleet Trailers Dropdown"
    val themePresetCollectionLabel: String get() = "Theme Preset Collection"
    val allRecordsLabel: String get() = "All Records"
    val audit6MonthsLabel: String get() = "Current + 6 Mo (Audit)"
    val continueToPermissionButton: String get() = "Continue to Permission"
    val backgroundGpsRequiredTitle: String get() = "Background GPS Required"
    val allowAllTheTimeButton: String get() = "Allow All the Time"
    val skipBackgroundButton: String get() = "Skip Background"
    val profileNameForImportedData: String get() = "Profile Name for Imported Data"
    val hexColorError: String get() = "Enter 6 hex characters (e.g. F59E0B)"
    val rgbFormatHint: String get() = "Standard RGB format (e.g. #F59E0B)"
    val enterSourceDriverPin: String get() = "Enter Source Driver PIN"
    val enterDestinationDriverPin: String get() = "Enter Destination Driver PIN"
    val fourDigitPinPlaceholder: String get() = "4-digit PIN"
    val quickAdd: String get() = "Quick Add:"
    val enterButton: String get() = "Enter"
    val addDriverTitle: String get() = "Add Driver"
    val switchDriverTitle: String get() = "Switch Driver"
    val jurisdictionUsaTitle: String get() = "🇺🇸 USA — 150 Air-Mile Exemption"
    val jurisdictionUsaDesc: String get() = "14h shift limit • 10h rest • 7-day history • Miles"
    val jurisdictionCanadaTitle: String get() = "🇨🇦 Canada — 160 km Exemption (NSC 9)"
    val jurisdictionCanadaDesc: String get() = "14h duty / 16h window • 8h rest • 14-day history • Kilometers"
    val designatedHomeTerminal: String get() = "Home Terminal / Yard"
    val wizardJurisdictionUsaTitle: String get() = "🇺🇸 USA (FMCSA)"
    val wizardJurisdictionUsaDesc: String get() = "150 Air-Mile • 14h Shift • 10h Rest"
    val wizardJurisdictionCanadaTitle: String get() = "🇨🇦 Canada (NSC)"
    val wizardJurisdictionCanadaDesc: String get() = "160 km • 16h Window • 8h Rest"
    val reportedOnDutyLabel: String get() = "Reported On Duty"
    val elapsedOnDutyLabel: String get() = "Total Elapsed"

    // SignInDialog & SignOutDialog
    val reportingTimeHeaderFormat: String get() = "Reporting Time: %s"
    val restMetBannerFormat: String get() = "%d-Hour Off-Duty Rest Met"
    val restCautionBannerFormat: String get() = "%d-Hour Off-Duty Caution"
    val restElapsedBannerDescFormat: String get() = "Elapsed rest: %s. Mandatory %d consecutive hours required between shifts."
    val saveTrailerToListLabel: String get() = "Save trailer to list"
    val certify150AirMileUs: String get() = "I certify I will operate within 150 air miles of this primary terminal location and be released from work within 14 consecutive hours (49 CFR § 395.1(e)(1))."
    val certify160KmCanada: String get() = "I certify I will operate within 160 km radius of this home terminal and be released within 16 elapsed hours (SOR/2005-313 s. 77(3) & NSC Standard 9)."
    val reportForDutyButton: String get() = "Report for Duty (On Duty)"
    val releaseTimeHeaderFormat: String get() = "Release Time: %s"
    val completeShiftSignOutButton: String get() = "Release From Duty (Off Duty)"

    // Settings Time Zone & Offline GPS
    val useCurrentGpsOfflineButton: String get() = "Use Current GPS (Offline)"
    val homeTerminalTimeZoneTitle: String get() = "Home Terminal Time Zone"
    val timeZoneAutoDetectedFormat: String get() = "Auto-Detected from Address: %s"
    val timeZoneLockedFormat: String get() = "Locked: %s"
    val timeZoneDeviceFallbackFormat: String get() = "Device Fallback (%s)"
    val timeZonePreventsMidnightShiftDesc: String get() = "Prevents midnight log shifts when crossing time zones within 150 air-miles."
    val applyZoneButton: String get() = "Apply Zone"
    val lockZoneButton: String get() = "Lock Zone"
    val lockedZoneButton: String get() = "Locked"

    // Roadside Inspection & DVIR Defect Repair
    val officerLockActiveBadge: String get() = "OFFICER LOCK ACTIVE"
    val unlockDriverModeTitle: String get() = "Unlock Driver Mode"
    val unlockDriverModePinSubtitle: String get() = "Enter your 4-digit Driver PIN to exit Roadside Inspection Mode."
    val exitInspectionConfirmTitle: String get() = "Exit Officer Inspection Mode?"
    val exitInspectionConfirmPrompt: String get() = "Roadside Inspection Mode locks personal tabs (Payday, Fuel, Settings, and 6-Month Archives). Confirm only when the inspection is complete and the device is returned to the driver."
    val unlockDriverViewButton: String get() = "Unlock Driver View"
    val stayInInspectionModeButton: String get() = "Stay in Inspection Mode"
    val dvirCertifyRepairUsButton: String get() = "Certify Defect Repaired (§ 396.11)"
    val dvirCertifyRepairCanadaButton: String get() = "Certify Defect Repaired (NSC 13)"
    val dvirCertifyRepairShortButton: String get() = "Certify Defect Repaired"
    val dvirRepairDialogTitleUs: String get() = "Defect Repair Certification (§ 396.11)"
    val dvirRepairDialogTitleCanada: String get() = "Defect Repair Sign-Off (NSC 13)"
    val dvirDefectsRepairedChoice: String get() = "Defects Repaired"
    val dvirSafeWithoutRepairChoice: String get() = "Safe Without Repair"
    val dvirMechanicSignatureLabel: String get() = "Mechanic / Certifying Signature *"
    val dvirRepairNotesLabel: String get() = "Repair / Work Order Notes (Optional)"
    val dvirCertifyAndSignButton: String get() = "Certify & Sign"

    // Standalone & Multi-Profile Granular PIN Protection
    val pinSecurityTitle: String get() = "Driver PIN & Privacy Lock"
    val pinConfiguredStatus: String get() = "Active 4-digit PIN configured"
    val pinNotSetStatus: String get() = "No PIN set (optional privacy & officer lock)"
    val setPinButton: String get() = "Set PIN"
    val changePinButton: String get() = "Change PIN"
    val clearPinButton: String get() = "Clear PIN"
    val verifyCurrentPinTitle: String get() = "Verify Current PIN"
    val verifyCurrentPinSubtitle: String get() = "Enter your current 4-digit PIN to continue"
    val pinScopeSectionTitle: String get() = "Require 4-Digit PIN For:"
    val pinScopeEnableAll3Label: String get() = "Enable All 3 Protections"
    val pinScopeEnableAll3Desc: String get() = "Lock app startup, DOT inspection mode exit, and payroll tab"
    val pinScopeAppLaunchLabel: String get() = "Opening the App"
    val pinScopeAppLaunchDesc: String get() = "Require 4-digit PIN whenever opening the app"
    val pinScopeInspectionLabel: String get() = "DOT Inspection Mode (Officer Lock)"
    val pinScopeInspectionDesc: String get() = "Require 4-digit PIN to exit roadside inspection mode back to driver tabs"
    val pinScopePayrollLabel: String get() = "Payroll / Pay Tab"
    val pinScopePayrollDesc: String get() = "Require 4-digit PIN to view pay rates, weekly earnings, and tax estimates"
    val unlockAppLaunchPinTitle: String get() = "Enter Driver PIN"
    val unlockAppLaunchPinSubtitle: String get() = "Enter your 4-digit PIN to unlock 1337 Air Mile Log"
    val unlockPayrollTabPinTitle: String get() = "Unlock Payroll Tab"
    val unlockPayrollTabPinSubtitle: String get() = "Enter your 4-digit PIN to view earnings and pay settings"

    // Unified Streamlined Initialization Wizard Strings
    val wizardStepLangCountryTitle: String get() = "Language, Country & HOS Cycle"
    val wizardStepLangCountryDesc: String get() = "Select your display language, operating country, and weekly duty cycle rule."
    val wizardJurisdictionSectionLabel: String get() = "Operating Country & Short-Haul Rule"
    val wizardWeeklyCycleSectionLabel: String get() = "Weekly On-Duty Cycle Rule"
    val wizardUsCycle70h8dTitle: String get() = "70 Hours / 8 Days (49 CFR § 395.3(b)(2))"
    val wizardUsCycle70h8dDesc: String get() = "For carriers operating commercial vehicles every day of the week (34h reset)"
    val wizardUsCycle60h7dTitle: String get() = "60 Hours / 7 Days (49 CFR § 395.3(b)(1))"
    val wizardUsCycle60h7dDesc: String get() = "For carriers that do NOT operate commercial vehicles every day of the week (34h reset)"
    val wizardCanadaCycle70h7dTitle: String get() = "70 Hours / 7 Days (NSC Cycle 1 — SOR/2005-313)"
    val wizardCanadaCycle70h7dDesc: String get() = "Canadian Cycle 1 short-haul rule with 36-hour consecutive off-duty reset"
    val wizardSecurityAndProfilesTitle: String get() = "PIN Security & Shared Tablet Mode"
    val wizardSecurityAndProfilesDesc: String get() = "Set an optional 4-digit PIN for privacy & DOT officer lock, or enable multi-driver tablet mode."
    val wizardToolsAlertsBackupsTitle: String get() = "Cab Tools, Alerts & Backups"
    val wizardToolsAlertsBackupsDesc: String get() = "Enable optional pay & fuel tabs, load counter, live duty alerts, geofencing, and auto-backups."
    val wizardLoadCounterTitle: String get() = "Shift Load Counter"
    val wizardLoadCounterSubtitle: String get() = "Track daily load counts directly on the Shift dashboard"
    val wizardViewAllCapabilitiesButton: String get() = "View All 14 Offline Capabilities"

    // Guided Setup Wizard Re-run & Security Card Headers in Settings
    val runSetupWizardTitle: String get() = "Initial Cab Setup Wizard"
    val runSetupWizardSubtitle: String get() = "Walk through language, HOS cycle rules, driver & terminal identity, carrier, PIN lock, and cab tools step by step."
    val runSetupWizardButton: String get() = "Run Setup Wizard Again"
    val securityAndProfilesCardTitle: String get() = "PIN SECURITY & DRIVER PROFILES"
    val securityAndProfilesCardSubtitle: String get() = "4-digit privacy & inspection lock, plus optional multi-driver shared tablet mode"

    // Profile PIN Dialog
    val pinDialogIncorrectPin: String get() = "Incorrect PIN. Try again."
    val pinDialogKeyClear: String get() = "CLEAR"
    val pinDialogKeyDel: String get() = "DEL"
    val pinDialogSubtitleDefault: String get() = "4-digit security code"

    // Sign-Out Dialog
    val signOutShiftUnderLimitFormat: String get() = "Shift Under %d Hours — Compliant"
    val signOutShiftExceededLimitFormat: String get() = "Shift Exceeded %d Hours — Non-Compliant"
    val signOutTotalDutyTimeFormatUs: String get() = "Total duty time: %dh %dm. (§ 395.1(e)(1) requires release within 14 consecutive hours)."
    val signOutTotalDutyTimeFormatCanada: String get() = "Total duty time: %dh %dm. (SOR/2005-313 requires release within 16 elapsed hours)."
    val signOutReleaseLocationFormat: String get() = "Release Location: %s"
    val signOutCertifyReturnedCanada: String get() = "I certify that I have returned to the home terminal work reporting location and am officially released from duty."
    val signOutCertifyReturnedUs: String get() = "I certify that I have returned to the primary terminal work reporting location and am officially released from duty."

    // Countdown Timer Card
    val timerWindowUnder2h: String get() = "WINDOW < 2H"
    val timerUrgentUnder1h: String get() = "URGENT < 1H"
    val timerExceeded14h: String get() = "EXCEEDED 14H"
    val timerExceeded16h: String get() = "EXCEEDED 16H"
    val timerShiftContentDesc: String get() = "Shift Timer"

    // Base of Operations Card
    val basePrimaryTerminalFallback: String get() = "Primary Terminal (Work Reporting Location)"
    val baseDesignatedTerminalFormat: String get() = "Designated primary work reporting & release terminal under %s"
    val baseUnitNa: String get() = "Unit N/A"
    val baseNotLogged: String get() = "Not logged"

    // Color Wheel Picker
    val colorWheelTouchPrompt: String get() = "Touch wheel or enter hex code below"
    val colorWheelResetDefault: String get() = "Reset to Default"
    val colorWheelBrightness: String get() = "Brightness / Luminosity"

    // Country Selection Dialog
    val countrySelectionTitle: String get() = "Select HOS Jurisdiction"
    val countrySelectionSubtitle: String get() = "1337 Air Mile Log supports both US and Canadian Short-Haul exemptions. Choose your primary operating jurisdiction. You can switch anytime in Settings or from the top header."
    val countryOptionUsaTitle: String get() = "USA (FMCSA Short-Haul)"
    val countryOptionUsaSubtitle: String get() = "49 CFR § 395.1(e)(1)"
    val countryOptionUsaBullet1: String get() = "150 Air-Mile exemption radius (172.6 mi)"
    val countryOptionUsaBullet2: String get() = "14 consecutive hour shift limit"
    val countryOptionUsaBullet3: String get() = "10 hours mandatory off-duty rest"
    val countryOptionUsaBullet4: String get() = "7-day preceding duty hours summary"
    val countryOptionUsaBullet5: String get() = "Units: Miles (mi) • FMCSA § 396.11 DVIR"
    val countryOptionCanadaTitle: String get() = "Canada (NSC 9 Short-Haul)"
    val countryOptionCanadaSubtitle: String get() = "SOR/2005-313 s. 77(3) & NSC Standard 9"
    val countryOptionCanadaBullet1: String get() = "160 km exemption radius of home terminal"
    val countryOptionCanadaBullet2: String get() = "14 hours max on-duty within 16-hr shift window"
    val countryOptionCanadaBullet3: String get() = "8 hours mandatory off-duty rest"
    val countryOptionCanadaBullet4: String get() = "14-day Cycle 1 duty hours summary"
    val countryOptionCanadaBullet5: String get() = "Units: Kilometers (km) • NSC Standard 13"
    val countryContinueCanada: String get() = "Continue with Canada (160km)"
    val countryContinueUsa: String get() = "Continue with USA (150mi)"

    // Backup Import Target Dialog
    val backupImportWhereToTitle: String get() = "WHERE TO IMPORT THIS DATA:"
    val backupImportNewProfileTitle: String get() = "Create as New Profile (Recommended)"
    val backupImportNewProfileDesc: String get() = "Keeps existing driver data intact and creates a separate workspace."
    val backupImportActiveProfileTitleFormat: String get() = "Restore into Active Profile (%s)"
    val backupImportActiveProfileDesc: String get() = "Imports logs directly into the currently selected driver profile."
    val backupImportMergeRecordsCheckbox: String get() = "Merge records (preserves existing records)"
    val backupImportAutoReconcileNotice: String get() = "Auto-reconciling changes"
    val backupImportDriverFormat: String get() = "Driver: %s"
    val backupImportCarrierFormat: String get() = "Carrier: %s"
    val backupImportRecordsSummaryFormat: String get() = "Records: %d shifts • %d DVIRs"
    val backupImportDefaultNewName: String get() = "Restored Driver"
    val backupImportUnnamedDriver: String get() = "Unnamed Driver"
    val backupImportCurrentDriver: String get() = "Current Driver"

    // Background Duty & Geofence Notifications
    val notifChannelDutyName: String get() = "Active Shift Duty"
    val notifChannelDutyDesc: String get() = "Persistent notification displaying active on-duty time and short-haul shift compliance"
    val notifShiftActive14hTitle: String get() = "Shift Active (14-Hour Window)"
    val notifTruckUnitActive: String get() = "Unit Active"
    val notifDutyTruckFormat: String get() = "Truck: %s"
    val notifDutyContentFormat: String get() = "%s • On-Duty: %dh %dm • Rem: %dh %dm"
    val notifChannelGeofenceName: String get() = "Short-Haul Geofencing Alerts"
    val notifChannelGeofenceDesc: String get() = "Notifies when approaching or exceeding statutory short-haul boundaries"
    val notifGeofenceExceededTitle: String get() = "Short-Haul Radius Exceeded"
    val notifGeofenceExceededMessageFormat: String get() = "You have traveled beyond the %s short-haul radius. 49 CFR § 395.8(a)(1)(iii)(A)(1) 8-in-30 day log exemption may apply."
    val notifGeofenceApproachingTitle: String get() = "Approaching Radius Boundary"
    val notifGeofenceApproachingMessageFormat: String get() = "You have entered the outer warning buffer (within 32 miles of the %s exemption boundary)."
    val notifBackupCompletedTitle: String get() = "Scheduled Backup Completed"
    val notifBackupCompletedMessageFormat: String get() = "Saved %s%s to %s.%s"
    val notifBackupCleanedRecordsFormat: String get() = " Cleaned %d records older than 8 months."
    val notifBackupBakAndPdfSummary: String get() = "Database backup (.bak) & Master PDF report"
    val notifBackupPdfOnlySummary: String get() = "Master PDF audit report"
    val notifBackupBakOnlySummary: String get() = "Database backup (.bak)"

    // Background Service Engine Notification
    val notifServiceEngineTitle: String get() = "1337 Air Mile Log • Background Service"
    val notifServiceEngineDesc: String get() = "Keeps your main 14-hour shift card updating in the background while driving or locked."
    val notifServiceEngineBigText: String get() = "Android requires this background service so your main 14-hour countdown card can update silently at the top of your screen."

    // Samsung & Priority Notification Settings
    val settingsNotifTestAlert: String get() = "Test Alert"
    val settingsNotifPriorityButton: String get() = "Priority"
    val samsungPinToTopTitle: String get() = "Samsung One UI: Hidden under 'More'?"
    val samsungPinToTopDesc: String get() = "On Samsung One UI, 'Alert' is your priority setting (already active). To show full cards on your lock screen instead of '+ more', set Lock screen notifications to 'Details'."
    val samsungPinToTopButton: String get() = "Pin to Top"
    val wizardSamsungTitle: String get() = "Samsung Galaxy • Keep Pinned at Top"
    val wizardSamsungDesc: String get() = "On Samsung One UI, '%s' is already set to 'Alert' (high priority). If your 14-hour clock card is hidden behind '+ more' on your lock screen, set Lock screen notifications to 'Details'."
    val wizardSamsungButton: String get() = "Configure Display Priority"
    val samsungPriorityDialogTitle: String get() = "Samsung Notification Priority"
    val samsungPriorityDialogMessage: String get() = "Your notification settings are already at maximum priority:\n\n• \"Alert\" IS Samsung's Priority Option: Having \"Alert\" selected (radio button filled) gives this channel top priority. There is no separate \"Priority\" button.\n• Modern Samsung One UI does not minimize \"Alert\" channels.\n\nWhy you might see \"+ more\":\n• Lock Screen: Samsung defaults the lock screen to \"Icons only\", hiding ongoing cards behind \"+ more\". To see the full timer, set Lock screen notifications to \"Details\".\n• Status Bar: Go to Notifications ➔ Advanced settings ➔ Show notification icons ➔ \"All notifications\"."
    val samsungPriorityDialogOpenSettings: String get() = "Open Categories"
    val samsungLockScreenButton: String get() = "Lock Screen Notification Settings"

    // PDF Reports (PdfExporter & MasterBackupExporter)
    val pdfHeaderNscTitle: String get() = "NSC 160 KM SHORT-HAUL EXEMPTION"
    val pdfHeaderDotTitle: String get() = "DOT 150 AIR MILE EXEMPTION"
    val pdfHeaderNscSubtitle: String get() = "SOR/2005-313 s. 77(3) & NSC Standard 9 Timecard Records & Standard 13 Inspections"
    val pdfHeaderDotSubtitle: String get() = "FMCSA 49 CFR § 395.1(e)(1) Timecard Records & § 396.11 Driver Vehicle Inspections"
    val pdfPageNumberFormat: String get() = "Page %d"
    val pdfColDate: String get() = "DATE"
    val pdfColStartTime: String get() = "START TIME"
    val pdfColReleaseTime: String get() = "RELEASE TIME"
    val pdfColTotalDuty: String get() = "TOTAL ON-DUTY"
    val pdfColOffDutyBreaks: String get() = "OFF-DUTY BREAKS"
    val pdfColTruck: String get() = "TRUCK"
    val pdfColTrailer: String get() = "TRAILER"
    val pdfColOdometer: String get() = "ODOMETER"
    val pdfColRemarks: String get() = "REMARKS / NOTES"
    val pdfAuditCoverTitle: String get() = "AUDIT REPORT: CURRENT MONTH + LAST 6 MONTHS"
    val pdfMasterBackupCoverTitle: String get() = "MASTER COMPLIANCE & DATA ARCHIVE BACKUP"
    val pdfCarrierDriverSectionTitle: String get() = "CARRIER & DRIVER INFORMATION"
    val pdfHosTimecardsSectionTitle: String get() = "HOS TIME CARDS"
    val pdfDvirSectionTitle: String get() = "DVIR VEHICLE INSPECTION REPORTS"
    val pdfFuelSectionTitle: String get() = "FUEL ENTRIES"
    val pdfPaySectionTitle: String get() = "PAY RECORDS"

    // Settings Screen Labels & Rationale
    val settingsDriverIdentityTitle: String get() = "DRIVER IDENTITY & TERMINAL LOCATION"
    val settingsMotorCarrierTitle: String get() = "MOTOR CARRIER PROFILES *"
    val settingsMotorCarrierSubtitle: String get() = "Authorized Carrier entity & required USDOT / Canadian NSC ID"
    val settingsNoSavedCarriers: String get() = "No saved carrier profiles yet. Tap below or above to add your motor carrier."
    val settingsEquipmentDefaultsTitle: String get() = "EQUIPMENT DEFAULTS"
    val settingsSavedTrailersTitle: String get() = "SAVED TRAILERS LIST"
    val settingsSavedTrailersSubtitle: String get() = "Maintain your fleet trailer list. Saved trailers appear in quick-pick dropdowns when starting a shift."
    val settingsNoSavedTrailers: String get() = "No saved trailers yet. Add trailers above or check 'Save trailer to list' on the dashboard."
    val settingsShareFleetTitle: String get() = "Share Fleet Settings Across Drivers"
    val settingsShareFleetSubtitle: String get() = "Sync motor carrier profiles, saved trailer inventories, and base terminal coordinates across all driver profiles on this tablet."
    val settingsDriversOnTabletTitleFormat: String get() = "DRIVERS ON THIS TABLET (%d)"
    val settingsDefaultTruckFormat: String get() = "Default Truck: %s"
    val settingsDefaultTruckNotSet: String get() = "Not set"
    val settingsCabModulesTitle: String get() = "CAB MODULES, ALERTS & PREFERENCES"
    val settingsStatusBarTitle: String get() = "STATUS BAR & DUTY NOTIFICATIONS"
    val settingsNotifBannerDismissed: String get() = "Dashboard notification banner is currently dismissed."
    val settingsNavModulesTitle: String get() = "NAVIGATION & CAB MODULES"
    val settingsShowFuelNavTitle: String get() = "Show Fuel Tab in Navigation"
    val settingsShowFuelNavSubtitle: String get() = "Display dedicated Fuel tracking and mileage tab in main bottom navigation."
    val settingsShowDvirNavTitle: String get() = "Show DVIR Tab on Bottom Navigation Bar"
    val settingsShowDvirNavSubtitle: String get() = "Pin a quick DVIR icon to the bottom bar, or access it anytime in HOS > DVIR."
    val settingsComplianceWarningsTitle: String get() = "COMPLIANCE WARNINGS & GEOFENCING"
    val settingsHosJurisdictionTitle: String get() = "HOS JURISDICTION & EXEMPTION RULES"
    val settingsHosJurisdictionSubtitle: String get() = "Select your operating jurisdiction. Automatically adapts shift countdown timers (14h vs 14h/16h), mandatory rest intervals, and inspection timecard standards."
    val settingsUsWeeklyCycleTitle: String get() = "US WEEKLY ON-DUTY CYCLE RULE (49 CFR § 395.3(b))"
    val settingsTimeFormatTitle: String get() = "TIME FORMAT PREFERENCES"
    val settingsTimeFormatSubtitle: String get() = "Choose how timestamps are displayed across the app."
    val settingsTimeFormatNote: String get() = "Note: DOT Inspections and official PDF/CSV exported logs will continue to use 24-hour time standards for legal compliance."
    val settingsDisplayThemeTitle: String get() = "DISPLAY THEME & AUTO SOLAR SWITCHING"
    val settingsDisplayThemeSubtitle: String get() = "Choose between automatic solar switching based on Detroit or your custom terminal sunrise/sunset coordinates, or lock to Day/Night mode."
    val settingsBackupManualTitle: String get() = "BACKUP & RESTORE LOCATION & MANUAL ACTIONS"
    val settingsBackupManualSubtitle: String get() = "Configure backup storage folder, create/restore local .bak archives, or export master PDF compliance files."
    val settingsBackgroundLocationRationale: String get() = "To monitor the 172.6-mile boundary while on duty when navigation apps are open or the screen is off, Android requires Background Location permission ('Allow all the time').\n\nYour location is only used locally on this device for real-time compliance alerts and is NEVER shared, uploaded, or transmitted off this device."
    val settingsPinClearedToast: String get() = "PIN protection cleared."
    val settingsPinUpdatedToast: String get() = "Driver PIN updated successfully."
    val settingsEnterPinPromptSubtitle: String get() = "Enter 4-digit code (Enter 0000 to clear PIN)"

    // Profile Merge Dialog
    val mergeSourceProfileTitle: String get() = "1. SOURCE PROFILE (WILL BE REMOVED)"
    val mergeDestProfileTitle: String get() = "2. DESTINATION PROFILE (WILL BE KEPT)"

    // Active Driver Fallback & Switch Driver
    val activeDriverChipFormat: String get() = "Driver #%d"
    val switchDriverButton: String get() = "Switch Driver"

    // Shift Dashboard Mandates & Geofence
    val dashboardProfileSetupRequiredTitle: String get() = "PROFILE SETUP REQUIRED"
    val dashboardProfileSetupRequiredMessageFormat: String get() = "%s mandates your legal Driver Name and Primary Terminal Location be configured on all records."
    val dashboardCompleteRequiredSetupButton: String get() = "Complete Required Setup"
    val dashboardTrailerPrefix: String get() = "Trailer: %s"
    val dashboardStatutoryLimitFormat: String get() = "Statutory Limit: %s %s (%s)"
    val dashboardGeofenceStatusFormat: String get() = "Status: %s"
    val geofenceStatusInactive: String get() = "Inactive"
    val geofenceLayerHubTitle: String get() = "Terminal Hub"
    val geofenceLayerCorridorTitle: String get() = "Safe Corridor"
    val geofenceLayerBufferTitle: String get() = "Warning Buffer"
    val geofenceLayerExceededTitle: String get() = "Boundary Exceeded"
    val dashboardTrailerDvirTitleFormat: String get() = "Trailer DVIR: %s"
    val dashboardTrailerDvirDescFormat: String get() = "Perform required safety inspection for trailer %s for shift compliance."
    val dashboardTrailerPreTripButton: String get() = "PRE-TRIP"
    val dashboardTrailerPostTripButton: String get() = "POST-TRIP"
    val dashboardTrailerDvirStatusSatisfactory: String get() = "Satisfactory (No defects found)"
    val dashboardTrailerDvirStatusDefects: String get() = "Defects Noted"
    val dashboardTrailerDvirDefectsLabelFormat: String get() = "Defects: %s"
    val dashboardTrailerDvirSignatureLabelFormat: String get() = "Driver Signature: %s"

    // Shift Timecard & Management Dialogs
    val shiftDetailsCardTitle: String get() = "SHIFT TIMECARD RECORD"
    val shiftDetailsStatusOnDuty: String get() = "ON DUTY"
    val shiftDetailsStatusCompliant: String get() = "COMPLIANT"
    val shiftDetailsStatusCompliant16h: String get() = "COMPLIANT (16H EXEMPT)"
    val shiftDetailsStatusExceeded16h: String get() = "16H EXCEEDED"
    val shiftDetailsStatusExceeded14h: String get() = "14H EXCEEDED"
    val shiftDetailsCarrierHeaderFormat: String get() = "Carrier: %s • %s: %s"
    val shiftDetailsPrimaryTerminalFormat: String get() = "Primary Terminal: %s"
    val shiftDetailsHomeTerminalFormat: String get() = "Home Terminal: %s"
    val shiftDetailsTruckFormat: String get() = "Truck: %s"
    val shiftDetailsTrailersFormat: String get() = "Trailers: %s"
    val shiftDetailsNone: String get() = "None"
    val shiftDetailsOdometerFormat: String get() = "Odometer: %d → %d (%d %s)"
    val shiftDetailsDutyRecordTitleFormat: String get() = "DUTY RECORD (%s)"
    val shiftDetailsReportingTimeInFormat: String get() = "Reporting Time (In) : %s"
    val shiftDetailsReleaseTimeOutFormat: String get() = "Release Time (Out)  : %s"
    val shiftDetailsTotalOffDutyTimeFormat: String get() = "Total Off-Duty Time : %dh %dm (%d min)"
    val shiftDetailsTotalOnDutyTimeFormat: String get() = "Total On-Duty Time  : %dh %dm (%d min)"
    val shiftDetailsExemptionStatus16h: String get() = "Exemption Status    : 16-Hour Short-Haul Exemption Used (49 CFR § 395.1(o) / SOR/2005-313 s. 13(3))"
    val shiftDetailsAttachedDvirTitleFormat: String get() = "ATTACHED VEHICLE INSPECTIONS (%s)"
    val shiftDetailsNoDvirsLinked: String get() = "No vehicle inspection reports linked to this shift."
    val shiftDetailsDvirPassSatisfactory: String get() = "PASS (Satisfactory)"
    val shiftDetailsDvirDefectsNoted: String get() = "DEFECTS NOTED"
    val shiftDetailsRemarksNotesTitle: String get() = "SHIFT REMARKS & NOTES"
    val shiftTimePeriodAm: String get() = "AM"
    val shiftTimePeriodPm: String get() = "PM"
    val shiftDeleteConfirmMessageFormat: String get() = "Are you sure you want to permanently delete this shift time record for %s (%s)?\n\nThis action cannot be undone."

    // DVIR Screen
    val dvirReportsCountFormat: String get() = "%d Reports"
    val dvirRepairUnnecessary: String get() = "Repair Unnecessary"
    val dvirDefectsCorrected: String get() = "Defects Corrected"
    val dvirShowNavBannerTitle: String get() = "Show DVIR Tab on Bottom Navigation Bar"
    val dvirShowNavBannerSubtitle: String get() = "Keep a quick DVIR icon pinned to the bottom bar, or access it anytime in HOS > DVIR."
    val dvirRepairSignOffFormat: String get() = "✓ Repair Sign-Off: %s by %s"
    val dvirStep1OptionsVehicleHeader: String get() = "STEP 1: INSPECTION OPTIONS & VEHICLE"
    val dvirStep3CertificationHeader: String get() = "STEP 3: DRIVER SAFETY CERTIFICATION"
    val dvirCertifiesBothSimultaneously: String get() = "Certifies both tractor and trailer safety checklists simultaneously."
    val dvirDefectDescriptionCountFormat: String get() = "Defect Description (%d items flagged)"
    val dvirInspectionHeaderFormat: String get() = "%s INSPECTION"

    // Payday Screen
    val payCalculationMethodTitle: String get() = "PAY CALCULATION METHOD"
    val payDaysWorkedDailyPayTitle: String get() = "DAYS WORKED (DAILY PAY)"
    val payDaysWorkedInstruction: String get() = "Check each day worked during this week. Checked days are multiplied by your daily pay rate."
    val payShiftLoggedInAppBadge: String get() = "Shift logged in app"
    val payDeliveredLoadsTitle: String get() = "DELIVERED LOADS PER DAY"
    val payDeliveredLoadsInstruction: String get() = "Use + / − buttons or enter the exact number of loads completed each day of this week."
    val payNoDutyShiftsInWeekMessage: String get() = "No duty shifts logged in this week. On-duty time from your shift cards will appear here automatically."
    val payHolidayMiscTitle: String get() = "HOLIDAY & MISCELLANEOUS PAY"
    val payHolidayMiscInstruction: String get() = "Enter extra amounts for this week such as Holiday Pay, Detention, Safety Bonus, or Layover."
    val payEnterTaxRatesTitle: String get() = "ENTER TAX RATES (%)"
    val payGrossEarningsLabel: String get() = "Gross Earnings"

    // Fuel & Compliance & Logs
    val fuelUnitLitres: String get() = "Litres"
    val fuelUnitGallons: String get() = "Gallons"
    val fuelUnitPriceLitre: String get() = "$ / Litre"
    val fuelUnitPriceGallon: String get() = "$ / Gallon"
    val fuelUnitL100km: String get() = "L/100km"
    val fuelUnitMpg: String get() = "MPG"
    val fuelShareSpreadsheetTitle: String get() = "Vehicle Fuel Log Spreadsheet"
    val complianceExemptionRequirementsTitle: String get() = "EXEMPTION REQUIREMENTS"
    val complianceGenerateReportTitle: String get() = "GENERATE A REPORT"
    val complianceWorkedDutyDaysFormat: String get() = "%d Worked Duty Days"
    val complianceNoLogsInRangeMessage: String get() = "No logs in this range. Pick another range or add missing shifts from the Logs tab."
    val complianceOverLimitWarningFormat: String get() = "%d shift(s) in this range exceed shift duty limits."
    val complianceCustomRangePrompt: String get() = "Specify start and end dates (YYYY-MM-DD):"
    val logsSubtitleText: String get() = "Every recorded shift, newest first. Tap a log for details or use the icons to edit or delete."
    val logsNoOlderThanFormat: String get() = "No logs older than %s"
    val logsAllOlderCountFormat: String get() = "All Older Logs (%d)"
    val logsCountSingle: String get() = "1 log"
    val logsCountPluralFormat: String get() = "%d logs"
    val logs16hExemptionUsedBadge: String get() = "• 16H Exemption Used"
    val logsTruckDistanceFormat: String get() = "%s • Truck %s • %d %s"

    // Roadside Text Report (DOT / NSC) in DotInspectionScreen
    val dotReportExemptionBadge16h: String get() = "• 16H EXEMPT"
    val dotReportClipboardLabel: String get() = "DOT Time Record"
    val dotReportCarrierHeaderFormat: String get() = "Carrier : %s"
    val dotReportDriverHeaderFormat: String get() = "Driver  : %s"
    val dotReportDateHeaderFormat: String get() = "Date    : %s (%s)"
    val dotReportNoOnDutyShiftToday: String get() = "(No On-Duty Shift Logged Today)"
    val dotReportPrecedingTotalFormat: String get() = "TOTAL: %s"
    val dotReportPrecedingCycleFormat: String get() = "CYCLE (%s): %s used / %s remaining"
    val dotReportNoDvirsLogged: String get() = "No DVIRs logged in current window"
    val dotReportConditionSatisfactory: String get() = "SATISFACTORY"
    val dotReportConditionResolvedFormat: String get() = "DEFECT RESOLVED (%s by %s)"
    val dotReportConditionDefectsNotedFormat: String get() = "DEFECTS NOTED (%s)"
    val dotReportTruckTrailerFormat: String get() = "Truck: %s | Trailer: %s"

    // Settings, Modals, Profiles & Storage
    val wizardMinutesMinFormat: String get() = "%d Min"
    val wizardErrorCarrierNameRequired: String get() = "Carrier name is required."
    val wizardErrorCarrierNumberRequired: String get() = "USDOT / Canadian registration is required."
    val profileTruckDisplayFormat: String get() = "Truck: %s"
    val profileCreateErrorNameRequired: String get() = "Please enter driver name"
    val profileCreateErrorPinDigits: String get() = "PIN must be exactly 4 digits"
    val profileDeleteConfirmMessageFormat: String get() = "Are you sure you want to permanently delete profile '%s'? All associated shifts, DVIRs, fuel entries, and pay records will be deleted."
    val profileStatusDeletedToast: String get() = "Profile deleted."
    val carrierDialogMandatoryNotice: String get() = "Enter carrier information. Motor Carrier name and DOT# / Safety Certificate are legally required on all exemption timecards."
    val exportedFilesTitleCountFormat: String get() = "Exported Files (%d)"
    val exportedFilesTabAllCountFormat: String get() = "All (%d)"
    val exportedFilesTabBackupsCountFormat: String get() = "Backups (%d)"
    val exportedFilesTabPdfsCountFormat: String get() = "PDFs (%d)"
    val exportedFilesTabCsvsCountFormat: String get() = "CSVs (%d)"
    val exportedFilesEmptyCategoryMessage: String get() = "No files found in this category."
    val timeZoneAtlantic: String get() = "Atlantic Time Zone"
    val timeZoneEastern: String get() = "Eastern Time Zone"
    val timeZoneCentral: String get() = "Central Time Zone"
    val timeZoneMountain: String get() = "Mountain Time Zone"
    val timeZonePacific: String get() = "Pacific Time Zone"
    val timeZoneAlaskaYukon: String get() = "Alaska / Yukon Time Zone"
    val storageNotConfigured: String get() = "Not Configured"
    val storageSelectedFolder: String get() = "Selected Backup Folder"
    val storageShareBackupChooserTitle: String get() = "Share Backup"
    val backupStatusStorageFolderSetFormat: String get() = "Backup storage folder set to: %s"
    val backupStatusCreatedSuccessFormat: String get() = "Backup created successfully with %d records%s."
    val backupStatusSafetyBackupRestoredFormat: String get() = "Safety backup saved! Restored %d records successfully."
    val backupErrorSafetyBackupFailedFormat: String get() = "Safety backup saved, but restore failed: %s"
    val backupErrorSafetySaveFailed: String get() = "Safety backup could not be saved. Restore was aborted to prevent data loss."
    val backupErrorSafetyCancelled: String get() = "Safety backup was cancelled. Restore operation was aborted to protect your data."
    val backupStatusAutoCompletedFormat: String get() = "Automatic backup completed successfully! Saved %s%s to %s.%s"
    val backupStatusProfilesExportedFormat: String get() = "Exported separate backups for %d driver profile(s) to %s."
    val backupStatusFolderSavedFormat: String get() = "Backup saved to %s!%s"
    val backupErrorMasterPdfFailedFormat: String get() = "Failed to export master PDF: %s"
    val backupStatusMasterPdfSavedFormat: String get() = "Master PDF saved to %s!"
    val backupErrorSavePdfFailedFormat: String get() = "Failed to save PDF to folder: %s"
    val backupErrorCannotOpenFileFormat: String get() = "Cannot open file: %s"
    val backupErrorCannotShareFileFormat: String get() = "Cannot share file: %s"
    val backupStatusRestoreCompletedFormat: String get() = "Restore completed successfully (%d records imported)."
    val backupErrorRestoreFailedFormat: String get() = "Restore failed: %s"
    val scheduledBackupDriverProfilesCountFormat: String get() = " (%d driver profiles)"
    val solarLocationCustomPreset: String get() = "Custom Solar"
    val solarGpsStatusFormat: String get() = "Solar GPS: %s • Location: %s"
    val solarPresetStatusMessageFormat: String get() = "NOAA solar theme location set to %s (%.5f°N, %.5f°W)"
    val solarImportedTerminalStatusFormat: String get() = "Imported Home Terminal coordinates (%.5f°N, %.5f°W)"
    val terminalGeofenceUpdatedFormat: String get() = "Terminal geofence coordinates updated to %.5f°N, %.5f°W"
    val offlineGpsTerminalSetFormat: String get() = "Offline GPS Terminal set to %.5f°N, %.5f°W"
    val offlineGpsFixFailedMessage: String get() = "Unable to acquire GPS fix. Check Location permission or enter coordinates manually."

    // Sub Tabs & Settings Backup & Export Localization
    val dvirSubTab: String get() = "DVIR"
    val backupIncludeScheduledLabel: String get() = "Include in Scheduled Backups:"
    val backupProfilesAutoBackupLabel: String get() = "Profiles to Auto-Backup:"
    val backupProfileActiveSuffix: String get() = " (Active)"
    val backupRunNowButton: String get() = "Run Now"
    val backupRunningButton: String get() = "Running..."
    val backupSelectProfilesTitle: String get() = "SELECT PROFILES TO BACKUP:"
    val backupSelectAllButton: String get() = "Select All"
    val backupDeselectAllButton: String get() = "Deselect All"
    val backupSaveBakToFolderButton: String get() = "Save .bak to Folder"
    val backupCreateBakButton: String get() = "Create Backup (.bak)"
    val backupRestoreBakButton: String get() = "Restore (.bak)"
    val backupSavingButton: String get() = "Saving..."
    val exportedCategoryBak: String get() = "Database Backups (.bak)"
    val exportedCategoryPdf: String get() = "PDF Compliance Reports (.pdf)"
    val exportedCategoryCsv: String get() = "Spreadsheets & CSV Exports (.csv)"
    val exportedCategoryOther: String get() = "Other Exported Files"
    val exportedFilesMoreFormat: String get() = "More (%d)"
    val exportedFilesMore: String get() = "More"
    val exportedFilesViewAllFormat: String get() = "View All Exported Files (%d)"
    val backupSavedBackupAndPdf: String get() = "backup & PDF"
    val backupSavedPdfReport: String get() = "PDF report"
    val backupSavedBackup: String get() = "backup"
    val backupStatusScheduledSuccessFormat: String get() = "Automatic backup completed successfully! Saved %s."

    // Time Format Preference Toggle Options
    val timeFormatMatchSystem: String get() = "Match System"
    val timeFormat12Hour: String get() = "12-Hour (AM/PM)"
    val timeFormat24Hour: String get() = "24-Hour (Military)"

    // Shared PDF & Regulatory Export Labels
    val pdfCycleCanadaLabel: String get() = "70h / 7-Day (NSC Cycle 1)"
    val pdfCycleUs60h7dLabel: String get() = "60h / 7-Day (§ 395.3(b)(1))"
    val pdfCycleUs70h8dLabel: String get() = "70h / 8-Day (§ 395.3(b)(2))"
    val pdfCarrierNumberCanadaLabel: String get() = "NSC / CVOR / Safety Fitness #"
    val pdfCarrierNumberUsLabel: String get() = "USDOT Number"
    val pdfDvirStandardCanadaLabel: String get() = "NSC Standard 13 Daily Inspection"
    val pdfDvirStandardUsLabel: String get() = "FMCSA § 396.11 DVIR"
    val pdfPrimaryTerminalFallback: String get() = "Primary Terminal Location"
    val pdfHomeTerminalFallback: String get() = "Home Terminal"
    val pdfNotSpecified: String get() = "Not Specified"
    val pdfIndependentOperator: String get() = "Independent Operator"
    val pdfContinuedSuffix: String get() = " (CONTINUED)"

    // Daily DOT / NSC Compliance PDF Exporter
    val pdfLabelMotorCarrier: String get() = "MOTOR CARRIER:"
    val pdfLabelDriverLegalName: String get() = "DRIVER LEGAL NAME:"
    val pdfLabelReportPeriodRange: String get() = "REPORT PERIOD / RANGE:"
    val pdfLabelHosCycleHomeTz: String get() = "HOS CYCLE & HOME TIME ZONE:"
    val pdfLabelTotalAuditRecords: String get() = "TOTAL AUDIT RECORDS IN RANGE:"
    val pdfAuditSummaryFormat: String get() = "%d Shifts • %d DVIRs • %s Net"
    val pdfLabelDesignatedHomeTerminal: String get() = "DESIGNATED HOME TERMINAL (NORMAL WORK REPORTING LOCATION):"
    val pdfLabelDesignatedPrimaryTerminal: String get() = "DESIGNATED PRIMARY TERMINAL (NORMAL WORK REPORTING LOCATION):"
    val pdfShiftSectionHeaderFormat: String get() = "1. SHIFT DUTY HOURS & TIMECARD RECORDS (%s)%s%s"
    val pdfColStatus: String get() = "STATUS"
    val pdfNoShiftsInRange: String get() = "No shift timecard records logged for the selected date range."
    val pdfStatusOffShort: String get() = "OFF"
    val pdfStatusInProgress: String get() = "In Progress"
    val pdfStatusCompliant14h: String get() = "Compliant (<14h)"
    val pdfStatus16hExempShort: String get() = "16h Exemp. (§395.1(o))"
    val pdfStatusExceeded16h: String get() = "Exceeded (>16h)"
    val pdfStatusExceeded14h: String get() = "Exceeded (>14h)"
    val pdfCarrierPrefixFormat: String get() = "Carrier: %s"
    val pdfNotePrefixFormat: String get() = "Note: %s"
    val pdfDvirSectionTitleCanadaFormat: String get() = "2. VEHICLE INSPECTION REPORTS (NSC STANDARD 13 — DAILY VEHICLE INSPECTION)%s"
    val pdfDvirSectionTitleUsFormat: String get() = "2. VEHICLE INSPECTION REPORTS (DVIR — 49 CFR § 396.11)%s"
    val pdfColInspectionTime: String get() = "INSPECTION TIME"
    val pdfColType: String get() = "TYPE"
    val pdfColTruckTrailer: String get() = "TRUCK / TRAILER"
    val pdfColSafetyCondition: String get() = "SAFETY CONDITION"
    val pdfColDriverSignature: String get() = "DRIVER SIGNATURE"
    val pdfNoDvirsInRange: String get() = "No DVIR vehicle inspection entries logged for the selected date range."
    val pdfDvirTypePreTrip: String get() = "PRE-TRIP"
    val pdfDvirTypePostTrip: String get() = "POST-TRIP"
    val pdfDvirConditionSatisfactory: String get() = "SATISFACTORY (SAFE)"
    val pdfDvirConditionResolved: String get() = "DEFECTS RESOLVED"
    val pdfDvirConditionDefectsNoted: String get() = "DEFECTS NOTED"
    val pdfDvirAllItemsCheckedCanada: String get() = "All NSC Standard 13 inspection items checked • No safety defects affecting vehicle operation"
    val pdfDvirAllItemsCheckedUs: String get() = "All FMCSA § 396.11 inspection items checked • No safety defects affecting vehicle operation"
    val pdfDvirFailedItemsPrefixFormat: String get() = "Failed Items: %s"
    val pdfDvirDefectDetailsPrefixFormat: String get() = "Defect Details: %s"
    val pdfDvirSafetyDefectsFallback: String get() = "Safety defects noted on vehicle"
    val pdfDvirReportedDefectsFormat: String get() = "Reported Defects: %s"
    val pdfDvirRepairOnDateFormat: String get() = " on %s"
    val pdfDvirRepairNotesFormat: String get() = " • Repair Notes: %s"
    val pdfDvirAuthorizedMechanicFallback: String get() = "Authorized Mechanic/Carrier"
    val pdfDvirRepairCorrectedFormat: String get() = "✓ § 396.11(a)(3) Certification: Defects CORRECTED • Certified by %s%s%s"
    val pdfDvirRepairNotNeededFormat: String get() = "✓ § 396.11(a)(3) Certification: Repair NOT NEEDED for safe operation • Certified by %s%s%s"
    val pdfDvirRepairPendingFormat: String get() = "⚠ § 396.11(a)(3) Status: Pending Mechanic / Carrier Repair Certification prior to dispatch%s"
    val pdfPeriodAuditTotalsLabel: String get() = "PERIOD AUDIT TOTALS:"
    val pdfTotalsShiftsFormat: String get() = "Shifts: %d"
    val pdfTotalsNetDutyFormat: String get() = "Net Duty: %s%s"
    val pdfTotalsBreakSuffixFormat: String get() = " (%dm brk)"
    val pdfTotalsDistKmFormat: String get() = "Dist: %d km"
    val pdfTotalsDistMiFormat: String get() = "Miles: %d mi"
    val pdfTotalsPreTripFormat: String get() = "Pre-Trip Inspections: %d"
    val pdfTotalsPostTripFormat: String get() = "Post-Trip Inspections: %d"
    val pdfTotalsDefectsFormat: String get() = "Reported Defects: %d"
    val pdfCertHeaderCanada: String get() = "DRIVER CERTIFICATION PURSUANT TO SOR/2005-313 s. 77(3) & NSC STANDARD 13:"
    val pdfCertBodyCanada: String get() = "I hereby certify that the above time records accurately represent the exact times I reported for duty, the times I was released from duty, and total on-duty hours in my home terminal time zone. All operations remained within 160 km of my designated home terminal, and all vehicle inspections were performed and certified accurate pursuant to Canadian National Safety Code (NSC) standards."
    val pdfCertHeaderUs: String get() = "DRIVER CERTIFICATION PURSUANT TO 49 CFR § 395.1(e)(1) AND § 396.11:"
    val pdfCertBodyUs: String get() = "I hereby certify that the above time records accurately represent the exact times I reported for duty, the times I was released from duty, and total net on-duty hours in my home terminal time zone. All operations remained within 150 air miles of my designated reporting terminal, and all vehicle inspections were performed and certified accurate pursuant to FMCSA regulations."
    val pdfDriverSignatureLineFormat: String get() = "Driver Signature: %s"
    val pdfCertifiedDateFormat: String get() = "Certified Date: %s"

    // Master Backup & Compliance Archive PDF Exporter
    val pdfMasterScopeAuditFormat: String get() = "DOT 6-Month Mandatory Retention Audit Scope (§ 395.8(k)) • Generated on %s"
    val pdfMasterScopeAllFormat: String get() = "Generated on %s • Complete Offline Database Export"
    val pdfMasterJurisdictionCanadaFormat: String get() = "Canada NSC Standard 9 & 13 (160 km Radius) • %s • %s"
    val pdfMasterJurisdictionUsFormat: String get() = "US 49 CFR § 395.1(e)(1) & § 396.11 (150 Air-Mile) • %s • %s"
    val pdfMasterLabelMotorCarrierName: String get() = "MOTOR CARRIER NAME"
    val pdfMasterLabelLegalDriverName: String get() = "LEGAL DRIVER NAME"
    val pdfMasterLabelCarrierRegNumber: String get() = "USDOT / REGISTRATION NUMBER"
    val pdfMasterLabelRegExemptionCycleTz: String get() = "REGULATORY EXEMPTION, HOS CYCLE & HOME TIME ZONE"
    val pdfMasterOverviewSectionTitle: String get() = "AUDIT OVERVIEW & DATA ARCHIVE METRICS"
    val pdfMasterTimelineRangeLabel: String get() = "TOTAL RECORDED TIMELINE RANGE"
    val pdfMasterTimelineValueFormat: String get() = "%s — %s (%d Active Calendar Months)"
    val pdfMasterTimelineNoRecords: String get() = "No historical records present in scope"
    val pdfMasterShiftsMetricFormat: String get() = "%d shifts (%dh %dm)"
    val pdfMasterReportsMetricFormat: String get() = "%d reports"
    val pdfMasterPayWeeksMetricFormat: String get() = "%d pay weeks"
    val pdfMasterFuelLogsMetricFormat: String get() = "%d logs (%.1f %s)"
    val pdfMasterFuelSpendLabel: String get() = "CUMULATIVE FUEL EXPENDITURE"
    val pdfMasterFuelSpendValueFormat: String get() = "$%.2f USD / CAD"
    val pdfMasterTotalMonthlyChaptersLabel: String get() = "TOTAL MONTHLY CHAPTERS"
    val pdfMasterMonthsIncludedFormat: String get() = "%d Months Included"
    val pdfMasterFleetSectionTitle: String get() = "REPORTING TERMINAL LOCATIONS & FLEET EQUIPMENT"
    val pdfMasterReportingLocationsLabel: String get() = "REPORTING LOCATIONS (ALL BASES OF OPERATION USED)"
    val pdfMasterPowerUnitsLabel: String get() = "COMMERCIAL POWER UNITS (ALL TRUCK NUMBERS OPERATED)"
    val pdfMasterTrailersLoggedLabel: String get() = "COMMERCIAL TRAILER UNITS LOGGED"
    val pdfMasterUnassigned: String get() = "Unassigned"
    val pdfMasterNone: String get() = "None"
    val pdfMasterCoverFooterFormat: String get() = "Cover Page • Master Archive Report • Page %d"
    val pdfMasterSystemBrandFooter: String get() = "1337 Air Mile Log - Regulatory Compliance System"
    val pdfMasterPageFooterFormat: String get() = "%s • Master Archive Backup • Page %d"
    val pdfMasterSec1HosTitleFormat: String get() = "1. HOS DAILY SHIFT TIMECARDS (%s • %s)"
    val pdfMasterSec1EmptyFormat: String get() = "No HOS shifts logged for %s."
    val pdfMasterSec2DvirTitleFormat: String get() = "2. DVIR VEHICLE SAFETY INSPECTIONS (%s)"
    val pdfMasterSec2EmptyFormat: String get() = "No DVIR inspections logged for %s."
    val pdfMasterSec3PayTitle: String get() = "3. PAYDAY & HOURLY EARNINGS SUMMARY"
    val pdfMasterSec3EmptyFormat: String get() = "No explicit pay calculation overrides saved for %s."
    val pdfMasterSec4FuelTitle: String get() = "4. VEHICLE FUEL & MILEAGE LOG"
    val pdfMasterSec4EmptyFormat: String get() = "No fuel entries logged for %s."
    val pdfMasterColTrailers: String get() = "Trailers"
    val pdfMasterColBase: String get() = "Base"
    val pdfMasterColSignIn: String get() = "Sign In"
    val pdfMasterColSignOut: String get() = "Sign Out"
    val pdfMasterColStartEndOdo: String get() = "Start-End Odo"
    val pdfMasterColNetDuty: String get() = "Net Duty"
    val pdfMasterColDateTime: String get() = "Date/Time"
    val pdfMasterColConditionDefects: String get() = "Condition / Defects & Repair Certification"
    val pdfMasterColDriverSignature: String get() = "Driver Signature"
    val pdfMasterColWeekPeriod: String get() = "Week Period"
    val pdfMasterColDaysWorked: String get() = "Days Worked"
    val pdfMasterColLoads: String get() = "Loads"
    val pdfMasterColMiscEarnings: String get() = "Misc Earnings"
    val pdfMasterColShiftHoursLogged: String get() = "Shift Hours Logged"
    val pdfMasterColVolume: String get() = "Volume"
    val pdfMasterColPriceUnit: String get() = "Price/Unit"
    val pdfMasterColTotalCost: String get() = "Total Cost"
    val pdfMasterColStationNotes: String get() = "Station / State / Notes"
    val pdfMasterColEconomy: String get() = "Economy"
    val pdfMasterShiftActive: String get() = "ACTIVE"
    val pdfMasterShiftOffDuty: String get() = "Off-Duty"
    val pdfMasterDvirSatisfactory: String get() = "SATISFACTORY (No Defects)"
    val pdfMasterDvirRepairedPrefixFormat: String get() = "[REPAIRED: %s] "
    val pdfMasterDvirSafePrefixFormat: String get() = "[SAFE/NO REPAIR NEEDED: %s] "
    val pdfMasterDvirPendingRepairPrefix: String get() = "[PENDING REPAIR] "
    val pdfMasterDvirCertifiedFallback: String get() = "Certified"
    val pdfMasterDvirRepairNotesParenFormat: String get() = " (Repair Notes: %s)"
    val pdfMasterDvirDefectsNotedFallback: String get() = "Defects Noted"
    val pdfMasterPayDaysFormat: String get() = "%d days"
    val pdfMasterPayLoadsFormat: String get() = "%d loads"
    val pdfMasterShareSubject: String get() = "Master Compliance & Data Archive Backup"
    val pdfMasterShareChooserTitle: String get() = "Export Master Compliance Backup (PDF)"

    // Fuel Report PDF & CSV Exporter
    val fuelPdfReportTitle: String get() = "COMMERCIAL MOTOR VEHICLE FUEL & MILEAGE LOG"
    val fuelPdfUnitsCanada: String get() = "Metric (Litres, Kilometers, L/100km)"
    val fuelPdfUnitsUs: String get() = "US Standard (Gallons, Miles, MPG)"
    val fuelPdfBannerSubFormat: String get() = "Compliance Record • Short-Haul Operations • %s"
    val fuelPdfGeneratedPageFormat: String get() = "Generated: %s • Page %d"
    val fuelPdfFooterFormat: String get() = "Generated on-device • 100%% Offline Capability • Retain records per FMCSA § 395 / NSC regulations • Page %d"
    val fuelPdfInfoDriverFormat: String get() = "DRIVER: %s"
    val fuelPdfInfoCarrierFormat: String get() = "CARRIER: %s"
    val fuelPdfInfoUsdotFormat: String get() = "USDOT / REG: %s"
    val fuelPdfInfoTotalEntriesFormat: String get() = "TOTAL ENTRIES: %d"
    val fuelPdfSummaryTotalLitres: String get() = "TOTAL LITRES"
    val fuelPdfSummaryTotalGallons: String get() = "TOTAL GALLONS"
    val fuelPdfInitialBaseline: String get() = "Initial Baseline"
    val fuelPdfColLitres: String get() = "LITRES"
    val fuelPdfColGallons: String get() = "GALLONS"
    val fuelPdfColPriceUnit: String get() = "PRICE/U"
    val fuelPdfColTotal: String get() = "TOTAL"
    val fuelPdfColEconomy: String get() = "ECONOMY"
    val fuelPdfColStationNotes: String get() = "STATION / LOCATION / NOTES"
    val fuelCsvHeaderRow: String get() = "Date,Odometer,Quantity,Unit,Price per Unit ($),Total Cost ($),Calculated Economy,Station Name,City/State,Truck Number,Notes"

    // Unified Export Tab, Dialog, Combined File Generator, Footer & Screen Localization
    val appVersionFormat: String get() = "Version %1\$s (Build %2\$d)"
    val appLicenseNotice: String get() = "Copyright © 2026 jorceshaman. Licensed under GNU GPLv3 (GPL-3.0)."
    val sourceCodeReleasesGithubButton: String get() = "Source Code & Releases (GitHub)"
    val exportTabTitle: String get() = "Export & Backups"
    val exportTabSubtitle: String get() = "Create compliance reports, spreadsheets, and manage automatic backups"
    val exportSectionCreateTitle: String get() = "CREATE REPORTS & BACKUPS"
    val exportSectionSetupTitle: String get() = "BACKUP SETUP & AUTOMATION"
    val exportUnifiedPdfCardTitle: String get() = "Compliance & Data PDF Reports"
    val exportUnifiedPdfCardSubtitle: String get() = "Generate DOT/NSC timecards, Master Backup archives, or custom multi-section PDFs"
    val exportCreatePdfButton: String get() = "Create PDF Report"
    val exportFuelSpreadsheetTitle: String get() = "Fuel & Mileage Spreadsheet (.csv)"
    val exportFuelSpreadsheetSubtitle: String get() = "Export vehicle fill-ups, odometer readings, and economy calculations for Excel or Google Sheets"
    val exportSaveCsvToFolderButton: String get() = "Save CSV to Folder"
    val exportDialogTitle: String get() = "Create PDF Report"
    val exportDialogSubtitle: String get() = "Choose a preset or customize sections and date range"
    val exportPresetLabel: String get() = "EXPORT PRESET"
    val exportPresetAudit: String get() = "Audit Compliance"
    val exportPresetMaster: String get() = "Master Backup"
    val exportPresetHos: String get() = "HOS Timecards"
    val exportPresetFuel: String get() = "Fuel Report"
    val exportPresetCustom: String get() = "Custom"
    val exportSectionsLabel: String get() = "SECTIONS TO INCLUDE"
    val exportSectionHos: String get() = "HOS Shift Timecards"
    val exportSectionNotes: String get() = "Shift Notes & Off-Duty Breaks"
    val exportSectionDvir: String get() = "DVIR Vehicle Inspections"
    val exportSectionPay: String get() = "Pay & Earnings Summaries"
    val exportSectionFuel: String get() = "Fuel & Mileage Logs"
    val exportMinSectionWarning: String get() = "Select at least one section to include in the PDF."
    val exportDateRangeLabel: String get() = "DATE SCOPE"
    val exportScopePast7Days: String get() = "Past 7 Days"
    val exportScopePast14Days: String get() = "Past 14 Days"
    val exportScopeCurrentMonth: String get() = "Current Month"
    val exportScopePreviousMonth: String get() = "Previous Month"
    val exportScopeLast6Months: String get() = "Last 6 Months"
    val exportScopeCustomRange: String get() = "Custom Range"
    val exportScopeAllRecords: String get() = "All Records"
    val exportGeneratingPdf: String get() = "Generating PDF..."
    val exportPdfShareSubjectFormat: String get() = "1337 Air Mile Log - %s"
    val exportPdfShareChooserTitle: String get() = "Share or Save PDF Report"
    val exportPdfSavedFolderSuccessFormat: String get() = "Saved PDF to backup folder (%s)"
    val exportPdfPresetSuccessFormat: String get() = "%s PDF exported successfully!"
    val exportPdfPresetSavedFolderSuccessFormat: String get() = "Saved %s PDF to backup folder (%s)"
    val exportCsvSavedFolderSuccessFormat: String get() = "Saved CSV to backup folder (%s)"
    val exportPdfErrorFormat: String get() = "PDF export error: %s"
    val complianceCanadaTitle: String get() = "160 KM SHORT-HAUL EXEMPTION COMPLIANCE"
    val complianceUsTitle: String get() = "150 AIR MILE EXEMPTION COMPLIANCE"
    val complianceCanadaIntro: String get() = "Time records kept under SOR/2005-313 s. 77(3) & NSC Standard 9 instead of a daily log. Generate certified PDF reports in the Export tab to share with your carrier or present at a roadside inspection."
    val complianceUsIntro: String get() = "Time records kept under 49 CFR § 395.1(e)(1) instead of a record of duty status (RODS). Generate certified PDF reports in the Export tab to share with your carrier or present at a roadside inspection."
    val complianceCanadaReq1: String get() = "Operate within a 160 km radius of your home terminal."
    val complianceCanadaReq2: String get() = "Return to the home terminal each day to begin at least 8 consecutive hours off duty."
    val complianceCanadaReq3: String get() = "Your carrier keeps records of the cycle followed and on-duty times for each day, for at least 6 months."
    val complianceCanadaReq4: String get() = "Not driving under a permit or an out-of-service declaration."
    val complianceUsReq1: String get() = "Operate within a 150 air-mile radius of your normal work reporting location."
    val complianceUsReq2: String get() = "Return to the work reporting location and be released within 14 consecutive hours."
    val complianceUsReq3: String get() = "Take at least 10 consecutive hours off duty between shifts."
    val complianceUsReq4: String get() = "Your carrier keeps time records (time in, time out, total on-duty hours each day) for 6 months."
    val complianceStep1: String get() = "Pick a date range below (defaults to this month)."
    val complianceStep2: String get() = "Review the shift count, on-duty total, and distance."
    val complianceStep3: String get() = "Tap Create PDF Report or open the Export tab to customize and share."
    val complianceOpenExportButton: String get() = "Create Certified PDF Report"
    val rangeThisMonthFormat: String get() = "This Month (%s)"
    val rangeLastMonthFormat: String get() = "Last Month (%s)"
    val rangeChooseMonth: String get() = "Choose Month..."
    val rangePast30Days: String get() = "Past 30 Days"
    val rangeCustomDateEllipsis: String get() = "Custom Date Range..."
    val rangeCustomDateWithBoundsFormat: String get() = "Custom Date Range (%s to %s)"
    val rangeAllRecordedLogsCountFormat: String get() = "All Recorded Logs (%d)"
    val complianceStartBeforeEndError: String get() = "Start date must be before or equal to end date"
    val complianceInvalidDateFormatError: String get() = "Invalid date format. Please use YYYY-MM-DD."
    val dotDesignatedHomeTerminalLabel: String get() = "Designated Home Terminal:"
    val dotPrimaryTerminalLabel: String get() = "Primary Terminal Location:"
    val dotHomeTerminalTzFormat: String get() = "Home Terminal Time Zone: %s"
    val dotTodaysTimecardTitle: String get() = "TODAY'S TIMECARD RECORD"
    val dotStatusOnDutyActive: String get() = "ON DUTY (ACTIVE)"
    val dotStatusReleasedToday: String get() = "RELEASED (COMPLETED TODAY)"
    val dotPendingReleaseActive: String get() = "Pending Release (Active)"
    val dotShiftComplianceStatusLabel: String get() = "Shift Compliance Status:"
    val dotCanadaLimitLabel: String get() = "14h Duty / 16h Window Limit:"
    val dotUsLimitLabel: String get() = "14-Hour Shift Limit:"
    val dotOffDutyTodayDesc: String get() = "Driver is currently OFF DUTY (0h 0m On-Duty today)."
    val dotNoDvirsInWindow: String get() = "No DVIR inspection reports logged in current inspection window."
    val dotDvirBadgeSafe: String get() = "SAFE"
    val dotDvirBadgeRepaired: String get() = "REPAIRED"
    val dotDvirBadgeDefect: String get() = "DEFECT"
    val dotTotalDutyDaysFormat: String get() = "Total On-Duty (%dd):"
    val pdfCustomReportCoverTitle: String get() = "CUSTOM COMPLIANCE & OPERATIONS REPORT"
    val pdfHosReportCoverTitle: String get() = "HOURS OF SERVICE TIME RECORD REPORT"
    val pdfGeneratedOnFormat: String get() = "Generated on %s"
    val pdfDateScopeFormat: String get() = "Report Scope: %s"
    val pdfTotalsFuelFillUpsFormat: String get() = "Fuel Fill-Ups: %d"
    val pdfTotalsFuelCostFormat: String get() = "Fuel Spend: $%.2f"
    val pdfTotalsPayWeeksFormat: String get() = "Pay Weeks: %d"
    val pdfTotalsGrossPayFormat: String get() = "Est. Gross Pay: $%.2f"
    val pdfTotalsDriverSignatureColon: String get() = "Driver Signature:"
}

object EnglishStrings : AppStrings {
    override val languageName = "English"
    override val aiTranslationNotice = "Text translation provided by AI so possible accuracy errors"

    override val navShift = "Shift"
    override val navDaily = "HOS"
    override val navDvir = "DVIR"
    override val navPayday = "Pay"
    override val navSettings = "Settings"
    override val archiveSubTab = "Monthly Archive"

    override val statusOffDuty = "OFF DUTY"
    override val statusOnDuty = "ON DUTY"
    override val statusDriving = "DRIVING"
    override val shiftCountdownTitle = "14-Hour Shift Clock"
    override val shiftWindowElapsed = "Shift Time Used"
    override val mandatoryRestTitle = "Required Rest Break (Reset)"
    override val actionSignIn = "Start Shift"
    override val actionSignOut = "End Shift"
    override val actionPreTrip = "Pre-Trip Inspection"
    override val actionPostTrip = "Post-Trip Inspection"
    override val baseOfOperationsTitle = "Home Terminal / Yard"
    override val recentActivityTitle = "Recent Shift Activity"
    override val complianceGood = "100% Compliant"
    override val complianceWarning = "Approaching 14h Limit"
    override val complianceViolation = "14h Window Exceeded"
    override val airMileRadiusTitle = "150 Air-Mile Zone (Radius)"

    override val details = "Details"
    override val edit = "Edit"
    override val delete = "Delete"
    override val generateFormattedPdf = "GENERATE FORMATTED PDF REPORT"
    override val pdfSubtitle = "Shift logs & DVIR vehicle inspections"
    override val addMissingLog = "Add Missing Log"
    override val shiftDetailsTitle = "Shift Compliance Details"
    override val totalDutyHours = "Total On-Duty"

    override val dvirTitle = "Truck & Trailer Inspection (DVIR)"
    override val dvirSubtitle = "Pre-trip and post-trip safety walkaround"
    override val preTripTab = "Pre-Trip"
    override val postTripTab = "Post-Trip"
    override val noDefectsFound = "No Defects — Ready to Roll"
    override val defectsNoted = "Defects Found — Needs Repair"
    override val submitDvirButton = "SUBMIT DVIR INSPECTION"
    override val truckNumberLabel = "Truck / Tractor #"
    override val trailerNumberLabel = "Trailer Number(s)"
    override val odometerLabel = "Odometer Reading"
    override val signatureLabel = "Driver Signature"
    override val dvirStep0Title = "Select Vehicle"
    override val dvirStep1Title = "Walkaround Inspection"
    override val dvirStep2Title = "Sign & Submit Inspection"
    override val dvirExpressPass = "Quick Pass — Everything Looks Good"
    override val dvirExpressPassDesc = "Certify that brakes, 5th wheel, tires, lights, and coupling are in safe working order with no defects."
    override val dvirItemPass = "Pass"
    override val dvirItemDefect = "Defect"

    override val dvirCatInCabTitle = "Cab & Gauges"
    override val dvirItemHorn = "Horn & Audible Warning Devices"
    override val dvirItemWipers = "Windshield Wipers & Washer Fluid"
    override val dvirItemMirrors = "Rear Vision Mirrors & Cab Glass"
    override val dvirItemAirGauges = "Air Pressure Warning Gauges"

    override val dvirCatBrakesTitle = "Brakes & Air Lines"
    override val dvirItemServiceBrakes = "Foot / Service Brakes"
    override val dvirItemParkingBrake = "Parking / Emergency Brakes"
    override val dvirItemTrailerAirLines = "Glad Hands & Trailer Air Lines"

    override val dvirCatSteeringTitle = "Steering & Front Suspension"
    override val dvirItemSteeringPlay = "Steering Mechanism & Play"
    override val dvirItemFrontAxle = "Front Axle & Suspension Springs"

    override val dvirCatLightsTitle = "Lights & Reflective Equipment"
    override val dvirItemHeadlights = "Headlights (High/Low Beams)"
    override val dvirItemTurnSignals = "Turn Signals & 4-Way Flashers"
    override val dvirItemMarkerLights = "Clearance, Marker & Tail Lights"
    override val dvirItemReflectors = "Reflectors & Conspicuity Tape"

    override val dvirCatTiresTitle = "Tires, Wheels & Fasteners"
    override val dvirItemTireTread = "Tire Tread Depth & Inflation"
    override val dvirItemWheelsRims = "Wheels, Rims & Wheel Lugs"
    override val dvirItemHubOil = "Hub Oil Levels & Seals"

    override val dvirCatCouplingTitle = "5th Wheel & Trailer Coupling"
    override val dvirItemFifthWheel = "Fifth Wheel Locking Jaw & Kingpin"
    override val dvirItemSafetyLatch = "Safety Latch & Slider Lock Pins"
    override val dvirItemConnections = "Electrical & Air Connections"

    override val dvirCatEmergencyTitle = "Emergency Safety Kit"
    override val dvirItemExtinguisher = "Fire Extinguisher (Charged & Secured)"
    override val dvirItemTriangles = "3 Reflective Warning Triangles"
    override val dvirItemFuses = "Spare Electrical Fuses"

    override val dotRoadsideModeTitle = "DOT ROADSIDE INSPECTION MODE"
    override val nscRoadsideModeTitle = "NSC / CVOR ROADSIDE INSPECTION MODE"
    override val dotExemptionTimeRecord = "FMCSA 49 CFR § 395.1(e)(1) Short-Haul Exemption Time Record"
    override val nscExemptionTimeRecord = "SOR/2005-313 s. 77(3) Short-Haul Exemption Time Record"
    override val officialIdTitle = "CARRIER & DRIVER IDENTIFICATION"
    override val driverLicenseLabel = "Driver's License (CDL) #"
    override val currentShiftDutyStatus = "CURRENT SHIFT DUTY STATUS"
    override val precedingDaysOnDutyTitle = "PAST 7 DAYS ON-DUTY HISTORY"
    override val exportDotPdfButton = "EXPORT DOT RECORD TO PDF"
    override val exportNscPdfButton = "EXPORT NSC RECORD TO PDF"
    override val copyReportTextButton = "Copy Text"
    override val shareReportTextButton = "Share Text"
    override val backToSettings = "Back to Settings"

    override val settingsTitle = "Settings & Configuration"
    override val languageSectionTitle = "App Language"
    override val languageSectionSubtitle = "Choose the display language for timecards and reports"
    override val themeSectionTitle = "Display Theme"
    override val jurisdictionSectionTitle = "HOS Jurisdiction & Exemption Mode"
    override val profileSectionTitle = "Driver Profile & Credentials"
    override val carrierSectionTitle = "Motor Carrier Profiles"
    override val paydaySectionTitle = "Payday & Overtime Calculations"
    override val saveSettingsButton = "Save Settings"
    override val settingsSavedFeedback = "Settings saved successfully!"
    override val editCarrierTitle = "Edit Motor Carrier Profile"
    override val editCarrierSubtitle = "Edit carrier information. Changes will update across the app and on the active shift."
    override val linkedTerminalNotice = "Terminal address linked across all records"
    override val savedTrailersTitle = "SAVED TRAILERS LIST"

    override val selectLanguageTitle = "Choose App Language"
    override val selectLanguageSubtitle = "Select your preferred language. You can change this anytime in Settings."
    override val saveAndContinue = "Save & Continue"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val save = "Save"
    override val close = "Close"
    override val editShiftTitle = "Edit Shift Log Record"
    override val editShiftSubtitle = "Update timecard information for this shift (§ 395.1):"
    override val primaryTrailerLabel = "Primary Trailer #"
    override val additionalTrailersLabel = "Additional Trailers (comma separated)"
    override val removeAllTrailersFromLog = "Remove All Trailers from Shift Log"

    // Payday & Weekly Earnings
    override val paydayHeroTitle = "HOURS & ESTIMATED PAY"
    override val paydayCurrentWeek = "Current Week"
    override val paydayPreviousWeek = "Previous Week"
    override val paydayTwoWeeksAgo = "2 Weeks Ago"
    override val paydayEstimatedGross = "ESTIMATED GROSS PAY"
    override val paydaySetHourlyRateBelow = "Set Hourly Rate Below"
    override val paydayTotalOnDuty = "TOTAL HOURS WORKED"
    override val paydayRegularHours = "Regular Hours"
    override val paydayOvertimeHours = "Overtime Hours"
    override val paydayOtBreakdownPrefix = "OT Breakdown:"
    override val paydayDailyOtNotice = "daily overtime"
    override val paydayWeeklyOtNotice = "weekly overtime"
    override val paydayShiftsInPeriodTitle = "SHIFTS IN THIS PAY PERIOD"
    override val paydayNoShiftsFound = "No duty shifts logged within this pay period range."
    override val paydayTruckLabel = "Truck"
    override val paydayTrailerLabel = "Trailer"
    override val paydayOtBadge = "OT"
    override val paydayConfigTitle = "PAY & OVERTIME SETTINGS"
    override val paydayConfigSubtitle = "Set your pay week, hourly rate, and overtime rules. These apply automatically to your weekly hours."
    override val paydayStartDayLabel = "Start Day of Week"
    override val paydayEndDayLabel = "End Day of Week"
    override val paydayHourlyRateLabel = "Hourly Pay Rate ($ / hr)"
    override val paydayHourlyRatePlaceholder = "e.g. 28.50"
    override val paydayWeeklyOtTitle = "Weekly Overtime (OT)"
    override val paydayWeeklyOtSubtitle = "Calculate overtime after 40 weekly hours"
    override val paydayOtMultiplierLabel = "OT Multiplier (default 1.5x)"
    override val paydayWeeklyThresholdLabel = "Weekly OT Threshold (hrs)"
    override val paydayDailyOtTitle = "Daily Overtime (e.g. California / local rules)"
    override val paydayDailyOtSubtitle = "Calculate overtime after 8 daily hours plus 40 weekly hours"
    override val paydayDailyThresholdLabel = "Daily OT Threshold (hrs/day)"
    override val paydaySaveButton = "Save Payday Settings"
    override val paydaySavedFeedback = "Payday hours and overtime settings saved successfully."

    // Day of week names
    override val daySunday = "Sunday"
    override val dayMonday = "Monday"
    override val dayTuesday = "Tuesday"
    override val dayWednesday = "Wednesday"
    override val dayThursday = "Thursday"
    override val dayFriday = "Friday"
    override val daySaturday = "Saturday"

    // Additional Settings & Common Strings
    override val showPayTabTitle = "Show Pay Calculation Tab"
    override val showPayTabSubtitle = "Display the weekly payday hours, overtime, and gross earnings tab in the bottom navigation bar."
    override val driverProfileSectionTitle = "Driver & Terminal Profile"
    override val driverNameLabel = "Driver Full Legal Name"
    override val defaultTruckLabel = "Default Truck #"
    override val defaultTrailerLabel = "Default Trailer #"
    override val addCarrierButtonLabel = "Add Carrier"
    override val addFirstCarrierPrompt = "Add First Motor Carrier"
    override val activeBadge = "ACTIVE"
    override val defaultBadge = "(Default)"
    override val trailerInputPlaceholder = "Trailer #"
    override val addButtonLabel = "Add"
    override val addCarrierDialogTitle = "Add Trucking Company / Motor Carrier"
    override val carrierNameFieldLabel = "Carrier Name *"
    override val carrierUsdotFieldLabel = "USDOT or MC Number"
    override val carrierTerminalFieldLabel = "Home Terminal / Yard Address"
    override val themeNightLabel = "Night"
    override val themeDarkOledLabel = "Dark (OLED)"
    override val themeDayLabel = "Day"
    override val themeLightLabel = "Light"
    override val themeAutoSolarLabel = "Auto (Sunrise / Sunset)"
    override val themeAutoSolarSubtitle = "Day theme during daylight, Night theme at night automatically"

    override val themeDaySubtitle = "Crisp daylight theme with clear road readability"
    override val themeNightSubtitle = "Pitch black OLED theme for glare-free night cab driving"
    override val themePaletteConfigTitle = "THEME PALETTE & COLORS"
    override val dayThemePresetLabel = "Day Theme Preset"
    override val nightThemePresetLabel = "Night Theme Preset"
    override val presetLightDefault = "Light (default)"
    override val presetDarkOledDefault = "Dark OLED (default)"
    override val presetHighContrastDay = "High Contrast Day"
    override val presetHighContrastNight = "High Contrast Night"

    // Custom Theme & Auto Switcher Targets
    override val themeCustomLabel = "Custom Theme"
    override val themeCustomSubtitle = "Personalize individual UI element colors with hex codes or color wheel"
    override val autoPairingTitle = "Auto Theme Mode Pairing"
    override val autoDayThemeLabel = "Daytime Theme Target"
    override val autoNightThemeLabel = "Nighttime Theme Target"
    override val themeTargetDayLight = "Day (Light)"
    override val themeTargetDayCustom = "Custom (Day)"
    override val themeTargetNightDark = "Night (Dark OLED)"
    override val themeTargetNightCustom = "Custom (Night)"
    override val syncDayNightColorsLabel = "Sync Day & Night Themes"
    override val syncDayNightColorsSubtitle = "Apply same custom colors to both day and night modes"
    override val customDayTab = "Custom Day"
    override val customNightTab = "Custom Night"
    override val colorCategoryAccent = "Primary Action Accent"
    override val colorCategoryBackground = "Screen Background"
    override val colorCategoryCard = "Card & Surface Container"
    override val colorCategoryTextPrimary = "Primary Text & Headers"
    override val colorCategoryTextMuted = "Muted Secondary Text"
    override val colorCategoryBorder = "Card Borders & Outlines"
    override val colorCategoryStatusGood = "Compliant / Good Status"
    override val colorCategoryStatusTransit = "Driving / Transit Status"
    override val colorCategoryStatusWarning = "14h Warning Status"
    override val colorCategoryStatusViolation = "Violation Red Status"
    override val resetAllColorsButton = "Reset All Custom Colors"
    override val geocoderAndroidOsNotice = "Terminal address geocoding queries the native Android OS System Geocoder (Google Play Services location provider) only when this button is clicked. All other app features remain 100% offline."

    override val legallyRequiredProfileTitle = "LEGALLY REQUIRED COMPLIANCE PROFILE"
    override val legallyRequiredSubtitle = "Mandatory DOT § 395.1(e)(1) / NSC Standard 13 Recordkeeping"
    override val includeNotesInPdfLabel = "Include Shift Notes in Report"
    override val shiftNotesLabel = "Shift Remarks & Notes"
    override val customizeThemeColorsButton = "Customize Theme Colors"
    override val carrierUsdotRequiredError = "DOT# or Canadian equivalent ID is required"

    // 100% Offline Capability Notice & Subsystems
    override val offlineAssuranceTitle = "100% ON-DEVICE & PRIVATE (NO CLOUD TRACKING)"
    override val offlineAssuranceSubtitle = "This application is designed from the ground up for strict privacy, complete data sovereignty, and reliable operation in remote areas without cellular reception."
    override val offlineFeatureItems = listOf(
        "Room SQLite Database" to "All shift records, 14-hour timers, and driver profiles stored 100% on-device.",
        "Vehicle Fuel & Mileage Tracker" to "Local fuel log, automated MPG / L/100km economy calculations, and CSV / PDF exports.",
        "HOS 14-Hour Shift & 150 Air-Mile Radius" to "Precision short-haul countdown timers and 150 air-mile radius boundary calculations run locally.",
        "Official DOT & NSC PDF Reports" to "Vector PDF generation operates completely offline with standard Android print spooler.",
        "DVIR Vehicle Inspections" to "Pre-trip and post-trip safety checklists generated and saved locally.",
        "Driver Payday & Overtime Engine" to "Weekly overtime and daily overtime gross earnings computed locally on device.",
        "Secure Local Backups" to "Encrypted .bak export and restore with pre-import safety backups and duplicate detection.",
        "Solar Astronomy Engine" to "Astronomical sunrise and sunset calculations run entirely on-device using local NOAA algorithms.",
        "Zero-Tracking Privacy Guarantee" to "Zero analytics, zero tracking SDKs, zero cloud telemetry. Your records never leave this device."
    )
    override val coordinateLookupNoticeTitle = "Optional Coordinate Lookup Notice"

    // Fuel & Mileage Tracker
    override val fuelTrackerTitle = "FUEL & MILEAGE TRACKER"
    override val fuelTrackerSubtitleCanada = "Canada NSC Metric Log (L / 100km)"
    override val fuelTrackerSubtitleUs = "US DOT Short-Haul Log (MPG)"
    override val fuelConfigureThresholds = "Configure Thresholds"
    override val fuelAvgEconomy = "AVERAGE ECONOMY"
    override val fuelBaselinePending = "Needs 2nd Fill-Up for MPG"
    override val fuelTotalSpend = "TOTAL SPEND"
    override val fuelTotalVolumeFormat = "Total Volume: %,.1f %s"
    override val fuelFillUpsRecordedFormat = "%d Fill-ups Recorded"
    override val fuelThresholdsCardTitle = "FUEL ECONOMY COLOR TARGETS"
    override val fuelThresholdsDescCanada = "Set L/100km thresholds (lower is better):\n• Green: Economy ≤ Target\n• Amber: Economy between Target and Warning\n• Alert (Red): Economy > Warning"
    override val fuelThresholdsDescUs = "Set MPG thresholds (higher is better):\n• Green: Economy ≥ Target\n• Amber: Economy between Warning and Target\n• Alert (Red): Economy < Warning"
    override val fuelTargetL100kmLabel = "Target L/100km (Green ≤)"
    override val fuelWarningL100kmLabel = "Warning L/100km (Amber ≤)"
    override val fuelTargetMpgLabel = "Target MPG (Green ≥)"
    override val fuelWarningMpgLabel = "Warning MPG (Amber ≥)"
    override val fuelSaveThresholdsButton = "Save Thresholds"
    override val fuelThresholdsSavedFeedback = "Fuel thresholds saved"
    override val fuelQuickFuelDashboardTitle = "Show Quick Fuel Fill on Main Dashboard"
    override val fuelQuickFuelDashboardSubtitle = "Adds an instant fuel log button directly beneath the duty status on the main Shift dashboard."
    override val fuelLogFillUpButton = "LOG FUEL FILL-UP"
    override val fuelExportPdfButton = "Export PDF"
    override val fuelExportCsvButton = "Spreadsheet (CSV)"
    override val fuelLogsSectionTitle = "FUEL FILL-UP LOGS"
    override val fuelEntriesCountFormat = "%d entries"
    override val fuelNoLogsTitle = "No Fuel Logs Yet"
    override val fuelNoLogsDesc = "Log your first fill-up to establish your odometer baseline. Subsequent fill-ups will automatically compute your vehicle fuel economy."
    override val fuelDeleteDialogTitle = "Delete Fuel Entry?"
    override val fuelDeleteDialogText = "Are you sure you want to delete the fuel entry on %s at odometer %s?"
    override val fuelFillUpRecorded = "Fuel fill-up recorded"

    // Fuel Fill Dialog
    override val fuelFillDialogTitle = "LOG FUEL FILL-UP"
    override val fuelFillDialogSubtitleCanada = "Canadian Metric Rules (Litres • L/100km)"
    override val fuelFillDialogSubtitleUs = "US Standard Rules (Gallons • MPG)"
    override val fuelTotalCost = "TOTAL COST"
    override val fuelEstimatedEconomyFormat = "ESTIMATED %s"
    override val fuelInitialBaseline = "First Fill-Up (Starting Point)"
    override val fuelFillDateButtonFormat = "Fill Date: %s"
    override val fuelOdometerLabelCanada = "Current Odometer (km) *"
    override val fuelOdometerLabelUs = "Current Odometer (miles) *"
    override val fuelOdometerPlaceholder = "e.g. 125430"
    override val fuelQuantityPlaceholderCanada = "e.g. 350.0"
    override val fuelQuantityPlaceholderUs = "e.g. 100.5"
    override val fuelPricePlaceholderCanada = "e.g. 1.65"
    override val fuelPricePlaceholderUs = "e.g. 3.89"
    override val fuelStationLabel = "Station Name"
    override val fuelStationPlaceholderCanada = "e.g. Petro-Pass, Esso"
    override val fuelStationPlaceholderUs = "e.g. Pilot Flying J, Love's"
    override val fuelCityStateLabelCanada = "City, Province"
    override val fuelCityStateLabelUs = "City, State"
    override val fuelCityStatePlaceholderCanada = "e.g. Windsor, ON"
    override val fuelCityStatePlaceholderUs = "e.g. Toledo, OH"
    override val fuelVehicleLabel = "Vehicle / Unit #"
    override val fuelNotesLabel = "Notes (Optional)"
    override val fuelErrorOdometer = "Please enter a valid odometer reading."
    override val fuelErrorQuantity = "Please enter a valid volume (%s)."
    override val fuelErrorPrice = "Please enter a valid price per unit."
    override val fuelSaveFillUpButton = "Save Fill-Up"
    override val fuelCancelButton = "Cancel"
    override val fuelNoEntriesToExport = "No fuel entries to export"
    override val fuelExportError = "Export error: %s"
    override val fuelUnspecifiedLocation = "Unspecified Location"
    override val fuelUnitNumberPrefix = "Unit: %s"
    override val fuelOdometerHeader = "ODOMETER"
    override val fuelVolumeHeaderCanada = "VOLUME (L)"
    override val fuelVolumeHeaderUs = "VOLUME (GAL)"
    override val fuelPriceHeader = "PRICE/UNIT"
    override val fuelCostHeader = "TOTAL COST"

    // Missing UI Textbox Placeholders & Common Labels
    override val terminalAddressPlaceholder = "Home terminal or yard address"
    override val odometerReadingPlaceholder = "e.g. 125430"
    override val notesWorkSummaryPlaceholder = "e.g. Local deliveries completed, returned to yard"
    override val dvirOdometerPlaceholder = "e.g. 125500"
    override val dvirDefectsPlaceholder = "Details of defects requiring correction..."
    override val dvirTruckUnitPlaceholder = "e.g. 101"
    override val dvirDriverNamePlaceholder = "Driver full legal name"
    override val trailerSelectOrEnterPlaceholder = "Trailer #"
    override val paydayHourlyRatePlaceholderText = "e.g. 28.50"
    override val paydayDefaultOtMultiplierPlaceholder = "1.5"
    override val paydayDefaultWeeklyHoursPlaceholder = "40.0"
    override val paydayDefaultDailyHoursPlaceholder = "8.0"
    override val paydayHolidayNamePlaceholder = "e.g. Labor Day"
    override val paydayHolidayAmountPlaceholder = "150.00"
    override val paydayFlatDayRatePlaceholder = "e.g. 250.00"
    override val paydayPerDiemPlaceholder = "e.g. 85.00"
    override val signInTitle = "Start Shift — Report for Duty"
    override val signOutTitle = "End Shift — Release From Duty"
    override val terminalLocationRequired = "Home Terminal / Yard Address *"
    override val truckNumberField = "Truck #"
    override val trailerNumberField = "Trailer #"
    override val persistentNotificationTitle = "Persistent On-Duty Notification"
    override val persistentNotificationSubtitle = "Show ongoing duty timer in system tray while on duty (Default: ON)."
    override val pullUpDotInspection = "Pull Up DOT Inspection Screen"
    override val pullUpNscInspection = "Pull Up NSC Inspection Screen"
    override val terminalReportingDesc = "Official home terminal or yard address for § 395.1(e)(1) 150-air mile exemption records and DOT inspection timecard."
    override val notifServiceEngineTitle = "1337 Air Mile Log • Background Service"
    override val notifServiceEngineDesc = "Keeps your main 14-hour shift card updating in the background while driving or locked."
    override val notifServiceEngineBigText = "Android requires this background service so your main 14-hour countdown card can update silently at the top of your screen."
    override val settingsNotifTestAlert = "Test Alert"
    override val settingsNotifPriorityButton = "Priority"
    override val samsungPinToTopTitle = "Samsung One UI: Hidden under 'More'?"
    override val samsungPinToTopDesc = "On Samsung One UI, 'Alert' is your priority setting (already active). To show full cards on your lock screen instead of '+ more', set Lock screen notifications to 'Details'."
    override val samsungPinToTopButton = "Pin to Top"
    override val wizardSamsungTitle = "Samsung Galaxy • Keep Pinned at Top"
    override val wizardSamsungDesc = "On Samsung One UI, '%s' is already set to 'Alert' (high priority). If your 14-hour clock card is hidden behind '+ more' on your lock screen, set Lock screen notifications to 'Details'."
    override val wizardSamsungButton = "Configure Display Priority"
    override val samsungPriorityDialogTitle = "Samsung Notification Priority"
    override val samsungPriorityDialogMessage = "Your notification settings are already at maximum priority:\n\n• \"Alert\" IS Samsung's Priority Option: Having \"Alert\" selected (radio button filled) gives this channel top priority. There is no separate \"Priority\" button.\n• Modern Samsung One UI does not minimize \"Alert\" channels.\n\nWhy you might see \"+ more\":\n• Lock Screen: Samsung defaults the lock screen to \"Icons only\", hiding ongoing cards behind \"+ more\". To see the full timer, set Lock screen notifications to \"Details\".\n• Status Bar: Go to Notifications ➔ Advanced settings ➔ Show notification icons ➔ \"All notifications\"."
    override val samsungPriorityDialogOpenSettings = "Open Categories"
    override val samsungLockScreenButton = "Lock Screen Notification Settings"

    // Zero-Hardcoded-Strings Audit Additions
    override val exemptionRadiusCanadaLabel = "160 km Radius"
    override val exemptionRadiusUsLabel = "150 Air-Mile (172.6 mi)"
    override val restFirstShiftNoPrevSignOut = "First shift / No previous sign out"
    override val geofenceStatusUpdated = "Updated"
    override val geofenceStatusFixUnavailable = "Fix unavailable"
    override val geofenceLimitCanada = "160 km"
    override val geofenceLimitUs = "172.6 statutory miles (150 air miles)"
    override val fuelUnknownDate = "Unknown Date"
    override val fuelVolShortLitres = "L"
    override val fuelVolShortGallons = "gal"
    override val notifChannelServiceName = "Duty Background Service"
    override val notifChannelServiceDesc = "Internal service keeping active on-duty tracking alive in the background"
    override val notifGpsPrefixFormat = "GPS: %s"
    override val notifTestAlertTitle = "1337 Air Mile Log • Test Alert"
    override val notifTestAlertDesc = "Notifications active! The 14-hour duty timer will display here when on-duty."
    override val notifTestAlertBigText = "Notifications are active and configured properly! The 14-hour countdown ticker and truck duty timer will show here whenever you are signed in on duty."
    override val notifChannelBackupName = "Automatic Backups & Compliance Archives"
    override val notifChannelBackupDesc = "Notifications for completed scheduled backups and data exports"
    override val notifActionShareSend = "Share / Send"
    override val backupErrorInvalidArchiveFormat = "Invalid file format. Not a valid 1337 Air Mile backup archive."
    override val backupErrorChecksumMismatch = "Archive corrupted or altered (SHA-256 checksum mismatch)."
    override val backupErrorUnableOpenOutput = "Unable to open output destination for writing."
    override val backupErrorUnableOpenSelected = "Unable to open selected backup file."
    override val backupErrorSaveFileFailed = "Failed to save backup file."
    override val backupErrorInspectFileFailed = "Failed to inspect backup file."
    override val backupImportBuildFormat = "Build #%d (%s)"
    override val refreshActionDesc = "Refresh"
    override val pdfMetaShiftsSummaryFormat = "%d Shifts (%s)"
    override val pdfMetaDvirsSummaryFormat = "%d DVIRs"
    override val pdfMetaPayWeeksSummaryFormat = "%d Pay Wks"
    override val pdfMetaFuelSummaryFormat = "%d Fuel"
    override val profileFallbackDriverName = "Driver"
    override val pinErrorIncorrectForDriverFormat = "Incorrect 4-digit PIN for %s"
    override val mergeErrorIncorrectSourcePinFormat = "Incorrect PIN for source profile (%s)"
    override val mergeErrorIncorrectDestPinFormat = "Incorrect PIN for destination profile (%s)"
    override val mergeSuccessIntoDestFormat = "Successfully merged records into %s"
    override val mergeErrorSameProfile = "Source and Destination profiles must be different."
    override val mergeErrorSourcePinRequired = "Please enter the PIN for the source profile."
    override val mergeErrorDestPinRequired = "Please enter the PIN for the destination profile."
    override val mergeSuccessDefault = "Profiles successfully merged"
    override val mergeErrorFailedDefault = "Merge failed. Please check PIN(s)."
    override val pinDialogDefaultTitle = "Enter Driver PIN"
    override val pinBackspaceDesc = "Backspace"
    override val pinProtectedDesc = "PIN Protected"
    override val loadCounterRatePerLoadFormat = "$%.2f/load"
    override val loadCounterEstimatedPayFormat = "Est: $%.2f"
    override val dvirCompletePreTripNowButton = "Complete Pre-Trip DVIR Now"
    override val dashboardMotorCarrierFallback = "Motor Carrier"
    override val dashboardProfileNotConfigured = "Profile Not Configured"
    override val nscCycle1ShortLabel = "NSC Cycle 1"
    override val removeTrailerFromShiftDescFormat = "Remove trailer %s from shift"
    override val selectSavedTrailerDesc = "Select saved trailer"
    override val radarLayerBadgeFormat = "LAYER %d: %s"
    override val radarGpsPositionTerminalFormat = "GPS Position: %.5f°N, %.5f°W  •  Terminal: %.5f°N, %.5f°W"
    override val dotReportPrecedingShiftLineFormat = "%s | In: %s | Out: %s | Duty: %s | Base: %s"
    override val dotShareSubjectCanadaFormat = "NSC 160 km Short-Haul Time Record - %s"
    override val dotShareSubjectUsFormat = "FMCSA 150 Air-Mile Time Record - %s"
    override val dotShareChooserTitleCanada = "Share NSC Time Record"
    override val dotShareChooserTitleUs = "Share DOT Time Record"
    override val dvirBadgeRepairedCertified = "REPAIRED / CERTIFIED"
    override val dvirCertifiedByPrefix = "Certified By:"
    override val dvirMechanicNotesFormat = "Mechanic Notes: %s"
    override val dvirRepairCertNoticeCanada = "Before operating a vehicle with noted defects, a mechanic or authorized carrier agent must certify that the defect has been repaired or does not affect safe operation (NSC Standard 13)."
    override val dvirRepairCertNoticeUs = "Under 49 CFR § 396.11(a)(3), before requiring or permitting a driver to operate a vehicle with reported defects, the motor carrier or mechanic must certify that the defect has been repaired or that repair is unnecessary for safe operation."
    override val dvirPopupSubtitleCanada = "NSC Standard 13 Daily Vehicle Inspection"
    override val dvirPopupSubtitleUs = "FMCSA § 396.11 Driver Vehicle Inspection Report"
    override val dvirAllItemsSatisfactoryHeader = "ALL SAFETY ITEMS SATISFACTORY"
    override val dvirDefectsRecordedCountFormat = "%d DEFECT(S) RECORDED"
    override val dvirCertifiedSafeUnderFormat = "Vehicle certified safe to operate under %s"
    override val dvirSignCertNoticeCanada = "Pursuant to Canadian NSC Standard 13, the driver must complete a daily vehicle inspection and sign certifying the vehicle is safe to operate or defects have been noted."
    override val dvirSignCertNoticeUs = "Pursuant to 49 CFR § 396.11, the driver must sign the report certifying that in their judgment the safety components are in good working order or defects have been noted."
    override val dvirErrorTruckRequired = "Truck number is required. Please enter your Truck #."
    override val dvirErrorTrailerRequired = "Trailer number is required. Please enter your Trailer #."
    override val dvirSignatureOnFileFallback = "Driver Signature On File"
    override val dvirCertifySubmitSatisfactoryButton = "Certify & Submit DVIR (Satisfactory)"
    override val dvirSubmitWithDefectsButton = "Submit DVIR with Defects"
    override val dvirUnitTruckFormat = "Truck #%s"
    override val dvirUnitTrailerFormat = "Trailer #%s"
    override val logsHeaderTitleCanada = "160 KM SHORT-HAUL TIME RECORDS"
    override val logsHeaderTitleUs = "150 AIR MILE TIME RECORDS"
    override val logsFilterCurrentMonthFormat = "Current: %s (%d)"
    override val logsFilterPreviousMonthFormat = "Previous: %s (%d)"
    override val logsFilterOlderCountFormat = "Older (%d)"
    override val logsFilterOlderLabel = "Older"
    override val logsStatOnDutyDays = "ON-DUTY DAYS"
    override val logsStatDistance = "DISTANCE"
    override val logsEmptyAll = "No duty logs recorded yet"
    override val logsEmptyForMonthFormat = "No duty logs found for %s"
    override val logsOlderMonthsDropdownDesc = "Older months dropdown"
    override val paySummaryDaysWorkedFormat = "%d Days Worked"
    override val paySummaryTotalLoadsFormat = "%d Total Loads"
    override val paySummaryManualHoursFormat = "%.1f Manual Hrs"
    override val paySummaryTotalHoursFormat = "%.1f Total Hrs"
    override val payBreakdownDailyCalcFormat = "%d days × $%.2f: $%.2f"
    override val payBreakdownLoadCalcFormat = "%d loads × $%.2f: $%.2f"
    override val payBreakdownHourlyCalcFormat = "Reg: $%.2f + OT: $%.2f"
    override val payMiscHolidaySummaryFormat = "Misc/Holiday: +$%.2f"
    override val payEstTaxesDeductionFormat = "-$%.2f Est. Taxes"
    override val payCombinedTaxRateFormat = "Combined Rate: %.2f%%"
    override val payRatePerDayFormat = "$%.2f / day"
    override val payRatePerLoadFormat = "$%.2f / load"
    override val payDayLoadTotalFormat = "$%.2f total"
    override val payLoggedShiftsThisWeekTitle = "LOGGED SHIFTS THIS WEEK"
    override val payRatePerHourFormat = "$%.2f / hr"
    override val payManualDayBreakdownFormat = "Reg: %.1f hrs • OT: %.1f hrs • $%.2f"
    override val payLoggedShiftBreakdownFormat = "%.1f hrs (Reg: %.1f, OT: %.1f)"
    override val decreaseDesc = "Decrease"
    override val increaseDesc = "Increase"
    override val wizardErrorDriverNameRequiredCanada = "Please enter your Driver Legal Name to comply with SOR/2005-313."
    override val wizardErrorDriverNameRequiredUs = "Please enter your Driver Legal Name to comply with 49 CFR § 395.8(c)."
    override val wizardErrorTerminalAddressRequired = "Please enter your Home Terminal reporting address."
    override val placeholderDriverExample = "e.g. John Doe"
    override val placeholderTerminalAddressCanada = "e.g. 1000 Intermodal Dr, Brampton, ON"
    override val placeholderTerminalAddressUs = "e.g. 1200 Clark Ave, Detroit, MI"
    override val wizardGpsFixFormat = "GPS Fix: %.5f°N, %.5f°W (%s)"
    override val wizardGpsUnavailableMessage = "GPS unavailable — please enter your actual terminal address above."
    override val placeholderTruckUnitExample = "e.g. Unit 408"
    override val placeholderTrailerUnit = "Van 53"
    override val carrierNumberShortPrefixCanadaFormat = "NSC/CVOR: %s"
    override val carrierNumberShortPrefixUsFormat = "USDOT: %s"
    override val placeholderCarrierName = "e.g. Acme Transport LLC"
    override val placeholderCarrierNumber = "e.g. 1234567"
    override val placeholderCityState = "City, State"
    override val shiftInProgressOnDuty = "In Progress (On Duty)"
    override val shiftEditInvalidDateTimeError = "Invalid input: Please use valid date and time formats."
    override val addMissingShiftSubtitleCanada = "Backfill a completed short-haul shift timecard (SOR/2005-313 s. 77(3)):"
    override val addMissingShiftSubtitleUs = "Backfill a completed short-haul shift timecard (§ 395.1(e)(1)):"
    override val offDutyDayHiddenInputsNotice = "24-hour off-duty rest recorded. Equipment and odometer inputs are hidden."
    override val selectStartDateDesc = "Select Start Date"
    override val selectEndDateDesc = "Select End Date"
    override val selectStartTimeDesc = "Select Start Time"
    override val selectEndTimeDesc = "Select End Time"
    override val clearTrailerDesc = "Clear trailer"
    override val clearAdditionalTrailersDesc = "Clear additional trailers"
    override val settingsRoadsideDescCanada = "Official tamper-evident timecard view for law enforcement and NSC / CVOR inspectors, showing today's reporting/release times, home terminal, and preceding 14 days on-duty records (SOR/2005-313 s. 77(3))."
    override val settingsRoadsideDescUs = "Official tamper-evident timecard view for law enforcement and DOT officers, showing today's reporting/release times, primary terminal location, and preceding 7 days on-duty records (§ 395.1(e)(1))."
    override val settingsTerminalCoordsStored = "Coordinates stored for this terminal (Geofencing active)"
    override val settingsTerminalCoordsChangedPrompt = "Terminal address changed — tap lookup to grab updated coordinates"
    override val settingsTzSetFormat = "Home Terminal Time Zone set to %s."
    override val settingsTzReturnedAuto = "Home Terminal Time Zone returned to Automatic."
    override val editCarrierDesc = "Edit Carrier"
    override val deleteCarrierDesc = "Delete Carrier"
    override val deleteTrailerDesc = "Delete Trailer"
    override val removeActionDesc = "Remove"
    override val deleteProfileDesc = "Delete Profile"
    override val changeLanguageDesc = "Change Language"
    override val editColorCategoryDescFormat = "Edit %s"
    override val settingsDefaultTrailerFormat = "Default Trailer: %s"
    override val settingsSavedTrailersCountFormat = "Saved Fleet Trailers (%d registered)"
    override val notifStatusTrackingShift = "Active • Tracking On-Duty Shift"
    override val notifStatusStandby = "Standby • Activates when signed in on duty"
    override val notifTestAlertSentToast = "Test alert sent! Check notification drawer."
    override val notifTestAlertFailedFormat = "Unable to post test notification: %s"
    override val settingsBatteryOptimizedTitle = "Battery: Optimized (Samsung One UI)"
    override val settingsBatteryOptimizedDesc = "Set to 'Unrestricted' so the duty timer is never killed in the background."
    override val settingsBatteryUnrestrictButton = "Unrestrict"
    override val settingsTapToChangeLanguage = "Tap to change language"
    override val settingsJurisdictionDropdownCanada = "🇨🇦 Canada — 160 km Radius (SOR/2005-313)"
    override val settingsJurisdictionDropdownUs = "🇺🇸 USA — 150 Air-Mile (49 CFR § 395.1(e)(1))"
    override val settingsCycle70h8dChip = "70 Hours / 8 Days (7-day carrier)"
    override val settingsCycle60h7dChip = "60 Hours / 7 Days"
    override val solarBadgeCustomSolar = "Custom Solar"
    override val solarDaylightActiveBanner = "DAYLIGHT ACTIVE — Light Theme Applied"
    override val solarNightActiveBanner = "NIGHT ACTIVE — OLED Dark Theme Applied"
    override val solarSunriseFormat = "☀️ Sunrise: %s"
    override val solarSunsetFormat = "🌙 Sunset: %s"
    override val solarPresetHeaderLabel = "Solar Location Preset (East to West by Time Zone):"
    override val solarCustomCoordsFormat = "📍 Custom Coordinates (%.5f°N, %.5f°W)"
    override val solarHomeTerminalCoordsFormat = "📍 %s (%.5f°N, %.5f°W)"
    override val solarStoredTerminalSuffix = "Stored Terminal"
    override val solarUseHomeTerminalCoordsFormat = "Use Home Terminal Coordinates (%.5f°N, %.5f°W)"
    override val solarUsingStoredHomeTerminalNotice = "Using stored Home Terminal coordinates for Auto Theme"
    override val solarCoordsDisclaimer = "NOAA solar coordinates are used strictly for sunrise/sunset theme switching and never modify your Home Terminal coordinates."
    override val presetDetroitDefault = "Detroit (default)"
    override val countryCanadaName = "Canada"
    override val countryUsaName = "USA"
    override val customDaylightPaletteName = "Custom Daylight Palette"
    override val customNightPaletteName = "Custom Night Palette"
    override val customizeIndividualElementsFormat = "Customize Individual UI Elements (%s):"
    override val presetLightDefaultDesc = "Original factory crisp light theme with amber safety accents"
    override val presetHighContrastDayDesc = "Maximum outdoor visibility with pure white background and solid black text"
    override val presetHighwayCobaltDay = "Highway Cobalt Day"
    override val presetHighwayCobaltDayDesc = "Clean daylight theme with vibrant royal cobalt blue accents"
    override val presetInspectionEmeraldDay = "Inspection Emerald Day"
    override val presetInspectionEmeraldDayDesc = "Crisp daytime theme with prominent inspection green accents"
    override val presetFleetSlateDay = "Fleet Slate Day"
    override val presetFleetSlateDayDesc = "Neutral daylight theme with industrial steel slate tones"
    override val presetSaradominDay = "Saradomin (Divine Blue & Gold) Day"
    override val presetSaradominDayDesc = "Divine royal blue with radiant holy gold accents and celestial light styling"
    override val presetZamorakDay = "Zamorak (Chaos Crimson & Ash) Day"
    override val presetZamorakDayDesc = "Chaotic crimson red with volcanic ash tones and fiery daytime contrast"
    override val presetGuthixDay = "Guthix (Balance Emerald & Bronze) Day"
    override val presetGuthixDayDesc = "Equilibrium natural emerald green paired with terrestrial bronze accents"
    override val presetZarosDay = "Zaros (Ancient Shadow Purple) Day"
    override val presetZarosDayDesc = "Imperial shadow purple of the Ancient pantheon on crisp daylight parchment"
    override val presetBandosDay = "Bandos (War Ogre Olive & Iron) Day"
    override val presetBandosDayDesc = "Brutal war ogre olive-khaki accented with forged iron trim"
    override val presetArmadylDay = "Armadyl (Law Aviansie Sky Cyan) Day"
    override val presetArmadylDayDesc = "Celestial law and justice aviansie sky cyan with pristine white plumage highlights"
    override val presetDarkOledDefaultDesc = "Original factory OLED true black theme with amber safety accents"
    override val presetHighContrastNightDesc = "Zero glare pitch black with razor-sharp white borders and luminous accents"
    override val presetHighwayCobaltNight = "Highway Cobalt Night"
    override val presetHighwayCobaltNightDesc = "Deep slate night theme with vivid highway cobalt accents"
    override val presetInspectionEmeraldNight = "Inspection Emerald Night"
    override val presetInspectionEmeraldNightDesc = "Dark neutral theme with glowing emerald compliance indicators"
    override val presetSignalOrangeNight = "Signal Orange Night"
    override val presetSignalOrangeNightDesc = "Heavy-duty night theme with high-visibility caution orange accents"
    override val presetFleetCharcoalNight = "Fleet Charcoal Night"
    override val presetFleetCharcoalNightDesc = "Balanced charcoal dark theme with steel slate accents"
    override val presetSaradominNight = "Saradomin (Divine Blue & Gold) Night"
    override val presetSaradominNightDesc = "Divine royal blue with radiant holy gold borders on obsidian dark card surfaces"
    override val presetZamorakNight = "Zamorak (Chaos Crimson & Ash) Night"
    override val presetZamorakNightDesc = "Chaotic crimson glow with volcanic ash charcoal and deep shadow background"
    override val presetGuthixNight = "Guthix (Balance Emerald & Bronze) Night"
    override val presetGuthixNightDesc = "Luminous emerald balance and dark bronze trim on deep nocturnal nature darks"
    override val presetZarosNight = "Zaros (Ancient Shadow Purple) Night"
    override val presetZarosNightDesc = "Ancient shadow empire royal purple glowing against an absolute obsidian void"
    override val presetBandosNight = "Bandos (War Ogre Olive & Iron) Night"
    override val presetBandosNightDesc = "Forged iron night with high-visibility battle khaki-olive indicators"
    override val presetArmadylNight = "Armadyl (Law Aviansie Sky Cyan) Night"
    override val presetArmadylNightDesc = "Law and sky cyan aviansie luminescence over deep twilight aeronautical darks"
    override val regInfoBoxTitleCanada = "FULL CANADIAN 160 KM EXEMPTION REGULATIONS"
    override val regInfoBoxBodyCanada = "• 160 km Operating Radius: Driver operates exclusively within a 160-kilometer radius of the home terminal (SOR/2005-313 s. 77(3)).\n\n• 14-Hour On-Duty Constraint: Driver does not exceed 14 hours of total on-duty time in a work shift (s. 13(2)).\n\n• 16-Hour Elapsed Window: Driving is prohibited after 16 hours have elapsed from the start of the work shift (s. 13(3)).\n\n• 8 Consecutive Hours Off-Duty: Driver takes at least 8 consecutive hours of off-duty rest prior to each work shift.\n\n• ELD Mandate Exemption: Qualified short-haul drivers operating under the 160 km exemption are legally exempt from standard ELDs and RODS logbooks."
    override val regInfoBoxTitleUs = "FULL FMCSA 150 AIR-MILE EXEMPTION REGULATIONS"
    override val regInfoBoxBodyUs = "• 150 Air-Mile Radius: Driver operates exclusively within a 150 nautical air-mile radius (~172.6 statute miles) of the designated normal work reporting location (49 CFR § 395.1(e)(1)).\n\n• 14 Consecutive Hour Limit: Driver returns to the normal work reporting location and is released from duty within 14 consecutive hours.\n\n• 10 Consecutive Hours Off-Duty: At least 10 consecutive hours off duty must separate each 14-hour on-duty shift.\n\n• 30-Minute Rest Break Exemption: Qualified drivers operating under § 395.1(e)(1) are completely exempt from mandatory 30-minute breaks.\n\n• ELD Mandate Exemption: Qualified short-haul drivers are legally exempt from using Electronic Logging Devices (ELDs) and standard RODS logbook grids."
}
