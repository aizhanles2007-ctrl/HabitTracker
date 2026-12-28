package com.example.habittracker.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.habittracker.ui.calendar.CalendarScreen
import com.example.habittracker.ui.details.HabitDetailsScreen
import com.example.habittracker.ui.edit.EditHabitScreen
import com.example.habittracker.ui.habits.HabitsScreen
import com.example.habittracker.ui.home.HomeScreen
import com.example.habittracker.ui.achievements.AchievementsScreen
import com.example.habittracker.ui.focus.FocusScreen
import com.example.habittracker.ui.quote.FavoritesScreen
import com.example.habittracker.ui.quote.QuoteScreen
import com.example.habittracker.work.NotificationHelper
import com.example.habittracker.ui.settings.SettingsScreen
import com.example.habittracker.ui.stats.StatsScreen

const val HABIT_ID = "habitId"
const val NEW_HABIT_ID = 0L

private const val DETAILS_ROUTE = "habit/{$HABIT_ID}"
private const val EDIT_ROUTE = "edit/{$HABIT_ID}"

@Composable
fun HabitNavHost() {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val habitIdArgument = listOf(navArgument(HABIT_ID) { type = NavType.LongType })

    val addHabit = { navController.navigate("edit/$NEW_HABIT_ID") { launchSingleTop = true } }
    val openHabit = { id: Long -> navController.navigate("habit/$id") { launchSingleTop = true } }
    val goBack: () -> Unit = { navController.popBackStack() }

    Column(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = MainTab.TODAY.route,
            modifier = Modifier.weight(1f),
            enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 } },
            exitTransition = { fadeOut(tween(120)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(120)) }
        ) {
            composable(
                MainTab.TODAY.route,
                deepLinks = listOf(navDeepLink { uriPattern = NotificationHelper.HOME_LINK })
            ) {
                TabScreen {
                    HomeScreen(
                        onAddHabit = addHabit,
                        onOpenHabit = openHabit,
                        onOpenQuote = {
                            navController.navigate("quote") { launchSingleTop = true }
                        },
                        onOpenSettings = {
                            navController.navigate("settings") { launchSingleTop = true }
                        }
                    )
                }
            }
            composable(MainTab.HABITS.route) {
                TabScreen { HabitsScreen(onAddHabit = addHabit, onOpenHabit = openHabit) }
            }
            composable(
                MainTab.FOCUS.route,
                deepLinks = listOf(navDeepLink { uriPattern = NotificationHelper.FOCUS_LINK })
            ) {
                TabScreen { FocusScreen() }
            }
            composable(MainTab.CALENDAR.route) {
                TabScreen { CalendarScreen() }
            }
            composable(MainTab.STATS.route) {
                TabScreen { 
                    StatsScreen(
                        onAddHabit = addHabit,
                        onOpenAchievements = {
                            navController.navigate("achievements") { launchSingleTop = true }
                        }
                    )
                }
            }
            composable(
                DETAILS_ROUTE,
                arguments = habitIdArgument,
                deepLinks = listOf(navDeepLink { uriPattern = "habits://$DETAILS_ROUTE" })
            ) {
                HabitDetailsScreen(
                    onBack = goBack,
                    onEdit = { id ->
                        navController.navigate("edit/$id") { launchSingleTop = true }
                    }
                )
            }
            composable(EDIT_ROUTE, arguments = habitIdArgument) {
                EditHabitScreen(
                    onBack = goBack,
                    // Өшірілген әдеттің беті де тарихтан алынады.
                    onDeleted = {
                        if (!navController.popBackStack(DETAILS_ROUTE, inclusive = true)) goBack()
                    }
                )
            }
            composable("quote") {
                QuoteScreen(
                    onBack = goBack,
                    onOpenFavorites = {
                        navController.navigate("favorites") { launchSingleTop = true }
                    }
                )
            }
            composable("favorites") { FavoritesScreen(onBack = goBack) }
            composable("achievements") { AchievementsScreen(onBack = goBack) }
            composable("settings") { SettingsScreen(onBack = goBack) }
        }

        if (MainTab.entries.any { it.route == currentRoute }) {
            BottomBar(currentRoute, onSelect = navController::openTab)
        }
    }
}

@Composable
private fun TabScreen(content: @Composable () -> Unit) {
    Box(Modifier.statusBarsPadding()) { content() }
}

/** Бөлімдер арасында ауысқанда әр бөлімнің орны сақталады, тарих жиналып қалмайды. */
private fun NavController.openTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
