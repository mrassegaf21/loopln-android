package com.loopln.app.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.loopln.app.ui.components.OutlinedActionButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.screens.PlaceholderScreen
import com.loopln.app.ui.theme.Primary
import com.loopln.app.ui.theme.Surface
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.screens.HangoutPlannerScreen
import com.loopln.app.ui.screens.HomeScreen
import com.loopln.app.ui.screens.PlacesScreen
import com.loopln.app.ui.screens.RandomPickerScreen
import com.loopln.app.ui.screens.WishlistScreen

private data class BottomTab(val route: Route, val label: String, val icon: ImageVector)

private val tabs = listOf(
    BottomTab(Route.Home, "Home", Icons.Default.Home),
    BottomTab(Route.Split, "Split", Icons.Default.Share),
    BottomTab(Route.Places, "Places", Icons.Default.Place),
    BottomTab(Route.Diary, "Diary", Icons.Default.DateRange)
)

@Composable
fun LooplnApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Tab bawah hanya tampil di 4 layar utama
            if (tabs.any { it.route.path == currentRoute }) {
                NavigationBar(containerColor = Surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route.path,
                            onClick = {
                                navController.navigate(tab.route.path) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Primary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home.path,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Home.path) { HomeScreen(navController) }
            composable(Route.Split.path) { PlaceholderScreen("Split") }
            composable(Route.Places.path) { PlacesScreen() }
            composable(Route.Diary.path) { PlaceholderScreen("Diary") }
            composable(
                route = Route.HangoutPlanner.path + "?title={title}",
                arguments = listOf(navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                HangoutPlannerScreen(prefillTitle = entry.arguments?.getString("title").orEmpty())
            }
            composable(Route.Wishlist.path) { WishlistScreen() }
            composable(Route.RandomPicker.path) { RandomPickerScreen(navController) }
            composable(Route.MiniPolling.path) { PlaceholderScreen("Mini Polling") }
            composable(Route.MemoryRecap.path) { PlaceholderScreen("Memory Recap") }
        }
    }
}

// Home sementara, hanya untuk tes pindah layar. Diganti Home asli di tahap berikutnya.
@Composable
fun HomeSementara(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(title = "Home", subtitle = "Layar sementara")
        Spacer(Modifier.height(16.dp))
        listOf(
            "Hangout Planner" to Route.HangoutPlanner,
            "Wishlist" to Route.Wishlist,
            "Random Picker" to Route.RandomPicker,
            "Mini Polling" to Route.MiniPolling,
            "Memory Recap" to Route.MemoryRecap
        ).forEach { (nama, rute) ->
            OutlinedActionButton(text = nama, onClick = { navController.navigate(rute.path) })
            Spacer(Modifier.height(8.dp))
        }
    }
}