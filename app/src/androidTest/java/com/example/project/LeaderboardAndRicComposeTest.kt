package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ai.RicDetection
import com.example.project.ai.RicPlasticCode
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBlock
import com.example.project.data.model.CampusBlockCategory
import com.example.project.data.model.CampusLeaderboardEntry
import com.example.project.ui.EcoDuelState
import com.example.project.ui.screens.LeaderboardContent
import com.example.project.ui.screens.ResultScreen
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LeaderboardAndRicComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun resultScreen_displaysRicPlasticCodeCard() {
        val bottleResult = WasteResult(
            itemName = "PET Water Bottle",
            binType = BinType.DRY_RECYCLABLE,
            confidence = 0.97f,
            reason = "Clear PET bottle.",
            disposalTip = "Crush and place in Blue bin.",
            isRecyclable = true,
            ricDetection = RicDetection(
                ricCode = RicPlasticCode.PET,
                symbolVisible = true,
                notes = "Embossed ♳ 1 PET symbol detected on bottle base."
            )
        )

        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = bottleResult,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("RIC #1 • PET / PETE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Widely Recyclable").assertIsDisplayed()
        composeTestRule.onNodeWithText("Symbol Detected").assertIsDisplayed()
    }

    @Test
    fun leaderboardContent_displaysHostelDuelAndFilters() {
        val bh4 = CampusBlock("bh_4", "BH-4", "Boys Hostel 4 (BH-4)", CampusBlockCategory.HOSTEL, 2480, 186, 94)
        val gh2 = CampusBlock("gh_2", "GH-2", "Girls Hostel 2 (GH-2)", CampusBlockCategory.HOSTEL, 2455, 182, 91)
        val entries = listOf(
            CampusLeaderboardEntry(bh4, 2495, 15, 187, 1, isUserBlock = true),
            CampusLeaderboardEntry(gh2, 2455, 0, 182, 2, isUserBlock = false)
        )
        var lastCategory: CampusBlockCategory? = null

        composeTestRule.setContent {
            SortItTheme {
                LeaderboardContent(
                    entries = entries,
                    allBlocks = listOf(bh4, gh2),
                    selectedCategory = null,
                    userEntry = entries.first(),
                    ecoDuel = EcoDuelState(entries[0], entries[1], "Weekly Hostel Rivalry • BH-4 vs. GH-2"),
                    onSelectCategory = { lastCategory = it },
                    onSelectUserBlock = {},
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("LPU Eco-Challenge").assertIsDisplayed()
        composeTestRule.onNodeWithText("Weekly Hostel Rivalry • BH-4 vs. GH-2").assertIsDisplayed()
        composeTestRule.onNodeWithText("YOU").assertIsDisplayed()

        composeTestRule.onNodeWithText("Departments").performClick()
        assertEquals(CampusBlockCategory.DEPARTMENT, lastCategory)
    }
}
