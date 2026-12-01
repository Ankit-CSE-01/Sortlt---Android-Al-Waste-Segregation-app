package com.example.project.ai

import com.example.project.data.model.BinType

enum class RicRecyclability(val label: String, val colorHex: Long) {
    WIDELY_RECYCLABLE("Widely Recyclable", 0xFF2E7D32),
    CONDITIONALLY_RECYCLABLE("Clean & Dry Only", 0xFFF57C00),
    NON_RECYCLABLE("Non-Recyclable (Landfill)", 0xFFD32F2F)
}

/**
 * Standard Resin Identification Codes (RIC 1-7 / ♳-♹) for plastic packaging.
 */
enum class RicPlasticCode(
    val code: Int,
    val symbol: String,
    val shortName: String,
    val fullName: String,
    val targetBin: BinType,
    val recyclability: RicRecyclability,
    val commonExamples: String,
    val disposalGuidance: String
) {
    PET(
        code = 1,
        symbol = "♳",
        shortName = "PET / PETE",
        fullName = "Polyethylene Terephthalate",
        targetBin = BinType.DRY_RECYCLABLE,
        recyclability = RicRecyclability.WIDELY_RECYCLABLE,
        commonExamples = "Water & cold drink bottles, clear food jars",
        disposalGuidance = "Empty liquid, rinse lightly, crush bottle, and drop in Blue Dry Recyclable bin."
    ),
    HDPE(
        code = 2,
        symbol = "♴",
        shortName = "HDPE",
        fullName = "High-Density Polyethylene",
        targetBin = BinType.DRY_RECYCLABLE,
        recyclability = RicRecyclability.WIDELY_RECYCLABLE,
        commonExamples = "Milk jugs, shampoo & detergent bottles, bottle caps",
        disposalGuidance = "Rinse soap or dairy residue and place in Blue Dry Recyclable bin."
    ),
    PVC(
        code = 3,
        symbol = "♵",
        shortName = "PVC",
        fullName = "Polyvinyl Chloride",
        targetBin = BinType.NON_RECYCLABLE,
        recyclability = RicRecyclability.NON_RECYCLABLE,
        commonExamples = "Cling wrap, shrink label sleeves, blister packs",
        disposalGuidance = "Peel PVC shrink sleeves off bottles and discard in Black/Grey Non-Recyclable bin."
    ),
    LDPE(
        code = 4,
        symbol = "♶",
        shortName = "LDPE",
        fullName = "Low-Density Polyethylene",
        targetBin = BinType.DRY_RECYCLABLE,
        recyclability = RicRecyclability.CONDITIONALLY_RECYCLABLE,
        commonExamples = "Milk pouches, bread bags, squeeze bottles, bubble wrap",
        disposalGuidance = "Rinse and dry plastic pouches completely before placing in Blue Dry Recyclable bin."
    ),
    PP(
        code = 5,
        symbol = "♷",
        shortName = "PP",
        fullName = "Polypropylene",
        targetBin = BinType.DRY_RECYCLABLE,
        recyclability = RicRecyclability.WIDELY_RECYCLABLE,
        commonExamples = "Food delivery tubs, yogurt cups, bottle caps, straws",
        disposalGuidance = "Wash out food grease/oil and drop in Blue Dry Recyclable bin."
    ),
    PS(
        code = 6,
        symbol = "♸",
        shortName = "PS",
        fullName = "Polystyrene",
        targetBin = BinType.NON_RECYCLABLE,
        recyclability = RicRecyclability.NON_RECYCLABLE,
        commonExamples = "Thermocol packaging, foam cups, disposable cutlery",
        disposalGuidance = "Do not mix with recyclables; place in Black/Grey Non-Recyclable bin."
    ),
    OTHER(
        code = 7,
        symbol = "♹",
        shortName = "OTHER",
        fullName = "Polycarbonate / Multi-layer / Bioplastic",
        targetBin = BinType.NON_RECYCLABLE,
        recyclability = RicRecyclability.NON_RECYCLABLE,
        commonExamples = "Multi-layer chips packets, laminated pouches, acrylic",
        disposalGuidance = "Multi-layer laminates go in Black/Grey bin unless explicitly marked compostable."
    );

    companion object {
        fun fromCode(code: Int?): RicPlasticCode? {
            if (code == null) return null
            return entries.find { it.code == code }
        }

        fun fromString(raw: String?): RicPlasticCode? {
            if (raw.isNullOrBlank()) return null
            val normalized = raw.trim().uppercase()
            normalized.toIntOrNull()?.let { return fromCode(it) }
            return when {
                normalized.contains("♳") || normalized.contains("PETE") || normalized == "PET" -> PET
                normalized.contains("♴") || normalized.contains("HDPE") -> HDPE
                normalized.contains("♵") || normalized.contains("PVC") -> PVC
                normalized.contains("♶") || normalized.contains("LDPE") -> LDPE
                normalized.contains("♷") || normalized == "PP" || normalized.contains("POLYPROPYLENE") -> PP
                normalized.contains("♸") || normalized == "PS" || normalized.contains("POLYSTYRENE") -> PS
                normalized.contains("♹") || normalized.contains("OTHER") -> OTHER
                else -> {
                    val digit = Regex("[1-7]").find(normalized)?.value?.toIntOrNull()
                    fromCode(digit)
                }
            }
        }

        fun inferFromItemText(text: String): RicPlasticCode? {
            val lower = text.lowercase()
            return when {
                lower.contains("bottle") || lower.contains("pet") -> PET
                lower.contains("shampoo") || lower.contains("detergent") || lower.contains("jug") -> HDPE
                lower.contains("cling") || lower.contains("blister") || lower.contains("pvc") -> PVC
                lower.contains("milk") || lower.contains("pouch") || lower.contains("polybag") -> LDPE
                lower.contains("container") || lower.contains("tub") || lower.contains("yogurt") || lower.contains("straw") -> PP
                lower.contains("thermocol") || lower.contains("foam") || lower.contains("polystyrene") -> PS
                lower.contains("chips") || lower.contains("wrapper") || lower.contains("laminate") -> OTHER
                else -> null
            }
        }
    }
}

data class RicDetection(
    val ricCode: RicPlasticCode,
    val symbolVisible: Boolean = false,
    val notes: String = ""
)
