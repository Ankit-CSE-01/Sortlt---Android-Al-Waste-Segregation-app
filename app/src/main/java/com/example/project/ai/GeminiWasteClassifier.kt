package com.example.project.ai

import android.graphics.Bitmap
import com.example.project.BuildConfig
import com.example.project.data.model.BinType
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import org.json.JSONArray
import org.json.JSONObject

/**
 * GEMINI WASTE CLASSIFIER:
 *
 * Uses active Gemini Flash models via the Gemini Developer API.
 * The API key is loaded from local.properties (or environment) via BuildConfig.GEMINI_API_KEY.
 */
class GeminiWasteClassifier(
    private val apiKey: String = BuildConfig.GEMINI_API_KEY
) : WasteClassifier {

    companion object {
        // Prioritized active models; falls back automatically on 404/503/transient errors.
        private val MODEL_CANDIDATES = listOf(
            "gemini-3-flash-preview",
            "gemini-3.8-flash",
            "gemini-3.5-flash",
            "gemini-3.1-flash-lite",
            "gemini-3.5-flash-lite"
        )
    }

    // Schema is provided via the system prompt for guaranteed JSON
    private val responseSchemaStr = """
        {
          "type": "object",
          "properties": {
            "itemName": { "type": "string" },
            "binType": { "type": "string", "enum": ["WET_ORGANIC", "DRY_RECYCLABLE", "E_WASTE", "HAZARDOUS", "SANITARY", "NON_RECYCLABLE"] },
            "confidence": { "type": "number" },
            "reason": { "type": "string" },
            "disposalTip": { "type": "string" },
            "isRecyclable": { "type": "boolean" },
            "notWaste": { "type": "boolean" },
            "deconstructionParts": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "partName": { "type": "string" },
                  "material": { "type": "string" },
                  "targetBin": { "type": "string", "enum": ["WET_ORGANIC", "DRY_RECYCLABLE", "E_WASTE", "HAZARDOUS", "SANITARY", "NON_RECYCLABLE"] },
                  "instruction": { "type": "string" }
                },
                "required": ["partName", "targetBin", "instruction"]
              }
            },
            "ricCode": {
              "type": "object",
              "properties": {
                "code": { "type": "integer", "enum": [1, 2, 3, 4, 5, 6, 7] },
                "polymer": { "type": "string" },
                "symbolVisible": { "type": "boolean" },
                "notes": { "type": "string" }
              },
              "required": ["code"]
            }
          },
          "required": ["itemName", "binType", "confidence", "reason", "disposalTip", "isRecyclable", "notWaste"]
        }
    """.trimIndent()

    private fun createModel(modelName: String): GenerativeModel {
        return GenerativeModel(
            modelName = modelName,
            apiKey = com.example.project.BuildConfig.GEMINI_API_KEY,
            systemInstruction = content {
                text(
                    "You are an expert Indian municipal waste segregation consultant " +
                    "following the Solid Waste Management (SWM) Rules 2016. " +
                    "Analyze the provided image and classify the primary waste item into exactly one of these bins: " +
                    "WET_ORGANIC, DRY_RECYCLABLE, E_WASTE, HAZARDOUS, SANITARY, or NON_RECYCLABLE. " +
                    "If multiple items exist, pick the most prominent one and mention others in the reason. " +
                    "If the item is a composite item made of separable components (such as a coffee cup with lid & sleeve, a parcel box with plastic tape & thermocol, a food delivery container with organic leftovers, or a coconut with straw), " +
                    "provide the breakdown in the 'deconstructionParts' array detailing each separated part and which bin it belongs to. " +
                    "Also inspect plastic packaging closely for a Resin Identification Code (RIC) recycling triangle symbol (♳-♹ / numbers 1-7 or polymer codes PET, HDPE, PVC, LDPE, PP, PS, OTHER). " +
                    "If an RIC symbol is visible OR the item is clearly identifiable plastic packaging, include 'ricCode' with integer 'code' (1-7), 'polymer', 'symbolVisible' (true if the triangle/number is visibly seen on the packaging, false if inferred from the packaging material), and brief 'notes'. Omit 'ricCode' for non-plastic items like food, electronics, or paper. " +
                    "If the image is completely blurry or contains no waste, set notWaste to true. " +
                    "Return ONLY a single valid JSON object (not an array) matching this schema: $responseSchemaStr"
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.1f // Low temperature for consistent JSON output
            },
            safetySettings = listOf(
                SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.ONLY_HIGH)
            )
        )
    }

    override suspend fun classify(bitmap: Bitmap): Result<WasteResult> {
        if (apiKey.isBlank()) {
            return Result.failure(Exception("Gemini API key is not configured. Please add gemini.api.key in local.properties."))
        }

        val promptContent = content {
            image(bitmap)
            text("Classify this waste item.")
        }

        var lastException: Exception? = null
        for (modelName in MODEL_CANDIDATES) {
            try {
                val response = createModel(modelName).generateContent(promptContent)
                val jsonText = response.text
                if (jsonText.isNullOrEmpty()) {
                    lastException = Exception("Empty response from AI ($modelName)")
                    continue
                }
                return Result.success(parseJsonResponse(jsonText))
            } catch (e: Exception) {
                lastException = e
                if (isNonRetryableAuthError(e)) {
                    break
                }
            }
        }

        val readableMsg = formatReadableError(lastException)
        return Result.failure(Exception(readableMsg, lastException))
    }

    private fun isNonRetryableAuthError(e: Exception): Boolean {
        val msg = e.message.orEmpty()
        return msg.contains("API_KEY_INVALID", ignoreCase = true) ||
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ||
            msg.contains("\"code\": 401") ||
            msg.contains("\"code\": 403")
    }

    internal fun formatReadableError(e: Exception?): String {
        val raw = e?.localizedMessage ?: e?.message ?: return "Unknown Gemini error."
        val jsonStart = raw.indexOf('{')
        val jsonEnd = raw.lastIndexOf('}')
        if (jsonStart in 0 until jsonEnd) {
            try {
                val root = JSONObject(raw.substring(jsonStart, jsonEnd + 1))
                val errorObj = root.optJSONObject("error") ?: root
                val code = errorObj.optInt("code", -1)
                val message = errorObj.optString("message", "")
                if (message.isNotBlank()) {
                    return if (code > 0) "Gemini API ($code): $message" else message
                }
            } catch (_: Exception) {
                // Fall back to cleaned raw message
            }
        }
        return raw.substringBefore("kotlinx.serialization.").trim().ifEmpty { raw }
    }

    internal fun parseJsonResponse(jsonString: String): WasteResult {
        // Strip markdown fences if AI returned ```json ... ``` or ``` ... ```
        val cleanJson = jsonString.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val jsonObject = if (cleanJson.startsWith("[")) {
            JSONArray(cleanJson).optJSONObject(0)
                ?: throw IllegalStateException("Empty JSON array in AI response")
        } else {
            JSONObject(cleanJson)
        }

        val notWaste = jsonObject.optBoolean("notWaste", false)
        if (notWaste) {
            return WasteResult(
                itemName = "No waste detected",
                binType = BinType.NON_RECYCLABLE,
                confidence = 1.0f,
                reason = "The image doesn't appear to contain a recognizable waste item.",
                disposalTip = "Please ensure the waste item is well-lit and centered in the frame.",
                isRecyclable = false,
                notWaste = true
            )
        }

        val itemName = jsonObject.optString("itemName", "Unknown Item")
        val binTypeStr = jsonObject.optString("binType")
        val binType = BinType.fromString(binTypeStr)
        val confidence = jsonObject.optDouble("confidence", 0.0).toFloat()
        val reason = jsonObject.optString("reason", "No reason provided.")
        val disposalTip = jsonObject.optString("disposalTip", binType.disposalInstructions)
        val isRecyclable = jsonObject.optBoolean("isRecyclable", false)

        val partsList = mutableListOf<WasteDeconstructionPart>()
        val partsArray = jsonObject.optJSONArray("deconstructionParts")
        if (partsArray != null) {
            for (i in 0 until partsArray.length()) {
                val partObj = partsArray.optJSONObject(i) ?: continue
                val partName = partObj.optString("partName", "Part ${i + 1}")
                val material = partObj.optString("material", "Mixed Material")
                val targetBinStr = partObj.optString("targetBin")
                val targetBin = BinType.fromString(targetBinStr)
                val instruction = partObj.optString("instruction", targetBin.disposalInstructions)
                partsList.add(
                    WasteDeconstructionPart(
                        partName = partName,
                        material = material,
                        targetBin = targetBin,
                        instruction = instruction
                    )
                )
            }
        }

        val ricDetection = parseRicDetection(jsonObject)

        return WasteResult(
            itemName = itemName,
            binType = binType,
            confidence = confidence,
            reason = reason,
            disposalTip = disposalTip,
            isRecyclable = isRecyclable,
            isOfflineGuess = false,
            notWaste = false,
            deconstructionParts = partsList,
            ricDetection = ricDetection
        )
    }

    private fun parseRicDetection(jsonObject: JSONObject): RicDetection? {
        val ricObj = jsonObject.optJSONObject("ricCode") ?: return null
        val codeInt = ricObj.optInt("code", -1).takeIf { it in 1..7 }
        val polymer = ricObj.optString("polymer", "")
        val resolvedCode = RicPlasticCode.fromCode(codeInt)
            ?: RicPlasticCode.fromString(polymer)
            ?: return null
        val symbolVisible = ricObj.optBoolean("symbolVisible", false)
        val notes = ricObj.optString("notes", "").trim()
        return RicDetection(
            ricCode = resolvedCode,
            symbolVisible = symbolVisible,
            notes = notes
        )
    }
}
