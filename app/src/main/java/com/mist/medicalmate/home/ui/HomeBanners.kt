package com.mist.medicalmate.home.ui

import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.component.MedicalMateBannerEntrance
import com.mist.medicalmate.core.designsystem.component.MedicalMateBannerLink
import com.mist.medicalmate.core.designsystem.component.MedicalMateHomeBannerHeader
import com.mist.medicalmate.core.designsystem.component.MedicalMateHomeBannerPage
import com.mist.medicalmate.core.designsystem.rememberMedicalMateMotionEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalTime

/*
 * 홈 맨 위 사진 배너(#312). Figma `Home Banner` 다섯 장과 각 장의 문구 · 사진 · 링크.
 */

/**
 * 배너를 저절로 넘긴다. 첫 장은 5초, 나머지는 4초 머문다.
 *
 * [paused]가 참인 동안은 세지 않고, 풀리면 첫 장이라도 4초부터 다시 센다.
 */
@Composable
private fun BannerAutoAdvance(pager: PagerState, size: Int, paused: () -> Boolean) {
    LaunchedEffect(pager, size) {
        var resuming = false
        snapshotFlow { pager.settledPage to paused() }
            .collectLatest { (page, held) ->
                if (held) {
                    resuming = true
                    return@collectLatest
                }
                val duration = if (!resuming && page % size == 0) FIRST_BANNER_DWELL_MILLIS else BANNER_DWELL_MILLIS
                delay(duration)
                resuming = false
                launch {
                    pager.animateScrollToPage(
                        (page + 1).coerceAtMost(pager.pageCount - 1),
                        animationSpec = tween(BANNER_SLIDE_MILLIS, easing = MotionEasing),
                    )
                }
            }
    }
}

/** 손가락이 닿아 있는 동안 [onPress]에 참을 준다. 넘기는 제스처는 소비하지 않는다. */
private fun Modifier.trackPress(onPress: (Boolean) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        onPress(true)
        try {
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
            } while (event.changes.any { it.pressed })
        } finally {
            onPress(false)
        }
    }
}

/**
 * 맨 위 사진 배너. 장이 넘어가도 헤더는 그대로 있다.
 *
 * 첫 장은 5초, 나머지는 4초 보여 준 뒤 0.5초 동안 넘긴다. 손이 닿거나 배너에 초점이
 * 있으면 멈추고, 조작이 끝나면 4초부터 다시 센다. 동작 줄이기가 켜지면 자동 넘김은 멈춘다.
 */
@Composable
internal fun HomeBannerPager(
    content: HomeUiState.Content,
    callbacks: HomeCallbacks,
    entrance: HomeEntryMotion,
    modifier: Modifier = Modifier,
    statusBar: Dp = 0.dp,
) {
    val banners = content.banners
    val looping = banners.size > 1
    val pager =
        rememberPagerState(initialPage = if (looping) LOOP_START - LOOP_START % banners.size else 0) {
            if (looping) LOOP_PAGES else banners.size
        }
    val animated = rememberMedicalMateMotionEnabled()
    var touched by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var bounds by remember { mutableStateOf(Rect.Zero) }
    val accessibilityFocused = rememberBannerAccessibilityFocus(bounds, enabled = looping && animated)

    if (looping && animated && entrance.finished) {
        BannerAutoAdvance(pager, banners.size) { touched || focused || accessibilityFocused.value }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pager,
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { bounds = it.boundsInRoot() }
                .onFocusChanged { focused = it.hasFocus }
                .focusGroup()
                .trackPress { touched = it },
        ) { page ->
            val index = page % banners.size
            BannerPage(
                banner = banners[index],
                page = stringResource(R.string.home_banner_page, index + 1, banners.size),
                callbacks = callbacks,
                entrance = entrance.banner,
            )
        }
        // 사진은 상태바 뒤까지 잇고 헤더는 상태바 아래에 둔다.
        MedicalMateHomeBannerHeader(
            modifier = Modifier.padding(top = statusBar).then(entrance.header),
            userInitial = content.userInitial,
            notificationLabel =
            stringResource(
                if (content.hasUnreadNotification) R.string.home_notification_unread else R.string.home_notification,
            ),
            profileLabel = stringResource(R.string.home_profile),
            onNotificationClick = callbacks.onNotificationClick,
            onProfileClick = callbacks.onProfileClick,
            hasUnread = content.hasUnreadNotification,
        )
    }
}

/** 배너 한 장. 문구와 사진과 링크를 고른다. */
@Composable
private fun BannerPage(
    banner: HomeBanner,
    page: String,
    callbacks: HomeCallbacks,
    entrance: MedicalMateBannerEntrance,
) {
    val copy = bannerCopy(banner)
    MedicalMateHomeBannerPage(
        image = banner.image(),
        scrimOpacity = banner.scrimOpacity,
        entrance = entrance,
        title = copy.title,
        body = copy.body,
        link = copy.link?.let {
            MedicalMateBannerLink(label = it, page = page, onClick = { callbacks.onBannerClick(banner) })
        },
    )
}

private class BannerCopy(val title: String, val body: String, val link: String?)

@Composable
private fun bannerCopy(banner: HomeBanner): BannerCopy = when (banner) {
    HomeBanner.Welcome ->
        BannerCopy(
            stringResource(R.string.home_banner_welcome_title),
            stringResource(R.string.home_banner_welcome_body),
            link = null,
        )

    is HomeBanner.Today ->
        BannerCopy(
            stringResource(R.string.home_banner_today_title),
            banner.clinic?.let { stringResource(R.string.home_banner_today_body, it) }
                ?: stringResource(R.string.home_banner_today_body_no_clinic),
            stringResource(R.string.home_banner_today_link),
        )

    is HomeBanner.Tomorrow ->
        BannerCopy(
            stringResource(R.string.home_banner_tomorrow_title),
            tomorrowDetail(banner.time, banner.clinic)?.let { stringResource(R.string.home_banner_tomorrow_body, it) }
                ?: stringResource(R.string.home_banner_tomorrow_body_no_detail),
            stringResource(R.string.home_banner_tomorrow_link),
        )

    is HomeBanner.CardReady ->
        BannerCopy(
            stringResource(R.string.home_banner_card_title),
            stringResource(R.string.home_banner_card_body, banner.symptom),
            stringResource(R.string.home_banner_card_link),
        )

    HomeBanner.Message ->
        BannerCopy(
            stringResource(R.string.home_banner_message_title),
            stringResource(R.string.home_banner_message_body),
            stringResource(R.string.home_banner_message_link),
        )

    HomeBanner.Schedule ->
        BannerCopy(
            stringResource(R.string.home_banner_schedule_title),
            stringResource(R.string.home_banner_schedule_body),
            stringResource(R.string.home_banner_schedule_link),
        )

    is HomeBanner.SaveCard ->
        BannerCopy(
            stringResource(R.string.home_banner_save_title),
            stringResource(R.string.home_banner_save_body),
            stringResource(R.string.home_banner_save_link),
        )

    HomeBanner.Mate ->
        BannerCopy(
            stringResource(R.string.home_banner_mate_title),
            stringResource(R.string.home_banner_mate_body),
            stringResource(R.string.home_banner_mate_link),
        )
}

/** "오전 10:30 서울OO병원 내과". 있는 것만 잇는다. 둘 다 없으면 null이다. */
internal fun tomorrowDetail(time: LocalTime?, clinic: String?): String? =
    listOfNotNull(time?.format(bannerTime), clinic).joinToString(" ").ifEmpty { null }

/** 장마다 다른 사진. 첫 장 자리의 셋은 같은 사진이고, 처음 홈은 그 사진을 짧은 칸에 맞춰 뽑은 것이다. */
@DrawableRes
private fun HomeBanner.image(): Int = when (this) {
    // 첫 장은 상황이 달라도 같은 사진이다(1n-2 · 1n-1 · 1n-1-4 · 1n-1-5가 모두 한 이미지를 쓴다).
    HomeBanner.Welcome, is HomeBanner.Today, is HomeBanner.Tomorrow, is HomeBanner.CardReady ->
        R.drawable.img_home_banner_first
    HomeBanner.Message -> R.drawable.img_home_banner_message
    HomeBanner.Schedule -> R.drawable.img_home_banner_schedule
    is HomeBanner.SaveCard -> R.drawable.img_home_banner_save
    HomeBanner.Mate -> R.drawable.img_home_banner_mate
}

private val HomeBanner.scrimOpacity: Float
    get() = when (this) {
        HomeBanner.Welcome -> 0.15f
        is HomeBanner.Today, is HomeBanner.Tomorrow, is HomeBanner.CardReady -> 0.24f
        HomeBanner.Message -> 0.16f
        HomeBanner.Schedule -> 0.50f
        is HomeBanner.SaveCard -> 0.41f
        HomeBanner.Mate -> 0.28f
    }

/**
 * Compose 키보드 초점과 별도로, TalkBack이 초점을 둔 가상 노드가 배너 안에 있는지 확인한다.
 * 접근성 초점 변화는 호스트가 소유하므로 자동 재생을 하는 동안만 조회한다.
 */
@Composable
private fun rememberBannerAccessibilityFocus(bounds: Rect, enabled: Boolean): androidx.compose.runtime.State<Boolean> {
    val focused = remember { mutableStateOf(false) }
    val view = LocalView.current
    val latestBounds = androidx.compose.runtime.rememberUpdatedState(bounds)
    LaunchedEffect(view, enabled) {
        if (!enabled) {
            focused.value = false
            return@LaunchedEffect
        }
        val manager = view.context.getSystemService(AccessibilityManager::class.java)
        val location = IntArray(2)
        val nodeBounds = android.graphics.Rect()
        while (true) {
            val node = if (manager?.isTouchExplorationEnabled == true) {
                view.accessibilityNodeProvider?.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
            } else {
                null
            }
            focused.value = if (node != null) {
                node.getBoundsInScreen(nodeBounds)
                view.getLocationOnScreen(location)
                latestBounds.value.contains(
                    androidx.compose.ui.geometry.Offset(
                        (nodeBounds.centerX() - location[0]).toFloat(),
                        (nodeBounds.centerY() - location[1]).toFloat(),
                    ),
                )
            } else {
                false
            }
            delay(ACCESSIBILITY_FOCUS_CHECK_MS)
        }
    }
    return focused
}

/** 문서의 기본 곡선 `cubic-bezier(0.22, 1, 0.36, 1)`. */
private val MotionEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private const val FIRST_BANNER_DWELL_MILLIS = 5_000L
private const val BANNER_DWELL_MILLIS = 4_000L
private const val ACCESSIBILITY_FOCUS_CHECK_MS = 150L
private const val BANNER_SLIDE_MILLIS = 500

/** 끝없이 도는 것처럼 보이게 잡은 장 수와 시작점. */
private const val LOOP_PAGES = 10_000
private const val LOOP_START = LOOP_PAGES / 2
