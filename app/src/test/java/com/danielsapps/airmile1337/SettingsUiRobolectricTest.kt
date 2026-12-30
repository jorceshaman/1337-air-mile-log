package com.danielsapps.airmile1337

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import com.danielsapps.airmile1337.data.db.ShortHaulDatabase
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.components.AppInfoFooter
import com.danielsapps.airmile1337.ui.components.GITHUB_SOURCE_RELEASES_URL
import com.danielsapps.airmile1337.ui.components.PdfLanguageSelector
import com.danielsapps.airmile1337.ui.screens.ExportDataScreen
import com.danielsapps.airmile1337.ui.screens.SettingsScreen
import com.danielsapps.airmile1337.ui.theme.MyApplicationTheme
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun pdfLanguageSelector_displaysEnglishFrenchAndSearchableMoreDialogForAll60Languages() {
        var selectedLang by mutableStateOf("en")

        composeTestRule.setContent {
            MyApplicationTheme {
                PdfLanguageSelector(
                    selectedLang = selectedLang,
                    onLangSelected = { selectedLang = it },
                    label = "Official Audit & Export Language"
                )
            }
        }

        composeTestRule.onNodeWithText("Official Audit & Export Language").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_chip_en").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_chip_fr").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_chip_other").assertIsDisplayed()

        // Clicking More opens searchable dialog with all 58 non-English/French languages
        composeTestRule.onNodeWithTag("pdf_lang_chip_other").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_language_more_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_chip_en").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_search_input").performTextReplacement("Spanish")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_lang_option_es").performClick()
        composeTestRule.waitForIdle()
        assertEquals("es", selectedLang)

        // Verify another language (e.g., Japanese) can be picked via More search
        composeTestRule.onNodeWithTag("pdf_lang_chip_other").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_lang_search_input").performTextReplacement("ja")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_lang_option_ja").performClick()
        composeTestRule.waitForIdle()
        assertEquals("ja", selectedLang)
    }

    @Test
    fun exportDataScreen_unifiedPdfDialogDisplaysPresetsAndAuditLanguageSelector() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
        }
        val viewModel = ShortHaulViewModel(context as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                ExportDataScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("export_all_records_pdf_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("csv_scope_all_records").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("csv_scope_past_30_days").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("csv_scope_specific_month").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("open_unified_pdf_dialog_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("unified_pdf_export_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_preset_audit_compliance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_preset_master_backup").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_scope_past_30_days").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_scope_specific_month").performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(hasAnyAncestor(isDialog()) and hasText("Official Audit & Export Language"))
            .performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(hasAnyAncestor(isDialog()) and hasTestTag("pdf_lang_chip_en"))
            .performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(hasAnyAncestor(isDialog()) and hasTestTag("pdf_lang_chip_fr"))
            .performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(hasAnyAncestor(isDialog()) and hasTestTag("pdf_lang_chip_other"))
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun mainAppContainer_hosTabShowsLogsAndDvirOnly_withoutComplianceSubTab() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
        }
        val viewModel = ShortHaulViewModel(context as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_daily").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("daily_sub_tab_logs").assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_sub_tab_dvir").assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_sub_tab_compliance").assertDoesNotExist()
    }

    @Test
    fun settingsScreen_hasFourTabsAndSyncedAppInfoFooterAcrossAllTabs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
        }
        val viewModel = ShortHaulViewModel(context as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                SettingsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        val expectedVersionText = context.getString(
            R.string.app_version_format,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        )
        assertEquals("Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", expectedVersionText)
        composeTestRule.onNodeWithTag("settings_tab_4").assertDoesNotExist()

        for (tabIndex in 0..3) {
            composeTestRule.onNodeWithTag("settings_tab_$tabIndex").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("app_info_card").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("app_name_text").assertIsDisplayed()
            composeTestRule.onNodeWithTag("app_version_text")
                .assertIsDisplayed()
                .assertTextContains(expectedVersionText)
            composeTestRule.onNodeWithTag("app_license_notice_text").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("source_code_github_button").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("privacy_policy_button").assertDoesNotExist()
            composeTestRule.onNodeWithTag("privacy_policy_info_button").assertDoesNotExist()
        }
    }

    @Test
    fun appInfoFooter_displaysLicenseNoticeAndOpensGithubSourceUrl() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val strings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en", context)
        val openedUris = mutableListOf<String>()
        val fakeUriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                openedUris.add(uri)
            }
        }

        composeTestRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalUriHandler provides fakeUriHandler) {
                    AppInfoFooter(strings = strings)
                }
            }
        }

        composeTestRule.waitForIdle()
        val expectedVersionText = context.getString(
            R.string.app_version_format,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        )
        assertEquals("Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", expectedVersionText)
        composeTestRule.onNodeWithTag("app_name_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_version_text")
            .assertIsDisplayed()
            .assertTextContains(expectedVersionText)
        composeTestRule.onNodeWithTag("app_license_notice_text")
            .assertIsDisplayed()
            .assertTextContains("Copyright © 2026 jorceshaman. Licensed under GNU GPLv3 (GPL-3.0).")
        composeTestRule.onNodeWithTag("source_code_github_button")
            .assertIsDisplayed()
            .assertTextContains("Source Code & Releases (GitHub)")
            .performClick()

        assertEquals(listOf(GITHUB_SOURCE_RELEASES_URL), openedUris)
        assertEquals("https://github.com/jorceshaman/1337-air-mile-log", GITHUB_SOURCE_RELEASES_URL)
    }

    @Test
    fun settingsScreen_intervalEntryFields_keepDefaults_andSaveAndClamp1To60Minutes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
            db.shortHaulDao().insertOrUpdateDriverSettings(
                DriverSettingsEntity(
                    id = 1,
                    geofencingEnabled = true
                )
            )
        }
        val viewModel = ShortHaulViewModel(context as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                SettingsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.driverSettings.value.geofencingEnabled
        }

        composeTestRule.onNodeWithTag("settings_tab_3").performClick()
        composeTestRule.waitForIdle()

        // Defaults must be preserved: 1, 55, 20, 4, 45
        composeTestRule.onNodeWithTag("settings_notif_interval_input")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("1")

        composeTestRule.onNodeWithTag("geofence_hub_interval_input")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("55")

        composeTestRule.onNodeWithTag("geofence_corridor_interval_input")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("20")

        composeTestRule.onNodeWithTag("geofence_buffer_interval_input")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("4")

        composeTestRule.onNodeWithTag("geofence_exceeded_interval_input")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("45")

        // Enter custom valid 1-60 values and save via floating Save button
        composeTestRule.onNodeWithTag("settings_notif_interval_input").performScrollTo().performTextReplacement("12")
        composeTestRule.onNodeWithTag("geofence_hub_interval_input").performScrollTo().performTextReplacement("40")
        composeTestRule.onNodeWithTag("geofence_corridor_interval_input").performScrollTo().performTextReplacement("18")
        composeTestRule.onNodeWithTag("geofence_buffer_interval_input").performScrollTo().performTextReplacement("3")
        composeTestRule.onNodeWithTag("geofence_exceeded_interval_input").performScrollTo().performTextReplacement("35")

        composeTestRule.onNodeWithTag("floating_save_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.driverSettings.value.persistentNotificationIntervalMinutes == 12
        }

        val saved = viewModel.driverSettings.value
        assertEquals(12, saved.persistentNotificationIntervalMinutes)
        assertEquals(40, saved.geofencePingIntervalLayer1Minutes)
        assertEquals(18, saved.geofencePingIntervalLayer2Minutes)
        assertEquals(3, saved.geofencePingIntervalLayer3Minutes)
        assertEquals(35, saved.geofencePingIntervalLayer4Minutes)

        // Out-of-range values clamp to 1..60 when saved
        composeTestRule.onNodeWithTag("settings_notif_interval_input").performScrollTo().performTextReplacement("0")
        composeTestRule.onNodeWithTag("geofence_hub_interval_input").performScrollTo().performTextReplacement("99")
        composeTestRule.onNodeWithTag("floating_save_settings_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.driverSettings.value.persistentNotificationIntervalMinutes == 1 &&
                viewModel.driverSettings.value.geofencePingIntervalLayer1Minutes == 60
        }

        assertEquals(1, viewModel.driverSettings.value.persistentNotificationIntervalMinutes)
        assertEquals(60, viewModel.driverSettings.value.geofencePingIntervalLayer1Minutes)
    }

    @Test
    fun settingsScreen_floatingSaveButtonLiftsAboveKeyboardWhenImeOpens() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
        }
        val viewModel = ShortHaulViewModel(context as Application)

        lateinit var rootView: android.view.View

        composeTestRule.setContent {
            rootView = androidx.compose.ui.platform.LocalView.current
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }

        composeTestRule.waitForIdle()
        val initialBounds = composeTestRule.onNodeWithTag("floating_save_settings_button")
            .fetchSemanticsNode().boundsInRoot

        composeTestRule.runOnUiThread {
            val imeInsets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 400))
                .build()
            ViewCompat.dispatchApplyWindowInsets(rootView.rootView, imeInsets)
        }
        composeTestRule.waitForIdle()

        val imeBounds = composeTestRule.onNodeWithTag("floating_save_settings_button")
            .fetchSemanticsNode().boundsInRoot

        assertTrue(
            "Floating save button should move upward when IME opens (initial bottom=${initialBounds.bottom}, ime bottom=${imeBounds.bottom})",
            imeBounds.bottom < initialBounds.bottom - 200f
        )
    }

    @Test
    fun exportDataScreen_separatesRecentFilesPerTypeShowingOnlyMostRecent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
        }

        val reportsDir = java.io.File(context.cacheDir, "reports").apply { deleteRecursively(); mkdirs() }
        val exportsDir = java.io.File(context.cacheDir, "exports").apply { deleteRecursively(); mkdirs() }
        val backupsDir = java.io.File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
            .apply { deleteRecursively(); mkdirs() }

        val oldPdf = java.io.File(reportsDir, "1337_Old_Report.pdf").apply {
            writeText("old-pdf")
            setLastModified(1_000_000L)
        }
        val newPdf = java.io.File(reportsDir, "1337_Audit_DOT_150Mi_Newest.pdf").apply {
            writeText("new-pdf")
            setLastModified(2_000_000L)
        }
        val oldCsv = java.io.File(exportsDir, "1337_Old_Fuel.csv").apply {
            writeText("old-csv")
            setLastModified(1_000_000L)
        }
        val newCsv = java.io.File(exportsDir, "1337_Fuel_Newest.csv").apply {
            writeText("new-csv")
            setLastModified(3_000_000L)
        }
        val oldBak = java.io.File(backupsDir, "1337_Old_Backup.bak").apply {
            writeText("old-bak")
            setLastModified(1_000_000L)
        }
        val newBak = java.io.File(backupsDir, "1337_Newest_Backup.bak").apply {
            writeText("new-bak")
            setLastModified(4_000_000L)
        }

        val viewModel = ShortHaulViewModel(context as Application)
        viewModel.exportManager.refreshExportedFiles()

        composeTestRule.setContent {
            MyApplicationTheme {
                ExportDataScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.exportManager.exportedFiles.value.size == 6
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("recent_file_card_pdf").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recent_file_card_csv").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recent_file_card_bak").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recent_file_card_other").assertDoesNotExist()

        composeTestRule.onNodeWithText(newPdf.name).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(newCsv.name).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(newBak.name).performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithText(oldPdf.name).assertDoesNotExist()
        composeTestRule.onNodeWithText(oldCsv.name).assertDoesNotExist()
        composeTestRule.onNodeWithText(oldBak.name).assertDoesNotExist()
        composeTestRule.onNode(hasText("View All Exported Files", substring = true)).assertDoesNotExist()
    }

    @Test
    fun unifiedPdfExportDialog_auditPresetEmitsAuditSuccessMessageNotMasterBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, ShortHaulDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = com.danielsapps.airmile1337.data.repository.ShortHaulRepository(
                db.shortHaulDao(),
                db.fuelDao(),
                db.payWeekDao()
            )
            val testScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.Main.immediate)
            val exportManager = com.danielsapps.airmile1337.util.ExportManager(
                application = context as Application,
                repository = repository,
                scope = testScope,
                getDriverSettings = { DriverSettingsEntity() },
                onDriverSettingsUpdated = {}
            )
            val strings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en", context)
            var capturedSuccess: String? = null
            var capturedError: String? = null

            composeTestRule.setContent {
                MyApplicationTheme {
                    com.danielsapps.airmile1337.ui.components.UnifiedPdfExportDialog(
                        exportManager = exportManager,
                        driverSettings = DriverSettingsEntity(),
                        strings = strings,
                        onSuccessMessage = { capturedSuccess = it },
                        onErrorMessage = { capturedError = it },
                        onDismiss = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("export_all_records_pdf_button").performClick()

            composeTestRule.waitUntil(timeoutMillis = 10_000) {
                capturedSuccess != null || capturedError != null
            }

            assertEquals(null, capturedError)
            assertEquals("Audit Compliance PDF exported successfully!", capturedSuccess)
            assertTrue(capturedSuccess?.contains("Master", ignoreCase = true) == false)
        } finally {
            db.close()
        }
    }

    @Test
    fun exportDataScreen_multiProfileBackupDisplaysAllLanguageSelectorWithMorePicker() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ShortHaulDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
            db.shortHaulDao().insertOrUpdateDriverSettings(
                DriverSettingsEntity(id = 1, driverName = "Driver One", isMultiProfileEnabled = true)
            )
        }
        val viewModel = ShortHaulViewModel(context as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                ExportDataScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.driverSettings.value.isMultiProfileEnabled
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("backup_restore_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(
            hasAnyAncestor(hasTestTag("backup_restore_card")) and hasTestTag("pdf_lang_chip_other")
        ).performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pdf_language_more_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_lang_search_input").performTextReplacement("Polish")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_lang_option_pl").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(
            hasAnyAncestor(hasTestTag("backup_restore_card")) and hasText("Polish", substring = true)
        ).performScrollTo().assertIsDisplayed()
    }
}

