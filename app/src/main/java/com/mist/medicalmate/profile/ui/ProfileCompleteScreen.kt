package com.mist.medicalmate.profile.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.KeyframesSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateLogo
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateStatusBarIcons
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.backgroundBehindSystemBars
import com.mist.medicalmate.core.designsystem.medicalMateBottomInset
import com.mist.medicalmate.core.designsystem.rememberMedicalMateMotionEnabled
import kotlinx.coroutines.delay

/**
 * 와이어프레임 1b-4. Figma `3663:6999`.
 *
 * 신상정보 세 화면(복용약·기저질환·알러지)을 끝내고 완료를 누르면 나온다. 버튼이 없어서
 * 머문 뒤 스스로 [onFinished]를 부른다. 다음은 `1b-4 · 홈 · 등록 완료 토스트`다.
 *
 * 전달 가이드 11.3절의 모션을 재생한 뒤 홈으로 이동한다. 시스템 동작 줄이기가 켜지면
 * 로고 조각을 즉시 정지 위치에 표시한다.
 */
@Composable
fun ProfileCompleteScreen(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) {
        delay(DWELL_MILLIS)
        onFinished()
    }

    // 파란 면이 상태 바와 내비게이션 바 뒤까지 이어지고 상태 바 글자는 흰색이다. 내용은 그 사이에 선다.
    MedicalMateStatusBarIcons(light = true)
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .backgroundBehindSystemBars(MedicalMateTheme.colors.bgPrimary),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    start = MedicalMateSize.gutter,
                    top = MedicalMateSize.contentTop,
                    end = MedicalMateSize.gutter,
                    bottom = MedicalMateSize.contentBottom,
                ),
            verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProfileCompleteMotion()
        }
        Box(modifier = Modifier.medicalMateBottomInset())
    }
}

/** 전달 가이드 11.3절. 진입, 충돌, 반동, 정지 위치를 순서대로 재생한다. */
@Composable
private fun ProfileCompleteMotion() {
    val enabled = rememberMedicalMateMotionEnabled()
    val travel = remember { Animatable(if (enabled) -ENTRY_TRAVEL else 0f) }
    val opacity = remember { Animatable(if (enabled) 0f else 1f) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            travel.snapTo(0f)
            opacity.snapTo(1f)
            return@LaunchedEffect
        }
        travel.animateTo(
            targetValue = OVERSHOOT,
            animationSpec = tween(durationMillis = 260, delayMillis = 150, easing = EnterEase),
        )
        travel.animateTo(-1.5f, tween(durationMillis = 60, delayMillis = 10, easing = LinearEasing))
        travel.animateTo(0f, tween(durationMillis = 120, delayMillis = 10, easing = RestEase))
    }
    LaunchedEffect(enabled) {
        if (enabled) opacity.animateTo(1f, tween(durationMillis = 260, delayMillis = 150, easing = EnterEase))
    }

    val titleAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (enabled) {
            alphaKeyframes(contact = 0.35f, rebound = 0.80f, rest = 1f)
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "titleAlpha",
    )
    val subAlpha by animateFloatAsState(
        targetValue = SUB_REST_ALPHA,
        animationSpec = if (enabled) {
            alphaKeyframes(contact = 0.12f, rebound = 0.55f, rest = SUB_REST_ALPHA)
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "subAlpha",
    )

    Box(Modifier.alpha(opacity.value)) { LogoMarkPair(offset = travel.value.dp) }
    Text(
        text = stringResource(R.string.profile_complete_title),
        style = MedicalMateTheme.typography.headingL,
        color = MedicalMateTheme.colors.fgOnPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(titleAlpha),
    )
    Text(
        text = stringResource(R.string.profile_complete_description),
        style = MedicalMateTheme.typography.bodyM,
        color = MedicalMateTheme.colors.fgOnPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(subAlpha),
    )
}

/**
 * 마크의 두 조각. [offset]은 왼쪽 조각의 가로 이동이고 오른쪽은 부호만 뒤집는다.
 *
 * 조각을 겹쳐 두면 원래 마크가 된다. 둘 다 장식이라 접근성 이름을 주지 않는다. 화면의
 * 뜻은 아래 제목이 전한다.
 */
@Composable
private fun LogoMarkPair(offset: Dp) {
    Box(modifier = Modifier.size(MarkSize)) {
        Image(
            painter = painterResource(MedicalMateLogo.MarkUpper),
            contentDescription = null,
            colorFilter = markTint(),
            modifier = Modifier
                .fillMaxSize()
                .offset(x = offset),
        )
        Image(
            painter = painterResource(MedicalMateLogo.MarkLower),
            contentDescription = null,
            colorFilter = markTint(),
            modifier = Modifier
                .fillMaxSize()
                .offset(x = -offset),
        )
    }
}

@Composable
private fun markTint() = ColorFilter.tint(MedicalMateTheme.colors.fgOnPrimary)

/** 제목과 설명은 로고 정지 시점까지 드러난다. */
private fun alphaKeyframes(contact: Float, rebound: Float, rest: Float): KeyframesSpec<Float> = keyframes {
    durationMillis = REST_MS
    0f at 0
    contact at CONTACT_MS
    rebound at REBOUND_MS
    rest at REST_MS
}

/** Figma 마크 크기. 1b-4의 인스턴스가 106이다. */
private val MarkSize = 106.dp

private const val ENTRY_TRAVEL = 150f
private const val OVERSHOOT = 4f
private const val CONTACT_MS = 410
private const val REBOUND_MS = 480
private const val REST_MS = 610

private val EnterEase = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val RestEase = CubicBezierEasing(0f, 0f, 0.58f, 1f)

/** 부제는 정지 상태에서도 완전히 불투명하지 않다. Figma `677:4017`이 0.85다. */
private const val SUB_REST_ALPHA = 0.85f

/** 완료 화면에서 홈으로 자동 이동하는 시간. */
private const val DWELL_MILLIS = 1_000L

@MedicalMateScreenPreviews
@Composable
private fun ProfileCompleteScreenPreview() {
    MedicalMateTheme {
        ProfileCompleteScreen(onFinished = {})
    }
}
