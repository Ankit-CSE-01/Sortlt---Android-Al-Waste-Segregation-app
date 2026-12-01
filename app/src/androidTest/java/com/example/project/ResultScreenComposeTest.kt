package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ai.WasteDeconstructionPart
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.ui.screens.ResultScreen
import com.example.project.ui.theme.SortItTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResultScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleCompositeResult = WasteResult(
        itemName = "Cafeteria Takeaway Cup",
        binType = BinType.DRY_RECYCLABLE,
        confidence = 0.94f,
        reason = "Composite item with separable components.",
        disposalTip = "Disassemble lid, sleeve, and cup.",
        isRecyclable = true,
        deconstructionParts = listOf(
            WasteDeconstructionPart(
                partName = "Plastic Sipper Lid",
                material = "Polypropylene (PP #5)",
                targetBin = BinType.DRY_RECYCLABLE,
                instruction = "Rinse residue and place in Blue bin."
            ),
            WasteDeconstructionPart(
                partName = "Cardboard Heat Sleeve",
                material = "Kraft Cardboard",
                targetBin = BinType.DRY_RECYCLABLE,
                instruction = "Flatten and drop in Blue bin."
            )
        )
    )

    @Test
    fun testResultScreenDisplaysCompositeItemDetails() {
        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = sampleCompositeResult,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {}
                )
            }
        }

        // Verify Hero & Identified Item
        composeTestRule.onNodeWithText("Cafeteria Takeaway Cup").assertIsDisplayed()
        composeTestRule.onNodeWithText("DISPOSE IN").assertIsDisplayed()

        // Verify Deconstruction Checklist is rendered
        composeTestRule.onNodeWithText("Deconstruction Checklist").assertIsDisplayed()
        composeTestRule.onNodeWithText("Plastic Sipper Lid").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cardboard Heat Sleeve").assertIsDisplayed()
        composeTestRule.onNodeWithText("0/2 Sorted").assertIsDisplayed()
    }

    @Test
    fun testCheckingDeconstructionPartsUpdatesProgress() {
        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = sampleCompositeResult,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {}
                )
            }
        }

        // Check the first part: "Plastic Sipper Lid"
        composeTestRule.onNodeWithText("Plastic Sipper Lid").performClick()

        // Progress updates to 1/2 Sorted
        composeTestRule.onNodeWithText("1/2 Sorted").assertIsDisplayed()
    }

    @Test
    fun testAllPartsCheckedShowsCelebrationMessage() {
        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = sampleCompositeResult,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {}
                )
            }
        }

        // Check both parts
        composeTestRule.onNodeWithText("Plastic Sipper Lid").performClick()
        composeTestRule.onNodeWithText("Cardboard Heat Sleeve").performClick()

        // Verify 2/2 Sorted and celebration bonus banner
        composeTestRule.onNodeWithText("2/2 Sorted").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "🎉 Awesome! All components segregated properly. +15 Eco-Points earned!"
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testVoiceGuidanceButtonsExist() {
        composeTestRule.setContent {
            SortItTheme {
                ResultScreen(
                    wasteResult = sampleCompositeResult,
                    onScanAnotherClick = {},
                    onWrongBinClick = {},
                    onShareClick = {}
                )
            }
        }

        // Verify English and Hindi Voice buttons are visible
        composeTestRule.onNodeWithText("EN").assertIsDisplayed()
        composeTestRule.onNodeWithText("हिंदी").assertIsDisplayed()
    }
}
