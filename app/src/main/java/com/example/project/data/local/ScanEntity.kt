package com.example.project.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.project.data.model.BinType

@Entity(tableName = "scan_history")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,
    val itemName: String,
    val binType: BinType,
    val confidence: Float,
    val timestamp: Long,
    val userCorrectedBin: BinType? = null,
    val offlineGuess: Boolean = false
)
