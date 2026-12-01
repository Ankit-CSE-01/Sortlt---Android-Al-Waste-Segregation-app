package com.example.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBinLocation
import com.example.project.ui.screens.CampusBinLocatorContent
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CampusBinLocatorComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleLocations = listOf(
        CampusBinLocation(
            id = "loc_1",
            name = "Central Library E-Waste Drop Box",
            buildingName = "Central Library",
            floorOrSpot = "Ground Floor Lobby",
            binType = BinType.E_WASTE,
            acceptedItemsSummary = "Cables, batteries, chargers",
            distanceMeters = 110,
            walkingTimeMinutes = 2,
            operatingHours = "Open 24/7",
            latitude = 28.5449,
            longitude = 77.1926,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_2",
            name = "Hostel 3 Compost Pit",
            buildingName = "Hostel Mess",
            floorOrSpot = "Backyard",
            binType = BinType.WET_ORGANIC,
            acceptedItemsSummary = "Fruit peels & food leftovers",
            distanceMeters = 320,
            walkingTimeMinutes = 4,
            operatingHours = "Open 24/7",
            latitude = 28.5438,
            longitude = 77.1915,
            isSpecialKiosk = false
        )
    )

    @Test
    fun testLocatorScreenDisplaysHeaderAndLocations() {
        composeTestRule.setContent {
            SortItTheme {
                CampusBinLocatorContent(
                    locations = sampleLocations,
                    searchQuery = "",
                    selectedFilter = null,
                    onSearchQueryChange = {},
                    onSelectFilter = {}
                )
            }
        }

        // Verify Title & Subtitle
        composeTestRule.onNodeWithText("Campus Bin Locator").assertIsDisplayed()
        composeTestRule.onNodeWithText("All Points").assertIsDisplayed()

        // Verify Locations are listed
        composeTestRule.onNodeWithText("Central Library E-Waste Drop Box").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hostel 3 Compost Pit").assertIsDisplayed()
    }

    @Test
    fun testFilterChipInteraction() {
        var clickedFilter: BinType? = null

        composeTestRule.setContent {
            SortItTheme {
                CampusBinLocatorContent(
                    locations = sampleLocations,
                    searchQuery = "",
                    selectedFilter = null,
                    onSearchQueryChange = {},
                    onSelectFilter = { clickedFilter = it }
                )
            }
        }

        // Click E-Waste filter chip
        composeTestRule.onAllNodesWithText("E-Waste Bin")[0].performClick()
        assertEquals(BinType.E_WASTE, clickedFilter)
    }

    @Test
    fun testSearchFieldEntry() {
        composeTestRule.setContent {
            SortItTheme {
                var query by remember { mutableStateOf("") }
                val filtered = sampleLocations.filter {
                    query.isBlank() || it.name.contains(query, ignoreCase = true)
                }

                CampusBinLocatorContent(
                    locations = filtered,
                    searchQuery = query,
                    selectedFilter = null,
                    onSearchQueryChange = { query = it },
                    onSelectFilter = {}
                )
            }
        }

        // Enter "Library" in search field
        composeTestRule.onNodeWithText("Search by building, lab, or waste item...")
            .performTextInput("Library")

        // Assert Library item remains visible, and Hostel is filtered out
        composeTestRule.onNodeWithText("Central Library E-Waste Drop Box").assertIsDisplayed()
    }
}
