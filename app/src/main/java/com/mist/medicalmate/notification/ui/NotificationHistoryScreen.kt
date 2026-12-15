package com.mist.medicalmate.notification.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.FigmaEaseInAndOut
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateEmptyState
import com.mist.medicalmate.core.designsystem.component.MedicalMateEmptyStateType
import com.mist.medicalmate.core.designsystem.component.MedicalMateLoadingSpinner
import com.mist.medicalmate.core.designsystem.component.MedicalMateNavBar
import com.mist.medicalmate.core.designsystem.component.MedicalMateNotificationRow
import com.mist.medicalmate.core.designsystem.component.MedicalMateTabs
import com.mist.medicalmate.core.designsystem.component.MedicalMateToast
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastHost
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastTone
import com.mist.medicalmate.core.designsystem.medicalMateBottomInset
import com.mist.medicalmate.core.voice.rememberVoiceLazyListState

internal enum class HistoryTab(val titleRes: Int, val categoryRes: Int, val icon: Int) {
    BEFORE_VISIT(R.string.notification_before, R.string.notification_appointment, MedicalMateIcons.Calendar),
    AFTER_VISIT_RECORD(R.string.notification_after, R.string.notification_record, MedicalMateIcons.Note),
}

internal data class HistoryRow(val id: String, val message: String, val receivedAt: String, val unread: Boolean)

internal sealed interface HistoryContent {
    data class Rows(val entries: List<HistoryRow>) : HistoryContent
    data class Empty(val allDisabled: Boolean) : HistoryContent
    data object Loading : HistoryContent
    data object Failed : HistoryContent
}

internal enum class HistoryNotice {
    PERMISSION_OFF,

    /** 누른 알림의 일정을 지웠거나 취소했다. 동작 없이 알리기만 한다. */
    GONE,
}

/** 알림 정본 1n-3 계열의 표시 전용 화면. 이력 조회와 읽음 처리는 호출자가 제공한다. */
@Composable
internal fun NotificationHistoryScreen(
    tab: HistoryTab,
    content: HistoryContent,
    onTab: (HistoryTab) -> Unit,
    onOpen: (HistoryRow) -> Unit,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onRetry: () -> Unit,
    onDeviceSettings: () -> Unit,
    modifier: Modifier = Modifier,
    notice: HistoryNotice? = null,
) {
    val colors = MedicalMateTheme.colors
    Box(modifier.fillMaxSize().background(colors.bgSurface)) {
        Column(Modifier.fillMaxSize()) {
            MedicalMateNavBar(
                title = stringResource(R.string.notification_title),
                onLeadingClick = onBack,
                actionLabel = stringResource(R.string.notification_settings),
                onActionClick = onSettings,
            )
            MedicalMateTabs(
                firstLabel = stringResource(HistoryTab.BEFORE_VISIT.titleRes),
                secondLabel = stringResource(HistoryTab.AFTER_VISIT_RECORD.titleRes),
                firstSelected = tab == HistoryTab.BEFORE_VISIT,
                onSelect = { first -> onTab(if (first) HistoryTab.BEFORE_VISIT else HistoryTab.AFTER_VISIT_RECORD) },
            )
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().medicalMateBottomInset(),
                contentAlignment = Alignment.Center,
            ) {
                LoadedContent(content) { shown ->
                    HistoryBody(tab, shown, notice != null, onOpen, onRetry)
                }
            }
        }
        MedicalMateToastHost(value = notice, modifier = Modifier.align(Alignment.BottomCenter)) { shown ->
            HistoryToast(shown, onDeviceSettings)
        }
    }
}

/** 불러오는 중에서 넘어갈 때만 겹쳐 바뀐다(1n-3-5 → 1n-3, 0.22초). 탭을 바꿀 때는 프로토타입대로 바로 바뀐다. */
@Composable
private fun LoadedContent(content: HistoryContent, body: @Composable (HistoryContent) -> Unit) {
    AnimatedContent(
        targetState = content,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            if (initialState == HistoryContent.Loading || targetState == HistoryContent.Loading) {
                val dissolve = tween<Float>(LOADED_MILLIS, easing = FigmaEaseInAndOut)
                fadeIn(dissolve) togetherWith fadeOut(dissolve)
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        contentKey = { it::class },
        label = "history",
    ) { shown ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { body(shown) }
    }
}

@Composable
private fun HistoryBody(
    tab: HistoryTab,
    shown: HistoryContent,
    noticeShown: Boolean,
    onOpen: (HistoryRow) -> Unit,
    onRetry: () -> Unit,
) {
    when (shown) {
        is HistoryContent.Rows -> HistoryList(tab, shown.entries, noticeShown, onOpen)

        is HistoryContent.Empty ->
            MedicalMateEmptyState(
                type = MedicalMateEmptyStateType.NO_RECORD,
                icon = MedicalMateIcons.Bell,
                title = stringResource(R.string.notification_empty),
                description = stringResource(
                    if (shown.allDisabled) {
                        R.string.notification_disabled
                    } else {
                        R.string.notification_empty_help
                    },
                ),
                modifier = Modifier.padding(horizontal = MedicalMateSize.gutter),
            )

        HistoryContent.Loading ->
            MedicalMateLoadingSpinner(
                message = stringResource(R.string.notification_loading),
                indicatorColor = MedicalMateTheme.colors.fgDefault,
            )

        HistoryContent.Failed ->
            MedicalMateEmptyState(
                type = MedicalMateEmptyStateType.OFFLINE,
                title = stringResource(R.string.notification_failed),
                description = stringResource(R.string.notification_failed_help),
                actionLabel = stringResource(R.string.hospital_pick_retry),
                onActionClick = onRetry,
                modifier = Modifier.padding(horizontal = MedicalMateSize.gutter),
            )
    }
}

/**
 * 권한 꺼짐(Warning · 기기 설정) 토스트. 행동이 있어 5초 이상 보인다.
 * 열 수 없는 일정(Info)은 행동 없이 알리기만 한다.
 */
@Composable
private fun HistoryToast(notice: HistoryNotice, onDeviceSettings: () -> Unit) {
    val placed =
        Modifier
            .medicalMateBottomInset()
            .padding(horizontal = MedicalMateSize.gutter, vertical = MedicalMateSpace.s16)
    when (notice) {
        HistoryNotice.PERMISSION_OFF ->
            MedicalMateToast(
                message = stringResource(R.string.notification_permission_off),
                modifier = placed,
                tone = MedicalMateToastTone.WARNING,
                actionLabel = stringResource(R.string.notification_open_settings),
                onActionClick = onDeviceSettings,
            )

        HistoryNotice.GONE ->
            MedicalMateToast(message = stringResource(R.string.notification_gone), modifier = placed)
    }
}

/** 알림 목록. 토스트가 떠 있으면 목록 끝이 토스트 뒤에 가리지 않게 토스트 높이 + 32를 비운다. */
@Composable
private fun HistoryList(tab: HistoryTab, entries: List<HistoryRow>, toastShown: Boolean, onOpen: (HistoryRow) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // 저장되는 상태라 `설정`이나 일자 화면에 다녀와도 보던 자리로 돌아온다. 말로도 굴린다.
        state = rememberVoiceLazyListState(),
        contentPadding = PaddingValues(
            bottom = if (toastShown) MedicalMateSize.touchMin + MedicalMateSpace.s32 else MedicalMateSize.contentBottom,
        ),
    ) {
        items(entries, key = HistoryRow::id) { row ->
            MedicalMateNotificationRow(
                icon = tab.icon,
                category = stringResource(tab.categoryRes),
                receivedAt = row.receivedAt,
                message = row.message,
                unread = row.unread,
                unreadLabel = stringResource(R.string.notification_unread),
                onClick = { onOpen(row) },
            )
        }
    }
}

@MedicalMateScreenPreviews
@Composable
private fun NotificationHistoryScreenPreview() {
    MedicalMateTheme {
        NotificationHistoryScreen(
            tab = HistoryTab.BEFORE_VISIT,
            content = HistoryContent.Rows(
                listOf(HistoryRow("1", "9월 18일 (금) 오전 10:30 서울OO병원 내과 진료가 있어요.", "오전 10:30", true)),
            ),
            onTab = {},
            onOpen = {},
            onBack = {},
            onSettings = {},
            onRetry = {},
            onDeviceSettings = {},
        )
    }
}

private const val LOADED_MILLIS = 220
