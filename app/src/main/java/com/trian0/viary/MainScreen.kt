package com.trian0.viary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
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
import com.trian0.viary.ads.ProvideBannerCache
import com.trian0.viary.ui.components.RequestLocationPermission
import com.trian0.viary.ui.components.RequestNotificationPermission
import com.trian0.viary.ui.navigation.AppNavigation
import com.trian0.viary.ui.navigation.BottomNavigation
import com.trian0.viary.ui.navigation.bottomBarRoutes
import com.trian0.viary.ui.theme.Travel

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    RequestLocationPermission()
    RequestNotificationPermission()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        color = Travel.Background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ProvideBannerCache {
                AppNavigation(
                    viewModel = viewModel,
                    navController = navController,
                )
            }

            AnimatedVisibility(
                visible = currentRoute in bottomBarRoutes,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    )
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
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
