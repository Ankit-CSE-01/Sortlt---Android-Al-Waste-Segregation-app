package com.example.project.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.ai.WasteResult
import com.example.project.data.local.ScanDao
import com.example.project.data.model.AppFeedbackCategory
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinType
import com.example.project.data.repository.ClassifierRepository
import com.example.project.data.repository.FirebaseTelemetryRepository
import com.example.project.data.repository.UserPreferencesRepository
import com.example.project.domain.SaveScanUseCase
import com.example.project.network.NetworkStatusMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScanUiState {
    object Idle : ScanUiState
    object Capturing : ScanUiState
    object Processing : ScanUiState
    data class Success(
        val result: WasteResult,
        val bitmap: Bitmap?,
        val savedScanId: Long = 0L
    ) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val classifierRepository: ClassifierRepository,
    private val saveScanUseCase: SaveScanUseCase,
    private val scanDao: ScanDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val firebaseTelemetryRepository: FirebaseTelemetryRepository,
    networkStatusMonitor: NetworkStatusMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    val showMilestonePrompt: StateFlow<Boolean> = combine(
        scanDao.getTotalScansCount(),
        userPreferencesRepository.milestoneFeedbackDismissed
    ) { scanCount, dismissed ->
        scanCount >= 5 && !dismissed
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val isOfflineMode: StateFlow<Boolean> = combine(
        networkStatusMonitor.isOnline,
        userPreferencesRepository.forceOfflineMode
    ) { isOnline, forceOffline ->
        !isOnline || forceOffline
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = !networkStatusMonitor.isCurrentlyOnline()
    )

    private val _isFlashEnabled = MutableStateFlow(false)
    val isFlashEnabled: StateFlow<Boolean> = _isFlashEnabled.asStateFlow()

    fun toggleFlash() {
        _isFlashEnabled.value = !_isFlashEnabled.value
    }

    fun processCapturedBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            
            val classificationResult = classifierRepository.classifyImage(bitmap)
            
            if (classificationResult.isSuccess) {
                val wasteResult = classificationResult.getOrNull()
                if (wasteResult != null) {
                    val savedId = saveScanUseCase(bitmap, wasteResult)
                    _uiState.value = ScanUiState.Success(
                        result = wasteResult.copy(id = savedId),
                        bitmap = bitmap,
                        savedScanId = savedId
                    )
                } else {
                    _uiState.value = ScanUiState.Error("Failed to parse AI response.")
                }
            } else {
                val err = classificationResult.exceptionOrNull()
                if (err != null) {
                    firebaseTelemetryRepository.recordNonFatalError("scan_classification", err)
                }
                val errorMsg = err?.localizedMessage ?: "Unknown classification error."
                _uiState.value = ScanUiState.Error(errorMsg)
            }
        }
    }

    fun markResultHelpful() {
        val currentState = _uiState.value as? ScanUiState.Success
        viewModelScope.launch {
            userPreferencesRepository.recordAiHelpful()
            if (currentState != null) {
                firebaseTelemetryRepository.uploadAiFeedback(
                    itemName = currentState.result.itemName,
                    predictedBin = currentState.result.binType,
                    correctedBin = null,
                    isHelpful = true,
                    isOfflineGuess = currentState.result.isOfflineGuess
                )
            }
        }
    }

    fun correctScanResult(newBinType: BinType) {
        val currentState = _uiState.value as? ScanUiState.Success ?: return
        val originalBin = currentState.result.binType
        val updatedResult = currentState.result.copy(
            binType = newBinType,
            isRecyclable = newBinType == BinType.DRY_RECYCLABLE,
            disposalTip = newBinType.disposalInstructions
        )
        _uiState.value = currentState.copy(result = updatedResult)

        viewModelScope.launch {
            if (currentState.savedScanId > 0L) {
                scanDao.updateUserCorrectedBin(currentState.savedScanId, newBinType)
            }
            userPreferencesRepository.recordAiCorrected(currentState.result.itemName, newBinType)
            firebaseTelemetryRepository.uploadAiFeedback(
                itemName = currentState.result.itemName,
                predictedBin = originalBin,
                correctedBin = newBinType,
                isHelpful = false,
                isOfflineGuess = currentState.result.isOfflineGuess
            )
        }
    }

    fun submitQuickMilestoneRating(rating: Int) {
        viewModelScope.launch {
            val entry = AppFeedbackEntry(
                id = System.currentTimeMillis(),
                rating = rating,
                category = AppFeedbackCategory.AI_ACCURACY,
                message = "Quick milestone rating from scan result",
                timestamp = System.currentTimeMillis()
            )
            userPreferencesRepository.addAppFeedback(entry)
            firebaseTelemetryRepository.uploadAppFeedback(entry)
        }
    }

    fun dismissMilestonePrompt() {
        viewModelScope.launch {
            userPreferencesRepository.dismissMilestoneFeedback()
        }
    }

    fun awardDeconstructionBonus() {
        viewModelScope.launch {
            userPreferencesRepository.awardEcoPointsToSelectedBlock(points = 15)
        }
    }

    fun resetState() {
        _uiState.value = ScanUiState.Idle
    }
}
