package com.mist.medicalmate.profile.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.rememberMedicalMateMotionEnabled
import kotlinx.coroutines.delay

/**
 * Figma `Onboarding Preview / 1 Start · 2 Point · 3 Organize · 4 Continue`(`4701:13691` · `13722` · `13753` · `13784`).
 *
 * 254×401 휴대폰 틀 안에서 앱 화면이 저절로 돈다. 틀(`휴대폰 외곽`) 위 (6, 6)에 반경 20으로 자른 화면을 두고, 그
 * 안에 시작 장면과 결과 장면 두 장이 겹친다. 프로토타입이 상태를 `AFTER_TIMEOUT`으로 넘기고 `SMART_ANIMATE`
 * `EASE_IN_AND_OUT`으로 잇는다 — 그 시간과 각 상태의 레이어 값을 그대로 옮겼다([OnboardingPreviewStep]).
 *
 * - 시작 → 누름: 터치 표시가 7에서 12로 커지며 62%로 나타난다.
 * - 누름 → 결과: 시작 장면이 왼쪽으로 15 밀리며 사라지고, 결과 장면이 오른쪽 15에서 들어온다. 터치 표시는 15로
 *   커지며 사라진다.
 * - 3 · 4는 결과 장면에서 한 번 더 아래로 굴러간다(3은 브리핑 카드 끝까지, 4는 진료 후 기록 끝까지와 스크롤 막대).
 * - 마지막 상태에서 시작으로 돌아와 되풀이한다.
 *
 * 그림은 축소 그림(`App Excerpt`)이라 Figma에서 레이어마다 3배로 내보낸 래스터다. 글자 스타일 · 간격 토큰은
 * 문서가 예외로 둔 자리다. 화면 면만 `bg/surface`이고 터치 표시도 Figma가 `bg/surface`에 묶었다.
 *
 * 기기에서 애니메이션을 껐으면 돌지 않고 마지막 상태(결과 · 카드 끝 · 기록 끝)를 보인다 — 문서의 재생 규칙이
 * "모든 모션을 건너뛰고 마지막 상태를 바로 보여 준다"이다. 꾸밈 그림이라 보조기술에는 읽히지 않는다.
 */
@Composable
internal fun OnboardingPreview(page: OnboardingPage, modifier: Modifier = Modifier) {
    val spec = page.preview
    val motion = rememberMedicalMateMotionEnabled()
    var index by remember(page, motion) { mutableIntStateOf(if (motion) 0 else spec.steps.lastIndex) }
    if (motion) {
        LaunchedEffect(page) {
            // 상태가 보인 뒤 `AFTER_TIMEOUT`만큼 기다리고, 다음 상태로 넘어가는 전환이 끝나면 다시 센다.
            while (true) {
                delay(spec.steps[index].holdMs.toLong())
                index = (index + 1) % spec.steps.size
                delay(spec.steps[index].enterMs.toLong())
            }
        }
    }
    val step = spec.steps[index]
    val phase = step.phase

    // 다음 상태로 들어가는 전환 하나가 모든 레이어에 같은 길이와 곡선으로 걸린다(스마트 애니메이트).
    fun <T> move() = tween<T>(if (motion) step.enterMs else 0, easing = FigmaEaseInAndOut)

    val startAlpha by animateFloatAsState(if (phase.showsResult) 0f else 1f, move(), label = "startAlpha")
    val startX by animateDpAsState(if (phase.showsResult) -SceneShift else 0.dp, move(), label = "startX")
    val resultAlpha by animateFloatAsState(if (phase.showsResult) 1f else 0f, move(), label = "resultAlpha")
    val resultX by animateDpAsState(if (phase.showsResult) 0.dp else SceneShift, move(), label = "resultX")
    val scrolled by animateFloatAsState(if (phase == PreviewPhase.END) 1f else 0f, move(), label = "scrolled")
    val touchSize by animateDpAsState(phase.touchSize, move(), label = "touchSize")
    val touchAlpha by animateFloatAsState(if (phase == PreviewPhase.TAP) TOUCH_ALPHA else 0f, move(), label = "touch")

    Box(modifier.size(PreviewWidth, PreviewHeight).clipToBounds()) {
        Image(
            painter = painterResource(R.drawable.img_onboarding_preview_frame),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.size(PreviewWidth, PreviewHeight),
        )
        Box(
            Modifier
                .offset(ScreenInset, ScreenInset)
                .size(SceneWidth, ScreenHeight)
                .clip(RoundedCornerShape(ScreenRadius))
                .background(MedicalMateTheme.colors.bgSurface),
        ) {
            Scene(startX, startAlpha) { SceneImage(spec.start, SceneHeight) }
            Scene(resultX, resultAlpha) { ResultScene(spec.result, scrolled) }
        }
        Box(
            Modifier
                .offset {
                    IntOffset((spec.touchX - touchSize / 2).roundToPx(), (spec.touchY - touchSize / 2).roundToPx())
                }
                .size(touchSize)
                .alpha(touchAlpha)
                .background(MedicalMateTheme.colors.bgSurface, CircleShape),
        )
    }
}

@Composable
private fun Scene(x: Dp, alpha: Float, content: @Composable () -> Unit) {
    val shift = with(LocalDensity.current) { x.toPx() }
    Box(
        Modifier
            .size(SceneWidth, SceneHeight)
            .graphicsLayer {
                translationX = shift
                this.alpha = alpha
            },
    ) { content() }
}

@Composable
private fun SceneImage(@DrawableRes image: Int, height: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier.size(SceneWidth, height),
    )
}

/** 결과 장면. 3 · 4는 상단 바 아래에서 본문이 굴러간다. */
@Composable
private fun ResultScene(result: PreviewResult, scrolled: Float) {
    when (result) {
        is PreviewResult.Still -> SceneImage(result.image, SceneHeight)
        is PreviewResult.Scroll -> Box(Modifier.size(SceneWidth, SceneHeight)) {
            Box(
                Modifier
                    .offset(y = ResultBarHeight)
                    .size(SceneWidth, SceneHeight - ResultBarHeight)
                    .clipToBounds(),
            ) {
                SceneImage(
                    result.body,
                    result.bodyHeight,
                    // 굴러가는 칸(357)보다 긴 본문이라 칸의 높이 제한을 풀어야 제 길이(720 · 434)로 놓인다.
                    Modifier
                        .wrapContentHeight(Alignment.Top, unbounded = true)
                        .offset { IntOffset(0, -(result.scrollEnd * scrolled).roundToPx()) },
                )
            }
            SceneImage(result.bar, ResultBarHeight)
            if (result.scrollbar != null) {
                Image(
                    painter = painterResource(result.scrollbar),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ScrollbarX.roundToPx(),
                                (ScrollbarTop + (ScrollbarBottom - ScrollbarTop) * scrolled).roundToPx(),
                            )
                        }
                        .size(ScrollbarWidth, ScrollbarHeight),
                )
            }
        }
    }
}

/** 프로토타입 상태. `Card Bottom` · `Scroll End`가 [END]다. */
internal enum class PreviewPhase(val touchSize: Dp) {
    START(7.dp),
    TAP(12.dp),
    RESULT(15.dp),
    END(15.dp),
    ;

    val showsResult: Boolean get() = this == RESULT || this == END
}

/**
 * 한 상태. [enterMs]는 앞 상태에서 이 상태로 넘어오는 스마트 애니메이트 길이, [holdMs]는 넘어온 뒤 다음으로 가기까지
 * 기다리는 `AFTER_TIMEOUT`이다.
 */
internal data class OnboardingPreviewStep(val phase: PreviewPhase, val enterMs: Int, val holdMs: Int)

internal sealed interface PreviewResult {
    data class Still(@DrawableRes val image: Int) : PreviewResult

    data class Scroll(
        @DrawableRes val bar: Int,
        @DrawableRes val body: Int,
        val bodyHeight: Dp,
        val scrollEnd: Dp,
        @DrawableRes val scrollbar: Int? = null,
    ) : PreviewResult
}

/** 한 장의 미리보기. 터치 표시 자리([touchX], [touchY])는 원의 중심이고 틀 왼쪽 위에서 잰다. */
internal data class OnboardingPreviewSpec(
    @DrawableRes val start: Int,
    val result: PreviewResult,
    val touchX: Dp,
    val touchY: Dp,
    val steps: List<OnboardingPreviewStep>,
)

/** 1 · 2의 세 상태. 마지막 380은 결과에서 시작으로 돌아가는 전환이다. */
private val SwapSteps = listOf(
    OnboardingPreviewStep(PreviewPhase.START, enterMs = 380, holdMs = 1220),
    OnboardingPreviewStep(PreviewPhase.TAP, enterMs = 160, holdMs = 190),
    OnboardingPreviewStep(PreviewPhase.RESULT, enterMs = 360, holdMs = 2140),
)

internal val OnboardingPage.preview: OnboardingPreviewSpec
    get() = when (this) {
        OnboardingPage.PREPARE -> OnboardingPreviewSpec(
            start = R.drawable.img_onboarding_preview_symptom_start,
            result = PreviewResult.Still(R.drawable.img_onboarding_preview_body_point),
            touchX = 206.5.dp,
            touchY = 256.5.dp,
            steps = SwapSteps,
        )

        OnboardingPage.POINT -> OnboardingPreviewSpec(
            start = R.drawable.img_onboarding_preview_body_point,
            result = PreviewResult.Still(R.drawable.img_onboarding_preview_pain_level),
            touchX = 126.5.dp,
            touchY = 268.5.dp,
            steps = SwapSteps,
        )

        OnboardingPage.CARD -> OnboardingPreviewSpec(
            start = R.drawable.img_onboarding_preview_symptom_chat,
            result = PreviewResult.Scroll(
                bar = R.drawable.img_onboarding_preview_card_nav,
                body = R.drawable.img_onboarding_preview_card_body,
                bodyHeight = 720.dp,
                scrollEnd = 362.6.dp,
            ),
            touchX = 127.5.dp,
            touchY = 297.5.dp,
            steps = listOf(
                OnboardingPreviewStep(PreviewPhase.START, enterMs = 420, holdMs = 1220),
                OnboardingPreviewStep(PreviewPhase.TAP, enterMs = 160, holdMs = 190),
                OnboardingPreviewStep(PreviewPhase.RESULT, enterMs = 360, holdMs = 1250),
                OnboardingPreviewStep(PreviewPhase.END, enterMs = 880, holdMs = 2200),
            ),
        )

        OnboardingPage.FOLLOW -> OnboardingPreviewSpec(
            start = R.drawable.img_onboarding_preview_memo,
            result = PreviewResult.Scroll(
                bar = R.drawable.img_onboarding_preview_record_nav,
                body = R.drawable.img_onboarding_preview_record_body,
                bodyHeight = 433.6.dp,
                scrollEnd = 76.2.dp,
                scrollbar = R.drawable.img_onboarding_preview_scrollbar,
            ),
            touchX = 127.5.dp,
            touchY = 347.5.dp,
            steps = listOf(
                OnboardingPreviewStep(PreviewPhase.START, enterMs = 380, holdMs = 1220),
                OnboardingPreviewStep(PreviewPhase.TAP, enterMs = 160, holdMs = 190),
                OnboardingPreviewStep(PreviewPhase.RESULT, enterMs = 360, holdMs = 1550),
                OnboardingPreviewStep(PreviewPhase.END, enterMs = 1160, holdMs = 2700),
            ),
        )
    }

/** Figma의 `EASE_IN_AND_OUT`. */
private val FigmaEaseInAndOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

private val PreviewWidth = 254.dp
private val PreviewHeight = 401.dp

/** `실제 앱 화면`. 틀 안 (6, 6)에 242×415, 반경 20이고 틀이 401에서 잘라 아래 모서리는 보이지 않는다. */
private val ScreenInset = 6.dp
private val ScreenHeight = 415.dp
private val ScreenRadius = 20.dp

private val SceneWidth = 242.dp
private val SceneHeight = 395.dp

/** 장면이 바뀔 때 미는 거리. */
private val SceneShift = 15.dp

private const val TOUCH_ALPHA = 0.62f

/** 결과 장면의 상단 바 높이. 그 아래가 굴러가는 칸이다. */
private val ResultBarHeight = 37.64.dp

private val ScrollbarX = 237.dp
private val ScrollbarTop = 45.dp
private val ScrollbarBottom = 346.dp
private val ScrollbarWidth = 2.dp
private val ScrollbarHeight = 41.dp

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewPreview() {
    MedicalMateTheme {
        OnboardingPreview(page = OnboardingPage.CARD)
    }
}
