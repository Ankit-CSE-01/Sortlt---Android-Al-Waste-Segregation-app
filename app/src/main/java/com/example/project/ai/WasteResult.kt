package com.example.project.ai

import com.example.project.data.model.BinType

data class WasteDeconstructionPart(
    val partName: String,
    val material: String,
    val targetBin: BinType,
    val instruction: String,
    val isChecked: Boolean = false
)

data class WasteResult(
    val id: Long = 0L,
    val itemName: String,
    val binType: BinType,
    val confidence: Float,
    val reason: String,
    val disposalTip: String,
    val isRecyclable: Boolean,
    val isOfflineGuess: Boolean = false,
    val notWaste: Boolean = false,
    val timestamp: Long = 0L,
    val deconstructionParts: List<WasteDeconstructionPart> = emptyList(),
    val ricDetection: RicDetection? = null
) {
    val isComposite: Boolean get() = deconstructionParts.isNotEmpty()
}
