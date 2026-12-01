package com.example.project.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class BinType(
    val binName: String,
    val color: Color,
    val icon: ImageVector,
    val description: String,
    val disposalInstructions: String
) {
    WET_ORGANIC(
        binName = "Wet / Organic Bin",
        color = Color(0xFF2E7D32), // Forest Green
        icon = Icons.Default.Eco,
        description = "Biodegradable food, fruit peels, canteen leftovers & tea bags",
        disposalInstructions = "Dispose directly into the Green compost bin without plastic bags."
    ),
    DRY_RECYCLABLE(
        binName = "Dry / Recyclable Bin",
        color = Color(0xFF1976D2), // Royal Blue
        icon = Icons.Default.Recycling,
        description = "Clean plastic bottles, paper, notebooks, cardboard & glass",
        disposalInstructions = "Rinse containers & flatten cartons before dropping in the Blue bin."
    ),
    E_WASTE(
        binName = "E-Waste Bin",
        color = Color(0xFFF57C00), // Amber / Yellow-Black
        icon = Icons.Default.BatteryAlert,
        description = "Batteries, old cables, mobile chargers, earphones & circuit boards",
        disposalInstructions = "Drop at campus e-waste collection kiosk or designated Yellow/Black bin."
    ),
    HAZARDOUS(
        binName = "Hazardous Waste Bin",
        color = Color(0xFFD32F2F), // Bright Red
        icon = Icons.Default.Warning,
        description = "Paints, household chemicals, expired medicines, aerosols & tube lights",
        disposalInstructions = "Keep segregated in a sealed container and drop in the Red hazardous bin."
    ),
    SANITARY(
        binName = "Sanitary Waste Bin",
        color = Color(0xFFC2185B), // Deep Pink / Red Dot
        icon = Icons.Default.MedicalServices,
        description = "Diapers, sanitary napkins, bandages, medical cotton & tissue paper",
        disposalInstructions = "Wrap securely in paper marked with a red dot before disposing."
    ),
    NON_RECYCLABLE(
        binName = "Non-Recyclable Bin",
        color = Color(0xFF424242), // Dark Charcoal Grey / Black
        icon = Icons.Default.Delete,
        description = "Multi-layer packaging (chips packets), thermocol, mirrors & soiled paper",
        disposalInstructions = "Place in the Black/Grey bin for landfill or energy recovery."
    );

    companion object {
        fun fromString(typeStr: String?): BinType {
            if (typeStr == null) return NON_RECYCLABLE
            return try {
                valueOf(typeStr.uppercase().trim())
            } catch (e: Exception) {
                entries.find { it.binName.contains(typeStr, ignoreCase = true) }
                    ?: NON_RECYCLABLE
            }
        }
    }
}
