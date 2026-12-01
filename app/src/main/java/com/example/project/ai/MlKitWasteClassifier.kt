package com.example.project.ai

import android.graphics.Bitmap
import com.example.project.data.model.BinType
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await

class MlKitWasteClassifier : WasteClassifier {

    private val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    override suspend fun classify(bitmap: Bitmap): Result<WasteResult> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val labels = labeler.process(image).await()

            if (labels.isEmpty()) {
                return Result.failure(Exception("No item detected in image."))
            }

            // Find best matching label in our taxonomy
            var bestMatchBin: BinType? = null
            var bestLabelName = ""
            var bestConfidence = 0f

            for (label in labels) {
                val matchedBin = IndianWasteTaxonomy.getBinForKeyword(label.text)
                if (matchedBin != null) {
                    bestMatchBin = matchedBin
                    bestLabelName = label.text
                    bestConfidence = label.confidence
                    break // take the highest confidence match
                }
            }

            if (bestMatchBin == null) {
                // Default fallback if no match is found
                val topLabel = labels.first()
                bestMatchBin = BinType.NON_RECYCLABLE
                bestLabelName = topLabel.text
                bestConfidence = topLabel.confidence
            }

            val parts = generateOfflineDeconstructionParts(bestLabelName)
            val inferredRic = RicPlasticCode.inferFromItemText(bestLabelName)?.let { code ->
                RicDetection(
                    ricCode = code,
                    symbolVisible = false,
                    notes = "Inferred offline from packaging shape; verify stamped triangle ♳–♹ on container."
                )
            }

            val result = WasteResult(
                itemName = bestLabelName.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                binType = bestMatchBin,
                confidence = bestConfidence,
                reason = "Based on offline shape detection.",
                disposalTip = bestMatchBin.disposalInstructions,
                isRecyclable = bestMatchBin == BinType.DRY_RECYCLABLE,
                isOfflineGuess = true,
                notWaste = false,
                deconstructionParts = parts,
                ricDetection = inferredRic
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateOfflineDeconstructionParts(label: String): List<WasteDeconstructionPart> {
        val lower = label.lowercase()
        return when {
            lower.contains("cup") || lower.contains("coffee") -> listOf(
                WasteDeconstructionPart(
                    partName = "Plastic Lid",
                    material = "Polypropylene (PP #5)",
                    targetBin = BinType.DRY_RECYCLABLE,
                    instruction = "Rinse residue and drop in Blue Recyclable bin."
                ),
                WasteDeconstructionPart(
                    partName = "Cardboard Heat Sleeve",
                    material = "Kraft Paperboard",
                    targetBin = BinType.DRY_RECYCLABLE,
                    instruction = "Flatten and drop in Blue bin."
                ),
                WasteDeconstructionPart(
                    partName = "Wax-coated Paper Cup",
                    material = "Poly-lined Paper",
                    targetBin = BinType.NON_RECYCLABLE,
                    instruction = "Contains polyethylene lining; dispose in Black landfill bin."
                )
            )
            lower.contains("bottle") -> listOf(
                WasteDeconstructionPart(
                    partName = "Bottle Body",
                    material = "Clear PET #1",
                    targetBin = BinType.DRY_RECYCLABLE,
                    instruction = "Empty liquid, crush to save space, and place in Blue bin."
                ),
                WasteDeconstructionPart(
                    partName = "Screw Cap & Ring",
                    material = "HDPE #2 Plastic",
                    targetBin = BinType.DRY_RECYCLABLE,
                    instruction = "Can be recycled in Blue bin along with bottle."
                ),
                WasteDeconstructionPart(
                    partName = "PVC Outer Label Sleeve",
                    material = "Shrink Film",
                    targetBin = BinType.NON_RECYCLABLE,
                    instruction = "Remove sleeve and discard in Black bin if non-recyclable."
                )
            )
            lower.contains("box") || lower.contains("cardboard") || lower.contains("package") -> listOf(
                WasteDeconstructionPart(
                    partName = "Corrugated Cardboard Box",
                    material = "Kraft Cardboard",
                    targetBin = BinType.DRY_RECYCLABLE,
                    instruction = "Flatten carton completely and drop in Blue bin."
                ),
                WasteDeconstructionPart(
                    partName = "Adhesive Tape & Plastic Film",
                    material = "BOPP Packing Tape",
                    targetBin = BinType.NON_RECYCLABLE,
                    instruction = "Peel off tape and discard in Black landfill bin."
                )
            )
            else -> emptyList()
        }
    }
}
