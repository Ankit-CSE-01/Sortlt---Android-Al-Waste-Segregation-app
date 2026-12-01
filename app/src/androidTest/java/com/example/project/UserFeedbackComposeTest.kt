package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ai.WasteResult
import com.example.project.data.model.AppFeedbackCategory
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.BinIssueType
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBinLocation
import com.example.project.ui.screens.CampusBinLocatorContent
import com.example.project.ui.screens.ResultScreen
import com.example.project.ui.screens.SettingsContent
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserFeedbackComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun resultScreen_quickAccurateFeedbackAndMilestonePromptWork() {
        var helpfulClicked = false
        var ratedStars = 0

        val result = WasteResult(
            id = 10L,
            itemName = "PET Bottle",
            binType = BinType.DRY_RECYCLABLE,
            confidence = 0.94f,
            reason = "Clean bottle",
            disposalTip = "Crush and recycle",
            isRecyclable = true
        )

        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = result,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {},
                    onHelpfulClick = { helpfulClicked = true },
                    showMilestonePrompt = true,
                    onMilestoneRate = { ratedStars = it }
                )
            }
        }

        composeTestRule.onNodeWithText("Accurate").performScrollTo().performClick()
        assertTrue(helpfulClicked)
        composeTestRule.onNodeWithText("Thanks! Marked AI classification accurate.").assertIsDisplayed()

        composeTestRule.onNodeWithText("Enjoying SortIt at LPU?").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("5").performScrollTo().performClick()
        assertEquals(5, ratedStars)
    }

    @Test
    fun campusBinLocator_reportIssueDialogSubmitsReport() {
        var reportedId = ""
        var reportedType: BinIssueType? = null
        val sampleBin = CampusBinLocation(
            id = "loc_lpu_1",
            name = "UniMall E-Waste Station",
            buildingName = "UniMall (Block 13)",
            floorOrSpot = "Ground Floor",
            binType = BinType.E_WASTE,
            acceptedItemsSummary = "Cables, batteries",
            distanceMeters = 120,
            walkingTimeMinutes = 2,
            operatingHours = "Open 24/7",
            latitude = 31.2538,
            longitude = 75.7042,
            isSpecialKiosk = true
        )

        composeTestRule.setContent {
            SortItTheme {
                CampusBinLocatorContent(
                    locations = listOf(sampleBin),
                    searchQuery = "",
                    selectedFilter = null,
                    onSearchQueryChange = {},
                    onSelectFilter = {},
                    onSubmitBinReport = { id, _, type, _ ->
                        reportedId = id
                        reportedType = type
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Report").performClick()
        composeTestRule.onNodeWithText("Report Bin Issue").assertIsDisplayed()
        composeTestRule.onNodeWithText("Damaged / Missing Bin").performClick()
        composeTestRule.onNodeWithText("Submit Report").performClick()

        assertEquals("loc_lpu_1", reportedId)
        assertEquals(BinIssueType.BIN_DAMAGED, reportedType)
    }

    @Test
    fun settingsContent_appFeedbackDialogSubmitsCategoryAndMessage() {
        var submittedCategory: AppFeedbackCategory? = null
        var submittedMessage = ""

        composeTestRule.setContent {
            SortItTheme {
                SettingsContent(
                    isOfflineModeOnly = false,
                    isAnalyticsEnabled = false,
                    onOfflineModeChanged = {},
                    onAnalyticsChanged = {},
                    onSubmitAppFeedback = { _, category, msg ->
                        submittedCategory = category
                        submittedMessage = msg
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Send App Feedback").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Bug Report").performClick()
        composeTestRule.onNodeWithText("Your feedback or bug details")
            .performTextInput("Works great in BH-4")
        composeTestRule.onNodeWithText("Submit").performClick()

        assertEquals(AppFeedbackCategory.BUG_REPORT, submittedCategory)
        assertEquals("Works great in BH-4", submittedMessage)
    }

    @Test
    fun settingsContent_viewMySubmissionsShowsFeedbackAndBinReports() {
        val entries = listOf(
            AppFeedbackEntry(1L, 5, AppFeedbackCategory.SUGGESTION, "Great LPU app!", 1700000000000L)
        )
        val reports = listOf(
            BinIssueReport(2L, "loc_1", "UniMall Station", BinIssueType.BIN_FULL, "Full bin", 31.2538, 75.7042, 1700000000000L)
        )

        composeTestRule.setContent {
            SortItTheme {
                SettingsContent(
                    isOfflineModeOnly = false,
                    isAnalyticsEnabled = false,
                    onOfflineModeChanged = {},
                    onAnalyticsChanged = {},
                    appFeedbackEntries = entries,
                    binIssueReports = reports
                )
            }
        }

        composeTestRule.onNodeWithText("View My Submissions (2)").performScrollTo().performClick()
        composeTestRule.onNodeWithText("My Submitted Feedback & Reports").assertIsDisplayed()
        composeTestRule.onNodeWithText("★ 5/5 • Suggestion").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bin Full / Overflowing • UniMall Station").assertIsDisplayed()
    }
}
