package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.ui.components.ScannerHudOverlay
import com.example.project.ui.screens.CampusBinLocatorContent
import com.example.project.ui.screens.HistoryScreen
import com.example.project.ui.screens.SettingsContent
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewFeaturesComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun historyScreen_clearAllOpensConfirmationDialogAndCallsCallback() {
        var cleared = false
        val sampleScans = listOf(
            WasteResult(
                id = 1L,
                itemName = "Plastic Bottle",
                binType = BinType.DRY_RECYCLABLE,
                confidence = 0.95f,
                reason = "PET bottle",
                disposalTip = "Crush and recycle",
                isRecyclable = true
            )
        )

        composeTestRule.setContent {
            SortItTheme {
                HistoryScreen(
                    scansList = sampleScans,
                    onDeleteClick = {},
                    onScanClick = {},
                    onClearAllClick = { cleared = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Clear All").performClick()
        composeTestRule.onNodeWithText("Clear All Scan History?").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Clear All").onLast().performClick()
        assertTrue(cleared)
    }

    @Test
    fun scannerHud_showsOfflineMlKitPillWhenOffline() {
        composeTestRule.setContent {
            SortItTheme {
                ScannerHudOverlay(
                    isFlashEnabled = false,
                    onToggleFlash = {},
                    onPickGallery = {},
                    onCaptureClick = {},
                    isOfflineMode = true
                )
            }
        }

        composeTestRule.onNodeWithText("Offline Mode • On-Device ML Kit Active").assertIsDisplayed()
    }

    @Test
    fun settingsContent_showsDarkModeAndStreakReminderControls() {
        composeTestRule.setContent {
            SortItTheme {
                SettingsContent(
                    isOfflineModeOnly = false,
                    isAnalyticsEnabled = false,
                    onOfflineModeChanged = {},
                    onAnalyticsChanged = {},
                    isDarkTheme = true,
                    onDarkThemeChanged = {},
                    isStreakReminderEnabled = true,
                    onStreakReminderChanged = {},
                    onSendTestReminderClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Dark Mode").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daily Eco-Streak Reminder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Send Test Streak Notification").assertIsDisplayed()
    }

    @Test
    fun campusBinLocator_displaysLiveGpsNearestBanner() {
        composeTestRule.setContent {
            SortItTheme {
                CampusBinLocatorContent(
                    locations = emptyList(),
                    searchQuery = "",
                    selectedFilter = null,
                    onSearchQueryChange = {},
                    onSelectFilter = {},
                    userCoordinates = 31.2536 to 75.7037,
                    hasLocationPermission = true
                )
            }
        }

        composeTestRule.onNodeWithText("Nearest to Me • GPS 31.2536, 75.7037").assertIsDisplayed()
    }
}
