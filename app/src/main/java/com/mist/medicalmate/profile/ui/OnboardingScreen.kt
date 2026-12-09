package com.mist.medicalmate.profile.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateButton
import com.mist.medicalmate.core.designsystem.component.MedicalMateFooter
import com.mist.medicalmate.core.designsystem.component.MedicalMateOnboardingProgress

/**
 * 와이어프레임 온보딩 v2. Figma `V2-00`~`V2-03`.
 *
 * 로그인 뒤 한 번 지나간다. 상단 바에 Nav Bar를 두지 않는다. 뒤로 갈 곳이 로그인이라
 * 돌아가면 로그아웃처럼 읽힌다. 앞으로 가는 길과 건너뛰는 길만 둔다. 시안도 그렇다.
 *
 * **장은 프로토타입대로 겹쳐 바뀐다**(#318). 12월 정본의 온보딩 프로토타입의 다음 버튼이 `DISSOLVE` 350ms
 * `EASE_IN_AND_OUT`으로 다음 장을 연다. 전에는 #227에서 정한 대로 옆으로 밀렸는데 시안에 맞춰 바꿨다. 되짚을
 * 때도 같은 전환이다.
 *
 * 상단 바와 하단 버튼은 그대로 둔다. 진행 표시가 함께 밀리면 몇 번째 장인지가 눈에서
 * 사라지고, 버튼은 자리가 고정이라 손가락이 따라다니지 않아도 된다.
 *
 * 글이 그림보다 위다. v1은 그림을 먼저 놓았는데 시안이 순서를 바꿨다.
 */
@Composable
fun OnboardingScreen(
    page: OnboardingPage,
    onNextClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPreviousClick: () -> Unit = {},
) {
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .background(MedicalMateTheme.colors.bgSurface),
    ) {
        TopBar(page = page, onSkipClick = onSkipClick)
        PageContent(
            page = page,
            onNext = onNextClick,
            onPrevious = onPreviousClick,
        )
        MedicalMateFooter {
            MedicalMateButton(
                label = stringResource(page.ctaLabel),
                onClick = onNextClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * 진행 표시와 건너뛰기.
 *
 * 시안이 건너뛰기 폭과 같은 빈 칸을 왼쪽에 둬서 진행 표시를 가운데에 세운다. 그 빈 칸을
 * 59로 박지 않고 양쪽에 같은 가중치를 준다. 결과는 시안과 같고, 글꼴 배율이 커져 건너뛰기가
 * 넓어져도 진행 표시가 한쪽으로 밀리지 않는다.
 *
 * 건너뛰기는 `Button`이 아니다. Ghost 버튼의 라벨이 15·13인데 시안은 `Body/L Strong` 17이다.
 * 대신 48 터치 영역과 버튼 역할을 얹는다 — 글자 높이가 26뿐이라 그냥 두면 접근성 기준에
 * 못 미친다.
 *
 * 마지막 장에도 둔다. 시안 네 장이 모두 그렇다.
 */
@Composable
private fun TopBar(page: OnboardingPage, onSkipClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TopBarHeight)
            .padding(horizontal = MedicalMateSize.gutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.weight(1f))
        MedicalMateOnboardingProgress(current = page.step, total = OnboardingPage.total)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = MedicalMateSize.touchMin)
                    .clip(MedicalMateRadius.sm)
                    .clickable(role = Role.Button, onClick = onSkipClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    style = MedicalMateTheme.typography.bodyLStrong,
                    color = MedicalMateTheme.colors.fgSubtle,
                )
            }
        }
    }
}

/** 문구와 미리보기를 스크롤하고 상단 진행과 하단 버튼은 고정한다. */
@Composable
private fun ColumnScope.PageContent(page: OnboardingPage, onNext: () -> Unit, onPrevious: () -> Unit) {
    val threshold = with(LocalDensity.current) { SwipeThreshold.toPx() }
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val dissolve = tween<Float>(PAGE_DURATION, easing = FigmaEaseInAndOut)
            fadeIn(dissolve) togetherWith fadeOut(dissolve)
        },
        modifier =
        Modifier
            .fillMaxWidth()
            .weight(1f)
            // 손가락으로 넘기고 되짚는다(#239). 끌리는 동안 화면이 따라오지는 않는다 —
            // `AnimatedContent`가 장을 통째로 갈아 끼우는 구조라 중간 상태가 없고,
            // 손을 떼는 순간 같은 전환이 돈다.
            .pointerInput(page) {
                var dragged = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = {
                        when {
                            dragged <= -threshold && !page.isLast -> onNext()
                            dragged >= threshold -> onPrevious()
                        }
                    },
                ) { change, amount ->
                    change.consume()
                    dragged += amount
                }
            },
        label = "onboarding",
    ) { shown ->
        PageBody(shown)
    }
}

/** 한 장의 문구와 저절로 도는 앱 미리보기(`Onboarding Preview`). */
@Composable
private fun PageBody(shown: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = MedicalMateSize.gutter,
                end = MedicalMateSize.gutter,
                top = MedicalMateSize.onboardingTop,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MedicalMateSize.onboardingGap),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12)) {
            Text(
                text = stringResource(shown.title),
                style = MedicalMateTheme.typography.displayM,
                color = MedicalMateTheme.colors.fgDefault,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(shown.description),
                style = MedicalMateTheme.typography.bodyMStrong,
                color = MedicalMateTheme.colors.fgSubtle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OnboardingPreview(page = shown)
    }
}

/** 프로토타입의 `DISSOLVE` 길이다. */
private const val PAGE_DURATION = 350

/** Figma의 `EASE_IN_AND_OUT`. */
private val FigmaEaseInAndOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/** 진행 표시와 건너뛰기를 담는 상단 바. */
private val TopBarHeight = 56.dp

/** 장이 넘어가는 최소 거리. 이보다 짧으면 넘기려던 것이 아니라 스쳤다고 본다. */
private val SwipeThreshold = 56.dp

@MedicalMateScreenPreviews
@Composable
private fun OnboardingPreparePreview() {
    MedicalMateTheme {
        OnboardingScreen(page = OnboardingPage.PREPARE, onNextClick = {}, onSkipClick = {})
    }
}

@MedicalMateScreenPreviews
@Composable
private fun OnboardingPointPreview() {
    MedicalMateTheme {
        OnboardingScreen(page = OnboardingPage.POINT, onNextClick = {}, onSkipClick = {})
    }
}

@MedicalMateScreenPreviews
@Composable
private fun OnboardingCardPreview() {
    MedicalMateTheme {
        OnboardingScreen(page = OnboardingPage.CARD, onNextClick = {}, onSkipClick = {})
    }
}

@MedicalMateScreenPreviews
@Composable
private fun OnboardingFollowPreview() {
    MedicalMateTheme {
        OnboardingScreen(page = OnboardingPage.FOLLOW, onNextClick = {}, onSkipClick = {})
    }
}
