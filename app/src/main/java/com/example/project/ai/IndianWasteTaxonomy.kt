package com.example.project.ai

import com.example.project.data.model.BinType

object IndianWasteTaxonomy {

    // Keyword to BinType mapping for Offline ML Kit fallback
    val keywordMap = mapOf(
        // Wet/Organic
        "banana" to BinType.WET_ORGANIC,
        "apple" to BinType.WET_ORGANIC,
        "food" to BinType.WET_ORGANIC,
        "fruit" to BinType.WET_ORGANIC,
        "vegetable" to BinType.WET_ORGANIC,
        "leaf" to BinType.WET_ORGANIC,
        "plant" to BinType.WET_ORGANIC,
        "bread" to BinType.WET_ORGANIC,

        // Dry/Recyclable
        "bottle" to BinType.DRY_RECYCLABLE,
        "plastic" to BinType.DRY_RECYCLABLE,
        "paper" to BinType.DRY_RECYCLABLE,
        "cardboard" to BinType.DRY_RECYCLABLE,
        "box" to BinType.DRY_RECYCLABLE,
        "can" to BinType.DRY_RECYCLABLE,
        "glass" to BinType.DRY_RECYCLABLE,
        "cup" to BinType.DRY_RECYCLABLE,
        "notebook" to BinType.DRY_RECYCLABLE,

        // E-Waste
        "battery" to BinType.E_WASTE,
        "phone" to BinType.E_WASTE,
        "electronic" to BinType.E_WASTE,
        "cable" to BinType.E_WASTE,
        "charger" to BinType.E_WASTE,
        "laptop" to BinType.E_WASTE,
        "computer" to BinType.E_WASTE,
        "earphone" to BinType.E_WASTE,

        // Hazardous
        "paint" to BinType.HAZARDOUS,
        "chemical" to BinType.HAZARDOUS,
        "medicine" to BinType.HAZARDOUS,
        "bulb" to BinType.HAZARDOUS,
        "spray" to BinType.HAZARDOUS,
        "aerosol" to BinType.HAZARDOUS,

        // Sanitary
        "diaper" to BinType.SANITARY,
        "pad" to BinType.SANITARY,
        "napkin" to BinType.SANITARY,
        "bandage" to BinType.SANITARY,
        "tissue" to BinType.SANITARY,
        "cotton" to BinType.SANITARY,

        // Non-recyclable
        "wrapper" to BinType.NON_RECYCLABLE,
        "chips" to BinType.NON_RECYCLABLE,
        "snack" to BinType.NON_RECYCLABLE,
        "thermocol" to BinType.NON_RECYCLABLE,
        "foam" to BinType.NON_RECYCLABLE,
        "mirror" to BinType.NON_RECYCLABLE
    )

    fun getBinForKeyword(keyword: String): BinType? {
        val lowerKeyword = keyword.lowercase()
        return keywordMap.entries.find { lowerKeyword.contains(it.key) }?.value
    }
}
