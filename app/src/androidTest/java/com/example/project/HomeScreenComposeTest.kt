package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ui.EcoImpactState
import com.example.project.ui.screens.HomeScreenContent
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleEcoState = EcoImpactState(
        totalScans = 18,
        currentStreak = 4,
        kgDiverted = 2.7f,
        co2SavedKg = 1.44f,
        rankTitle = "Campus Ranger",
        rankBadge = "🛡️",
        rankLevel = 3,
        nextMilestone = 30,
        rankProgress = 0.6f
    )

    @Test
    fun testHomeScreenDisplaysEcoImpactStatsAndStreak() {
        var scanClicked = false

        composeTestRule.setContent {
            SortItTheme {
                HomeScreenContent(
                    ecoState = sampleEcoState,
                    onScanClick = { scanClicked = true },
                    onLocatorClick = {}
                )
            }
        }

        // App Title & Streak
        composeTestRule.onNodeWithText("SortIt").assertIsDisplayed()
        composeTestRule.onNodeWithText("4 Days").assertIsDisplayed()

        // Hero CTA Card
        composeTestRule.onNodeWithText("Scan Waste Item").assertIsDisplayed()
        composeTestRule.onNodeWithText("Scan Waste Item").performClick()
        assertTrue(scanClicked)

        // Impact Metrics
        composeTestRule.onNodeWithText("2.7 kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Landfill Diverted").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.44 kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("CO₂ Saved").assertIsDisplayed()

        // Rank Badge
        composeTestRule.onNodeWithText("Level 3 • Campus Ranger").assertIsDisplayed()

        // Campus Bin Locator Shortcut Card
        composeTestRule.onNodeWithText("Campus Bin Locator & Map").assertIsDisplayed()
    }

    @Test
    fun testTaxonomyExplorerExpandsDetailsOnBinClick() {
        composeTestRule.setContent {
            SortItTheme {
                HomeScreenContent(
                    ecoState = sampleEcoState,
                    onScanClick = {},
                    onLocatorClick = {}
                )
            }
        }

        // Click Dry bin
        composeTestRule.onNodeWithText("Dry").performClick()

        // Verify expanded details are shown
        composeTestRule.onNodeWithText(
            "Tip: Rinse containers & flatten cartons before dropping in the Blue bin."
        ).performScrollTo().assertIsDisplayed()
    }
}
