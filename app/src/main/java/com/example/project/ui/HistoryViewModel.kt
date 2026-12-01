package com.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.ai.WasteResult
import com.example.project.data.local.ScanDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val scanDao: ScanDao
) : ViewModel() {

    val scanHistory: StateFlow<List<WasteResult>> = scanDao.getAllScans().map { entities ->
        entities.map { entity ->
            WasteResult(
                id = entity.id,
                itemName = entity.itemName,
                binType = entity.userCorrectedBin ?: entity.binType,
                confidence = entity.confidence,
                reason = "Scanned on ${java.util.Date(entity.timestamp)}",
                disposalTip = "Refer to campus guide.",
                isRecyclable = entity.binType.name.contains("RECYCLABLE"),
                isOfflineGuess = entity.offlineGuess,
                notWaste = false,
                timestamp = entity.timestamp
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun deleteScan(result: WasteResult) {
        viewModelScope.launch {
            scanDao.deleteScanById(result.id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            scanDao.deleteAllScans()
        }
    }
}
