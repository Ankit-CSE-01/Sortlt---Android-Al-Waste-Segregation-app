package com.example.project

import com.example.project.ai.RicPlasticCode
import com.example.project.ai.RicRecyclability
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.data.repository.CampusLeaderboardRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RicAndLeaderboardUnitTest {

    @Test
    fun ricFromCodeAndString_mapsAllSevenCodes() {
        assertEquals(RicPlasticCode.PET, RicPlasticCode.fromCode(1))
        assertEquals(RicPlasticCode.HDPE, RicPlasticCode.fromCode(2))
        assertEquals(RicPlasticCode.PVC, RicPlasticCode.fromCode(3))
        assertEquals(RicPlasticCode.LDPE, RicPlasticCode.fromCode(4))
        assertEquals(RicPlasticCode.PP, RicPlasticCode.fromCode(5))
        assertEquals(RicPlasticCode.PS, RicPlasticCode.fromCode(6))
        assertEquals(RicPlasticCode.OTHER, RicPlasticCode.fromCode(7))
        assertNull(RicPlasticCode.fromCode(99))

        assertEquals(RicPlasticCode.PET, RicPlasticCode.fromString("♳ PETE"))
        assertEquals(RicPlasticCode.HDPE, RicPlasticCode.fromString("hdpe"))
        assertEquals(RicPlasticCode.PP, RicPlasticCode.fromString("♷"))
        assertEquals(RicPlasticCode.PS, RicPlasticCode.fromString("Polystyrene"))
        assertEquals(RicPlasticCode.OTHER, RicPlasticCode.fromString("7 - OTHER"))
    }

    @Test
    fun ricRecyclabilityAndTargetBins_followSwmRules() {
        assertEquals(BinType.DRY_RECYCLABLE, RicPlasticCode.PET.targetBin)
        assertEquals(RicRecyclability.WIDELY_RECYCLABLE, RicPlasticCode.PET.recyclability)
        assertEquals(RicRecyclability.CONDITIONALLY_RECYCLABLE, RicPlasticCode.LDPE.recyclability)
        assertEquals(BinType.NON_RECYCLABLE, RicPlasticCode.PS.targetBin)
        assertEquals(RicRecyclability.NON_RECYCLABLE, RicPlasticCode.PS.recyclability)
    }

    @Test
    fun ricInferFromItemText_matchesCommonPackaging() {
        assertEquals(RicPlasticCode.PET, RicPlasticCode.inferFromItemText("Plastic water bottle"))
        assertEquals(RicPlasticCode.LDPE, RicPlasticCode.inferFromItemText("Amul milk pouch"))
        assertEquals(RicPlasticCode.PP, RicPlasticCode.inferFromItemText("Food delivery container"))
        assertEquals(RicPlasticCode.PS, RicPlasticCode.inferFromItemText("Thermocol cup"))
        assertNull(RicPlasticCode.inferFromItemText("Banana peel"))
    }

    @Test
    fun leaderboardPointsForResult_computesExpectedPoints() {
        val recyclable = WasteResult(itemName = "Bottle", binType = BinType.DRY_RECYCLABLE, confidence = 0.9f, reason = "", disposalTip = "", isRecyclable = true)
        val nonRecyclable = WasteResult(itemName = "Wrapper", binType = BinType.NON_RECYCLABLE, confidence = 0.9f, reason = "", disposalTip = "", isRecyclable = false)
        val notWaste = WasteResult(itemName = "None", binType = BinType.NON_RECYCLABLE, confidence = 1.0f, reason = "", disposalTip = "", isRecyclable = false, notWaste = true)

        assertEquals(15, CampusLeaderboardRepository.pointsForResult(recyclable))
        assertEquals(5, CampusLeaderboardRepository.pointsForResult(nonRecyclable))
        assertEquals(0, CampusLeaderboardRepository.pointsForResult(notWaste))
    }
}
