package com.mist.medicalmate.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.mist.medicalmate.core.designsystem.FigmaEaseInAndOut

/**
 * [MedicalMateToast]를 띄우고 거두는 자리. 프로토타입의 `DISSOLVE`대로 0.22초에 걸쳐 나타나고 0.3초에
 * 걸쳐 옅어진다.
 *
 * [value]가 null이 되면 사라진다. 옅어지는 동안에는 마지막 값으로 그린다 — 호출부의 문구와 톤이 먼저 비면 빈 토스트가
 * 옅어진다. 그동안 행동은 눌리지 않는다. 기기에서 애니메이션을 껐으면 바로 사라진다.
 *
 * 화면 안 자리(`align`)는 [modifier]로, 여백은 [content]의 토스트에 준다. 여백이 밖에 있으면 옅어지는 동안 그림자가
 * 토스트 테두리에서 잘린다.
 */
@Composable
fun <T : Any> MedicalMateToastHost(value: T?, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    val transition = updateTransition(value, label = "toast")
    transition.AnimatedVisibility(
        visible = { it != null },
        modifier = modifier,
        enter = fadeIn(tween(TOAST_APPEAR_MILLIS, easing = FigmaEaseInAndOut)),
        exit = fadeOut(tween(TOAST_FADE_MILLIS, easing = FigmaEaseInAndOut)),
    ) {
        (transition.targetState ?: transition.currentState)?.let { shown ->
            Box(if (value == null) Modifier.blockTouches() else Modifier) { content(shown) }
        }
    }
}

/** 문구가 하나뿐인 토스트. */
@Composable
fun MedicalMateToastHost(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    MedicalMateToastHost(value = Unit.takeIf { visible }, modifier = modifier) { content() }
}

private fun Modifier.blockTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}

private const val TOAST_APPEAR_MILLIS = 220

private const val TOAST_FADE_MILLIS = 300
