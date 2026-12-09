package com.mist.medicalmate.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.component.MedicalMateBannerEntrance
import com.mist.medicalmate.core.designsystem.rememberMedicalMateMotionEnabled

/** 11.1절의 레이어별 모션을 홈 진입부터 하나의 시간선으로 진행한다. */
internal class HomeEntryMotion(private val elapsed: State<Float>) {
    val finished: Boolean get() = elapsed.value >= DURATION_MS

    val banner = MedicalMateBannerEntrance(
        photo = Modifier.graphicsLayer {
            alpha = progress(0, 600, strong = false)
            val scale = 1f + 0.08f * (1f - progress(0, 1_400, strong = false))
            scaleX = scale
            scaleY = scale
        },
        title = Modifier.slide(250, 800, 14.dp),
        body = Modifier.slide(350, 900, 14.dp),
        link = Modifier.slide(450, 1_000, 14.dp),
    )

    val header: Modifier = Modifier.graphicsLayer { alpha = progress(150, 550, strong = false) }

    val sheet: Modifier = Modifier.graphicsLayer { translationY = 56.dp.toPx() * (1f - progress(100, 800)) }

    val action: Modifier = Modifier.slide(400, 900, 12.dp)
    val resumeOrEmpty: Modifier = Modifier.slide(490, 990, 12.dp)
    val recent: Modifier = Modifier.slide(580, 1_080, 12.dp)
    val upcoming: Modifier = Modifier.slide(670, 1_170, 12.dp)

    fun ringFill(): Float = progress(750, 1_550, strong = false)
    fun ringLabel(): Float = progress(1_000, 1_400, strong = false)

    private fun Modifier.slide(start: Int, end: Int, distance: Dp): Modifier = graphicsLayer {
        val fraction = progress(start, end)
        alpha = fraction
        translationY = distance.toPx() * (1f - fraction)
    }

    private fun progress(start: Int, end: Int, strong: Boolean = true): Float {
        val fraction = ((elapsed.value - start) / (end - start)).coerceIn(0f, 1f)
        return (if (strong) StrongEaseOut else EaseOut).transform(fraction)
    }
}

@Composable
internal fun rememberHomeEntryMotion(): HomeEntryMotion {
    val enabled = rememberMedicalMateMotionEnabled()
    val clock = remember { Animatable(if (enabled) 0f else DURATION_MS.toFloat()) }
    LaunchedEffect(enabled) {
        if (enabled) {
            clock.animateTo(DURATION_MS.toFloat(), tween(DURATION_MS, easing = LinearEasing))
        } else {
            clock.snapTo(DURATION_MS.toFloat())
        }
    }
    val elapsed = clock.asState()
    return remember(elapsed) { HomeEntryMotion(elapsed) }
}

private const val DURATION_MS = 1_550
private val StrongEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
