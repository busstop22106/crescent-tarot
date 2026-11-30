package com.crescent.tarot.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.crescent.tarot.app.ui.theme.CrescentColors

object Routes {
    const val HOME = "home"
    const val DRAW = "draw"
    const val READING = "reading"
    const val JOURNAL = "journal"
    const val JOURNAL_DETAIL = "journalDetail/{recordId}"
    const val LIBRARY = "library"
    const val CARD_DETAIL = "cardDetail/{cardId}"

    fun journalDetail(recordId: String) = "journalDetail/$recordId"
    fun cardDetail(cardId: String) = "cardDetail/$cardId"
}

private data class MainTab(val route: String, val label: String, val icon: ImageVector)

private val MAIN_TABS = listOf(
    MainTab(Routes.HOME, "오늘 밤", Icons.Filled.Star),
    MainTab(Routes.JOURNAL, "기록", Icons.Filled.MenuBook),
    MainTab(Routes.LIBRARY, "도감", Icons.Filled.GridView)
)

@Composable
fun CrescentApp(viewModel: CrescentViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = MAIN_TABS.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        containerColor = CrescentColors.Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CrescentColors.Background.copy(alpha = 0.92f)
                ) {
                    MAIN_TABS.forEach { tab ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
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
                                selectedIconColor = CrescentColors.Gold,
                                selectedTextColor = CrescentColors.Gold,
                                unselectedIconColor = CrescentColors.Muted,
                                unselectedTextColor = CrescentColors.Muted,
                                indicatorColor = CrescentColors.Gold.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onStartDraw = { navController.navigate(Routes.DRAW) },
                    onOpenCard = { cardId ->
                        navController.navigate(Routes.cardDetail(cardId))
                    }
                )
            }
            composable(Routes.DRAW) {
                DrawScreen(
                    viewModel = viewModel,
                    onReadingReady = { navController.navigate(Routes.READING) },
                    onBackHome = { navController.popBackStack() }
                )
            }
            composable(Routes.READING) {
                ReadingScreen(
                    viewModel = viewModel,
                    onDrawAgain = {
                        viewModel.resetDraft()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onOpenJournal = {
                        navController.navigate(Routes.JOURNAL) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }
            composable(Routes.JOURNAL) {
                JournalScreen(
                    viewModel = viewModel,
                    onOpenDetail = { id -> navController.navigate(Routes.journalDetail(id)) },
                    onDrawNow = { navController.navigate(Routes.HOME) }
                )
            }
            composable(
                Routes.JOURNAL_DETAIL,
                arguments = listOf(navArgument("recordId") { type = NavType.StringType })
            ) { entry ->
                val recordId = entry.arguments?.getString("recordId").orEmpty()
                JournalDetailScreen(
                    viewModel = viewModel,
                    recordId = recordId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    viewModel = viewModel,
                    onOpenCard = { cardId -> navController.navigate(Routes.cardDetail(cardId)) }
                )
            }
            composable(
                Routes.CARD_DETAIL,
                arguments = listOf(navArgument("cardId") { type = NavType.StringType })
            ) { entry ->
                val cardId = entry.arguments?.getString("cardId").orEmpty()
                CardDetailScreen(
                    viewModel = viewModel,
                    cardId = cardId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
