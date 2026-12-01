package com.example.project.data.model

enum class CampusBlockCategory(val label: String) {
    HOSTEL("Hostels"),
    DEPARTMENT("Departments")
}

data class CampusBlock(
    val id: String,
    val code: String,
    val name: String,
    val category: CampusBlockCategory,
    val basePoints: Int,
    val baseRecycledItems: Int,
    val activeParticipants: Int
)

data class CampusLeaderboardEntry(
    val block: CampusBlock,
    val totalPoints: Int,
    val userContributedPoints: Int,
    val totalRecycledItems: Int,
    val rank: Int,
    val isUserBlock: Boolean
)
