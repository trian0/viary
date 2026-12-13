package com.trian0.viary.ui.plandetail

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.trian0.viary.R
import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.ui.theme.Travel

fun PlanActivityCategory.labelRes(): Int = when (this) {
    PlanActivityCategory.SIGHTSEEING -> R.string.activity_category_sightseeing
    PlanActivityCategory.FOOD -> R.string.activity_category_food
    PlanActivityCategory.DRIVE -> R.string.activity_category_drive
    PlanActivityCategory.STAY -> R.string.activity_category_stay
    PlanActivityCategory.FUEL -> R.string.activity_category_fuel
}

fun PlanActivityCategory.icon(): ImageVector = when (this) {
    PlanActivityCategory.SIGHTSEEING -> Icons.Outlined.PhotoCamera
    PlanActivityCategory.FOOD -> Icons.Outlined.Restaurant
    PlanActivityCategory.DRIVE -> Icons.Outlined.DirectionsCar
    PlanActivityCategory.STAY -> Icons.Outlined.Hotel
    PlanActivityCategory.FUEL -> Icons.Outlined.LocalGasStation
}

fun PlanActivityCategory.badgeColors(): Pair<Color, Color> = when (this) {
    PlanActivityCategory.DRIVE -> Travel.Ink to Color.White
    PlanActivityCategory.FOOD -> Color(0xFFFFE3D6) to Color(0xFFAE3100)
    PlanActivityCategory.FUEL -> Travel.Peach to Travel.PeachText
    PlanActivityCategory.SIGHTSEEING, PlanActivityCategory.STAY -> Travel.Info to Travel.Ink
}
