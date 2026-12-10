package com.mist.medicalmate.home.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.component.MedicalMateBannerEntrance
import com.mist.medicalmate.core.designsystem.rememberMedicalMateMotionEnabled

/**
 * 11.1절의 레이어별 모션을 홈 진입부터 하나의 시간선으로 진행한다.
 *
 * **시계가 둘이다**(가이드 11.4 · 사용자 결정). 사진 · 시트는 홈을 불러오는 동안의 스켈레톤이라 [skeleton] 시계로
 * 바로 끝까지 간다. 헤더 · 배너 글 · 시트 안 블록 · 진행 원은 내용이 있어야 보이므로 [content] 시계를 따른다. 이
 * 시계는 불러오는 동안 첫 내용 움직임(헤더, [CONTENT_HOLD_MS]) 앞에서 멈춰 있다가, 다 불러오면 그 자리부터 원래
 * 속도로 이어 간다. 그래서 블록 사이의 순서와 간격은 시안 그대로이고, 빨리 불러오면 전체가 시안의 1.55초다.
 * 시계 하나로 두면 불러오는 사이에 시간이 다 지나가 카드가 움직임 없이 나타난다.
 */
internal class HomeEntryMotion(private val skeleton: State<Float>, private val content: State<Float>) {
    val finished: Boolean get() = content.value >= DURATION_MS

    val banner = MedicalMateBannerEntrance(
        photo = Modifier.graphicsLayer {
            alpha = skeleton.progress(0, 600, strong = false)
            val scale = 1f + 0.08f * (1f - skeleton.progress(0, 1_400, strong = false))
            scaleX = scale
            scaleY = scale
        },
        title = Modifier.slide(250, 800, 14.dp),
        body = Modifier.slide(350, 900, 14.dp),
        link = Modifier.slide(450, 1_000, 14.dp),
    )

    val header: Modifier = Modifier.graphicsLayer { alpha = content.progress(150, 550, strong = false) }

    val sheet: Modifier = Modifier.graphicsLayer { translationY = 56.dp.toPx() * (1f - skeleton.progress(100, 800)) }

    val action: Modifier = Modifier.slide(400, 900, 12.dp)
    val resumeOrEmpty: Modifier = Modifier.slide(490, 990, 12.dp)
    val recent: Modifier = Modifier.slide(580, 1_080, 12.dp)
    val upcoming: Modifier = Modifier.slide(670, 1_170, 12.dp)

    fun ringFill(): Float = content.progress(750, 1_550, strong = false)
    fun ringLabel(): Float = content.progress(1_000, 1_400, strong = false)

    private fun Modifier.slide(start: Int, end: Int, distance: Dp): Modifier = graphicsLayer {
        val fraction = content.progress(start, end)
        alpha = fraction
        translationY = distance.toPx() * (1f - fraction)
    }
}

private fun State<Float>.progress(start: Int, end: Int, strong: Boolean = true): Float {
    val fraction = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return (if (strong) StrongEaseOut else EaseOut).transform(fraction)
}

/**
 * 내용 시계가 가리키는 시각(밀리초). [sinceEntry]는 홈에 들어온 뒤 흐른 시간, [loadedAt]은 다 불러온 때(아직이면
 * null)다. 불러오기 전에는 [CONTENT_HOLD_MS]에서 멈추고, 불러온 뒤에는 멈춘 만큼 늦게 흐른다.
 */
internal fun homeEntryContentElapsed(sinceEntry: Long, loadedAt: Long?): Long {
    val elapsed = when {
        loadedAt == null -> minOf(sinceEntry, CONTENT_HOLD_MS)
        else -> sinceEntry - maxOf(0L, loadedAt - CONTENT_HOLD_MS)
    }
    return elapsed.coerceIn(0L, DURATION_MS.toLong())
}

/** @param loaded 홈을 다 불러왔는지. 실패도 다 불러온 것으로 본다 — 더 기다릴 것이 없다. */
@Composable
internal fun rememberHomeEntryMotion(loaded: Boolean): HomeEntryMotion {
    val enabled = rememberMedicalMateMotionEnabled()
    val initial = if (enabled) 0f else DURATION_MS.toFloat()
    val skeleton = remember { mutableFloatStateOf(initial) }
    val content = remember { mutableFloatStateOf(initial) }
    val loadedNow by rememberUpdatedState(loaded)
    LaunchedEffect(enabled) {
        if (!enabled) {
            skeleton.floatValue = DURATION_MS.toFloat()
            content.floatValue = DURATION_MS.toFloat()
            return@LaunchedEffect
        }
        val start = withFrameMillis { it }
        var loadedAt: Long? = null
        while (content.floatValue < DURATION_MS) {
            withFrameMillis { now ->
                val sinceEntry = now - start
                if (loadedAt == null && loadedNow) loadedAt = sinceEntry
                skeleton.floatValue = minOf(sinceEntry, DURATION_MS.toLong()).toFloat()
                content.floatValue = homeEntryContentElapsed(sinceEntry, loadedAt).toFloat()
            }
        }
        skeleton.floatValue = DURATION_MS.toFloat()
    }
    return remember(skeleton, content) { HomeEntryMotion(skeleton, content) }
}

/** 내용 모션이 불러오는 동안 멈춰 서는 자리. 내용 쪽 첫 움직임인 헤더가 나타나기 시작하는 때다. */
internal const val CONTENT_HOLD_MS = 150L

internal const val DURATION_MS = 1_550
private val StrongEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
