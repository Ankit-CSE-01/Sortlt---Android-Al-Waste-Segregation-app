package com.example.project.ai

import android.graphics.Bitmap

interface WasteClassifier {
    suspend fun classify(bitmap: Bitmap): Result<WasteResult>
}
