package com.example.project

import com.example.project.ai.IndianWasteTaxonomy
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaxonomyMapperTest {

    @Test
    fun testWetOrganicMapping() {
        val result = IndianWasteTaxonomy.getBinForKeyword("banana")
        assertEquals(BinType.WET_ORGANIC, result)
    }

    @Test
    fun testDryRecyclableMapping() {
        val result = IndianWasteTaxonomy.getBinForKeyword("plastic bottle")
        assertEquals(BinType.DRY_RECYCLABLE, result)
    }

    @Test
    fun testEwasteMapping() {
        val result = IndianWasteTaxonomy.getBinForKeyword("old BATTERY")
        assertEquals(BinType.E_WASTE, result)
    }

    @Test
    fun testHazardousMapping() {
        val paintResult = IndianWasteTaxonomy.getBinForKeyword("spray paint")
        val medResult = IndianWasteTaxonomy.getBinForKeyword("expired medicine")
        assertEquals(BinType.HAZARDOUS, paintResult)
        assertEquals(BinType.HAZARDOUS, medResult)
    }

    @Test
    fun testSanitaryMapping() {
        val napkinResult = IndianWasteTaxonomy.getBinForKeyword("sanitary napkin")
        val diaperResult = IndianWasteTaxonomy.getBinForKeyword("baby diaper")
        assertEquals(BinType.SANITARY, napkinResult)
        assertEquals(BinType.SANITARY, diaperResult)
    }

    @Test
    fun testNonRecyclableMapping() {
        val chipsResult = IndianWasteTaxonomy.getBinForKeyword("chips wrapper")
        val thermocolResult = IndianWasteTaxonomy.getBinForKeyword("thermocol packaging")
        assertEquals(BinType.NON_RECYCLABLE, chipsResult)
        assertEquals(BinType.NON_RECYCLABLE, thermocolResult)
    }

    @Test
    fun testUnknownKeywordReturnsNull() {
        val unknown = IndianWasteTaxonomy.getBinForKeyword("space spaceship asteroid")
        assertNull(unknown)
    }

    @Test
    fun testBinTypeFromString() {
        assertEquals(BinType.WET_ORGANIC, BinType.fromString("WET_ORGANIC"))
        assertEquals(BinType.DRY_RECYCLABLE, BinType.fromString("dry_recyclable"))
        assertEquals(BinType.E_WASTE, BinType.fromString("E-Waste Bin"))
        assertEquals(BinType.NON_RECYCLABLE, BinType.fromString("UNKNOWN_XYZ"))
    }

    @Test
    fun testWasteResultWithIdAndTimestamp() {
        val result = WasteResult(
            id = 42L,
            itemName = "Soda Can",
            binType = BinType.DRY_RECYCLABLE,
            confidence = 0.99f,
            reason = "Aluminium beverage can",
            disposalTip = "Rinse before binning",
            isRecyclable = true,
            timestamp = 1700000000000L
        )
        assertEquals(42L, result.id)
        assertEquals(1700000000000L, result.timestamp)
        assertTrue(result.isRecyclable)
    }

    @Test
    fun testCompositeWasteDeconstruction() {
        val parts = listOf(
            com.example.project.ai.WasteDeconstructionPart(
                partName = "Lid",
                material = "PP #5",
                targetBin = BinType.DRY_RECYCLABLE,
                instruction = "Recycle in Blue bin"
            ),
            com.example.project.ai.WasteDeconstructionPart(
                partName = "Cup",
                material = "Waxed paper",
                targetBin = BinType.NON_RECYCLABLE,
                instruction = "Dispose in Black bin"
            )
        )
        val compositeResult = WasteResult(
            itemName = "Coffee Cup",
            binType = BinType.DRY_RECYCLABLE,
            confidence = 0.95f,
            reason = "Composite item",
            disposalTip = "Disassemble",
            isRecyclable = true,
            deconstructionParts = parts
        )
        assertTrue("Should be identified as composite", compositeResult.isComposite)
        assertEquals(2, compositeResult.deconstructionParts.size)
        assertEquals(BinType.DRY_RECYCLABLE, compositeResult.deconstructionParts[0].targetBin)
        assertEquals(BinType.NON_RECYCLABLE, compositeResult.deconstructionParts[1].targetBin)
    }
}
