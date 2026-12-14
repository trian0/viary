package com.trian0.viary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trian0.viary.ui.components.RequestLocationPermission
import com.trian0.viary.ui.components.RequestNotificationPermission
import com.trian0.viary.ui.navigation.AppNavigation
import com.trian0.viary.ui.navigation.BottomNavigation
import com.trian0.viary.ui.navigation.NavigationItem
import com.trian0.viary.ui.theme.Tertiary90
import com.trian0.viary.ui.theme.Travel

private val screensWithoutBottomBar = setOf(
    NavigationItem.Splash.route,
    NavigationItem.Checkpoint.route,
    NavigationItem.ViaryDetails.route,
    NavigationItem.PlanDetail.route,
    NavigationItem.PlanDay.route,
    NavigationItem.Create.route,
    NavigationItem.CreateFromPlan.route,
)

private val travelStyledScreens = setOf(
    NavigationItem.Home.route,
    NavigationItem.Plans.route,
    NavigationItem.Historical.route,
    NavigationItem.PlanDetail.route,
    NavigationItem.PlanDay.route,
    NavigationItem.Create.route,
    NavigationItem.CreateFromPlan.route,
    NavigationItem.Checkpoint.route,
    NavigationItem.ViaryDetails.route,
)

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    RequestLocationPermission()
    RequestNotificationPermission()

    val showBottomBar = currentRoute !in screensWithoutBottomBar
    val isFullBleed = currentRoute == NavigationItem.Splash.route || currentRoute == NavigationItem.Checkpoint.route ||
        currentRoute == NavigationItem.ViaryDetails.route
    val screenBackground = if (currentRoute in travelStyledScreens) Travel.Background else Tertiary90.copy(alpha = 0.3f)
    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        containerColor = screenBackground,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isFullBleed) PaddingValues() else innerPadding)
                .background(screenBackground)
        ) {
            AppNavigation(
                viewModel = viewModel,
                navController = navController,
                paddingValues = PaddingValues(
                    bottom = if (showBottomBar) 100.dp else 0.dp
                )
            )

            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                ) {
                    BottomNavigation(
                        navController = navController,
                        currentRoute = currentRoute,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}