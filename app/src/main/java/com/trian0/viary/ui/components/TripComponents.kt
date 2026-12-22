package com.trian0.viary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.trian0.viary.R

@Composable
fun TripCover(image: String?, modifier: Modifier = Modifier) {
    if (image.isNullOrBlank()) {
        Image(
            painter = painterResource(R.drawable.ic_card_plan),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        val context = LocalContext.current
        val request = remember(context, image) {
            ImageRequest.Builder(context).data(image).error(R.drawable.ic_card_plan).build()
        }
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}
