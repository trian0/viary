package com.trian0.viary.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.trian0.viary.MainViewModel
import com.trian0.viary.ui.components.NavigationBottomItem
import com.trian0.viary.ui.theme.NavBarDark

@Composable
fun BottomNavigation(
    navController: NavController,
    currentRoute: String?,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val actionItem = if (viewModel.hasViaryInProgress) NavigationItem.Checkpoint else NavigationItem.Create
    val items = remember(actionItem) {
        listOf(
            NavigationItem.Home,
            NavigationItem.Plans,
            actionItem,
            NavigationItem.Historical,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                clip = false,
            )
            .background(NavBarDark, CircleShape)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            NavigationBottomItem(
                selected = currentRoute == item.route,
                highlighted = item == actionItem,
                onClick = {
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                    }
                },
                icon = item.icon,
                contentDescription = item.labelRes?.let { stringResource(it) },
                modifier = Modifier.testTag("nav_${item.route}")
            )
        }
    }
}
