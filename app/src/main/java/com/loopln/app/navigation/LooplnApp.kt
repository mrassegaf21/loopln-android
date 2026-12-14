package com.loopln.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.DiaryRepository
import com.loopln.app.data.FirebaseClient
import com.loopln.app.data.ProfileStore
import com.loopln.app.data.SpinWheelRepository
import com.loopln.app.data.SplitBillRepository
import com.loopln.app.data.WishlistRepository
import com.loopln.app.ui.screens.DiaryViewModel
import com.loopln.app.ui.screens.HangoutPlannerScreen
import com.loopln.app.ui.screens.HomeScreen
import com.loopln.app.ui.screens.NameScreen
import com.loopln.app.ui.screens.PhotoCollectionScreen
import com.loopln.app.ui.screens.RecapScreen
import com.loopln.app.ui.screens.RandomPickerScreen
import com.loopln.app.ui.screens.SplitBillScreen
import com.loopln.app.ui.screens.WelcomeScreen
import com.loopln.app.ui.screens.WishlistScreen
import com.loopln.app.ui.theme.NavyDeep
import com.loopln.app.ui.theme.Slate

private val NavIvorySurface = Color(0xFFFCF7EE)
private val NavEspressoText = Color(0xFF231F1E)

private data class BottomTab(val route: Route, val label: String, val icon: ImageVector)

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
    val diaryViewModel: DiaryViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var hideBottomBarForOverlay by remember { mutableStateOf(false) }
    val showBar = tabs.any { it.route.path == currentRoute } && !hideBottomBarForOverlay

    val context = LocalContext.current
    val profile = remember { ProfileStore(context.applicationContext) }
    val name by profile.name.collectAsState()
    val startRoute = remember {
        if (profile.name.value.isBlank()) Route.Welcome.path else Route.Home.path
    }

    LaunchedEffect(Unit) {
        val authResult = FirebaseClient.ensureAnonymousAuth()
        if (authResult.isSuccess) {
            ActivityRepository.startObserving()
            WishlistRepository.startObserving()
            SplitBillRepository.startObserving()
            SpinWheelRepository.startObserving()
            DiaryRepository.syncPendingLocalPhotos(
                context = context.applicationContext,
                authorName = profile.name.value
            )
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.fillMaxSize()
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
            composable(Route.Split.path) { SplitBillScreen() }
            composable(Route.RandomPicker.path) { RandomPickerScreen(navController) }
            composable(Route.Wishlist.path) { WishlistScreen() }
            composable(Route.MemoryRecap.path) {
                RecapScreen(
                    diaryViewModel = diaryViewModel,
                    onFullScreenOverlayChange = { hideBottomBarForOverlay = it }
                )
            }
            composable(Route.Diary.path) {
                RecapScreen(
                    diaryViewModel = diaryViewModel,
                    onFullScreenOverlayChange = { hideBottomBarForOverlay = it }
                )
            }
            composable(Route.Photos.path) {
                PhotoCollectionScreen(onBack = { navController.popBackStack() })
            }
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
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth()
            .height(72.dp)
            .shadow(8.dp, shape, clip = false)
            .background(NavIvorySurface, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route.path
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (selected) {
                            if (tab.route.path != Route.Home.path) {
                                navController.popBackStack(tab.route.path, inclusive = false)
                            }
                            return@clickable
                        }

                        if (tab.route.path == Route.Home.path) {
                            navController.navigate(Route.Home.path) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(tab.route.path) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = false
                                }
                                launchSingleTop = true
                                restoreState = false
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .offset(y = (-10).dp)
                                .size(54.dp)
                                .background(NavIvorySurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .shadow(6.dp, CircleShape)
                                    .background(NavyDeep, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    tab.icon,
                                    contentDescription = tab.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Text(
                            tab.label,
                            color = NavyDeep,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.offset(y = (-8).dp)
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            tint = Slate,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            tab.label,
                            color = NavEspressoText.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}