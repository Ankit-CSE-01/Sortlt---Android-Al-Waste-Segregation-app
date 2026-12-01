package com.example.project

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.ai.GeminiWasteClassifier
import com.example.project.ai.RicPlasticCode
import com.example.project.data.model.BinType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeminiWasteClassifierTest {

    @Test
    fun parseJsonResponse_handlesObjectAndArrayAndFences() {
        val classifier = GeminiWasteClassifier(apiKey = "test-key")

        val objectJson = """
            ```json
            {
              "itemName": "Plastic Water Bottle",
              "binType": "DRY_RECYCLABLE",
              "confidence": 0.96,
              "reason": "Clean PET bottle.",
              "disposalTip": "Crush and drop in Blue bin.",
              "isRecyclable": true,
              "notWaste": false,
              "ricCode": {
                "code": 1,
                "polymer": "PET",
                "symbolVisible": true,
                "notes": "♳ PET #1 stamped on bottle base."
              }
            }
            ```
        """.trimIndent()
        val parsedObj = classifier.parseJsonResponse(objectJson)
        assertEquals("Plastic Water Bottle", parsedObj.itemName)
        assertEquals(BinType.DRY_RECYCLABLE, parsedObj.binType)
        assertTrue(parsedObj.isRecyclable)
        assertFalse(parsedObj.notWaste)
        assertNotNull(parsedObj.ricDetection)
        assertEquals(RicPlasticCode.PET, parsedObj.ricDetection?.ricCode)
        assertTrue(parsedObj.ricDetection?.symbolVisible == true)

        val arrayJson = """
            [{
              "itemName": "Banana Peel",
              "binType": "WET_ORGANIC",
              "confidence": 0.92,
              "reason": "Organic fruit peel.",
              "disposalTip": "Put in Green compost bin.",
              "isRecyclable": false,
              "notWaste": false
            }]
        """.trimIndent()
        val parsedArr = classifier.parseJsonResponse(arrayJson)
        assertEquals("Banana Peel", parsedArr.itemName)
        assertEquals(BinType.WET_ORGANIC, parsedArr.binType)
    }

    @Test
    fun formatReadableError_extractsApiMessageWithoutSerializationTrace() {
        val classifier = GeminiWasteClassifier(apiKey = "test-key")
        val rawException = Exception(
            """
            Unexpected Response:
            {
              "error": {
                "code": 404,
                "message": "models/gemini-1.5-flash is not found for API version v1beta",
                "status": "NOT_FOUND"
              }
            }
            kotlinx.serialization.MissingFieldException: Field 'details' is required
            """.trimIndent()
        )
        val formatted = classifier.formatReadableError(rawException)
        assertTrue(formatted.contains("Gemini API (404):"))
        assertFalse(formatted.contains("MissingFieldException"))
    }

    @Test
    fun classify_liveApiCall_succeedsOnAndroid() = runBlocking {
        val bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply { color = Color.BLUE }
        canvas.drawRect(32f, 20f, 96f, 110f, paint)

        val classifier = GeminiWasteClassifier()
        val result = classifier.classify(bitmap)
        assertTrue(
            "Expected live Gemini classify to succeed, but failed with: ${result.exceptionOrNull()?.message}",
            result.isSuccess
        )
    }
}
