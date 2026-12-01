package com.example.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.data.model.LpuProfileValidator
import com.example.project.data.model.LpuStudentProfile
import com.example.project.ui.EcoImpactState
import com.example.project.ui.LpuSignInFormState
import com.example.project.ui.screens.HomeScreenContent
import com.example.project.ui.screens.LpuSignInContent
import com.example.project.ui.screens.OnboardingScreen
import com.example.project.ui.theme.SortItTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LpuProfileComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingScreen_allowsInstantContinueAsGuest() {
        var guestClicked = false
        composeTestRule.setContent {
            SortItTheme {
                OnboardingScreen(onFinish = { guestClicked = true })
            }
        }

        composeTestRule.onNodeWithText("Continue as Guest").assertIsDisplayed().performClick()
        assertTrue(guestClicked)
    }

    @Test
    fun lpuSignInContent_displaysValidationAndZoneChips() {
        var selectedZone = ""
        val invalidState = LpuSignInFormState(
            validation = LpuProfileValidator.validate("", "123", "bad", "12")
        )

        composeTestRule.setContent {
            SortItTheme {
                LpuSignInContent(
                    formState = invalidState,
                    onNameChange = {},
                    onRegIdChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onZoneSelected = { selectedZone = it },
                    onSignInClick = {},
                    onContinueAsGuestClick = {},
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("LPU Reg. No. must be 8 digits (e.g. 12214567)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enter a valid email address").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password must be at least 6 characters").assertIsDisplayed()

        composeTestRule.onNodeWithText("Day Scholar").performClick()
        assertEquals("Day Scholar", selectedZone)
    }

    @Test
    fun homeScreen_displaysSignedInStudentNameRegNoAndHostelTag() {
        val profile = LpuStudentProfile(
            isSignedIn = true,
            name = "Priya Verma",
            regId = "12219876",
            email = "priya@lpu.in",
            hostelOrZone = "GH-2"
        )

        composeTestRule.setContent {
            SortItTheme {
                HomeScreenContent(
                    ecoState = EcoImpactState(totalScans = 5, currentStreak = 3),
                    studentProfile = profile,
                    onScanClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("GH-2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Priya Verma • Reg. 12219876").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hostel/Zone: GH-2 • Eco-Impact Streak Synced").assertIsDisplayed()
    }
}
