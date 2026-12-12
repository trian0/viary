package com.trian0.viary.ui.splash

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.SplashNavState
import com.trian0.viary.ui.theme.PlusJakartaSans

private val RiseEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

private val routeIcon = PathParser()
    .parsePathString("M8 18h7a3.5 3.5 0 0 0 0-7H9a3.5 3.5 0 0 1 0-7h7").toPath()
private val arrowIcon = PathParser().parsePathString("M5 12h14M13 6l6 6-6 6").toPath()

@Composable
fun CustomSplashScreen(
    onNavigateToHome: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val navState by viewModel.navState.collectAsStateWithLifecycle()
    val currentOnNavigateToHome by rememberUpdatedState(onNavigateToHome)
    val showIntro by viewModel.showIntro.collectAsStateWithLifecycle()
    val background = colorResource(R.color.introBackground)

    LaunchedEffect(navState, showIntro) {
        if (navState is SplashNavState.NavigateToHome && !showIntro) currentOnNavigateToHome()
    }

    if (showIntro) {
        IntroContent(background = background, onStart = viewModel::onIntroFinished)
    } else {
        Box(modifier = Modifier.fillMaxSize().background(background))
    }
}

@Composable
private fun IntroContent(background: Color, onStart: () -> Unit) {
    val inPreview = LocalInspectionMode.current
    var revealed by remember { mutableStateOf(inPreview) }
    LaunchedEffect(Unit) { revealed = true }
    val reveal by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 550, delayMillis = 100, easing = RiseEasing),
        label = "introReveal",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(background)) {
        IntroIllustration(background = background)

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 26.dp, end = 26.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Bottom),
        ) {
            TagChip(text = stringResource(R.string.intro_tag))

            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = reveal
                    translationY = (1f - reveal) * 14.dp.toPx()
                }
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 60.sp,
                        lineHeight = 57.sp,
                        letterSpacing = (-0.04).em,
                    ),
                )
                Text(
                    text = stringResource(R.string.intro_subtitle),
                    color = colorResource(R.color.introSubtitle),
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .widthIn(max = 280.dp),
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                    ),
                )
            }

            StartButton(
                text = stringResource(R.string.intro_start),
                textColor = background,
                onClick = onStart,
            )
        }
    }
}

@Composable
private fun TagChip(text: String) {
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)), CircleShape)
            .padding(start = 5.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.size(24.dp).clip(CircleShape).background(colorResource(R.color.introAccent)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val scale = size.width / 24f
                withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
                    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round)
                    drawCircle(Color.White, radius = 2f, center = Offset(6f, 18f), style = stroke)
                    drawCircle(Color.White, radius = 2f, center = Offset(18f, 6f), style = stroke)
                    drawPath(routeIcon, Color.White, style = stroke)
                }
            }
        }
        Text(
            text = text,
            color = Color.White,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
            ),
        )
    }
}

@Composable
private fun StartButton(text: String, textColor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("intro_start")
            .padding(start = 28.dp, end = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = text,
            color = textColor,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
        )
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(colorResource(R.color.introAccent)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val scale = size.width / 24f
                withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
                    drawPath(
                        arrowIcon,
                        Color.White,
                        style = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}

@Preview(name = "Português", locale = "pt", widthDp = 390, heightDp = 812)
@Preview(name = "Español", locale = "es", widthDp = 390, heightDp = 812)
@Preview(name = "Français", locale = "fr", widthDp = 390, heightDp = 812)
@Preview(widthDp = 390, heightDp = 812)
@Composable
private fun IntroContentPreview() {
    IntroContent(background = colorResource(R.color.introBackground), onStart = {})
}
