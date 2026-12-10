package com.mist.medicalmate.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import kotlinx.coroutines.launch

/**
 * `Progress Ring`(`Step=1/3` …). 지름 44 · 굵기 3.96(지름의 9%) · 빈 칸 `bg/subtle` · 채움 `bg/primary`. 끝은 각지다.
 *
 * **카드가 뜨면 호가 0에서 [done]까지 찬다**(#318). 홈 프로토타입(`3677:11740`)의 `Progress (열린 호 · 0→1/3)`가 0.75초
 * 뒤에 0.8초 동안 ease-out으로 그려지고, 숫자(`Step`)는 1초 뒤에 0.4초 동안 ease-out으로 나타난다. 진행이 바뀌면
 * 다시 찬다. 기기에서 애니메이션을 껐으면 바로 다 찬 모양이다.
 *
 * [fillFraction] · [labelFraction]을 주면 호와 숫자의 진행을 호출자가 정한다(홈 첫 진입 모션).
 */
@Composable
fun MedicalMateProgressRing(
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
    fillFraction: (() -> Float)? = null,
    labelFraction: (() -> Float)? = null,
) {
    val track = MedicalMateTheme.colors.bgSubtle
    val fill = MedicalMateTheme.colors.bgPrimary
    val spoken = stringResource(R.string.progress_step, done, total)
    val drawn = remember(done, total) { Animatable(0f) }
    val stepAlpha = remember(done, total) { Animatable(0f) }
    LaunchedEffect(drawn, stepAlpha, fillFraction) {
        if (fillFraction != null) return@LaunchedEffect
        launch { drawn.animateTo(1f, tween(RING_FILL_MS, delayMillis = RING_FILL_DELAY_MS, easing = CssEaseOut)) }
        stepAlpha.animateTo(1f, tween(STEP_FADE_MS, delayMillis = STEP_FADE_DELAY_MS, easing = CssEaseOut))
    }
    Box(
        modifier = modifier.size(RingSize).clearAndSetSemantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(RingSize)) {
            val width = size.minDimension * RING_STROKE_RATIO
            val inset = width / 2
            val arcSize = Size(size.width - width, size.height - width)
            val topLeft = Offset(inset, inset)
            drawArc(track, 0f, FULL_TURN, false, topLeft, arcSize, style = Stroke(width))
            if (total > 0 && done > 0) {
                val sweep = FULL_TURN * done / total * (fillFraction?.invoke() ?: drawn.value)
                drawArc(fill, START_ANGLE, sweep, false, topLeft, arcSize, style = Stroke(width))
            }
        }
        Text(
            text = "$done/$total",
            style = MedicalMateTheme.typography.labelXS,
            color = MedicalMateTheme.colors.fgPrimary,
            modifier = Modifier.graphicsLayer { alpha = labelFraction?.invoke() ?: stepAlpha.value },
        )
    }
}

/** CSS `ease-out`. 프로토타입이 이 곡선이다. */
private val CssEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private const val RING_FILL_DELAY_MS = 750
private const val RING_FILL_MS = 800
private const val STEP_FADE_DELAY_MS = 1_000
private const val STEP_FADE_MS = 400

private val RingSize = 44.dp

/** 마스터 원의 굵기 3.96 ÷ 지름 44. */
private const val RING_STROKE_RATIO = 0.09f
private const val FULL_TURN = 360f

/** 12시에서 시작한다. */
private const val START_ANGLE = -90f
