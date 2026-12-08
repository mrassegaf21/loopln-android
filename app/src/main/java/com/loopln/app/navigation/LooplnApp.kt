package com.loopln.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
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
import com.loopln.app.ui.screens.RandomPickerScreen
import com.loopln.app.ui.screens.SplitBillScreen
import com.loopln.app.ui.screens.WelcomeScreen
import com.loopln.app.ui.screens.WishlistScreen
import com.loopln.app.ui.screens.PhotoCollectionScreen

private data class BottomTab(val route: Route, val label: String, val icon: ImageVector)

// Urutan: kiri (Split Bill, Spin Wheel), tengah (Home), kanan (Wishlist, Recap)
private val tabs = listOf(
    BottomTab(Route.Split, "Split Bill", Icons.Default.Receipt),
    BottomTab(Route.RandomPicker, "Spin Wheel", Icons.Default.Casino),
    BottomTab(Route.Home, "Home", Icons.Default.Home),
    BottomTab(Route.Wishlist, "Wishlist", Icons.Default.Favorite),
    BottomTab(Route.MemoryRecap, "Recap", Icons.Default.PhotoLibrary)
)

@Composable
fun LooplnApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBar = tabs.any { it.route.path == currentRoute }

    val context = LocalContext.current
    val profile = remember { ProfileStore(context.applicationContext) }
    val name by profile.name.collectAsState()
    val startRoute = remember {
        if (profile.name.value.isBlank()) Route.Welcome.path else Route.Home.path
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(
            navController = navController,
            startDestination = startRoute,
            // ruang di bawah agar konten tidak tertutup kapsul
            modifier = Modifier.padding(bottom = if (showBar) 96.dp else 0.dp)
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
            composable(Route.RandomPicker.path) { RandomPickerScreen(navController) }
            composable(Route.Wishlist.path) { WishlistScreen() }
            composable(Route.Photos.path) { PhotoCollectionScreen(onBack = { navController.popBackStack() }) }
            composable(Route.MemoryRecap.path) { PlaceholderScreen("Recap") }
            composable(
                route = Route.HangoutPlanner.path + "?title={title}",
                arguments = listOf(navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                HangoutPlannerScreen(prefillTitle = entry.arguments?.getString("title").orEmpty())
            }
        }

        if (showBar) {
            FloatingNavBar(
                currentRoute = currentRoute,
                navController = navController,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun FloatingNavBar(
    currentRoute: String?,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .background(Color(0xFF1C1C1E), shape)   // abu gelap, lebar mengikuti isi
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route.path
            Box(
                Modifier
                    .width(if (selected) 64.dp else 48.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) Color(0xFF3A3A3C) else Color.Transparent)
                    .clickable {
                        navController.navigate(tab.route.path) {
                            popUpTo(Route.Home.path) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    tab.icon, contentDescription = tab.label,
                    tint = if (selected) Color.White else Color(0xFF8E8E93),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}