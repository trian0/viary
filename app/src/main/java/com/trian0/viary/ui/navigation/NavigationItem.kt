package com.trian0.viary.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.graphics.vector.ImageVector
import com.trian0.viary.R

sealed class NavigationItem(
    val route: String,
    val icon: ImageVector,
    @StringRes val labelRes: Int? = null,
) {
    object Splash : NavigationItem("splash", Icons.Outlined.Navigation)
    object Home : NavigationItem("home", Icons.Outlined.Home, R.string.nav_home)
    object Plans : NavigationItem("plans", Icons.Outlined.CalendarMonth, R.string.nav_plans)
    object Create : NavigationItem("create", Icons.Rounded.Add, R.string.nav_create)
    object CreateFromPlan : NavigationItem("create_from_plan/{planId}", Icons.Rounded.Add) {
        fun route(planId: String) = "create_from_plan/$planId"
    }
    object Historical : NavigationItem("historical", Icons.Outlined.History, R.string.nav_historical)
    object Checkpoint : NavigationItem("checkpoint", Icons.Rounded.Add, R.string.nav_checkpoint)
    object ViaryDetails : NavigationItem("viary_details/{viaryId}", Icons.Outlined.Home) {
        fun route(viaryId: String) = "viary_details/$viaryId"
    }
    object PlanDay : NavigationItem("plan_day/{planId}/{day}", Icons.Outlined.CalendarMonth) {
        fun route(planId: String, day: Int) = "plan_day/$planId/$day"
    }
    object PlanDetail : NavigationItem("plan_detail/{planId}", Icons.Outlined.CalendarMonth) {
        fun route(planId: String) = "plan_detail/$planId"
    }

    companion object {
        fun primaryAction(hasViaryInProgress: Boolean): NavigationItem =
            if (hasViaryInProgress) Checkpoint else Create
    }
}
