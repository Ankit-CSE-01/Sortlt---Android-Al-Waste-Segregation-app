package com.example.project.data.repository

import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBlock
import com.example.project.data.model.CampusBlockCategory
import com.example.project.data.model.CampusLeaderboardEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampusLeaderboardRepository @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    val allBlocks: List<CampusBlock> = listOf(
        // LPU Hostels
        CampusBlock(
            id = "bh_4",
            code = "BH-4",
            name = "Boys Hostel 4 (BH-4)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 2480,
            baseRecycledItems = 186,
            activeParticipants = 94
        ),
        CampusBlock(
            id = "gh_2",
            code = "GH-2",
            name = "Girls Hostel 2 (GH-2)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 2455,
            baseRecycledItems = 182,
            activeParticipants = 91
        ),
        CampusBlock(
            id = "bh_5",
            code = "BH-5",
            name = "Boys Hostel 5 (BH-5)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 2210,
            baseRecycledItems = 164,
            activeParticipants = 83
        ),
        CampusBlock(
            id = "gh_1",
            code = "GH-1",
            name = "Girls Hostel 1 (GH-1)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 2090,
            baseRecycledItems = 154,
            activeParticipants = 79
        ),
        CampusBlock(
            id = "bh_1",
            code = "BH-1",
            name = "Boys Hostel 1 (BH-1)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1840,
            baseRecycledItems = 136,
            activeParticipants = 68
        ),
        CampusBlock(
            id = "bh_3",
            code = "BH-3",
            name = "Boys Hostel 3 (BH-3)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1730,
            baseRecycledItems = 128,
            activeParticipants = 62
        ),
        CampusBlock(
            id = "gh_3",
            code = "GH-3",
            name = "Girls Hostel 3 (GH-3)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1695,
            baseRecycledItems = 125,
            activeParticipants = 64
        ),
        CampusBlock(
            id = "bh_6",
            code = "BH-6",
            name = "Boys Hostel 6 (BH-6)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1520,
            baseRecycledItems = 112,
            activeParticipants = 55
        ),
        CampusBlock(
            id = "gh_4",
            code = "GH-4",
            name = "Girls Hostel 4 (GH-4)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1410,
            baseRecycledItems = 104,
            activeParticipants = 49
        ),
        CampusBlock(
            id = "bh_2",
            code = "BH-2",
            name = "Boys Hostel 2 (BH-2)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1380,
            baseRecycledItems = 99,
            activeParticipants = 47
        ),
        CampusBlock(
            id = "gh_5",
            code = "GH-5",
            name = "Girls Hostel 5 (GH-5)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1320,
            baseRecycledItems = 95,
            activeParticipants = 44
        ),
        CampusBlock(
            id = "bh_7",
            code = "BH-7",
            name = "Boys Hostel 7 (BH-7)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1260,
            baseRecycledItems = 91,
            activeParticipants = 41
        ),
        CampusBlock(
            id = "gh_6",
            code = "GH-6",
            name = "Girls Hostel 6 (GH-6)",
            category = CampusBlockCategory.HOSTEL,
            basePoints = 1190,
            baseRecycledItems = 86,
            activeParticipants = 38
        ),

        // LPU Academic Blocks & Departments
        CampusBlock(
            id = "block_38",
            code = "Block 38",
            name = "CSE & IT (Block 38)",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 2390,
            baseRecycledItems = 175,
            activeParticipants = 112
        ),
        CampusBlock(
            id = "block_34",
            code = "Block 34",
            name = "Central Library & Humanities (Block 34)",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 1980,
            baseRecycledItems = 149,
            activeParticipants = 76
        ),
        CampusBlock(
            id = "block_28",
            code = "Block 28",
            name = "Bio-Sciences & Pharmacy (Block 28)",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 1910,
            baseRecycledItems = 141,
            activeParticipants = 71
        ),
        CampusBlock(
            id = "block_14",
            code = "Block 14",
            name = "Mittal School of Business (Block 14)",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 1640,
            baseRecycledItems = 121,
            activeParticipants = 63
        ),
        CampusBlock(
            id = "agri_unit",
            code = "Agri-Farm",
            name = "School of Agriculture",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 1580,
            baseRecycledItems = 118,
            activeParticipants = 58
        ),
        CampusBlock(
            id = "block_55",
            code = "Block 55",
            name = "Mechanical & Civil Engg (Block 55)",
            category = CampusBlockCategory.DEPARTMENT,
            basePoints = 1375,
            baseRecycledItems = 101,
            activeParticipants = 52
        )
    )

    val selectedBlockId: Flow<String> = userPreferencesRepository.selectedCampusBlockId

    val leaderboardEntries: Flow<List<CampusLeaderboardEntry>> = combine(
        userPreferencesRepository.selectedCampusBlockId,
        userPreferencesRepository.userBlockPointsMap,
        userPreferencesRepository.userBlockScansMap
    ) { selectedId, pointsMap, scansMap ->
        allBlocks
            .map { block ->
                val userPts = pointsMap[block.id] ?: 0
                val userScans = scansMap[block.id] ?: 0
                CampusLeaderboardEntry(
                    block = block,
                    totalPoints = block.basePoints + userPts,
                    userContributedPoints = userPts,
                    totalRecycledItems = block.baseRecycledItems + userScans,
                    rank = 0,
                    isUserBlock = block.id == selectedId
                )
            }
            .sortedByDescending { it.totalPoints }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }

    suspend fun selectUserBlock(blockId: String) {
        if (allBlocks.any { it.id == blockId }) {
            userPreferencesRepository.setSelectedCampusBlock(blockId)
        }
    }

    companion object {
        fun pointsForResult(result: WasteResult): Int {
            if (result.notWaste) return 0
            return when (result.binType) {
                BinType.DRY_RECYCLABLE,
                BinType.E_WASTE,
                BinType.WET_ORGANIC -> 15
                BinType.HAZARDOUS,
                BinType.SANITARY -> 10
                BinType.NON_RECYCLABLE -> 5
            }
        }
    }
}
