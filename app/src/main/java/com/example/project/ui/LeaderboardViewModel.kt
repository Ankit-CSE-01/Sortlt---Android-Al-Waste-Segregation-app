package com.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.CampusBlock
import com.example.project.data.model.CampusBlockCategory
import com.example.project.data.model.CampusLeaderboardEntry
import com.example.project.data.repository.CampusLeaderboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EcoDuelState(
    val left: CampusLeaderboardEntry,
    val right: CampusLeaderboardEntry,
    val title: String
)

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val campusLeaderboardRepository: CampusLeaderboardRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<CampusBlockCategory?>(null)
    val selectedCategory: StateFlow<CampusBlockCategory?> = _selectedCategory.asStateFlow()

    val allBlocks: List<CampusBlock> = campusLeaderboardRepository.allBlocks

    val allEntries: StateFlow<List<CampusLeaderboardEntry>> =
        campusLeaderboardRepository.leaderboardEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredEntries: StateFlow<List<CampusLeaderboardEntry>> = combine(
        campusLeaderboardRepository.leaderboardEntries,
        _selectedCategory
    ) { entries, category ->
        if (category == null) entries
        else entries.filter { it.block.category == category }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val userEntry: StateFlow<CampusLeaderboardEntry?> =
        campusLeaderboardRepository.leaderboardEntries
            .map { entries -> entries.firstOrNull { it.isUserBlock } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val ecoDuel: StateFlow<EcoDuelState?> =
        campusLeaderboardRepository.leaderboardEntries
            .map { entries -> buildFeaturedDuel(entries) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    fun selectCategory(category: CampusBlockCategory?) {
        _selectedCategory.value = category
    }

    fun selectUserBlock(blockId: String) {
        viewModelScope.launch {
            campusLeaderboardRepository.selectUserBlock(blockId)
        }
    }

    private fun buildFeaturedDuel(entries: List<CampusLeaderboardEntry>): EcoDuelState? {
        if (entries.size < 2) return null
        val bh4 = entries.find { it.block.id == "bh_4" }
        val gh2 = entries.find { it.block.id == "gh_2" }
        val user = entries.firstOrNull { it.isUserBlock }

        if (user == null || user.block.id == "bh_4" || user.block.id == "gh_2") {
            if (bh4 != null && gh2 != null) {
                return EcoDuelState(
                    left = bh4,
                    right = gh2,
                    title = "Weekly Hostel Rivalry • BH-4 vs. GH-2"
                )
            }
        }

        val rival = entries.firstOrNull { it.block.id != user?.block?.id } ?: return null
        return if (user != null) {
            EcoDuelState(
                left = user,
                right = rival,
                title = "Head-to-Head • ${user.block.code} vs. ${rival.block.code}"
            )
        } else {
            null
        }
    }
}
