package com.example.project.data.model

data class CampusBinLocation(
    val id: String,
    val name: String,
    val buildingName: String,
    val floorOrSpot: String,
    val binType: BinType,
    val acceptedItemsSummary: String,
    val distanceMeters: Int,
    val walkingTimeMinutes: Int,
    val operatingHours: String,
    val latitude: Double,
    val longitude: Double,
    val isSpecialKiosk: Boolean = false
)
