package com.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.ScanDao
import com.example.project.data.model.LpuStudentProfile
import com.example.project.data.repository.CampusLeaderboardRepository
import com.example.project.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class EcoImpactState(
    val totalScans: Int = 0,
    val currentStreak: Int = 0,
    val kgDiverted: Float = 0.0f,
    val co2SavedKg: Float = 0.0f,
    val rankTitle: String = "Green Seedling",
    val rankBadge: String = "🌱",
    val rankLevel: Int = 1,
    val nextMilestone: Int = 5,
    val rankProgress: Float = 0.0f
)

data class LeaderboardHighlight(
    val userBlockCode: String,
    val userRank: Int,
    val userBlockPoints: Int,
    val rivalryText: String
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val scanDao: ScanDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val campusLeaderboardRepository: CampusLeaderboardRepository
) : ViewModel() {

    val totalScans: StateFlow<Int> = scanDao.getTotalScansCount().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val currentStreak: StateFlow<Int> = userPreferencesRepository.currentStreak.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    val studentProfile: StateFlow<LpuStudentProfile> =
        userPreferencesRepository.studentProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LpuStudentProfile()
        )

    val ecoImpactState: StateFlow<EcoImpactState> = combine(
        scanDao.getTotalScansCount(),
        userPreferencesRepository.currentStreak
    ) { scans, streak ->
        val kgDiverted = scans * 0.15f
        val co2Saved = scans * 0.08f

        val (rankTitle, badge, level, nextMilestone, progress) = when {
            scans < 5 -> EcoRankInfo("Green Seedling", "🌱", 1, 5, scans / 5f)
            scans < 15 -> EcoRankInfo("Eco Cadet", "🌿", 2, 15, (scans - 5) / 10f)
            scans < 30 -> EcoRankInfo("Campus Ranger", "🛡️", 3, 30, (scans - 15) / 15f)
            else -> EcoRankInfo("Zero Waste Master", "👑", 4, scans, 1.0f)
        }

        EcoImpactState(
            totalScans = scans,
            currentStreak = streak,
            kgDiverted = (Math.round(kgDiverted * 10f) / 10f),
            co2SavedKg = (Math.round(co2Saved * 100f) / 100f),
            rankTitle = rankTitle,
            rankBadge = badge,
            rankLevel = level,
            nextMilestone = nextMilestone,
            rankProgress = progress.coerceIn(0f, 1f)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EcoImpactState()
    )

    val leaderboardHighlight: StateFlow<LeaderboardHighlight?> =
        campusLeaderboardRepository.leaderboardEntries
            .map { entries ->
                val userEntry = entries.firstOrNull { it.isUserBlock } ?: return@map null
                val bh4 = entries.find { it.block.id == "bh_4" }
                val gh2 = entries.find { it.block.id == "gh_2" }
                val rivalryText = if (bh4 != null && gh2 != null) {
                    "BH-4 (${bh4.totalPoints}) vs. GH-2 (${gh2.totalPoints}) • #${userEntry.rank} overall"
                } else {
                    "Rank #${userEntry.rank} • ${userEntry.totalPoints} eco-points"
                }
                LeaderboardHighlight(
                    userBlockCode = userEntry.block.code,
                    userRank = userEntry.rank,
                    userBlockPoints = userEntry.totalPoints,
                    rivalryText = rivalryText
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
}

private data class EcoRankInfo(
    val title: String,
    val badge: String,
    val level: Int,
    val nextMilestone: Int,
    val progress: Float
)
