package com.example.project

import com.example.project.location.CampusLocationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationHaversineUnitTest {

    @Test
    fun haversineDistance_fromLpuMainGateToUniMall_isRealistic() {
        // Main Gate 1 (31.2536, 75.7037) to UniMall Block 13 (31.2538, 75.7042)
        val meters = CampusLocationProvider.calculateHaversineMeters(
            31.2536,
            75.7037,
            31.2538,
            75.7042
        )
        assertTrue("Expected ~45-65m, got $meters", meters in 35..80)
        assertEquals(1, CampusLocationProvider.estimateWalkingMinutes(meters))
    }

    @Test
    fun haversineDistance_fromLpuMainGateToBh4_isFurtherThanUniMall() {
        val toUniMall = CampusLocationProvider.calculateHaversineMeters(31.2536, 75.7037, 31.2538, 75.7042)
        val toBh4 = CampusLocationProvider.calculateHaversineMeters(31.2536, 75.7037, 31.2560, 75.7075)
        assertTrue(toBh4 > toUniMall)
        assertTrue(CampusLocationProvider.estimateWalkingMinutes(toBh4) >= 4)
    }
}
