package com.trian0.viary.ui.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser

private const val ART_WIDTH = 400f
private const val ART_HEIGHT = 300f
private const val ART_HEIGHT_FRACTION = 0.78f
private const val FADE_START_FRACTION = 0.4f
private const val FADE_HEIGHT_FRACTION = 0.4f

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private val farMountains = path("M0 190 60 150 110 168 170 132 230 160 300 128 400 170V230H0Z")
private val mainMountain = path("M60 236 150 110 176 128 206 74 236 110 252 96 330 190 400 214V260H60Z")
private val mountainShadow = path("M206 74 236 110 252 96 330 190 400 214V260H230L222 150Z")
private val mountainHighlight = path("M150 110 176 128 160 160 132 150Z")
private val ground = path("M0 300V228C70 214 140 236 210 226S330 240 400 232V300Z")

private val skyBrush = Brush.verticalGradient(
    0f to Color(0xFF6FA8C2),
    0.7f to Color(0xFFC9DCDD),
    1f to Color(0xFFF2B68C),
    startY = 0f,
    endY = ART_HEIGHT,
)

@Composable
fun IntroIllustration(background: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val artAreaHeight = size.height * ART_HEIGHT_FRACTION
        val scale = maxOf(size.width / ART_WIDTH, artAreaHeight / ART_HEIGHT)

        clipRect(right = size.width, bottom = artAreaHeight) {
            withTransform({
                translate(
                    left = (size.width - ART_WIDTH * scale) / 2f,
                    top = (artAreaHeight - ART_HEIGHT * scale) / 2f,
                )
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                drawRect(skyBrush, size = Size(ART_WIDTH, ART_HEIGHT))
                drawPath(farMountains, Color(0xFF9AB2B8), alpha = 0.8f)
                drawPath(mainMountain, Color(0xFFC2623F))
                drawPath(mountainShadow, Color(0xFF7A3A28))
                drawPath(mountainHighlight, Color(0xFFE08A5E), alpha = 0.7f)
                drawPath(ground, Color(0xFF2B2521))
            }
        }

        val fadeTop = size.height * FADE_START_FRACTION
        val fadeHeight = size.height * FADE_HEIGHT_FRACTION
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(background.copy(alpha = 0f), background),
                startY = fadeTop,
                endY = fadeTop + fadeHeight,
            ),
            topLeft = Offset(0f, fadeTop),
            size = Size(size.width, size.height - fadeTop),
        )
    }
}
