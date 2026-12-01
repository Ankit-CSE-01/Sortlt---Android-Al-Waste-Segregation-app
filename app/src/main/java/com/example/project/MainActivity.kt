package com.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.project.ui.navigation.Screen
import com.example.project.ui.navigation.SortItNavHost
import com.example.project.ui.theme.SortItTheme
import androidx.lifecycle.lifecycleScope
import com.example.project.data.repository.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        lifecycleScope.launch {
            val isOnboarded = userPreferencesRepository.onboardingCompleted.first()
            val initialDarkOverride = userPreferencesRepository.darkModeOverride.first()
            keepSplashScreen = false
            
            enableEdgeToEdge()
            setContent {
                val darkOverride by userPreferencesRepository.darkModeOverride
                    .collectAsState(initial = initialDarkOverride)
                val useDarkTheme = darkOverride ?: isSystemInDarkTheme()
                SortItTheme(darkTheme = useDarkTheme) {
                    MainAppScreen(startDestination = if (isOnboarded) Screen.Home.route else Screen.Onboarding.route)
                }
            }
        }
    }
}

@Composable
fun MainAppScreen(startDestination: String) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.BinLocator,
        Screen.Guide,
        Screen.History,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            // Hide bottom bar on immersive/auth flows
            if (
                currentRoute != Screen.Scan.route &&
                currentRoute != Screen.Result.route &&
                currentRoute != Screen.Onboarding.route &&
                currentRoute != Screen.LpuSignIn.route
            ) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let { icon ->
                                    Icon(imageVector = icon, contentDescription = screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        SortItNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
