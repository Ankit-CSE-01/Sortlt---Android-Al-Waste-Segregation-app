package com.example.project.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.project.ai.GeminiWasteClassifier
import com.example.project.ai.MlKitWasteClassifier
import com.example.project.ai.WasteResult
import com.example.project.network.NetworkStatusMonitor
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClassifierRepository @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val networkStatusMonitor: NetworkStatusMonitor
) {

    private val geminiClassifier = GeminiWasteClassifier()
    private val mlKitClassifier = MlKitWasteClassifier()

    suspend fun classifyImage(bitmap: Bitmap): Result<WasteResult> {
        return try {
            val isForceOffline = userPreferencesRepository.forceOfflineMode.first()
            val isOnline = networkStatusMonitor.isCurrentlyOnline()
            if (isForceOffline || !isOnline) {
                Log.d("ClassifierRepo", "Offline mode active (force=$isForceOffline, online=$isOnline), using on-device ML Kit.")
                val offlineResult = mlKitClassifier.classify(bitmap)
                val item = offlineResult.getOrNull() ?: return offlineResult
                val learnedBin = userPreferencesRepository.getLearnedBinForItem(item.itemName)
                return if (learnedBin != null && learnedBin != item.binType) {
                    Result.success(
                        item.copy(
                            binType = learnedBin,
                            isRecyclable = learnedBin == com.example.project.data.model.BinType.DRY_RECYCLABLE,
                            disposalTip = learnedBin.disposalInstructions,
                            reason = "${item.reason} (Applied your previous bin correction)"
                        )
                    )
                } else {
                    offlineResult
                }
            }

            // Attempt Gemini online classification
            val geminiResult = geminiClassifier.classify(bitmap)
            val resultObject = geminiResult.getOrNull()

            if (geminiResult.isSuccess && resultObject != null) {
                // Return Gemini result, even if it says "notWaste"
                geminiResult
            } else {
                val errorMsg = geminiResult.exceptionOrNull()?.localizedMessage ?: "Unknown Gemini Error"
                Log.w("ClassifierRepo", "Gemini failed ($errorMsg), falling back to offline ML Kit classifier.")
                
                // Return failure directly to the UI instead of falling back to MLKit for diagnostic purposes
                Result.failure(Exception("AI Error: $errorMsg"))
            }
        } catch (e: Exception) {
            Log.e("ClassifierRepo", "Unexpected error during classification, falling back to ML Kit", e)
            Result.failure(e)
        }
    }
}
