package com.trian0.viary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.trian0.viary.R

@Composable
fun TripCover(image: String?, modifier: Modifier = Modifier) {
    val fallbackCover = painterResource(R.drawable.ic_card_plan)
    if (image.isNullOrBlank()) {
        Image(
            painter = fallbackCover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        AsyncImage(
            model = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            error = fallbackCover,
            modifier = modifier,
        )
    }
}
