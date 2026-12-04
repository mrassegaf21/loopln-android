package com.loopln.app.navigation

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.loopln.app.data.ProfileStore
import com.loopln.app.ui.screens.HangoutPlannerScreen
import com.loopln.app.ui.screens.HomeScreen
import com.loopln.app.ui.screens.NameScreen
import com.loopln.app.ui.screens.PlaceholderScreen
import com.loopln.app.ui.screens.PlacesScreen
import com.loopln.app.ui.screens.RandomPickerScreen
import com.loopln.app.ui.screens.WelcomeScreen
import com.loopln.app.ui.screens.WishlistScreen
import com.loopln.app.ui.theme.Ink
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.Surface
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.screens.SplitBillScreen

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

    val context = LocalContext.current
    val profile = remember { ProfileStore(context.applicationContext) }
    val name by profile.name.collectAsState()
    val startRoute = remember {
        if (profile.name.value.isBlank()) Route.Welcome.path else Route.Home.path
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (tabs.any { it.route.path == currentRoute }) {
                NavigationBar(containerColor = Surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route.path,
                            onClick = {
                                navController.navigate(tab.route.path) {
                                    popUpTo(Route.Home.path) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Ink,
                                selectedTextColor = Color.White,
                                indicatorColor = Lime,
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
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Welcome.path) {
                WelcomeScreen(onStart = { navController.navigate(Route.Name.path) })
            }
            composable(Route.Name.path) {
                NameScreen(onDone = { input ->
                    profile.saveName(input)
                    navController.navigate(Route.Home.path) {
                        popUpTo(Route.Welcome.path) { inclusive = true }
                    }
                })
            }
            composable(Route.Home.path) { HomeScreen(navController, name) }
            composable(Route.Split.path) { SplitBillScreen(name) }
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