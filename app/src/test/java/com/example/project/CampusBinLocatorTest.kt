package com.example.project

import com.example.project.data.model.BinType
import com.example.project.data.repository.CampusBinRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusBinLocatorTest {

    private val repository = CampusBinRepository()

    @Test
    fun testLocationsLoadedSuccessfully() = runTest {
        val locations = repository.getAllLocations().first()
        assertTrue("LPU Campus locations should not be empty", locations.isNotEmpty())
        assertEquals("Should have 12 curated LPU drop points", 12, locations.size)
    }

    @Test
    fun testSpecialKiosksAvailable() = runTest {
        val locations = repository.getAllLocations().first()
        val ewasteLocations = locations.filter { it.binType == BinType.E_WASTE }
        assertTrue("Should have e-waste kiosks", ewasteLocations.isNotEmpty())
        assertTrue("E-waste location should be marked special kiosk", ewasteLocations.any { it.isSpecialKiosk })
    }

    @Test
    fun testCompostLocationsAvailable() = runTest {
        val locations = repository.getAllLocations().first()
        val compostLocation = locations.find { it.binType == BinType.WET_ORGANIC }
        assertNotNull("Should have wet/organic compost point", compostLocation)
        assertTrue(compostLocation!!.name.contains("Bio-Compost", ignoreCase = true))
    }

    @Test
    fun testSearchFilterLogic() = runTest {
        val locations = repository.getAllLocations().first()
        val libraryQuery = "Library"
        val matched = locations.filter {
            it.name.contains(libraryQuery, ignoreCase = true) ||
            it.buildingName.contains(libraryQuery, ignoreCase = true)
        }
        assertEquals(1, matched.size)
        assertEquals("Central Library (Block 34)", matched.first().buildingName)
    }

    @Test
    fun testLpuUniMallLocations() = runTest {
        val locations = repository.getAllLocations().first()
        val uniMallQuery = "UniMall"
        val matched = locations.filter {
            it.name.contains(uniMallQuery, ignoreCase = true) ||
            it.buildingName.contains(uniMallQuery, ignoreCase = true)
        }
        assertTrue("UniMall should have multiple drop points (E-waste & Food Court)", matched.size >= 2)
        assertTrue("Should contain UniMall Block 13", matched.any { it.buildingName.contains("Block 13") })
    }

    @Test
    fun testAllSixSWM2016BinTypesCoveredInLpu() = runTest {
        val locations = repository.getAllLocations().first()
        val presentTypes = locations.map { it.binType }.toSet()
        assertEquals("All 6 SWM 2016 bin types must be represented across LPU campus", 6, presentTypes.size)
    }
}
