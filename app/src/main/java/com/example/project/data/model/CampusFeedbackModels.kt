package com.example.project.data.model

enum class BinIssueType(val label: String) {
    BIN_FULL("Bin Full / Overflowing"),
    BIN_DAMAGED("Damaged / Missing Bin"),
    WRONG_SIGNAGE("Wrong Bin Signage"),
    NEW_SPOT("Suggest New LPU Spot")
}

data class BinIssueReport(
    val id: Long,
    val locationId: String,
    val locationName: String,
    val issueType: BinIssueType,
    val notes: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long
)

enum class AppFeedbackCategory(val label: String) {
    AI_ACCURACY("AI Accuracy"),
    CAMPUS_GPS("Campus GPS"),
    RIC_SCANNER("RIC Scanner"),
    BUG_REPORT("Bug Report"),
    SUGGESTION("Suggestion")
}

data class AppFeedbackEntry(
    val id: Long,
    val rating: Int,
    val category: AppFeedbackCategory,
    val message: String,
    val timestamp: Long
)
