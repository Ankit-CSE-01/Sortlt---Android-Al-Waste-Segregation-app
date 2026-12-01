package com.example.project

import com.example.project.data.model.LpuProfileValidator
import com.example.project.data.model.LpuStudentProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LpuProfileValidatorUnitTest {

    @Test
    fun validator_acceptsValidLpuStudentInputs() {
        val result = LpuProfileValidator.validate(
            name = "Ankit Sharma",
            regId = "12214567",
            email = "ankit.12214567@lpu.in",
            password = "secret123"
        )
        assertTrue(result.isValid)
    }

    @Test
    fun validator_rejectsInvalidRegIdEmailAndShortPassword() {
        val result = LpuProfileValidator.validate(
            name = "A",
            regId = "1234",
            email = "not-an-email",
            password = "123"
        )
        assertFalse(result.isValid)
        assertNotNull(result.nameError)
        assertNotNull(result.regIdError)
        assertNotNull(result.emailError)
        assertNotNull(result.passwordError)
    }

    @Test
    fun zoneMapping_mapsAllHostelsAndDayScholar() {
        assertEquals("bh_4", LpuStudentProfile.toLeaderboardBlockId("BH-4"))
        assertEquals("bh_7", LpuStudentProfile.toLeaderboardBlockId("BH-7"))
        assertEquals("gh_2", LpuStudentProfile.toLeaderboardBlockId("GH-2"))
        assertEquals("gh_6", LpuStudentProfile.toLeaderboardBlockId("GH-6"))
        assertEquals("block_38", LpuStudentProfile.toLeaderboardBlockId("Day Scholar"))
    }
}
