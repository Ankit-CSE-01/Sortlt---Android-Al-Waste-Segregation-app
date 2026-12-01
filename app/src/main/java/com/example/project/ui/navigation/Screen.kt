package com.example.project.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object BinLocator : Screen("locator", "Bin Locator", Icons.Default.Place)
    object Leaderboard : Screen("leaderboard", "Leaderboard", Icons.Default.EmojiEvents)
    object Scan : Screen("scan", "Scan", Icons.Default.QrCodeScanner)
    object Result : Screen("result", "Result")
    object History : Screen("history", "History", Icons.Default.History)
    object Guide : Screen("guide", "Guide", Icons.Default.Book)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Quiz : Screen("quiz", "Quiz")
    object Onboarding : Screen("onboarding", "Onboarding")
    object LpuSignIn : Screen("lpu_signin", "LPU Sign-In")
}
