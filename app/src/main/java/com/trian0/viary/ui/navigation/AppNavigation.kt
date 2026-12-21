package com.trian0.viary.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.trian0.viary.MainViewModel
import com.trian0.viary.ui.checkpoint.CheckpointScreen
import com.trian0.viary.ui.create.CreateScreen
import com.trian0.viary.ui.historical.HistoricalScreen
import com.trian0.viary.ui.home.HomeScreen
import com.trian0.viary.ui.plandetail.PlanDetailScreen
import com.trian0.viary.ui.planday.PlanDayScreen
import com.trian0.viary.ui.plans.PlansScreen
import com.trian0.viary.ui.splash.CustomSplashScreen
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.viarydetails.ViaryDetailsScreen
import org.koin.androidx.compose.koinViewModel

val bottomBarRoutes = setOf(
    NavigationItem.Home.route,
    NavigationItem.Plans.route,
    NavigationItem.Historical.route,
)

private val BottomBarSpace = 100.dp
private const val TRANSITION_MILLIS = 250

private fun NavGraphBuilder.screen(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(route, arguments) { entry ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Travel.Background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = if (route in bottomBarRoutes) BottomBarSpace else 0.dp)
        ) {
            content(entry)
        }
    }
}

@Composable
fun AppNavigation(
    viewModel: MainViewModel = koinViewModel(),
    navController: NavHostController,
) {
    fun backToHome() {
        navController.popBackStack(NavigationItem.Home.route, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = NavigationItem.Splash.route,
        enterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
    ) {
        composable(NavigationItem.Splash.route) {
            CustomSplashScreen(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate(NavigationItem.Home.route) {
                        popUpTo(NavigationItem.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        screen(NavigationItem.Home.route) {
            HomeScreen(
                mainViewModel = viewModel,
                onNavigateCheckpoint = {
                    navController.navigate(NavigationItem.Checkpoint.route) { launchSingleTop = true }
                },
                onNavigateCreate = {
                    navController.navigate(NavigationItem.Create.route) { launchSingleTop = true }
                },
                onNavigateHistorical = {
                    navController.navigate(NavigationItem.Historical.route)
                },
                onNavigateViaryDetails = { viaryId ->
                    navController.navigate(NavigationItem.ViaryDetails.route(viaryId))
                }
            )
        }
        screen(NavigationItem.Create.route) {
            CreateScreen(
                mainViewModel = viewModel,
                onNavigateBack = ::backToHome
            )
        }
        screen(
            route = NavigationItem.CreateFromPlan.route,
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) {
            CreateScreen(
                mainViewModel = viewModel,
                onNavigateBack = ::backToHome
            )
        }
        screen(NavigationItem.Plans.route) {
            PlansScreen(
                onPlanClick = { planId -> navController.navigate(NavigationItem.PlanDetail.route(planId)) }
            )
        }
        screen(
            route = NavigationItem.PlanDetail.route,
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) { backStackEntry ->
            val planId = backStackEntry.arguments?.getString("planId") ?: return@screen
            PlanDetailScreen(
                planId = planId,
                onBack = { navController.popBackStack() },
                onOpenDay = { day -> navController.navigate(NavigationItem.PlanDay.route(planId, day)) },
                canStartViary = !viewModel.hasViaryInProgress,
                onStartViary = { navController.navigate(NavigationItem.CreateFromPlan.route(planId)) },
            )
        }
        screen(
            route = NavigationItem.PlanDay.route,
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("day") { type = NavType.IntType },
            )
        ) { backStackEntry ->
            val planId = backStackEntry.arguments?.getString("planId") ?: return@screen
            val day = backStackEntry.arguments?.getInt("day") ?: 1
            PlanDayScreen(planId = planId, firstDay = day, onBack = { navController.popBackStack() })
        }
        screen(NavigationItem.Historical.route) {
            HistoricalScreen(
                mainViewModel = viewModel,
                onViaryClick = { viaryId ->
                    navController.navigate(NavigationItem.ViaryDetails.route(viaryId))
                },
                onNavigateCreate = {
                    // antes de saber se ha viagem em andamento, o destino certo ainda e incerto
                    if (viewModel.isViaryStateLoaded) {
                        navController.navigate(NavigationItem.primaryAction(viewModel.hasViaryInProgress).route)
                    }
                },
            )
        }
        composable(
            route = NavigationItem.ViaryDetails.route,
            arguments = listOf(navArgument("viaryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viaryId = backStackEntry.arguments?.getString("viaryId") ?: return@composable
            ViaryDetailsScreen(
                viaryId = viaryId,
                mainViewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavigationItem.Checkpoint.route) {
            CheckpointScreen(
                mainViewModel = viewModel,
                onNavigateBack = ::backToHome
            )
        }
    }
}