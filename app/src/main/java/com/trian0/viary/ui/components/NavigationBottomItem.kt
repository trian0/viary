package com.trian0.viary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.trian0.viary.ui.theme.NavBarDark
import com.trian0.viary.ui.theme.NavIconInactive
import com.trian0.viary.ui.theme.Primary
import com.trian0.viary.ui.theme.White

@Composable
fun NavigationBottomItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val background = when {
        highlighted -> Primary
        selected -> White
        else -> null
    }
    val tint = when {
        highlighted -> White
        selected -> NavBarDark
        else -> NavIconInactive
    }

    Box(
        modifier = modifier
            .size(54.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null
            )
            .then(if (background != null) Modifier.background(background, CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
