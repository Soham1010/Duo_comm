package com.duocomm.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.duocomm.app.domain.model.PracticeType
import com.duocomm.app.ui.screens.home.HomeScreen
import com.duocomm.app.ui.screens.practice.PracticeScreen
import com.duocomm.app.ui.screens.profile.ProfileScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Practice : Screen("practice", "Practice", Icons.Default.PlayArrow)
    data object PracticeSession : Screen("practice_session/{type}", "Practice", Icons.Default.PlayArrow) {
        fun createRoute(type: PracticeType) = "practice_session/${type.name}"
    }
    data object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

val bottomNavItems = listOf(Screen.Home, Screen.Practice, Screen.Profile)

@Composable
fun DuoCommNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    var selectedPracticeType by remember { mutableStateOf<PracticeType?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            selectedPracticeType = null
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { 
                HomeScreen(
                    onNavigateToPractice = { type ->
                        selectedPracticeType = type
                        navController.navigate(Screen.PracticeSession.createRoute(type))
                    }
                ) 
            }
            composable(Screen.Practice.route) { 
                PracticeScreen(
                    practiceType = selectedPracticeType ?: PracticeType.SPEECH,
                    onBack = { navController.popBackStack() },
                    onSessionComplete = { 
                        selectedPracticeType = null
                        navController.popBackStack()
                    }
                ) 
            }
            composable(Screen.PracticeSession.route) { backStackEntry ->
                val typeName = backStackEntry.arguments?.getString("type") ?: PracticeType.SPEECH.name
                val type = try {
                    PracticeType.valueOf(typeName)
                } catch (e: Exception) {
                    PracticeType.SPEECH
                }
                PracticeScreen(
                    practiceType = type,
                    onBack = { navController.popBackStack() },
                    onSessionComplete = { navController.popBackStack() }
                )
            }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}