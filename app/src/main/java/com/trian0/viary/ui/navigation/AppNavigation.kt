package com.trian0.viary.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.trian0.viary.ui.viarydetails.ViaryDetailsScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavigation(
    viewModel: MainViewModel = koinViewModel(),
    navController: NavHostController,
    paddingValues: PaddingValues
) {
    fun leaveCreate(createRoute: String) {
        navController.navigate(NavigationItem.Home.route) {
            popUpTo(createRoute) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavigationItem.Splash.route,
        modifier = Modifier.padding(paddingValues)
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

        composable(NavigationItem.Home.route) {
            HomeScreen(
                mainViewModel = viewModel,
                onNavigateCheckpoint = {
                    navController.navigate(NavigationItem.Checkpoint.route) {
                        popUpTo(NavigationItem.Home.route) { inclusive = true }
                    }
                },
                onNavigateCreate = {
                    navController.navigate(NavigationItem.Create.route) {
                        popUpTo(NavigationItem.Home.route) { inclusive = true }
                    }
                },
                onNavigateHistorical = {
                    navController.navigate(NavigationItem.Historical.route)
                },
                onNavigateViaryDetails = { viaryId ->
                    navController.navigate(NavigationItem.ViaryDetails.route(viaryId))
                }
            )
        }
        composable(NavigationItem.Create.route) {
            CreateScreen(
                mainViewModel = viewModel,
                onNavigateBack = { leaveCreate(NavigationItem.Create.route) }
            )
        }
        composable(
            route = NavigationItem.CreateFromPlan.route,
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) {
            CreateScreen(
                mainViewModel = viewModel,
                onNavigateBack = { leaveCreate(NavigationItem.CreateFromPlan.route) }
            )
        }
        composable(NavigationItem.Plans.route) {
            PlansScreen(
                onPlanClick = { planId -> navController.navigate(NavigationItem.PlanDetail.route(planId)) }
            )
        }
        composable(
            route = NavigationItem.PlanDetail.route,
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) { backStackEntry ->
            val planId = backStackEntry.arguments?.getString("planId") ?: return@composable
            PlanDetailScreen(
                planId = planId,
                onBack = { navController.popBackStack() },
                onOpenDay = { day -> navController.navigate(NavigationItem.PlanDay.route(planId, day)) },
                canStartViary = !viewModel.hasViaryInProgress,
                onStartViary = { navController.navigate(NavigationItem.CreateFromPlan.route(planId)) },
            )
        }
        composable(
            route = NavigationItem.PlanDay.route,
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("day") { type = NavType.IntType },
            )
        ) { backStackEntry ->
            val planId = backStackEntry.arguments?.getString("planId") ?: return@composable
            val day = backStackEntry.arguments?.getInt("day") ?: 1
            PlanDayScreen(planId = planId, firstDay = day, onBack = { navController.popBackStack() })
        }
        composable(NavigationItem.Historical.route) {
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
                onNavigateBack = {
                    navController.navigate(NavigationItem.Home.route) {
                        popUpTo(NavigationItem.Checkpoint.route) { inclusive = true }
                    }
                }
            )
        }
    }
}