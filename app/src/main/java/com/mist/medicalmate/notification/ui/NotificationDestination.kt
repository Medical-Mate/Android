package com.mist.medicalmate.notification.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mist.medicalmate.R
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationType
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 알림 화면(1n-3). 홈 배너의 벨에서 연다. */
@Serializable
internal data object NotificationDestination

/**
 * 그래프 등록.
 *
 * @param onSettings 상단 `설정`. 내 정보(1s-1)의 알림 칸으로 간다.
 * @param onOpenDay 행을 눌렀다. 그 일정이 지금 있는 날의 일자 화면(1r-2)을 연다. 진료 후 기록 알림이면 마지막 값이 참이고
 *   일자 화면이 "이 날 기록"을 보이게 연다.
 */
internal fun NavGraphBuilder.notificationDestination(
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onOpenDay: (LocalDate, Long, Boolean) -> Unit,
) {
    composable<NotificationDestination> {
        NotificationRoute(onBack = onBack, onSettings = onSettings, onOpenDay = onOpenDay)
    }
}

@Composable
private fun NotificationRoute(
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onOpenDay: (LocalDate, Long, Boolean) -> Unit,
    viewModel: NotificationHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // 휴대폰 알림이 꺼져 있는지. 기기 설정에서 바꾸고 돌아올 수 있어 보일 때마다 다시 본다.
    var notificationsBlocked by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.load()
        notificationsBlocked = !NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    // 화면을 옮기기 전에 소비한다. 옮긴 뒤에는 이 효과가 취소돼 뒤에 둔 코드가 돌지 않는다.
    LaunchedEffect(state.open) {
        val target = state.open ?: return@LaunchedEffect
        viewModel.onOpenHandled()
        onOpenDay(target.date, target.appointmentId, target.focusRecord)
    }
    LaunchedEffect(state.gone) {
        if (!state.gone) return@LaunchedEffect
        delay(GONE_TOAST_MILLIS)
        viewModel.onGoneShown()
    }

    val today = LocalDate.now()
    val rows = state.rows.map { it.toRow(today) }
    NotificationHistoryScreen(
        tab = state.tab,
        content =
        when (val load = state.load) {
            NotificationLoad.Loading -> HistoryContent.Loading
            NotificationLoad.Failed -> HistoryContent.Failed
            is NotificationLoad.Loaded ->
                if (rows.isEmpty()) HistoryContent.Empty(allDisabled = state.allDisabled) else HistoryContent.Rows(rows)
        },
        onTab = viewModel::onTab,
        onOpen = { viewModel.onOpen(it.id) },
        onBack = onBack,
        onSettings = onSettings,
        onRetry = viewModel::load,
        onDeviceSettings = { context.openNotificationSettings() },
        notice =
        when {
            state.gone -> HistoryNotice.GONE
            state.refreshFailed -> HistoryNotice.REFRESH_FAILED
            notificationsBlocked && state.anyEnabled -> HistoryNotice.PERMISSION_OFF
            else -> null
        },
    )
}

/**
 * 한 문장 메시지와 받은 시각(알림 PRD).
 *
 * 진료 전은 "9월 18일 (금) 오전 10:30 서울OO병원 내과 진료가 있어요.", 진료 후 기록은 "9월 12일 (토) 서울OO병원 내과
 * 진료에서 들은 말을 남겨 볼까요?"다. 시간 미정이면 시각을, 병원이 없으면 병원을 뺀다. 진료 후 기록에는 시각을 적지 않는다.
 * 받은 시각은 오늘이면 시각만, 그 전이면 날짜와 시각이다.
 */
@Composable
private fun VisitNotification.toRow(today: LocalDate): HistoryRow {
    val before = type == VisitNotificationType.BEFORE_VISIT
    val subject =
        listOfNotNull(
            visitDate.format(VISIT_DATE),
            visitTime?.takeIf { before }?.format(TIME),
            clinic,
        ).joinToString(" ")
    val message =
        stringResource(
            if (before) R.string.notification_message_before else R.string.notification_message_after,
            subject,
        )
    return HistoryRow(id = id, message = message, receivedAt = occurredAt.receivedLabel(today), unread = unread)
}

private fun LocalDateTime.receivedLabel(today: LocalDate): String =
    if (toLocalDate() == today) format(TIME) else format(RECEIVED_DATE_TIME)

/** 이 앱의 알림 설정 화면. 휴대폰 알림이 꺼진 사람을 그 자리로 보낸다. */
private fun Context.openNotificationSettings() {
    val intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

private const val GONE_TOAST_MILLIS = 3_000L

private val VISIT_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

private val RECEIVED_DATE_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일 a h:mm", Locale.KOREAN)
