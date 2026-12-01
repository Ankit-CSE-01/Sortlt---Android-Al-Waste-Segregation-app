package com.example.project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.ui.ScanUiState
import com.example.project.ui.ScanViewModel
import com.example.project.ui.screens.GuideScreen
import com.example.project.ui.screens.HistoryScreen
import com.example.project.ui.screens.HomeScreen
import com.example.project.ui.screens.LpuSignInScreen
import com.example.project.ui.screens.QuizScreen
import com.example.project.ui.screens.ResultScreen
import com.example.project.ui.screens.ScannerScreen
import com.example.project.ui.screens.SettingsScreen

import com.example.project.ui.OnboardingViewModel
import com.example.project.ui.screens.OnboardingScreen

@Composable
fun SortItNavHost(
    navController: NavHostController,
    startDestination: String = Screen.Home.route,
    modifier: Modifier = Modifier,
    scanViewModel: ScanViewModel = hiltViewModel()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            val onboardingViewModel: OnboardingViewModel = hiltViewModel()
            OnboardingScreen(
                onFinish = {
                    onboardingViewModel.completeOnboarding()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onLpuSignInClick = {
                    onboardingViewModel.completeOnboarding()
                    navController.navigate(Screen.LpuSignIn.route)
                }
            )
        }

        composable(Screen.LpuSignIn.route) {
            LpuSignInScreen(
                onSignedIn = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onContinueAsGuest = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onScanClick = {
                    scanViewModel.resetState()
                    navController.navigate(Screen.Scan.route)
                },
                onLocatorClick = {
                    navController.navigate(Screen.BinLocator.route)
                },
                onLeaderboardClick = {
                    navController.navigate(Screen.Leaderboard.route)
                },
                onSignInClick = {
                    navController.navigate(Screen.LpuSignIn.route)
                }
            )
        }

        composable(Screen.BinLocator.route) {
            com.example.project.ui.screens.CampusBinLocatorScreen()
        }

        composable(Screen.Leaderboard.route) {
            com.example.project.ui.screens.LeaderboardScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Scan.route) {
            val isOfflineMode by scanViewModel.isOfflineMode.collectAsState()
            ScannerScreen(
                isOfflineMode = isOfflineMode,
                onPhotoCaptured = { bitmap ->
                    scanViewModel.processCapturedBitmap(bitmap)
                    navController.navigate(Screen.Result.route)
                }
            )
        }

        composable(Screen.Result.route) {
            val uiState by scanViewModel.uiState.collectAsState()
            val showMilestonePrompt by scanViewModel.showMilestonePrompt.collectAsState()
            
            when (val state = uiState) {
                is ScanUiState.Success -> {
                    ResultScreen(
                        wasteResult = state.result,
                        onScanAnotherClick = {
                            scanViewModel.resetState()
                            navController.navigate(Screen.Scan.route) {
                                popUpTo(Screen.Home.route)
                            }
                        },
                        onWrongBinClick = { newBinType ->
                            scanViewModel.correctScanResult(newBinType)
                        },
                        onShareClick = {},
                        onDeconstructionBonusEarned = {
                            scanViewModel.awardDeconstructionBonus()
                        },
                        onHelpfulClick = {
                            scanViewModel.markResultHelpful()
                        },
                        showMilestonePrompt = showMilestonePrompt,
                        onMilestoneRate = { rating ->
                            scanViewModel.submitQuickMilestoneRating(rating)
                        },
                        onMilestoneDismiss = {
                            scanViewModel.dismissMilestonePrompt()
                        }
                    )
                }
                is ScanUiState.Processing -> {
                    com.example.project.ui.components.LoadingOverlay(message = "AI is analyzing your item...")
                }
                is ScanUiState.Error -> {
                    com.example.project.ui.components.EmptyState(
                        title = "Scan Failed",
                        description = state.message,
                        actionLabel = "Try Again",
                        onActionClick = {
                            scanViewModel.resetState()
                            navController.popBackStack()
                        }
                    )
                }
                else -> {
                    // Fallback empty state if accessed directly
                    com.example.project.ui.components.EmptyState(
                        title = "No Scan Result",
                        description = "Please scan an item first.",
                        actionLabel = "Scan Item",
                        onActionClick = {
                            navController.navigate(Screen.Scan.route) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    )
                }
            }
        }

        composable(Screen.History.route) {
            val historyViewModel: com.example.project.ui.HistoryViewModel = hiltViewModel()
            val scansList by historyViewModel.scanHistory.collectAsState()

            HistoryScreen(
                scansList = scansList,
                onDeleteClick = { historyViewModel.deleteScan(it) },
                onClearAllClick = { historyViewModel.clearAllHistory() },
                onScanClick = {
                    navController.navigate(Screen.Scan.route)
                }
            )
        }

        composable(Screen.Guide.route) {
            GuideScreen(
                onStartQuizClick = {
                    navController.navigate(Screen.Quiz.route)
                }
            )
        }

        composable(Screen.Quiz.route) {
            QuizScreen(
                onCloseClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onOpenLpuSignIn = {
                    navController.navigate(Screen.LpuSignIn.route)
                }
            )
        }
    }
}
