package com.example.project.domain

import android.content.Context
import android.graphics.Bitmap
import com.example.project.ai.WasteResult
import com.example.project.data.local.ScanDao
import com.example.project.data.local.ScanEntity
import com.example.project.data.repository.CampusLeaderboardRepository
import com.example.project.data.repository.FirebaseTelemetryRepository
import com.example.project.data.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class SaveScanUseCase @Inject constructor(
    private val scanDao: ScanDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val firebaseTelemetryRepository: FirebaseTelemetryRepository,
    @param:ApplicationContext private val context: Context
) {
    suspend operator fun invoke(bitmap: Bitmap?, result: WasteResult): Long = withContext(Dispatchers.IO) {
        val imagePath = if (bitmap != null) {
            val file = File(context.filesDir, "scan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            file.absolutePath
        } else {
            ""
        }

        val entity = ScanEntity(
            imagePath = imagePath,
            itemName = result.itemName,
            binType = result.binType,
            confidence = result.confidence,
            timestamp = System.currentTimeMillis(),
            userCorrectedBin = null,
            offlineGuess = result.isOfflineGuess
        )
        val insertedId = scanDao.insertScan(entity)
        userPreferencesRepository.recordScanEvent()
        val ecoPoints = CampusLeaderboardRepository.pointsForResult(result)
        userPreferencesRepository.awardEcoPointsToSelectedBlock(
            points = ecoPoints,
            incrementScanCount = !result.notWaste
        )
        firebaseTelemetryRepository.logScanAndSyncLeaderboard(result, ecoPoints)
        insertedId
    }
}
